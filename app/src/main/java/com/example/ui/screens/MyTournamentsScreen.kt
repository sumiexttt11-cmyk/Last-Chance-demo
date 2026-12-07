package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.data.model.Registration
import com.example.data.model.RegistrationStatus
import com.example.data.model.Tournament
import com.example.data.model.TournamentRoomDetails
import com.example.data.model.TournamentStatus
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.EsportsCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.ModeBadge
import com.example.ui.components.RegistrationStatusBadge
import com.example.ui.state.UiState
import com.example.ui.theme.ApprovedContainer
import com.example.ui.theme.ApprovedGreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmberHighlight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RejectedRed
import com.example.ui.theme.SilverText

@Composable
fun MyTournamentsScreen(
    registrationsState: UiState<List<Registration>>,
    tournamentsState: UiState<List<Tournament>>,
    roomDetailsByTournament: Map<String, TournamentRoomDetails?>,
    onBrowseTournaments: () -> Unit,
    onWithdrawRegistration: (Registration) -> Unit,
    onOpenTournament: (Tournament) -> Unit,
    onCopiedNotice: (String) -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tournamentsById = (tournamentsState as? UiState.Success)?.data
        ?.associateBy { it.id }
        .orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(
            text = "MY TOURNAMENTS",
            style = MaterialTheme.typography.headlineLarge,
            color = PureWhite,
        )
        Text(
            text = "Match schedules, entry status, and private room credentials",
            style = MaterialTheme.typography.bodySmall,
            color = MutedSteel,
        )
        Spacer(modifier = Modifier.height(12.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CarbonSurface,
            contentColor = PureWhite,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = CrimsonPrimary,
                )
            },
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Active & Upcoming", style = MaterialTheme.typography.labelLarge) },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Past Matches", style = MaterialTheme.typography.labelLarge) },
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (registrationsState) {
            is UiState.Loading -> LoadingStateBox("Loading your entries...")
            is UiState.Error -> ErrorBannerCard(message = registrationsState.message)
            is UiState.Success -> {
                val allRegs = registrationsState.data
                val filteredRegs = allRegs.filter { reg ->
                    val tour = tournamentsById[reg.tournamentId]
                    val isCompleted = tour?.parsedStatus == TournamentStatus.COMPLETED
                    if (selectedTab == 0) !isCompleted else isCompleted
                }

                if (filteredRegs.isEmpty()) {
                    EmptyStateCard(
                        icon = if (selectedTab == 0) Icons.Rounded.SportsEsports else Icons.Rounded.History,
                        title = if (selectedTab == 0) "No Active Entries" else "No Past Participation",
                        subtitle = if (selectedTab == 0) {
                            "Register for an upcoming Solo, Duo, or Squad tournament to unlock your match schedule and Room ID."
                        } else {
                            "Completed tournaments you participated in will appear here."
                        },
                        actionLabel = if (selectedTab == 0) "Find Tournaments" else null,
                        onAction = if (selectedTab == 0) onBrowseTournaments else null,
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(filteredRegs, key = { it.id }) { reg ->
                            val tournament = tournamentsById[reg.tournamentId]
                            val roomDetails = roomDetailsByTournament[reg.tournamentId]
                            MyTournamentCard(
                                registration = reg,
                                tournament = tournament,
                                roomDetails = roomDetails,
                                onOpenTournament = { tournament?.let(onOpenTournament) },
                                onWithdraw = { onWithdrawRegistration(reg) },
                                onCopiedNotice = onCopiedNotice,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyTournamentCard(
    registration: Registration,
    tournament: Tournament?,
    roomDetails: TournamentRoomDetails?,
    onOpenTournament: () -> Unit,
    onWithdraw: () -> Unit,
    onCopiedNotice: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    EsportsCard(
        borderColor = when (registration.parsedStatus) {
            RegistrationStatus.APPROVED -> ApprovedGreen.copy(alpha = 0.5f)
            RegistrationStatus.PENDING -> PendingAmber.copy(alpha = 0.45f)
            RegistrationStatus.REJECTED -> RejectedRed.copy(alpha = 0.45f)
        },
        onClick = if (tournament != null) onOpenTournament else null,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ModeBadge(mode = registration.parsedMode)
            RegistrationStatusBadge(status = registration.parsedStatus)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = tournament?.title ?: registration.tournamentTitle,
            style = MaterialTheme.typography.titleLarge,
            color = PureWhite,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = EmberHighlight,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "${tournament?.matchDate ?: registration.matchDate} • ${tournament?.matchTime ?: registration.matchTime}",
                style = MaterialTheme.typography.labelMedium,
                color = SilverText,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Team: ${registration.teamName} • IGN: ${registration.inGameName} (UID: ${registration.freeFireUid})",
            style = MaterialTheme.typography.bodySmall,
            color = MutedSteel,
        )

        if (!registration.adminNote.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Organizer Note: ${registration.adminNote}",
                style = MaterialTheme.typography.bodySmall,
                color = SilverText,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Protected Room ID & Password Vault — strictly gated to APPROVED registrations
        when (registration.parsedStatus) {
            RegistrationStatus.APPROVED -> {
                if (roomDetails != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ApprovedContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, ApprovedGreen.copy(alpha = 0.55f)),
                        modifier = Modifier.testTag("room_vault_unlocked_${registration.tournamentId}"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = null,
                                    tint = ApprovedGreen,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "PRIVATE ROOM CREDENTIALS",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ApprovedGreen,
                                )
                            }
                            CredentialCopyRow(
                                label = "ROOM ID",
                                value = roomDetails.roomId,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(roomDetails.roomId))
                                    onCopiedNotice("Room ID copied")
                                },
                            )
                            CredentialCopyRow(
                                label = "PASSWORD",
                                value = roomDetails.roomPassword,
                                onCopy = {
                                    clipboard.setText(AnnotatedString(roomDetails.roomPassword))
                                    onCopiedNotice("Room Password copied")
                                },
                            )
                            if (!roomDetails.serverNote.isNullOrBlank()) {
                                Text(
                                    text = roomDetails.serverNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SilverText,
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PitchBlack,
                        border = BorderStroke(1.dp, HairlineBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = ApprovedGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Slot Approved! Room ID & Password will appear here as soon as the organizer publishes the lobby.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverText,
                            )
                        }
                    }
                }
            }
            RegistrationStatus.PENDING -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PitchBlack,
                    border = BorderStroke(1.dp, HairlineBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = PendingAmber,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Private Room ID & Password are locked until an organizer approves your registration.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSteel,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onWithdraw,
                    border = BorderStroke(1.dp, RejectedRed.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RejectedRed),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("WITHDRAW PENDING ENTRY", style = MaterialTheme.typography.labelLarge)
                }
            }
            RegistrationStatus.REJECTED -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PitchBlack,
                    border = BorderStroke(1.dp, RejectedRed.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = RejectedRed,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Entry not approved. Private room credentials are restricted to approved rosters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSteel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CredentialCopyRow(
    label: String,
    value: String,
    onCopy: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = PitchBlack,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedSteel)
                Text(text = value, style = MaterialTheme.typography.titleMedium, color = PureWhite)
            }
            IconButton(onClick = onCopy, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy $label",
                    tint = ApprovedGreen,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
