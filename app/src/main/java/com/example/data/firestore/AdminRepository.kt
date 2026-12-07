package com.example.data.firestore

import com.example.data.model.AdminRecord
import com.example.data.model.Announcement
import com.example.data.model.AnnouncementCategory
import com.example.data.model.BannerPreset
import com.example.data.model.GameMode
import com.example.data.model.MatchResult
import com.example.data.model.NotificationType
import com.example.data.model.Registration
import com.example.data.model.RegistrationStatus
import com.example.data.model.Tournament
import com.example.data.model.TournamentRoomDetails
import com.example.data.model.TournamentStatus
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

class AdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireAdminUid(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Admin sign-in required.")

    private fun <T> Flow<T>.logAndRethrow(
        operationType: OperationType,
        path: String,
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeAllTournaments(): Flow<List<Tournament>> = flow {
        requireAdminUid()
        emitAll(
            db.collection("tournaments")
                .snapshots()
                .map { it.toObjects(Tournament::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "tournaments")
        )
    }

    fun observeAllRegistrations(): Flow<List<Registration>> = flow {
        requireAdminUid()
        emitAll(
            db.collection("registrations")
                .snapshots()
                .map { it.toObjects(Registration::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "registrations")
        )
    }

    fun observeAllMatchResults(): Flow<List<MatchResult>> = flow {
        requireAdminUid()
        emitAll(
            db.collection("match_results")
                .snapshots()
                .map { it.toObjects(MatchResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "match_results")
        )
    }

    fun observeAllAnnouncements(): Flow<List<Announcement>> = flow {
        requireAdminUid()
        emitAll(
            db.collection("announcements")
                .snapshots()
                .map { it.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "announcements")
        )
    }

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        requireAdminUid()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { it.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "users")
        )
    }

    fun observeAllAdmins(): Flow<List<AdminRecord>> = flow {
        requireAdminUid()
        emitAll(
            db.collection("admins")
                .snapshots()
                .map { it.toObjects(AdminRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "admins")
        )
    }

    suspend fun getRoomDetailsForAdmin(tournamentId: String): Result<TournamentRoomDetails?> {
        val path = "tournaments/$tournamentId/private_room/credentials"
        return try {
            requireAdminUid()
            val snap = db.collection("tournaments")
                .document(tournamentId)
                .collection("private_room")
                .document("credentials")
                .get()
                .await()
            val details = if (snap.exists()) {
                snap.toObject(TournamentRoomDetails::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(details)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun createTournament(
        title: String,
        subtitle: String,
        bannerPreset: BannerPreset,
        gameMode: GameMode,
        mapName: String,
        matchDate: String,
        matchTime: String,
        maxSlots: Long,
        rules: String,
        rewardLabel: String,
        status: TournamentStatus,
        featured: Boolean,
        visibility: String,
    ): Result<Unit> {
        val path = "tournaments"
        return try {
            val adminUid = requireAdminUid()
            require(title.trim().length in 3..80) { "Title must be 3 to 80 characters." }
            require(mapName.trim().length in 2..40) { "Map name must be 2 to 40 characters." }
            require(matchDate.trim().length in 4..30) { "Enter a valid match date." }
            require(matchTime.trim().length in 3..20) { "Enter a valid match time." }
            require(maxSlots in 1L..100L) { "Max slots must be between 1 and 100." }
            require(rules.trim().length in 10..2000) { "Rules must be at least 10 characters." }
            require(rewardLabel.trim().length in 2..100) { "Non-cash reward label must be 2 to 100 characters." }

            val tournament = Tournament(
                title = title.trim(),
                subtitle = subtitle.trim().take(120),
                bannerKey = bannerPreset.wireValue,
                gameMode = gameMode.wireValue,
                mapName = mapName.trim(),
                matchDate = matchDate.trim(),
                matchTime = matchTime.trim(),
                maxSlots = maxSlots,
                availableSlots = maxSlots,
                rules = rules.trim(),
                rewardLabel = rewardLabel.trim(),
                status = status.wireValue,
                featured = featured,
                visibility = if (visibility == "draft") "draft" else "public",
                roomPublished = false,
                createdBy = adminUid,
            )
            db.collection("tournaments").document().set(tournament.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTournament(
        existing: Tournament,
        title: String,
        subtitle: String,
        bannerPreset: BannerPreset,
        gameMode: GameMode,
        mapName: String,
        matchDate: String,
        matchTime: String,
        maxSlots: Long,
        availableSlots: Long,
        rules: String,
        rewardLabel: String,
        status: TournamentStatus,
        featured: Boolean,
        visibility: String,
    ): Result<Unit> {
        val path = "tournaments/${existing.id}"
        return try {
            requireAdminUid()
            require(existing.id.isNotBlank())
            require(title.trim().length in 3..80) { "Title must be 3 to 80 characters." }
            require(maxSlots in 1L..100L) { "Max slots must be 1 to 100." }
            val boundedAvailable = availableSlots.coerceIn(0L, maxSlots)
            require(rules.trim().length in 10..2000) { "Rules must be at least 10 characters." }

            val scheduleChanged = existing.matchDate != matchDate.trim() || existing.matchTime != matchTime.trim()

            db.collection("tournaments").document(existing.id)
                .update(
                    mapOf(
                        "title" to title.trim().take(80),
                        "subtitle" to subtitle.trim().take(120),
                        "bannerKey" to bannerPreset.wireValue,
                        "gameMode" to gameMode.wireValue,
                        "mapName" to mapName.trim().take(40),
                        "matchDate" to matchDate.trim().take(30),
                        "matchTime" to matchTime.trim().take(20),
                        "maxSlots" to maxSlots,
                        "availableSlots" to boundedAvailable,
                        "rules" to rules.trim().take(2000),
                        "rewardLabel" to rewardLabel.trim().take(100),
                        "status" to status.wireValue,
                        "featured" to featured,
                        "visibility" to if (visibility == "draft") "draft" else "public",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                .await()

            if (scheduleChanged) {
                notifyTournamentRegistrants(
                    tournamentId = existing.id,
                    title = "Schedule Updated",
                    message = "${title.trim()} match moved to ${matchDate.trim()} at ${matchTime.trim()}.",
                    type = NotificationType.SCHEDULE_UPDATE,
                    approvedOnly = false,
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTournament(tournamentId: String): Result<Unit> {
        val path = "tournaments/$tournamentId"
        return try {
            requireAdminUid()
            require(tournamentId.isNotBlank())
            db.collection("tournaments").document(tournamentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun publishRoomCredentials(
        tournament: Tournament,
        roomId: String,
        roomPassword: String,
        serverNote: String?,
    ): Result<Unit> {
        val path = "tournaments/${tournament.id}/private_room/credentials"
        return try {
            val adminUid = requireAdminUid()
            val cleanRoomId = roomId.trim()
            val cleanPassword = roomPassword.trim()
            require(cleanRoomId.length in 2..40) { "Room ID must be 2 to 40 characters." }
            require(cleanPassword.length in 1..40) { "Room Password must be 1 to 40 characters." }

            val roomDocRef = db.collection("tournaments")
                .document(tournament.id)
                .collection("private_room")
                .document("credentials")
            val existingRoom = roomDocRef.get().await()

            val batch = db.batch()
            if (existingRoom.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "roomId" to cleanRoomId,
                    "roomPassword" to cleanPassword,
                    "updatedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                val cleanNote = serverNote?.trim()?.take(200)
                if (!cleanNote.isNullOrEmpty()) {
                    updates["serverNote"] = cleanNote
                }
                batch.update(roomDocRef, updates)
            } else {
                val payload = mutableMapOf<String, Any>(
                    "tournamentId" to tournament.id,
                    "roomId" to cleanRoomId,
                    "roomPassword" to cleanPassword,
                    "updatedBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                val cleanNote = serverNote?.trim()?.take(200)
                if (!cleanNote.isNullOrEmpty()) {
                    payload["serverNote"] = cleanNote
                }
                batch.set(roomDocRef, payload)
            }

            batch.update(
                db.collection("tournaments").document(tournament.id),
                mapOf(
                    "roomPublished" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()

            notifyTournamentRegistrants(
                tournamentId = tournament.id,
                title = "Room ID & Password Ready",
                message = "Private lobby credentials for ${tournament.title} are live in My Tournaments.",
                type = NotificationType.ROOM_PUBLISHED,
                approvedOnly = true,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewRegistration(
        registration: Registration,
        newStatus: RegistrationStatus,
        adminNote: String?,
    ): Result<Unit> {
        val path = "registrations/${registration.id}"
        return try {
            requireAdminUid()
            require(registration.id.isNotBlank())
            val oldStatus = registration.parsedStatus
            val cleanNote = adminNote?.trim()?.takeIf { it.isNotBlank() }?.take(200)

            val batch = db.batch()
            val regRef = db.collection("registrations").document(registration.id)
            val regUpdates = mutableMapOf<String, Any>(
                "status" to newStatus.wireValue,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (cleanNote != null) {
                regUpdates["adminNote"] = cleanNote
            }
            batch.update(regRef, regUpdates)

            // Adjust slot count cleanly if transitioning to/from rejected
            val tourRef = db.collection("tournaments").document(registration.tournamentId)
            val tourSnap = tourRef.get().await()
            if (tourSnap.exists()) {
                val maxSlots = tourSnap.getLong("maxSlots") ?: 100L
                val availSlots = tourSnap.getLong("availableSlots") ?: 0L
                if (oldStatus != RegistrationStatus.REJECTED && newStatus == RegistrationStatus.REJECTED) {
                    if (availSlots < maxSlots) {
                        batch.update(
                            tourRef,
                            mapOf(
                                "availableSlots" to FieldValue.increment(1L),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                } else if (oldStatus == RegistrationStatus.REJECTED && newStatus != RegistrationStatus.REJECTED) {
                    if (availSlots > 0L) {
                        batch.update(
                            tourRef,
                            mapOf(
                                "availableSlots" to FieldValue.increment(-1L),
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }
            }

            val notifMessage = when (newStatus) {
                RegistrationStatus.APPROVED ->
                    "Your entry for ${registration.tournamentTitle} has been approved! Room credentials will unlock in My Tournaments."
                RegistrationStatus.REJECTED ->
                    "Your entry for ${registration.tournamentTitle} was not approved.${if (cleanNote != null) " Note: $cleanNote" else ""}"
                RegistrationStatus.PENDING ->
                    "Your entry for ${registration.tournamentTitle} was moved back to review."
            }
            batch.set(
                db.collection("notifications").document(),
                mapOf(
                    "userId" to registration.userId,
                    "title" to "Registration ${newStatus.label}",
                    "message" to notifMessage.take(400),
                    "type" to NotificationType.REGISTRATION_CONFIRMATION.wireValue,
                    "tournamentId" to registration.tournamentId,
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
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveMatchResult(
        tournament: Tournament,
        userId: String,
        playerName: String,
        freeFireUid: String,
        teamName: String,
        kills: Long,
        placement: Long,
        totalPoints: Long,
        badge: String?,
        published: Boolean,
        existingResultId: String? = null,
    ): Result<Unit> {
        val path = if (existingResultId != null) "match_results/$existingResultId" else "match_results"
        return try {
            val adminUid = requireAdminUid()
            require(playerName.trim().length in 2..40) { "Player name must be 2 to 40 characters." }
            require(freeFireUid.trim().length in 5..20) { "Free Fire UID must be 5 to 20 characters." }
            require(teamName.trim().length in 2..40) { "Team name must be 2 to 40 characters." }
            require(kills in 0L..99L) { "Kills must be 0 to 99." }
            require(placement in 1L..100L) { "Placement must be 1 to 100." }
            require(totalPoints in 0L..5000L) { "Total points must be 0 to 5000." }

            val cleanBadge = badge?.trim()?.takeIf { it.isNotBlank() }?.take(40)
            if (existingResultId != null) {
                val updates = mutableMapOf<String, Any>(
                    "playerName" to playerName.trim().take(40),
                    "freeFireUid" to freeFireUid.trim().take(20),
                    "teamName" to teamName.trim().take(40),
                    "kills" to kills,
                    "placement" to placement,
                    "totalPoints" to totalPoints,
                    "published" to published,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (cleanBadge != null) updates["badge"] = cleanBadge
                db.collection("match_results").document(existingResultId).update(updates).await()
            } else {
                val result = MatchResult(
                    tournamentId = tournament.id,
                    tournamentTitle = tournament.title,
                    gameMode = tournament.gameMode,
                    userId = userId.trim().ifBlank { adminUid },
                    playerName = playerName.trim(),
                    freeFireUid = freeFireUid.trim(),
                    teamName = teamName.trim(),
                    kills = kills,
                    placement = placement,
                    totalPoints = totalPoints,
                    badge = cleanBadge,
                    published = published,
                    matchDate = tournament.matchDate,
                    createdBy = adminUid,
                )
                db.collection("match_results").document().set(result.toCreateMap()).await()

                // Update player's career stats if matching user document exists
                if (userId.isNotBlank()) {
                    val userRef = db.collection("users").document(userId)
                    val userSnap = userRef.get().await()
                    if (userSnap.exists()) {
                        val userUpdates = mutableMapOf<String, Any>(
                            "totalMatches" to FieldValue.increment(1L),
                            "totalKills" to FieldValue.increment(kills),
                            "totalWins" to FieldValue.increment(if (placement == 1L) 1L else 0L),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                        if (cleanBadge != null) {
                            userUpdates["badges"] = FieldValue.arrayUnion(cleanBadge)
                        }
                        userRef.update(userUpdates).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun publishLeaderboardForTournament(tournament: Tournament): Result<Unit> {
        val path = "match_results"
        return try {
            requireAdminUid()
            val results = db.collection("match_results")
                .whereEqualTo("tournamentId", tournament.id)
                .get()
                .await()
            val batch = db.batch()
            results.documents.forEach { doc ->
                batch.update(
                    doc.reference,
                    mapOf(
                        "published" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()

            notifyTournamentRegistrants(
                tournamentId = tournament.id,
                title = "Leaderboard Published",
                message = "Official kills, placements, and standings for ${tournament.title} are now live!",
                type = NotificationType.RESULT_ANNOUNCEMENT,
                approvedOnly = false,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun announceWinners(
        tournament: Tournament,
        winnerTeam: String,
        summaryNote: String,
    ): Result<Unit> {
        val path = "tournaments/${tournament.id}"
        return try {
            val adminUid = requireAdminUid()
            val cleanWinner = winnerTeam.trim().take(80)
            require(cleanWinner.length >= 2) { "Enter the winning player or squad name." }

            val batch = db.batch()
            batch.update(
                db.collection("tournaments").document(tournament.id),
                mapOf(
                    "winnerTeam" to cleanWinner,
                    "status" to TournamentStatus.COMPLETED.wireValue,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(
                db.collection("announcements").document(),
                mapOf(
                    "title" to "Winners: ${tournament.title}".take(80),
                    "message" to "Congratulations to $cleanWinner! ${summaryNote.trim()}".take(600),
                    "category" to AnnouncementCategory.WINNERS.wireValue,
                    "pinned" to true,
                    "active" to true,
                    "createdBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()

            notifyTournamentRegistrants(
                tournamentId = tournament.id,
                title = "Champions Crowned!",
                message = "$cleanWinner won ${tournament.title}! View full match results and badges on the Leaderboard.",
                type = NotificationType.RESULT_ANNOUNCEMENT,
                approvedOnly = false,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createAnnouncement(
        title: String,
        message: String,
        category: AnnouncementCategory,
        pinned: Boolean,
    ): Result<Unit> {
        val path = "announcements"
        return try {
            val adminUid = requireAdminUid()
            require(title.trim().length in 3..80) { "Headline must be 3 to 80 characters." }
            require(message.trim().length in 5..600) { "Message must be 5 to 600 characters." }
            db.collection("announcements").document().set(
                mapOf(
                    "title" to title.trim().take(80),
                    "message" to message.trim().take(600),
                    "category" to category.wireValue,
                    "pinned" to pinned,
                    "active" to true,
                    "createdBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleAnnouncementActive(announcement: Announcement): Result<Unit> {
        val path = "announcements/${announcement.id}"
        return try {
            requireAdminUid()
            db.collection("announcements").document(announcement.id)
                .update(
                    mapOf(
                        "active" to !announcement.active,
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

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireAdminUid()
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun sendBroadcastNotification(
        targetUserIds: List<String>,
        title: String,
        message: String,
        type: NotificationType,
        tournamentId: String? = null,
    ): Result<Int> {
        val path = "notifications"
        return try {
            requireAdminUid()
            require(title.trim().length in 3..80) { "Title must be 3 to 80 characters." }
            require(message.trim().length in 3..400) { "Message must be 3 to 400 characters." }
            val uniqueTargets = targetUserIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
            require(uniqueTargets.isNotEmpty()) { "No target players selected." }

            uniqueTargets.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { uid ->
                    val payload = mutableMapOf<String, Any>(
                        "userId" to uid,
                        "title" to title.trim().take(80),
                        "message" to message.trim().take(400),
                        "type" to type.wireValue,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    if (!tournamentId.isNullOrBlank()) {
                        payload["tournamentId"] = tournamentId
                    }
                    batch.set(db.collection("notifications").document(), payload)
                }
                batch.commit().await()
            }
            Result.success(uniqueTargets.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun grantAdminRole(user: UserProfile): Result<Unit> {
        val path = "admins/${user.userId}"
        return try {
            val adminUid = requireAdminUid()
            val batch = db.batch()
            batch.set(
                db.collection("admins").document(user.userId),
                mapOf(
                    "uid" to user.userId,
                    "email" to user.email.take(120),
                    "grantedBy" to adminUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                db.collection("users").document(user.userId),
                mapOf(
                    "role" to "admin",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun revokeAdminRole(targetUid: String): Result<Unit> {
        val path = "admins/$targetUid"
        return try {
            val adminUid = requireAdminUid()
            require(targetUid != adminUid) { "You cannot revoke your own active admin access." }
            val batch = db.batch()
            batch.delete(db.collection("admins").document(targetUid))
            batch.update(
                db.collection("users").document(targetUid),
                mapOf(
                    "role" to "player",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun notifyTournamentRegistrants(
        tournamentId: String,
        title: String,
        message: String,
        type: NotificationType,
        approvedOnly: Boolean,
    ) {
        val query = db.collection("registrations").whereEqualTo("tournamentId", tournamentId)
        val docs = query.get().await().toObjects(Registration::class.java)
        val targets = docs
            .filter { if (approvedOnly) it.parsedStatus == RegistrationStatus.APPROVED else it.parsedStatus != RegistrationStatus.REJECTED }
            .map { it.userId }
            .distinct()
        if (targets.isNotEmpty()) {
            sendBroadcastNotification(targets, title, message, type, tournamentId)
        }
    }
}
