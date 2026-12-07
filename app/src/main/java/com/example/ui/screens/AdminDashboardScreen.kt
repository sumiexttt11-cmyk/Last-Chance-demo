package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Announcement
import com.example.data.model.MatchResult
import com.example.data.model.Registration
import com.example.data.model.RegistrationStatus
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.EsportsCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.ModeBadge
import com.example.ui.components.RegistrationStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.state.AdminViewModel
import com.example.ui.state.UiState
import com.example.ui.theme.ApprovedContainer
import com.example.ui.theme.ApprovedGreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmberHighlight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RejectedRed
import com.example.ui.theme.SilverText

@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    isAdmin: Boolean,
    onExitAdmin: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    BackHandler(onBack = onExitAdmin)

    LaunchedEffect(isAdmin) {
        if (!isAdmin) onExitAdmin()
    }
    if (!isAdmin) return

    val tournamentsState by adminViewModel.allTournamentsState.collectAsStateWithLifecycle()
    val registrationsState by adminViewModel.allRegistrationsState.collectAsStateWithLifecycle()
    val resultsState by adminViewModel.allMatchResultsState.collectAsStateWithLifecycle()
    val announcementsState by adminViewModel.allAnnouncementsState.collectAsStateWithLifecycle()
    val usersState by adminViewModel.allUsersState.collectAsStateWithLifecycle()
    val adminsState by adminViewModel.allAdminsState.collectAsStateWithLifecycle()

    val isBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()
    val statusMsg by adminViewModel.statusMessage.collectAsStateWithLifecycle()
    val errorMsg by adminViewModel.errorMessage.collectAsStateWithLifecycle()
    val loadedRoom by adminViewModel.loadedRoomDetails.collectAsStateWithLifecycle()

    LaunchedEffect(statusMsg) {
        statusMsg?.let {
            onShowMessage(it)
            adminViewModel.clearFeedback()
        }
    }
    LaunchedEffect(errorMsg) {
        errorMsg?.let {
            onShowMessage(it)
            adminViewModel.clearFeedback()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingTournament by remember { mutableStateOf<Tournament?>(null) }
    var showCreateTournament by remember { mutableStateOf(false) }
    var deleteConfirmTournament by remember { mutableStateOf<Tournament?>(null) }
    var roomTargetTournament by remember { mutableStateOf<Tournament?>(null) }
    var resultTargetTournament by remember { mutableStateOf<Tournament?>(null) }
    var winnerTargetTournament by remember { mutableStateOf<Tournament?>(null) }
    var showCreateAnnouncement by remember { mutableStateOf(false) }
    var showSendNotification by remember { mutableStateOf(false) }

    val tournaments = (tournamentsState as? UiState.Success)?.data.orEmpty()
    val registrations = (registrationsState as? UiState.Success)?.data.orEmpty()
    val results = (resultsState as? UiState.Success)?.data.orEmpty()
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
    val users = (usersState as? UiState.Success)?.data.orEmpty()
    val admins = (adminsState as? UiState.Success)?.data.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        // Admin Top Bar
        Surface(
            color = CarbonSurface,
            border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.5f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onExitAdmin,
                        modifier = Modifier.size(48.dp).testTag("admin_exit_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Return to Player Mode",
                            tint = PureWhite,
                        )
                    }
                    Column {
                        Text(
                            text = "ADMIN COMMAND",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                        )
                        Text(
                            text = "LAST CHANCE ORGANIZER CONSOLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmberHighlight,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = ApprovedGreen,
                    modifier = Modifier.padding(end = 12.dp),
                )
            }
        }

        val tabs = listOf("Events", "Entries", "Results", "Comms", "History & Staff")
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = CarbonSurface,
            contentColor = PureWhite,
            edgePadding = 12.dp,
            indicator = { positions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                    color = CrimsonPrimary,
                )
            },
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                )
            }
        }

        when (selectedTab) {
            0 -> AdminEventsTab(
                tournamentsState = tournamentsState,
                onCreateClick = { showCreateTournament = true },
                onEditClick = { editingTournament = it },
                onDeleteClick = { deleteConfirmTournament = it },
                onRoomClick = { tour ->
                    adminViewModel.loadRoomDetails(tour.id)
                    roomTargetTournament = tour
                },
            )
            1 -> AdminEntriesTab(
                registrationsState = registrationsState,
                isBusy = isBusy,
                onApprove = { reg -> adminViewModel.reviewRegistration(reg, RegistrationStatus.APPROVED) },
                onReject = { reg -> adminViewModel.reviewRegistration(reg, RegistrationStatus.REJECTED, "Entry declined by organizer") },
            )
            2 -> AdminResultsTab(
                tournaments = tournaments,
                resultsState = resultsState,
                isBusy = isBusy,
                onAddResult = { tour -> resultTargetTournament = tour },
                onPublishLeaderboard = { tour -> adminViewModel.publishLeaderboard(tour) },
                onAnnounceWinner = { tour -> winnerTargetTournament = tour },
            )
            3 -> AdminCommsTab(
                announcementsState = announcementsState,
                onNewAnnouncement = { showCreateAnnouncement = true },
                onSendNotification = { showSendNotification = true },
                onToggleAnnouncement = { adminViewModel.toggleAnnouncementActive(it) },
                onDeleteAnnouncement = { adminViewModel.deleteAnnouncement(it.id) },
            )
            4 -> AdminHistoryAndStaffTab(
                tournaments = tournaments,
                users = users,
                adminUids = admins.map { it.uid }.toSet(),
                currentAdminUid = adminViewModel.adminUid,
                isBusy = isBusy,
                onGrantAdmin = { adminViewModel.grantAdminRole(it) },
                onRevokeAdmin = { adminViewModel.revokeAdminRole(it) },
            )
        }
    }

    if (showCreateTournament || editingTournament != null) {
        TournamentEditorDialog(
            existing = editingTournament,
            isBusy = isBusy,
            onDismiss = {
                showCreateTournament = false
                editingTournament = null
            },
            onSave = { title, sub, banner, mode, map, date, time, maxS, availS, rules, reward, status, featured, vis ->
                val target = editingTournament
                if (target == null) {
                    adminViewModel.createTournament(
                        title, sub, banner, mode, map, date, time, maxS, rules, reward, status, featured, vis,
                        onSuccess = { showCreateTournament = false },
                    )
                } else {
                    adminViewModel.updateTournament(
                        target, title, sub, banner, mode, map, date, time, maxS, availS, rules, reward, status, featured, vis,
                        onSuccess = { editingTournament = null },
                    )
                }
            },
        )
    }

    deleteConfirmTournament?.let { tour ->
        AlertDialog(
            onDismissRequest = { deleteConfirmTournament = null },
            containerColor = CarbonSurface,
            title = { Text("Delete Tournament?", color = PureWhite) },
            text = { Text("Permanently remove \"${tour.title}\"? Existing registrations will remain archived.", color = SilverText) },
            confirmButton = {
                Button(
                    onClick = {
                        adminViewModel.deleteTournament(tour.id)
                        deleteConfirmTournament = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RejectedRed),
                ) {
                    Text("DELETE", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmTournament = null }) {
                    Text("Cancel", color = SilverText)
                }
            },
        )
    }

    roomTargetTournament?.let { tour ->
        PublishRoomDialog(
            tournament = tour,
            initialDetails = loadedRoom?.takeIf { it.tournamentId == tour.id },
            isBusy = isBusy,
            onDismiss = { roomTargetTournament = null },
            onPublish = { rId, rPass, note ->
                adminViewModel.publishRoomCredentials(
                    tournament = tour,
                    roomId = rId,
                    roomPassword = rPass,
                    serverNote = note,
                    onSuccess = { roomTargetTournament = null },
                )
            },
        )
    }

    resultTargetTournament?.let { tour ->
        MatchResultEditorDialog(
            tournament = tour,
            registrations = registrations,
            isBusy = isBusy,
            onDismiss = { resultTargetTournament = null },
            onSave = { uid, pName, ffUid, team, kills, place, pts, badge, pub ->
                adminViewModel.saveMatchResult(
                    tournament = tour,
                    userId = uid,
                    playerName = pName,
                    freeFireUid = ffUid,
                    teamName = team,
                    kills = kills,
                    placement = place,
                    totalPoints = pts,
                    badge = badge,
                    published = pub,
                    onSuccess = { resultTargetTournament = null },
                )
            },
        )
    }

    winnerTargetTournament?.let { tour ->
        AnnounceWinnerDialog(
            tournament = tour,
            isBusy = isBusy,
            onDismiss = { winnerTargetTournament = null },
            onAnnounce = { winner, note ->
                adminViewModel.announceWinners(
                    tournament = tour,
                    winnerTeam = winner,
                    summaryNote = note,
                    onSuccess = { winnerTargetTournament = null },
                )
            },
        )
    }

    if (showCreateAnnouncement) {
        CreateAnnouncementDialog(
            isBusy = isBusy,
            onDismiss = { showCreateAnnouncement = false },
            onCreate = { title, msg, cat, pinned ->
                adminViewModel.createAnnouncement(
                    title = title,
                    message = msg,
                    category = cat,
                    pinned = pinned,
                    onSuccess = { showCreateAnnouncement = false },
                )
            },
        )
    }

    if (showSendNotification) {
        SendNotificationDialog(
            tournaments = tournaments,
            registrations = registrations,
            allUserIds = users.map { it.userId },
            isBusy = isBusy,
            onDismiss = { showSendNotification = false },
            onSend = { targets, title, msg, type, tourId ->
                adminViewModel.sendNotification(
                    targetUserIds = targets,
                    title = title,
                    message = msg,
                    type = type,
                    tournamentId = tourId,
                    onSuccess = { showSendNotification = false },
                )
            },
        )
    }
}

