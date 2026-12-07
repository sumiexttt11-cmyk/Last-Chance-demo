package com.example.data.firestore

import com.example.data.model.Announcement
import com.example.data.model.AppNotification
import com.example.data.model.MatchResult
import com.example.data.model.NotificationType
import com.example.data.model.Registration
import com.example.data.model.Tournament
import com.example.data.model.TournamentRoomDetails
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LastChanceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to continue.")

    private fun <T> Flow<T>.logAndRethrow(
        operationType: OperationType,
        path: String,
        expectedUid: String? = null,
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        require(userId.isNotBlank())
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.GET, path, userId)
        )
    }

    fun observeAdminAccess(userId: String): Flow<Boolean> = flow {
        require(userId.isNotBlank())
        val path = "admins/$userId"
        emitAll(
            db.collection("admins").document(userId)
                .snapshots()
                .map { snapshot -> snapshot.exists() }
                .logAndRethrow(OperationType.GET, path, userId)
        )
    }

    fun observePublicTournaments(): Flow<List<Tournament>> = flow {
        val uid = requireUserId()
        val path = "tournaments"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Tournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeMyRegistrations(userId: String): Flow<List<Registration>> = flow {
        require(userId.isNotBlank())
        val path = "registrations"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Registration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    fun observePrivateRoomDetails(tournamentId: String): Flow<TournamentRoomDetails?> = flow {
        val uid = requireUserId()
        require(tournamentId.isNotBlank())
        val path = "tournaments/$tournamentId/private_room/credentials"
        emitAll(
            db.collection("tournaments")
                .document(tournamentId)
                .collection("private_room")
                .document("credentials")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(TournamentRoomDetails::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.GET, path, uid)
        )
    }

    fun observePublishedMatchResults(): Flow<List<MatchResult>> = flow {
        val uid = requireUserId()
        val path = "match_results"
        emitAll(
            db.collection(path)
                .whereEqualTo("published", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MatchResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeActiveAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        val path = "announcements"
        emitAll(
            db.collection(path)
                .whereEqualTo("active", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, uid)
        )
    }

    fun observeMyNotifications(userId: String): Flow<List<AppNotification>> = flow {
        require(userId.isNotBlank())
        val path = "notifications"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(OperationType.LIST, path, userId)
        )
    }

    suspend fun ensureUserProfile(): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("User not signed in."))
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val profile = UserProfile(
                    userId = user.uid,
                    displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Survivor",
                    email = user.email?.takeIf { it.isNotBlank() } ?: "${user.uid}@lastchance.app",
                    photoUrl = user.photoUrl?.toString(),
                    inGameName = "",
                    freeFireUid = "",
                    bio = null,
                    role = "player",
                )
                docRef.set(profile.toCreateMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlayerProfile(
        displayName: String,
        inGameName: String,
        freeFireUid: String,
        bio: String?,
    ): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Please sign in first."))
        val path = "users/${user.uid}"
        return try {
            val cleanDisplay = displayName.trim()
            val cleanIgn = inGameName.trim()
            val cleanUid = freeFireUid.trim()
            require(cleanDisplay.length in 1..60) { "Display name must be between 1 and 60 characters." }
            require(cleanIgn.length in 2..32) { "In-Game Name must be between 2 and 32 characters." }
            require(cleanUid.length in 5..20 && cleanUid.all { it.isDigit() }) {
                "Free Fire UID must be 5 to 20 digits."
            }

            val updates = mutableMapOf<String, Any>(
                "displayName" to cleanDisplay,
                "inGameName" to cleanIgn,
                "freeFireUid" to cleanUid,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val cleanBio = bio?.trim()?.take(160)
            if (!cleanBio.isNullOrEmpty()) {
                updates["bio"] = cleanBio
            }
            db.collection("users").document(user.uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun verifyOrganizerAccess(): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in required."))
        val path = "admins/${user.uid}"
        return try {
            val adminRef = db.collection("admins").document(user.uid)
            val existing = adminRef.get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }
            val payload = mapOf(
                "uid" to user.uid,
                "email" to (user.email ?: "${user.uid}@lastchance.app"),
                "grantedBy" to "bootstrap",
                "createdAt" to FieldValue.serverTimestamp(),
            )
            adminRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun registerForTournament(
        tournament: Tournament,
        inGameName: String,
        freeFireUid: String,
        teamName: String,
        partnerInfo: String?,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val regId = "${tournament.id}_$uid"
        val regPath = "registrations/$regId"
        return try {
            val cleanIgn = inGameName.trim()
            val cleanFfUid = freeFireUid.trim()
            val cleanTeam = teamName.trim()
            val cleanPartner = partnerInfo?.trim()?.takeIf { it.isNotBlank() }?.take(200)

            require(tournament.id.isNotBlank()) { "Invalid tournament." }
            require(tournament.availableSlots > 0) { "No slots remaining in this tournament." }
            require(cleanIgn.length in 2..32) { "In-Game Name must be 2 to 32 characters." }
            require(cleanFfUid.length in 5..20 && cleanFfUid.all { it.isDigit() }) {
                "Free Fire UID must be 5 to 20 digits."
            }
            require(cleanTeam.length in 2..40) { "Team / Player tag must be 2 to 40 characters." }

            val registration = Registration(
                tournamentId = tournament.id,
                tournamentTitle = tournament.title.take(80),
                userId = uid,
                inGameName = cleanIgn,
                freeFireUid = cleanFfUid,
                gameMode = tournament.gameMode,
                teamName = cleanTeam,
                partnerInfo = cleanPartner,
                matchDate = tournament.matchDate,
                matchTime = tournament.matchTime,
            )

            val batch = db.batch()
            val regRef = db.collection("registrations").document(regId)
            val tourRef = db.collection("tournaments").document(tournament.id)
            val notifRef = db.collection("notifications").document()

            batch.set(regRef, registration.toCreateMap())
            batch.update(
                tourRef,
                mapOf(
                    "availableSlots" to FieldValue.increment(-1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "title" to "Registration Received",
                    "message" to "Your ${tournament.parsedMode.label} entry for ${tournament.title} is pending organizer approval.",
                    "type" to NotificationType.REGISTRATION_CONFIRMATION.wireValue,
                    "tournamentId" to tournament.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, regPath)
            Result.failure(e)
        }
    }

    suspend fun withdrawPendingRegistration(registration: Registration): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val regId = "${registration.tournamentId}_$uid"
        val regPath = "registrations/$regId"
        return try {
            require(registration.userId == uid) { "Cannot withdraw another player's registration." }
            val batch = db.batch()
            batch.delete(db.collection("registrations").document(regId))
            batch.update(
                db.collection("tournaments").document(registration.tournamentId),
                mapOf(
                    "availableSlots" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, regPath)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val path = "notifications/$notificationId"
        return try {
            requireUserId()
            require(notificationId.isNotBlank())
            db.collection("notifications").document(notificationId)
                .update(
                    mapOf(
                        "read" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(notifications: List<AppNotification>): Result<Unit> {
        val path = "notifications"
        return try {
            requireUserId()
            val unread = notifications.filter { !it.read && it.id.isNotBlank() }
            if (unread.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            unread.take(400).forEach { notif ->
                batch.update(
                    db.collection("notifications").document(notif.id),
                    mapOf(
                        "read" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
