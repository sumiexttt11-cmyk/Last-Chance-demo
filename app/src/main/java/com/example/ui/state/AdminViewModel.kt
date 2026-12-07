package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firestore.AdminRepository
import com.example.data.firestore.toFriendlyMessage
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
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val repository: AdminRepository,
    val adminUid: String,
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _loadedRoomDetails = MutableStateFlow<TournamentRoomDetails?>(null)
    val loadedRoomDetails: StateFlow<TournamentRoomDetails?> = _loadedRoomDetails.asStateFlow()

    fun clearFeedback() {
        _statusMessage.value = null
        _errorMessage.value = null
    }

    private fun <T> Flow<T>.toUiState(fallback: String): StateFlow<UiState<T>> {
        return this
            .map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(error.toFriendlyMessage(fallback)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )
    }

    val allTournamentsState: StateFlow<UiState<List<Tournament>>> =
        repository.observeAllTournaments()
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Unable to load tournaments.")

    val allRegistrationsState: StateFlow<UiState<List<Registration>>> =
        repository.observeAllRegistrations()
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Unable to load registrations.")

    val allMatchResultsState: StateFlow<UiState<List<MatchResult>>> =
        repository.observeAllMatchResults()
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Unable to load match results.")

    val allAnnouncementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAllAnnouncements()
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Unable to load announcements.")

    val allUsersState: StateFlow<UiState<List<UserProfile>>> =
        repository.observeAllUsers()
            .map { list -> list.sortedBy { it.inGameName.ifBlank { it.displayName } } }
            .toUiState("Unable to load player directory.")

    val allAdminsState: StateFlow<UiState<List<AdminRecord>>> =
        repository.observeAllAdmins()
            .toUiState("Unable to load admin staff.")

    fun loadRoomDetails(tournamentId: String) {
        viewModelScope.launch {
            _loadedRoomDetails.value = null
            repository.getRoomDetailsForAdmin(tournamentId)
                .onSuccess { _loadedRoomDetails.value = it }
                .onFailure { _errorMessage.value = it.toFriendlyMessage("Could not fetch room details.") }
        }
    }

    fun createTournament(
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
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            val res = repository.createTournament(
                title, subtitle, bannerPreset, gameMode, mapName,
                matchDate, matchTime, maxSlots, rules, rewardLabel, status, featured, visibility,
            )
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Tournament \"$title\" created."
                onSuccess()
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to create tournament.")
            }
        }
    }

    fun updateTournament(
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
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            val res = repository.updateTournament(
                existing, title, subtitle, bannerPreset, gameMode, mapName,
                matchDate, matchTime, maxSlots, availableSlots, rules, rewardLabel, status, featured, visibility,
            )
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Tournament updated."
                onSuccess()
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to update tournament.")
            }
        }
    }

    fun deleteTournament(tournamentId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteTournament(tournamentId)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Tournament deleted."
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to delete tournament.")
            }
        }
    }

    fun publishRoomCredentials(
        tournament: Tournament,
        roomId: String,
        roomPassword: String,
        serverNote: String?,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.publishRoomCredentials(tournament, roomId, roomPassword, serverNote)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Private Room ID & Password published to approved players."
                onSuccess()
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to publish room credentials.")
            }
        }
    }

    fun reviewRegistration(
        registration: Registration,
        newStatus: RegistrationStatus,
        adminNote: String? = null,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.reviewRegistration(registration, newStatus, adminNote)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "${registration.inGameName} marked as ${newStatus.label}."
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to update registration.")
            }
        }
    }

    fun saveMatchResult(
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
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveMatchResult(
                tournament, userId, playerName, freeFireUid, teamName,
                kills, placement, totalPoints, badge, published, existingResultId,
            )
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Match result saved for $playerName."
                onSuccess()
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to save match result.")
            }
        }
    }

    fun publishLeaderboard(tournament: Tournament) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.publishLeaderboardForTournament(tournament)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Leaderboard published for ${tournament.title}."
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to publish leaderboard.")
            }
        }
    }

    fun announceWinners(
        tournament: Tournament,
        winnerTeam: String,
        summaryNote: String,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.announceWinners(tournament, winnerTeam, summaryNote)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Winners announced and tournament marked completed."
                onSuccess()
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to announce winners.")
            }
        }
    }

    fun createAnnouncement(
        title: String,
        message: String,
        category: AnnouncementCategory,
        pinned: Boolean,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createAnnouncement(title, message, category, pinned)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Announcement posted."
                onSuccess()
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to post announcement.")
            }
        }
    }

    fun toggleAnnouncementActive(announcement: Announcement) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.toggleAnnouncementActive(announcement)
            _isBusy.value = false
            res.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to toggle announcement.")
            }
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteAnnouncement(announcementId)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Announcement deleted."
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to delete announcement.")
            }
        }
    }

    fun sendNotification(
        targetUserIds: List<String>,
        title: String,
        message: String,
        type: NotificationType,
        tournamentId: String? = null,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.sendBroadcastNotification(targetUserIds, title, message, type, tournamentId)
            _isBusy.value = false
            res.onSuccess { count ->
                _statusMessage.value = "Notification sent to $count player(s)."
                onSuccess()
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to send notification.")
            }
        }
    }

    fun grantAdminRole(user: UserProfile) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.grantAdminRole(user)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Admin role granted to ${user.displayName}."
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to grant admin role.")
            }
        }
    }

    fun revokeAdminRole(uid: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.revokeAdminRole(uid)
            _isBusy.value = false
            res.onSuccess {
                _statusMessage.value = "Admin access revoked."
            }.onFailure {
                _errorMessage.value = it.toFriendlyMessage("Failed to revoke admin access.")
            }
        }
    }
}
