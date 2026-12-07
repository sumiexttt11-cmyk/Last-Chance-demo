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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.GameMode
import com.example.data.model.Registration
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.EsportsCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.NonCashRewardChip
import com.example.ui.components.RegistrationStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SlotsProgressBar
import com.example.ui.components.TournamentBannerArtwork
import com.example.ui.state.UiState
import com.example.ui.theme.ApprovedGreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmberHighlight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RejectedRed
import com.example.ui.theme.SilverText

@Composable
fun TournamentsScreen(
    tournamentsState: UiState<List<Tournament>>,
    registrationsState: UiState<List<Registration>>,
    onSelectTournament: (Tournament) -> Unit,
) {
    var selectedMode by remember { mutableStateOf<GameMode?>(null) }
    var selectedStatus by remember { mutableStateOf<TournamentStatus?>(null) }

    val registrationsByTournament = (registrationsState as? UiState.Success)?.data
        ?.associateBy { it.tournamentId }
        .orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(
            text = "TOURNAMENTS",
            style = MaterialTheme.typography.headlineLarge,
            color = PureWhite,
        )
        Text(
            text = "Free-entry Solo, Duo & Squad community lobbies",
            style = MaterialTheme.typography.bodySmall,
            color = MutedSteel,
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Mode Filter Row
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                TournamentFilterChip(
                    selected = selectedMode == null,
                    label = "All Modes",
                    onClick = { selectedMode = null },
                )
            }
            items(GameMode.entries) { mode ->
                TournamentFilterChip(
                    selected = selectedMode == mode,
                    label = mode.label,
                    onClick = { selectedMode = if (selectedMode == mode) null else mode },
                )
            }
            items(TournamentStatus.entries) { status ->
                TournamentFilterChip(
                    selected = selectedStatus == status,
                    label = status.label,
                    onClick = { selectedStatus = if (selectedStatus == status) null else status },
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (tournamentsState) {
            is UiState.Loading -> LoadingStateBox("Loading tournaments...")
            is UiState.Error -> ErrorBannerCard(message = tournamentsState.message)
            is UiState.Success -> {
                val filtered = tournamentsState.data.filter { tour ->
                    (selectedMode == null || tour.parsedMode == selectedMode) &&
                        (selectedStatus == null || tour.parsedStatus == selectedStatus)
                }
                if (filtered.isEmpty()) {
                    EmptyStateCard(
                        title = "No Matching Tournaments",
                        subtitle = "Adjust your Solo/Duo/Squad or status filters, or check back for newly created matches.",
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp),
                    ) {
                        items(filtered, key = { it.id }) { tournament ->
                            CompactTournamentRowCard(
                                tournament = tournament,
                                registration = registrationsByTournament[tournament.id],
                                onClick = { onSelectTournament(tournament) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TournamentFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = CarbonSurface,
            labelColor = SilverText,
            selectedContainerColor = CrimsonPrimary,
            selectedLabelColor = PureWhite,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = HairlineBorder,
            selectedBorderColor = CrimsonPrimary,
        ),
    )
}

@Composable
fun TournamentDetailScreen(
    tournament: Tournament,
    existingRegistration: Registration?,
    profile: UserProfile?,
    isBusy: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onGoToMyTournaments: () -> Unit,
    onRegister: (inGameName: String, freeFireUid: String, teamName: String, partnerInfo: String?) -> Unit,
) {
    BackHandler(onBack = onBack)
    var showRegisterDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp).testTag("detail_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = PureWhite,
                )
            }
            Text(
                text = "TOURNAMENT BRIEFING",
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            TournamentBannerArtwork(
                bannerPreset = tournament.parsedBanner,
                gameMode = tournament.parsedMode,
                status = tournament.parsedStatus,
                mapName = tournament.mapName,
                height = 168.dp,
            )

            Text(
                text = tournament.title,
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
            )
            if (tournament.subtitle.isNotBlank()) {
                Text(
                    text = tournament.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSteel,
                )
            }

            EsportsCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailMetaRow(
                        icon = Icons.Rounded.Groups,
                        label = "Mode & Format",
                        value = "${tournament.parsedMode.label} (${tournament.parsedMode.maxTeamNote}) • ${tournament.mapName}",
                    )
                    DetailMetaRow(
                        icon = Icons.Rounded.CalendarToday,
                        label = "Match Date",
                        value = tournament.matchDate,
                    )
                    DetailMetaRow(
                        icon = Icons.Rounded.Schedule,
                        label = "Match Time",
                        value = tournament.matchTime,
                    )
                    DetailMetaRow(
                        icon = Icons.Rounded.Verified,
                        label = "Entry & Rewards",
                        value = "Free Entry • ${tournament.rewardLabel}",
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    SlotsProgressBar(
                        availableSlots = tournament.availableSlots,
                        maxSlots = tournament.maxSlots,
                    )
                }
            }

            if (existingRegistration != null) {
                EsportsCard(borderColor = CrimsonPrimary.copy(alpha = 0.6f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "YOUR REGISTRATION",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                        RegistrationStatusBadge(status = existingRegistration.parsedStatus)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Team / Entry: ${existingRegistration.teamName} (${existingRegistration.inGameName} • UID ${existingRegistration.freeFireUid})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverText,
                    )
                    if (!existingRegistration.partnerInfo.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = existingRegistration.partnerInfo,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSteel,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onGoToMyTournaments,
                        border = BorderStroke(1.dp, CrimsonPrimary),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("OPEN IN MY TOURNAMENTS", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            SectionHeader(title = "Tournament Rules & Fair Play")
            EsportsCard {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Gavel,
                        contentDescription = null,
                        tint = EmberHighlight,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = tournament.rules,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverText,
                    )
                }
            }

            NonCashRewardChip(rewardLabel = "Non-Cash Recognition: ${tournament.rewardLabel}")
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Bottom CTA Bar
        Surface(
            color = CarbonSurface,
            border = BorderStroke(1.dp, HairlineBorder),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                val canRegister = existingRegistration == null &&
                    tournament.parsedStatus != TournamentStatus.COMPLETED &&
                    tournament.availableSlots > 0L

                Button(
                    onClick = { showRegisterDialog = true },
                    enabled = canRegister && !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        disabledContainerColor = CrimsonContainer.copy(alpha = 0.4f),
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("register_tournament_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            existingRegistration != null -> "ALREADY REGISTERED (${existingRegistration.parsedStatus.label.uppercase()})"
                            tournament.parsedStatus == TournamentStatus.COMPLETED -> "TOURNAMENT COMPLETED"
                            tournament.availableSlots <= 0L -> "SLOTS FULL"
                            else -> "REGISTER FREE (${tournament.parsedMode.label.uppercase()})"
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    if (showRegisterDialog) {
        RegistrationDialog(
            tournament = tournament,
            profile = profile,
            isBusy = isBusy,
            serverError = errorMessage,
            onDismiss = { showRegisterDialog = false },
            onSubmit = { ign, ffUid, team, partner ->
                onRegister(ign, ffUid, team, partner)
                showRegisterDialog = false
            },
        )
    }
}

@Composable
private fun DetailMetaRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = EmberHighlight,
            modifier = Modifier.size(18.dp),
        )
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedSteel)
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = PureWhite)
        }
    }
}

@Composable
private fun RegistrationDialog(
    tournament: Tournament,
    profile: UserProfile?,
    isBusy: Boolean,
    serverError: String?,
    onDismiss: () -> Unit,
    onSubmit: (inGameName: String, freeFireUid: String, teamName: String, partnerInfo: String?) -> Unit,
) {
    var ign by remember(profile) { mutableStateOf(profile?.inGameName.orEmpty()) }
    var ffUid by remember(profile) { mutableStateOf(profile?.freeFireUid.orEmpty()) }
    var teamName by remember(profile) {
        mutableStateOf(
            if (tournament.parsedMode == GameMode.SOLO) profile?.inGameName.orEmpty() else ""
        )
    }
    var partnerInfo by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CrimsonPrimary,
        unfocusedBorderColor = HairlineBorder,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        focusedLabelColor = CrimsonPrimary,
        unfocusedLabelColor = MutedSteel,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        title = {
            Text(
                text = "Register • ${tournament.parsedMode.label}",
                style = MaterialTheme.typography.headlineSmall,
                color = PureWhite,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Free-entry registration for ${tournament.title}. Organizers review entries before unlocking Room ID & Password.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSteel,
                )
                OutlinedTextField(
                    value = ign,
                    onValueChange = { ign = it },
                    label = { Text("Your Free Fire IGN") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("reg_ign_input"),
                )
                OutlinedTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it.filter { c -> c.isDigit() }.take(20) },
                    label = { Text("Your Free Fire UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("reg_uid_input"),
                )
                OutlinedTextField(
                    value = teamName,
                    onValueChange = { teamName = it.take(40) },
                    label = {
                        Text(
                            when (tournament.parsedMode) {
                                GameMode.SOLO -> "Player Callsign"
                                GameMode.DUO -> "Duo Team Name"
                                GameMode.SQUAD -> "Squad Name"
                            },
                        )
                    },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth().testTag("reg_team_input"),
                )
                if (tournament.parsedMode != GameMode.SOLO) {
                    OutlinedTextField(
                        value = partnerInfo,
                        onValueChange = { partnerInfo = it.take(200) },
                        label = {
                            Text(
                                if (tournament.parsedMode == GameMode.DUO) {
                                    "Partner IGN & Free Fire UID"
                                } else {
                                    "Squad Teammates (IGNs & UIDs)"
                                },
                            )
                        },
                        placeholder = {
                            Text(
                                if (tournament.parsedMode == GameMode.DUO) {
                                    "e.g. DuoMate (UID: 482910394)"
                                } else {
                                    "e.g. P2: Blaze (123456), P3: Apex (789012), P4: Nova (345678)"
                                },
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("reg_partner_input"),
                    )
                }

                val err = localError ?: serverError
                if (err != null) {
                    Text(text = err, style = MaterialTheme.typography.bodySmall, color = RejectedRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    localError = when {
                        ign.trim().length < 2 -> "Enter your Free Fire IGN (min 2 chars)."
                        ffUid.trim().length < 5 -> "Enter a valid Free Fire UID (5–20 digits)."
                        teamName.trim().length < 2 -> "Enter your team/callsign name."
                        tournament.parsedMode != GameMode.SOLO && partnerInfo.trim().length < 4 ->
                            "Provide your ${tournament.parsedMode.label.lowercase()} teammate IGN & UID details."
                        else -> null
                    }
                    if (localError == null) {
                        onSubmit(ign, ffUid, teamName, partnerInfo.takeIf { it.isNotBlank() })
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                modifier = Modifier.testTag("confirm_registration_button"),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PureWhite, strokeWidth = 2.dp)
                } else {
                    Text("SUBMIT ENTRY", style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverText)
            }
        },
    )
}
