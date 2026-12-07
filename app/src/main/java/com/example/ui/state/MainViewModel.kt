package com.example.ui.state

import com.example.data.firestore.LastChanceRepository
import com.example.data.firestore.toFriendlyMessage
import com.example.data.model.Announcement
import com.example.data.model.AppNotification
import com.example.data.model.LeaderboardAggregate
import com.example.data.model.MatchResult
import com.example.data.model.Registration
import com.example.data.model.RegistrationStatus
import com.example.data.model.Tournament
import com.example.data.model.TournamentRoomDetails
import com.example.data.model.UserProfile
import com.google.firebase.Timestamp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class MainViewModel(
    private val repository: LastChanceRepository,
    val currentUserId: String,
) : ViewModel() {

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
        }
    }

    fun clearFeedback() {
        _actionMessage.value = null
        _actionError.value = null
    }

    private fun <T> kotlinx.coroutines.flow.Flow<T>.toUiState(fallbackError: String): StateFlow<UiState<T>> {
        return this
            .map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(error.toFriendlyMessage(fallbackError)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )
    }

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiState("Unable to load player profile.")

    val isAdminState: StateFlow<Boolean> =
        repository.observeAdminAccess(currentUserId)
            .catch { error ->
                if (error is CancellationException) throw error
                emit(false)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = false,
            )

    val tournamentsState: StateFlow<UiState<List<Tournament>>> =
        repository.observePublicTournaments()
            .map { list ->
                list.sortedWith(
                    compareBy<Tournament> {
                        when (it.parsedStatus.wireValue) {
                            "active" -> 0
                            "upcoming" -> 1
                            else -> 2
                        }
                    }.thenByDescending { it.featured }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }
            .toUiState("Failed to load tournaments.")

    val registrationsState: StateFlow<UiState<List<Registration>>> =
        repository.observeMyRegistrations(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Failed to load your registrations.")

    @OptIn(ExperimentalCoroutinesApi::class)
    val approvedRoomDetailsState: StateFlow<Map<String, TournamentRoomDetails?>> =
        registrationsState
            .flatMapLatest { state ->
                val approvedIds = (state as? UiState.Success)?.data
                    ?.filter { it.parsedStatus == RegistrationStatus.APPROVED }
                    ?.map { it.tournamentId }
                    ?.distinct()
                    .orEmpty()
                if (approvedIds.isEmpty()) {
                    flowOf(emptyMap())
                } else {
                    val roomFlows = approvedIds.map { tid ->
                        repository.observePrivateRoomDetails(tid)
                            .map { details -> tid to details }
                            .catch { err ->
                                if (err is CancellationException) throw err
                                emit(tid to null)
                            }
                    }
                    combine(roomFlows) { pairs -> pairs.toMap() }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyMap(),
            )

    val matchResultsState: StateFlow<UiState<List<MatchResult>>> =
        repository.observePublishedMatchResults()
            .map { list ->
                list.sortedWith(
                    compareByDescending<MatchResult> { it.totalPoints }
                        .thenByDescending { it.kills }
                        .thenBy { it.placement }
                )
            }
            .toUiState("Failed to load leaderboard.")

    val leaderboardAggregatesState: StateFlow<UiState<List<LeaderboardAggregate>>> =
        matchResultsState
            .map { state ->
                when (state) {
                    is UiState.Loading -> UiState.Loading
                    is UiState.Error -> UiState.Error(state.message)
                    is UiState.Success -> {
                        val grouped = state.data.groupBy { it.freeFireUid.ifBlank { it.playerName } }
                        val ranked = grouped.values.map { rows ->
                            val latest = rows.maxByOrNull { it.createdAt ?: Timestamp(0, 0) } ?: rows.first()
                            LeaderboardAggregate(
                                rank = 0,
                                userId = latest.userId,
                                playerName = latest.playerName,
                                freeFireUid = latest.freeFireUid,
                                teamName = latest.teamName,
                                totalKills = rows.sumOf { it.kills },
                                bestPlacement = rows.minOf { it.placement },
                                totalPoints = rows.sumOf { it.totalPoints },
                                matchesPlayed = rows.size,
                                badges = rows.mapNotNull { it.badge?.takeIf { b -> b.isNotBlank() } }.distinct(),
                            )
                        }.sortedWith(
                            compareByDescending<LeaderboardAggregate> { it.totalPoints }
                                .thenByDescending { it.totalKills }
                                .thenBy { it.bestPlacement }
                        ).mapIndexed { index, item -> item.copy(rank = index + 1) }
                        UiState.Success(ranked)
                    }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading,
            )

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeActiveAnnouncements()
            .map { list ->
                list.sortedWith(
                    compareByDescending<Announcement> { it.pinned }
                        .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                )
            }
            .toUiState("Failed to load announcements.")

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        repository.observeMyNotifications(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .toUiState("Failed to load notifications.")

    val unreadNotificationCount: StateFlow<Int> =
        notificationsState
            .map { state -> (state as? UiState.Success)?.data?.count { !it.read } ?: 0 }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = 0,
            )

    fun savePlayerProfile(
        displayName: String,
        inGameName: String,
        freeFireUid: String,
        bio: String?,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            val result = repository.updatePlayerProfile(displayName, inGameName, freeFireUid, bio)
            _isBusy.value = false
            result.onSuccess {
                _actionMessage.value = "Player profile updated."
                onSuccess()
            }.onFailure { err ->
                _actionError.value = err.toFriendlyMessage("Could not update profile.")
            }
        }
    }

    fun registerForTournament(
        tournament: Tournament,
        inGameName: String,
        freeFireUid: String,
        teamName: String,
        partnerInfo: String?,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            val result = repository.registerForTournament(
                tournament = tournament,
                inGameName = inGameName,
                freeFireUid = freeFireUid,
                teamName = teamName,
                partnerInfo = partnerInfo,
            )
            _isBusy.value = false
            result.onSuccess {
                _actionMessage.value = "Registered for ${tournament.title}!"
                onSuccess()
            }.onFailure { err ->
                _actionError.value = err.toFriendlyMessage("Registration failed.")
            }
        }
    }

    fun withdrawRegistration(registration: Registration) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            val result = repository.withdrawPendingRegistration(registration)
            _isBusy.value = false
            result.onSuccess {
                _actionMessage.value = "Pending registration withdrawn."
            }.onFailure { err ->
                _actionError.value = err.toFriendlyMessage("Could not withdraw registration.")
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead() {
        val current = (notificationsState.value as? UiState.Success)?.data.orEmpty()
        viewModelScope.launch {
            repository.markAllNotificationsRead(current)
        }
    }

    fun verifyOrganizerAccess(onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            _actionError.value = null
            val result = repository.verifyOrganizerAccess()
            _isBusy.value = false
            result.onSuccess {
                _actionMessage.value = "Organizer access verified."
                onSuccess()
            }.onFailure {
                _actionError.value = "Access denied: This Google account is not authorized as a Last Chance organizer."
            }
        }
    }
}
