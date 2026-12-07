package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class GameMode(val wireValue: String, val label: String, val maxTeamNote: String) {
    SOLO("SOLO", "Solo", "1 Player per slot"),
    DUO("DUO", "Duo", "2 Players per slot"),
    SQUAD("SQUAD", "Squad", "4 Players per slot");

    companion object {
        fun fromWire(raw: String?): GameMode =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: SOLO
    }
}

enum class TournamentStatus(val wireValue: String, val label: String) {
    UPCOMING("upcoming", "Upcoming"),
    ACTIVE("active", "Live"),
    COMPLETED("completed", "Completed");

    companion object {
        fun fromWire(raw: String?): TournamentStatus =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: UPCOMING
    }
}

enum class BannerPreset(val wireValue: String, val title: String, val mapDefault: String) {
    CRIMSON_INFERNO("crimson_inferno", "Crimson Inferno", "Bermuda"),
    BERMUDA_OPS("bermuda_ops", "Bermuda Ops", "Bermuda"),
    PURGATORY_DROP("purgatory_drop", "Purgatory Drop", "Purgatory"),
    KALAHARI_SIEGE("kalahari_siege", "Kalahari Siege", "Kalahari"),
    CLASH_ARENA("clash_arena", "Clash Arena", "Nexterra");

    companion object {
        fun fromWire(raw: String?): BannerPreset =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: CRIMSON_INFERNO
    }
}

enum class RegistrationStatus(val wireValue: String, val label: String) {
    PENDING("pending", "Pending Review"),
    APPROVED("approved", "Approved"),
    REJECTED("rejected", "Rejected");