@Composable
private fun AdminEventsTab(
    tournamentsState: UiState<List<Tournament>>,
    onCreateClick: () -> Unit,
    onEditClick: (Tournament) -> Unit,
    onDeleteClick: (Tournament) -> Unit,
    onRoomClick: (Tournament) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Button(
                onClick = onCreateClick,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_create_tournament_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("CREATE NEW TOURNAMENT", style = MaterialTheme.typography.labelLarge)
            }
        }
        when (tournamentsState) {
            is UiState.Loading -> item { LoadingStateBox("Loading events...") }
            is UiState.Error -> item { ErrorBannerCard(message = tournamentsState.message) }
            is UiState.Success -> {
                if (tournamentsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Tournaments Created",
                            subtitle = "Tap Create New Tournament above to launch your first Free Fire India Solo, Duo, or Squad match.",
                        )
                    }
                } else {
                    items(tournamentsState.data, key = { it.id }) { tour ->
                        EsportsCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ModeBadge(mode = tour.parsedMode)
                                Text(
                                    text = "${tour.parsedStatus.label.uppercase()} • ${tour.availableSlots}/${tour.maxSlots} Open",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (tour.roomPublished) ApprovedGreen else EmberHighlight,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = tour.title, style = MaterialTheme.typography.titleLarge, color = PureWhite)
                            Text(
                                text = "${tour.matchDate} at ${tour.matchTime} • ${tour.mapName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSteel,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = { onRoomClick(tour) },
                                    border = BorderStroke(1.dp, ApprovedGreen.copy(alpha = 0.6f)),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(15.dp), tint = ApprovedGreen)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (tour.roomPublished) "Edit Room" else "Room ID", style = MaterialTheme.typography.labelMedium, color = ApprovedGreen)
                                }
                                OutlinedButton(
                                    onClick = { onEditClick(tour) },
                                    border = BorderStroke(1.dp, HairlineBorder),
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp), tint = SilverText)
                                }
                                OutlinedButton(
                                    onClick = { onDeleteClick(tour) },
                                    border = BorderStroke(1.dp, RejectedRed.copy(alpha = 0.5f)),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = RejectedRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEntriesTab(
    registrationsState: UiState<List<Registration>>,
    isBusy: Boolean,
    onApprove: (Registration) -> Unit,
    onReject: (Registration) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (registrationsState) {
            is UiState.Loading -> item { LoadingStateBox("Loading registrations...") }
            is UiState.Error -> item { ErrorBannerCard(message = registrationsState.message) }
            is UiState.Success -> {
                if (registrationsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Player Entries Yet",
                            subtitle = "Player registrations for Solo, Duo, and Squad tournaments will appear here for approval.",
                        )
                    }
                } else {
                    items(registrationsState.data, key = { it.id }) { reg ->
                        EsportsCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(reg.tournamentTitle, style = MaterialTheme.typography.labelMedium, color = EmberHighlight)
                                RegistrationStatusBadge(status = reg.parsedStatus)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${reg.teamName} • ${reg.inGameName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                            )
                            Text(
                                text = "Free Fire UID: ${reg.freeFireUid} • ${reg.parsedMode.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SilverText,
                            )
                            if (!reg.partnerInfo.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(reg.partnerInfo, style = MaterialTheme.typography.bodySmall, color = MutedSteel)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onApprove(reg) },
                                    enabled = !isBusy && reg.parsedStatus != RegistrationStatus.APPROVED,
                                    colors = ButtonDefaults.buttonColors(containerColor = ApprovedContainer, contentColor = ApprovedGreen),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("APPROVE", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { onReject(reg) },
                                    enabled = !isBusy && reg.parsedStatus != RegistrationStatus.REJECTED,
                                    border = BorderStroke(1.dp, RejectedRed.copy(alpha = 0.6f)),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = RejectedRed)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("REJECT", style = MaterialTheme.typography.labelMedium, color = RejectedRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminResultsTab(
    tournaments: List<Tournament>,
    resultsState: UiState<List<MatchResult>>,
    isBusy: Boolean,
    onAddResult: (Tournament) -> Unit,
    onPublishLeaderboard: (Tournament) -> Unit,
    onAnnounceWinner: (Tournament) -> Unit,
) {
    val results = (resultsState as? UiState.Success)?.data.orEmpty()
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionHeader(title = "Scorecards & Winner Control") }
        if (tournaments.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "Create a Tournament First",
                    subtitle = "Create a tournament in the Events tab to enter kills, placements, and winners.",
                )
            }
        } else {
            items(tournaments, key = { "res_tour_${it.id}" }) { tour ->
                val count = results.count { it.tournamentId == tour.id }
                EsportsCard {
                    Text(tour.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    Text(
                        text = "$count result entries • ${tour.matchDate} • Winner: ${tour.winnerTeam ?: "Pending"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSteel,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onAddResult(tour) },
                            border = BorderStroke(1.dp, CrimsonPrimary),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Kills", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { onPublishLeaderboard(tour) },
                            enabled = !isBusy && count > 0,
                            border = BorderStroke(1.dp, ApprovedGreen.copy(alpha = 0.6f)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Publish, contentDescription = null, modifier = Modifier.size(16.dp), tint = ApprovedGreen)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Publish", style = MaterialTheme.typography.labelSmall, color = ApprovedGreen)
                        }
                        OutlinedButton(
                            onClick = { onAnnounceWinner(tour) },
                            border = BorderStroke(1.dp, ChampionGold.copy(alpha = 0.6f)),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp), tint = ChampionGold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Winner", style = MaterialTheme.typography.labelSmall, color = ChampionGold)
                        }
                    }
                }
            }
        }

        if (results.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                SectionHeader(title = "Entered Match Results")
            }
            items(results, key = { "admin_res_${it.id}" }) { row ->
                EsportsCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("${row.playerName} (${row.teamName})", style = MaterialTheme.typography.titleSmall, color = PureWhite)
                        Text(
                            text = if (row.published) "LIVE" else "DRAFT",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (row.published) ApprovedGreen else MutedSteel,
                        )
                    }
                    Text(
                        text = "${row.tournamentTitle} • ${row.kills} Kills • Rank #${row.placement} • ${row.totalPoints} Pts",
                        style = MaterialTheme.typography.bodySmall,
                        color = SilverText,
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminCommsTab(
    announcementsState: UiState<List<Announcement>>,
    onNewAnnouncement: () -> Unit,
    onSendNotification: () -> Unit,
    onToggleAnnouncement: (Announcement) -> Unit,
    onDeleteAnnouncement: (Announcement) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onNewAnnouncement,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ANNOUNCEMENT", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onSendNotification,
                    border = BorderStroke(1.dp, CrimsonPrimary),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp), tint = EmberHighlight)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("NOTIFY", style = MaterialTheme.typography.labelMedium, color = PureWhite)
                }
            }
        }

        when (announcementsState) {
            is UiState.Loading -> item { LoadingStateBox("Loading announcements...") }
            is UiState.Error -> item { ErrorBannerCard(message = announcementsState.message) }
            is UiState.Success -> {
                if (announcementsState.data.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Announcements",
                            subtitle = "Post community announcements or send tournament reminders to registered players.",
                        )
                    }
                } else {
                    items(announcementsState.data, key = { it.id }) { ann ->
                        EsportsCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(ann.title, style = MaterialTheme.typography.titleMedium, color = PureWhite, modifier = Modifier.weight(1f))
                                Text(
                                    text = if (ann.active) "ACTIVE" else "HIDDEN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ann.active) ApprovedGreen else MutedSteel,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(ann.message, style = MaterialTheme.typography.bodySmall, color = SilverText)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onToggleAnnouncement(ann) },
                                    border = BorderStroke(1.dp, HairlineBorder),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(if (ann.active) "Hide" else "Show", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { onDeleteAnnouncement(ann) },
                                    border = BorderStroke(1.dp, RejectedRed.copy(alpha = 0.5f)),
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = RejectedRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminHistoryAndStaffTab(
    tournaments: List<Tournament>,
    users: List<UserProfile>,
    adminUids: Set<String>,
    currentAdminUid: String,
    isBusy: Boolean,
    onGrantAdmin: (UserProfile) -> Unit,
    onRevokeAdmin: (String) -> Unit,
) {
    val pastTournaments = tournaments.filter { it.parsedStatus == TournamentStatus.COMPLETED }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionHeader(title = "Tournament History (${pastTournaments.size})") }
        if (pastTournaments.isEmpty()) {
            item {
                EsportsCard {
                    Text(
                        text = "Completed tournaments will be archived here once winners are announced or status is set to Completed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSteel,
                    )
                }
            }
        } else {
            items(pastTournaments, key = { "admin_hist_${it.id}" }) { tour ->
                EsportsCard {
                    Text(tour.title, style = MaterialTheme.typography.titleMedium, color = PureWhite)
                    Text(
                        text = "${tour.parsedMode.label} • ${tour.matchDate} • Winner: ${tour.winnerTeam ?: "N/A"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampionGold,
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeader(title = "Players & Staff Roles (${users.size})")
        }
        items(users, key = { "staff_user_${it.userId}" }) { user ->
            val userIsAdmin = adminUids.contains(user.userId)
            EsportsCard(borderColor = if (userIsAdmin) ApprovedGreen.copy(alpha = 0.5f) else HairlineBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user.inGameName.ifBlank { user.displayName },
                            style = MaterialTheme.typography.titleSmall,
                            color = PureWhite,
                        )
                        Text(
                            text = "UID: ${user.freeFireUid.ifBlank { "Unset" }} • ${user.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSteel,
                        )
                    }
                    if (userIsAdmin) {
                        if (user.userId == currentAdminUid) {
                            Surface(shape = RoundedCornerShape(8.dp), color = PitchBlack) {
                                Text(
                                    text = "YOU (ADMIN)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ApprovedGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onRevokeAdmin(user.userId) },
                                enabled = !isBusy,
                                border = BorderStroke(1.dp, RejectedRed.copy(alpha = 0.6f)),
                            ) {
                                Text("Revoke", style = MaterialTheme.typography.labelSmall, color = RejectedRed)
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onGrantAdmin(user) },
                            enabled = !isBusy,
                            border = BorderStroke(1.dp, CrimsonPrimary),
                        ) {
                            Text("Make Admin", style = MaterialTheme.typography.labelSmall, color = EmberHighlight)
                        }
                    }
                }
            }
        }
    }
}
