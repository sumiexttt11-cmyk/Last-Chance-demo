const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_uid_001";
const ADMIN_EMAIL = "sumiexttt.11@gmail.com";
const PLAYER_A_UID = "player_a_123";
const PLAYER_B_UID = "player_b_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowMinus(ms = 1000) {
  return new Date(Date.now() - ms);
}

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("tournaments").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("users").doc(PLAYER_A_UID).get());
  await assertFails(unauthDb.collection("announcements").where("active", "==", true).get());
  await assertFails(
    unauthDb.collection("tournaments").doc("t1").set({
      title: "Fake",
    })
  );
});

test("User profile isolation, self-registration, and anti-privilege-escalation", async () => {
  const playerADb = testEnv.authenticatedContext(PLAYER_A_UID, {
    email: "playera@example.com",
    email_verified: true,
  }).firestore();
  const playerBDb = testEnv.authenticatedContext(PLAYER_B_UID, {
    email: "playerb@example.com",
    email_verified: true,
  }).firestore();

  const ts = nowMinus(2000);
  // Valid profile create
  await assertSucceeds(
    playerADb.collection("users").doc(PLAYER_A_UID).set({
      userId: PLAYER_A_UID,
      displayName: "ShadowStrike",
      email: "playera@example.com",
      inGameName: "LC_Shadow",
      freeFireUid: "2849102938",
      role: "player",
      totalMatches: 0,
      totalKills: 0,
      totalWins: 0,
      badges: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Player cannot escalate their own role to admin or inflate stats
  await assertFails(
    playerADb.collection("users").doc(PLAYER_A_UID).update({
      role: "admin",
      updatedAt: nowMinus(500),
    })
  );
  await assertFails(
    playerADb.collection("users").doc(PLAYER_A_UID).update({
      totalKills: 99,
      updatedAt: nowMinus(500),
    })
  );

  // Valid player profile edit (IGN + UID + bio)
  await assertSucceeds(
    playerADb.collection("users").doc(PLAYER_A_UID).update({
      inGameName: "LC_ShadowX",
      freeFireUid: "2849102939",
      bio: "Rusher main",
      updatedAt: nowMinus(500),
    })
  );

  // Cross-user PII read/list denied
  await assertFails(playerBDb.collection("users").doc(PLAYER_A_UID).get());
  await assertFails(playerBDb.collection("users").get());
});

test("Admin email spoofing with unverified email is strictly rejected", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  const ts = nowMinus(2000);

  await assertFails(
    spoofDb.collection("admins").doc("spoof_uid").set({
      uid: "spoof_uid",
      email: ADMIN_EMAIL,
      grantedBy: "bootstrap",
      createdAt: ts,
    })
  );

  await assertFails(
    spoofDb.collection("tournaments").doc("tour_spoof").set({
      title: "Spoof Cup",
      subtitle: "Invalid",
      bannerKey: "crimson_inferno",
      gameMode: "SOLO",
      mapName: "Bermuda",
      matchDate: "2026-12-20",
      matchTime: "20:00 IST",
      maxSlots: 48,
      availableSlots: 48,
      rules: "Standard Free Fire community fair-play rules.",
      rewardLabel: "Champion Badge",
      status: "upcoming",
      featured: true,
      visibility: "public",
      roomPublished: false,
      createdBy: "spoof_uid",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Private room credentials are strictly protected until player is approved", async () => {
  const adminDb = adminContext().firestore();
  const playerADb = testEnv.authenticatedContext(PLAYER_A_UID).firestore();
  const playerBDb = testEnv.authenticatedContext(PLAYER_B_UID).firestore();
  const ts = nowMinus(5000);

  // Admin creates tournament and publishes private room
  await assertSucceeds(
    adminDb.collection("tournaments").doc("tour_1").set({
      title: "Last Chance Bermuda Cup",
      subtitle: "Zero Entry Community Clash",
      bannerKey: "crimson_inferno",
      gameMode: "SQUAD",
      mapName: "Bermuda",
      matchDate: "2026-12-22",
      matchTime: "21:00 IST",
      maxSlots: 12,
      availableSlots: 12,
      rules: "No emulators, no teaming, no hacks. Respect lobby timer.",
      rewardLabel: "Booyah Hall of Fame Badge",
      status: "upcoming",
      featured: true,
      visibility: "public",
      roomPublished: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("tournaments").doc("tour_1").collection("private_room").doc("credentials").set({
      tournamentId: "tour_1",
      roomId: "88441122",
      roomPassword: "LC99",
      serverNote: "Join 10 minutes early in Slot 1-12.",
      updatedBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Unregistered Player B CANNOT read private room details
  await assertFails(
    playerBDb.collection("tournaments").doc("tour_1").collection("private_room").doc("credentials").get()
  );

  // Player A submits registration atomically with slot decrement
  const batch = playerADb.batch();
  const regRef = playerADb.collection("registrations").doc(`tour_1_${PLAYER_A_UID}`);
  const tourRef = playerADb.collection("tournaments").doc("tour_1");
  batch.set(regRef, {
    tournamentId: "tour_1",
    tournamentTitle: "Last Chance Bermuda Cup",
    userId: PLAYER_A_UID,
    inGameName: "LC_Striker",
    freeFireUid: "123456789",
    gameMode: "SQUAD",
    teamName: "Red Vipers",
    partnerInfo: "Teammates: Viper2, Viper3, Viper4",
    matchDate: "2026-12-22",
    matchTime: "21:00 IST",
    status: "pending",
    createdAt: nowMinus(1000),
    updatedAt: nowMinus(1000),
  });
  batch.update(tourRef, {
    availableSlots: 11,
    updatedAt: nowMinus(1000),
  });
  await assertSucceeds(batch.commit());

  // While status is pending, Player A STILL CANNOT read private room details
  await assertFails(
    playerADb.collection("tournaments").doc("tour_1").collection("private_room").doc("credentials").get()
  );

  // Player A CANNOT self-approve registration
  await assertFails(
    playerADb.collection("registrations").doc(`tour_1_${PLAYER_A_UID}`).update({
      status: "approved",
      updatedAt: nowMinus(500),
    })
  );

  // Admin approves Player A
  await assertSucceeds(
    adminDb.collection("registrations").doc(`tour_1_${PLAYER_A_UID}`).update({
      status: "approved",
      adminNote: "Roster verified",
      updatedAt: nowMinus(400),
    })
  );

  // Now approved Player A CAN read private room details, while Player B STILL CANNOT
  await assertSucceeds(
    playerADb.collection("tournaments").doc("tour_1").collection("private_room").doc("credentials").get()
  );
  await assertFails(
    playerBDb.collection("tournaments").doc("tour_1").collection("private_room").doc("credentials").get()
  );
});

test("Leaderboard, announcements, and per-user notifications enforce role & ownership isolation", async () => {
  const adminDb = adminContext().firestore();
  const playerADb = testEnv.authenticatedContext(PLAYER_A_UID).firestore();
  const playerBDb = testEnv.authenticatedContext(PLAYER_B_UID).firestore();
  const ts = nowMinus(3000);

  await assertSucceeds(
    adminDb.collection("tournaments").doc("tour_2").set({
      title: "Solo Inferno",
      subtitle: "Fast Rush",
      bannerKey: "bermuda_ops",
      gameMode: "SOLO",
      mapName: "Bermuda",
      matchDate: "2026-12-25",
      matchTime: "19:00 IST",
      maxSlots: 48,
      availableSlots: 48,
      rules: "Solo rules: no teaming allowed.",
      rewardLabel: "MVP Title",
      status: "completed",
      featured: false,
      visibility: "public",
      roomPublished: false,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Player cannot write match_results or announcements
  await assertFails(
    playerADb.collection("match_results").doc("res_1").set({
      tournamentId: "tour_2",
      tournamentTitle: "Solo Inferno",
      gameMode: "SOLO",
      userId: PLAYER_A_UID,
      playerName: "Hacker",
      freeFireUid: "123456789",
      teamName: "Solo",
      kills: 20,
      placement: 1,
      totalPoints: 50,
      published: true,
      matchDate: "2026-12-25",
      createdBy: PLAYER_A_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin publishes match result & announcement & notification
  await assertSucceeds(
    adminDb.collection("match_results").doc("res_1").set({
      tournamentId: "tour_2",
      tournamentTitle: "Solo Inferno",
      gameMode: "SOLO",
      userId: PLAYER_A_UID,
      playerName: "LC_Striker",
      freeFireUid: "123456789",
      teamName: "LC_Striker",
      kills: 8,
      placement: 1,
      totalPoints: 20,
      badge: "BOOYAH KING",
      published: true,
      matchDate: "2026-12-25",
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("announcements").doc("ann_1").set({
      title: "Season 1 Open",
      message: "Welcome to Last Chance India community tournaments.",
      category: "system",
      pinned: true,
      active: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    adminDb.collection("notifications").doc("notif_1").set({
      userId: PLAYER_A_UID,
      title: "Room Published",
      message: "Check My Tournaments for your match lobby details.",
      type: "room_published",
      tournamentId: "tour_2",
      read: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered Kotlin queries succeed
  await assertSucceeds(playerADb.collection("tournaments").where("visibility", "==", "public").get());
  await assertSucceeds(playerADb.collection("match_results").where("published", "==", true).get());
  await assertSucceeds(playerADb.collection("announcements").where("active", "==", true).get());
  await assertSucceeds(playerADb.collection("notifications").where("userId", "==", PLAYER_A_UID).get());
  await assertSucceeds(playerADb.collection("registrations").where("userId", "==", PLAYER_A_UID).get());

  // Unfiltered list queries fail for non-admins
  await assertFails(playerADb.collection("notifications").get());
  await assertFails(playerADb.collection("registrations").get());
  await assertFails(playerBDb.collection("notifications").where("userId", "==", PLAYER_A_UID).get());

  // Player A can mark own notification as read
  await assertSucceeds(
    playerADb.collection("notifications").doc("notif_1").update({
      read: true,
      updatedAt: nowMinus(200),
    })
  );
});