    companion object {
        fun fromWire(raw: String?): RegistrationStatus =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class AnnouncementCategory(val wireValue: String, val label: String) {
    TOURNAMENT("tournament", "Tournament"),
    RULES("rules", "Rules Update"),
    WINNERS("winners", "Winners"),
    SYSTEM("system", "System");

    companion object {
        fun fromWire(raw: String?): AnnouncementCategory =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: TOURNAMENT
    }
}

enum class NotificationType(val wireValue: String, val label: String) {
    REGISTRATION_CONFIRMATION("registration_confirmation", "Registration"),
    TOURNAMENT_REMINDER("tournament_reminder", "Reminder"),
    SCHEDULE_UPDATE("schedule_update", "Schedule"),
    ROOM_PUBLISHED("room_published", "Room Ready"),
    RESULT_ANNOUNCEMENT("result_announcement", "Results"),
    GENERAL("general", "Update");

    companion object {
        fun fromWire(raw: String?): NotificationType =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: GENERAL
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val inGameName: String = "",
    val freeFireUid: String = "",
    val bio: String? = null,
    val role: String = "player",
    val totalMatches: Long = 0L,
    val totalKills: Long = 0L,
    val totalWins: Long = 0L,
    val badges: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val hasCompletedEsportsProfile: Boolean
        get() = inGameName.trim().length >= 2 && freeFireUid.trim().length >= 5

    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "userId" to userId,
            "displayName" to displayName.take(60),
            "email" to email.take(120),
            "photoUrl" to photoUrl?.takeIf { it.isNotBlank() }?.take(500),
            "inGameName" to inGameName.trim().take(32),
            "freeFireUid" to freeFireUid.trim().take(20),
            "bio" to bio?.takeIf { it.isNotBlank() }?.take(160),
            "role" to "player",
            "totalMatches" to 0L,
            "totalKills" to 0L,
            "totalWins" to 0L,
            "badges" to emptyList<String>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    val grantedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Tournament(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val bannerKey: String = BannerPreset.CRIMSON_INFERNO.wireValue,
    val gameMode: String = GameMode.SOLO.wireValue,
    val mapName: String = "Bermuda",
    val matchDate: String = "",
    val matchTime: String = "",
    val maxSlots: Long = 48L,
    val availableSlots: Long = 48L,
    val rules: String = "",
    val rewardLabel: String = "Champion Title & Verified Badge",
    val status: String = TournamentStatus.UPCOMING.wireValue,
    val featured: Boolean = false,
    val visibility: String = "public",
    val roomPublished: Boolean = false,
    val winnerTeam: String? = null,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedMode: GameMode get() = GameMode.fromWire(gameMode)
    val parsedStatus: TournamentStatus get() = TournamentStatus.fromWire(status)
    val parsedBanner: BannerPreset get() = BannerPreset.fromWire(bannerKey)

    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "title" to title.trim().take(80),
            "subtitle" to subtitle.trim().take(120),
            "bannerKey" to BannerPreset.fromWire(bannerKey).wireValue,
            "gameMode" to GameMode.fromWire(gameMode).wireValue,
            "mapName" to mapName.trim().take(40),
            "matchDate" to matchDate.trim().take(30),
            "matchTime" to matchTime.trim().take(20),
            "maxSlots" to maxSlots.coerceIn(1L, 100L),
            "availableSlots" to availableSlots.coerceIn(0L, maxSlots.coerceIn(1L, 100L)),
            "rules" to rules.trim().take(2000),
            "rewardLabel" to rewardLabel.trim().take(100),
            "status" to TournamentStatus.fromWire(status).wireValue,
            "featured" to featured,
            "visibility" to if (visibility == "draft") "draft" else "public",
            "roomPublished" to roomPublished,
            "winnerTeam" to winnerTeam?.trim()?.takeIf { it.isNotBlank() }?.take(80),
            "createdBy" to createdBy,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class TournamentRoomDetails(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val roomId: String = "",
    val roomPassword: String = "",
    val serverNote: String? = null,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Registration(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val userId: String = "",
    val inGameName: String = "",
    val freeFireUid: String = "",
    val gameMode: String = GameMode.SOLO.wireValue,
    val teamName: String = "",
    val partnerInfo: String? = null,
    val matchDate: String = "",
    val matchTime: String = "",
    val status: String = RegistrationStatus.PENDING.wireValue,
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: RegistrationStatus get() = RegistrationStatus.fromWire(status)
    val parsedMode: GameMode get() = GameMode.fromWire(gameMode)

    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "tournamentId" to tournamentId,
            "tournamentTitle" to tournamentTitle.trim().take(80),
            "userId" to userId,
            "inGameName" to inGameName.trim().take(32),
            "freeFireUid" to freeFireUid.trim().take(20),
            "gameMode" to GameMode.fromWire(gameMode).wireValue,
            "teamName" to teamName.trim().take(40),
            "partnerInfo" to partnerInfo?.trim()?.takeIf { it.isNotBlank() }?.take(200),
            "matchDate" to matchDate.trim().take(30),
            "matchTime" to matchTime.trim().take(20),
            "status" to RegistrationStatus.PENDING.wireValue,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class MatchResult(
    @DocumentId val id: String = "",
    val tournamentId: String = "",
    val tournamentTitle: String = "",
    val gameMode: String = GameMode.SOLO.wireValue,
    val userId: String = "",
    val playerName: String = "",
    val freeFireUid: String = "",
    val teamName: String = "",
    val kills: Long = 0L,
    val placement: Long = 1L,
    val totalPoints: Long = 0L,
    val badge: String? = null,
    val published: Boolean = true,
    val matchDate: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedMode: GameMode get() = GameMode.fromWire(gameMode)

    fun toCreateMap(): Map<String, Any> {
        val raw = mapOf(
            "tournamentId" to tournamentId,
            "tournamentTitle" to tournamentTitle.trim().take(80),
            "gameMode" to GameMode.fromWire(gameMode).wireValue,
            "userId" to userId,
            "playerName" to playerName.trim().take(40),
            "freeFireUid" to freeFireUid.trim().take(20),
            "teamName" to teamName.trim().take(40),
            "kills" to kills.coerceIn(0L, 99L),
            "placement" to placement.coerceIn(1L, 100L),
            "totalPoints" to totalPoints.coerceIn(0L, 5000L),
            "badge" to badge?.trim()?.takeIf { it.isNotBlank() }?.take(40),
            "published" to published,
            "matchDate" to matchDate.trim().take(30),
            "createdBy" to createdBy,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = AnnouncementCategory.TOURNAMENT.wireValue,
    val pinned: Boolean = false,
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedCategory: AnnouncementCategory get() = AnnouncementCategory.fromWire(category)
}

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = NotificationType.GENERAL.wireValue,
    val tournamentId: String? = null,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedType: NotificationType get() = NotificationType.fromWire(type)
}

data class LeaderboardAggregate(
    val rank: Int,
    val userId: String,
    val playerName: String,
    val freeFireUid: String,
    val teamName: String,
    val totalKills: Long,
    val bestPlacement: Long,
    val totalPoints: Long,
    val matchesPlayed: Int,
    val badges: List<String>,
)
