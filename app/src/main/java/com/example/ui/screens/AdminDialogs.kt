package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AnnouncementCategory
import com.example.data.model.BannerPreset
import com.example.data.model.GameMode
import com.example.data.model.NotificationType
import com.example.data.model.Registration
import com.example.data.model.Tournament
import com.example.data.model.TournamentRoomDetails
import com.example.data.model.TournamentStatus
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RejectedRed
import com.example.ui.theme.SilverText

@Composable
private fun adminFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CrimsonPrimary,
    unfocusedBorderColor = HairlineBorder,
    focusedTextColor = PureWhite,
    unfocusedTextColor = PureWhite,
    focusedLabelColor = CrimsonPrimary,
    unfocusedLabelColor = MutedSteel,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TournamentEditorDialog(
    existing: Tournament?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        subtitle: String,
        banner: BannerPreset,
        mode: GameMode,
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
    ) -> Unit,
) {
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var subtitle by remember(existing) { mutableStateOf(existing?.subtitle.orEmpty()) }
    var mode by remember(existing) { mutableStateOf(existing?.parsedMode ?: GameMode.SQUAD) }
    var banner by remember(existing) { mutableStateOf(existing?.parsedBanner ?: BannerPreset.CRIMSON_INFERNO) }
    var mapName by remember(existing) { mutableStateOf(existing?.mapName ?: "Bermuda") }
    var matchDate by remember(existing) { mutableStateOf(existing?.matchDate ?: "2026-12-20") }
    var matchTime by remember(existing) { mutableStateOf(existing?.matchTime ?: "20:00 IST") }
    var maxSlotsText by remember(existing) { mutableStateOf((existing?.maxSlots ?: 12L).toString()) }
    var availSlotsText by remember(existing) { mutableStateOf((existing?.availableSlots ?: 12L).toString()) }
    var rules by remember(existing) {
        mutableStateOf(
            existing?.rules ?: "1. Free entry community fair play.\n2. Mobile devices only — no emulators or third-party tools.\n3. Join custom lobby 10 minutes before match start."
        )
    }
    var rewardLabel by remember(existing) {
        mutableStateOf(existing?.rewardLabel ?: "Champion Title & Hall of Fame Badge")
    }
    var status by remember(existing) { mutableStateOf(existing?.parsedStatus ?: TournamentStatus.UPCOMING) }
    var featured by remember(existing) { mutableStateOf(existing?.featured ?: true) }
    var isPublic by remember(existing) { mutableStateOf(existing?.visibility != "draft") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        title = {
            Text(
                text = if (existing == null) "Create Tournament" else "Edit Tournament",
                style = MaterialTheme.typography.headlineSmall,
                color = PureWhite,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Tournament Title") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it.take(120) },
                    label = { Text("Tagline / Subtitle") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Game Mode", style = MaterialTheme.typography.labelMedium, color = SilverText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GameMode.entries.forEach { m ->
                        FilterChip(
                            selected = mode == m,
                            onClick = { mode = m },
                            label = { Text(m.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonPrimary,
                                selectedLabelColor = PureWhite,
                            ),
                        )
                    }
                }
                Text("Banner Theme", style = MaterialTheme.typography.labelMedium, color = SilverText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BannerPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = banner == preset,
                            onClick = {
                                banner = preset
                                if (existing == null) mapName = preset.mapDefault
                            },
                            label = { Text(preset.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonPrimary,
                                selectedLabelColor = PureWhite,
                            ),
                        )
                    }
                }
                OutlinedTextField(
                    value = mapName,
                    onValueChange = { mapName = it.take(40) },
                    label = { Text("Map Name") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = matchDate,
                        onValueChange = { matchDate = it.take(30) },
                        label = { Text("Date") },
                        singleLine = true,
                        colors = adminFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = matchTime,
                        onValueChange = { matchTime = it.take(20) },
                        label = { Text("Time") },
                        singleLine = true,
                        colors = adminFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = maxSlotsText,
                        onValueChange = { maxSlotsText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Max Slots (1-100)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = adminFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    if (existing != null) {
                        OutlinedTextField(
                            value = availSlotsText,
                            onValueChange = { availSlotsText = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Open Slots") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = adminFieldColors(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                OutlinedTextField(
                    value = rewardLabel,
                    onValueChange = { rewardLabel = it.take(100) },
                    label = { Text("Non-Cash Participation Reward") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = rules,
                    onValueChange = { rules = it.take(2000) },
                    label = { Text("Tournament Rules") },
                    minLines = 3,
                    maxLines = 5,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Status", style = MaterialTheme.typography.labelMedium, color = SilverText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TournamentStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonPrimary,
                                selectedLabelColor = PureWhite,
                            ),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Feature on Home", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                    Switch(
                        checked = featured,
                        onCheckedChange = { featured = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = CrimsonPrimary),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Publicly Visible", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                    Switch(
                        checked = isPublic,
                        onCheckedChange = { isPublic = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = CrimsonPrimary),
                    )
                }
                if (localError != null) {
                    Text(localError!!, style = MaterialTheme.typography.bodySmall, color = RejectedRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val maxS = maxSlotsText.toLongOrNull() ?: 0L
                    val availS = if (existing == null) maxS else (availSlotsText.toLongOrNull() ?: maxS)
                    localError = when {
                        title.trim().length < 3 -> "Title must be at least 3 characters."
                        mapName.trim().length < 2 -> "Map name is required."
                        matchDate.trim().length < 4 || matchTime.trim().length < 3 -> "Enter date and time."
                        maxS !in 1L..100L -> "Max slots must be between 1 and 100."
                        rules.trim().length < 10 -> "Rules must be at least 10 characters."
                        rewardLabel.trim().length < 2 -> "Enter a non-cash reward label."
                        else -> null
                    }
                    if (localError == null) {
                        onSave(
                            title, subtitle, banner, mode, mapName, matchDate, matchTime,
                            maxS, availS.coerceIn(0L, maxS), rules, rewardLabel, status,
                            featured, if (isPublic) "public" else "draft",
                        )
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            ) {
                Text(if (existing == null) "CREATE" else "SAVE", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverText)
            }
        },
    )
}

@Composable
fun PublishRoomDialog(
    tournament: Tournament,
    initialDetails: TournamentRoomDetails?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onPublish: (roomId: String, roomPassword: String, serverNote: String?) -> Unit,
) {
    var roomId by remember(initialDetails) { mutableStateOf(initialDetails?.roomId.orEmpty()) }
    var password by remember(initialDetails) { mutableStateOf(initialDetails?.roomPassword.orEmpty()) }
    var serverNote by remember(initialDetails) {
        mutableStateOf(initialDetails?.serverNote ?: "Join lobby 10 mins prior to start. Slot verification active.")
    }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        title = {
            Text("Publish Room Credentials", style = MaterialTheme.typography.headlineSmall, color = PureWhite)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Only approved players for ${tournament.title} can view these credentials.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSteel,
                )
                OutlinedTextField(
                    value = roomId,
                    onValueChange = { roomId = it.take(40) },
                    label = { Text("Custom Room ID") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it.take(40) },
                    label = { Text("Room Password") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = serverNote,
                    onValueChange = { serverNote = it.take(200) },
                    label = { Text("Lobby Instructions (Optional)") },
                    minLines = 2,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (localError != null) {
                    Text(localError!!, style = MaterialTheme.typography.bodySmall, color = RejectedRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    localError = when {
                        roomId.trim().length < 2 -> "Room ID must be at least 2 characters."
                        password.trim().isEmpty() -> "Room password is required."
                        else -> null
                    }
                    if (localError == null) {
                        onPublish(roomId, password, serverNote.takeIf { it.isNotBlank() })
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            ) {
                Text("PUBLISH ROOM", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverText)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MatchResultEditorDialog(
    tournament: Tournament,
    registrations: List<Registration>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        userId: String,
        playerName: String,
        freeFireUid: String,
        teamName: String,
        kills: Long,
        placement: Long,
        totalPoints: Long,
        badge: String?,
        published: Boolean,
    ) -> Unit,
) {
    var selectedUserId by remember { mutableStateOf("") }
    var playerName by remember { mutableStateOf("") }
    var ffUid by remember { mutableStateOf("") }
    var teamName by remember { mutableStateOf("") }
    var killsText by remember { mutableStateOf("0") }
    var placementText by remember { mutableStateOf("1") }
    var pointsText by remember { mutableStateOf("12") }
    var badge by remember { mutableStateOf("") }
    var published by remember { mutableStateOf(true) }
    var localError by remember { mutableStateOf<String?>(null) }

    val approvedRegs = registrations.filter { it.tournamentId == tournament.id }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        title = {
            Text("Enter Match Result", style = MaterialTheme.typography.headlineSmall, color = PureWhite)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (approvedRegs.isNotEmpty()) {
                    Text("Quick-fill from Registered Players", style = MaterialTheme.typography.labelMedium, color = SilverText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        approvedRegs.take(12).forEach { reg ->
                            FilterChip(
                                selected = selectedUserId == reg.userId,
                                onClick = {
                                    selectedUserId = reg.userId
                                    playerName = reg.inGameName
                                    ffUid = reg.freeFireUid
                                    teamName = reg.teamName
                                },
                                label = { Text(reg.inGameName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CrimsonPrimary,
                                    selectedLabelColor = PureWhite,
                                ),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = playerName,
                    onValueChange = { playerName = it.take(40) },
                    label = { Text("Player IGN") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it.filter { c -> c.isDigit() }.take(20) },
                    label = { Text("Free Fire UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = teamName,
                    onValueChange = { teamName = it.take(40) },
                    label = { Text("Team / Callsign") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = killsText,
                        onValueChange = { killsText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Kills") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = adminFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = placementText,
                        onValueChange = { placementText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Placement") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = adminFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = pointsText,
                        onValueChange = { pointsText = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Points") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = adminFieldColors(),
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = badge,
                    onValueChange = { badge = it.take(40) },
                    label = { Text("Achievement Badge (Optional)") },
                    placeholder = { Text("BOOYAH KING, MVP FRAGGER, TOP 3") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Publish to Leaderboard", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                    Switch(
                        checked = published,
                        onCheckedChange = { published = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = CrimsonPrimary),
                    )
                }
                if (localError != null) {
                    Text(localError!!, style = MaterialTheme.typography.bodySmall, color = RejectedRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val kills = killsText.toLongOrNull() ?: -1L
                    val placement = placementText.toLongOrNull() ?: 0L
                    val pts = pointsText.toLongOrNull() ?: -1L
                    localError = when {
                        playerName.trim().length < 2 -> "Enter player IGN."
                        ffUid.trim().length < 5 -> "Enter valid Free Fire UID."
                        teamName.trim().length < 2 -> "Enter team name."
                        kills !in 0L..99L -> "Kills must be 0–99."
                        placement !in 1L..100L -> "Placement must be 1–100."
                        pts !in 0L..5000L -> "Points must be 0–5000."
                        else -> null
                    }
                    if (localError == null) {
                        onSave(
                            selectedUserId,
                            playerName,
                            ffUid,
                            teamName,
                            kills,
                            placement,
                            pts,
                            badge.takeIf { it.isNotBlank() },
                            published,
                        )
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            ) {
                Text("SAVE RESULT", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverText)
            }
        },
    )
}

@Composable
fun AnnounceWinnerDialog(
    tournament: Tournament,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onAnnounce: (winnerTeam: String, summaryNote: String) -> Unit,
) {
    var winner by remember(tournament) { mutableStateOf(tournament.winnerTeam.orEmpty()) }
    var note by remember { mutableStateOf("GGs to every squad! Official points and badges are live.") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        title = {
            Text("Announce Tournament Winners", style = MaterialTheme.typography.headlineSmall, color = PureWhite)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = winner,
                    onValueChange = { winner = it.take(80) },
                    label = { Text("Champion Player / Squad") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(300) },
                    label = { Text("Victory Announcement Note") },
                    minLines = 2,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (localError != null) {
                    Text(localError!!, style = MaterialTheme.typography.bodySmall, color = RejectedRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (winner.trim().length < 2) {
                        localError = "Enter the winning player or squad name."
                    } else {
                        onAnnounce(winner, note)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            ) {
                Text("ANNOUNCE", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverText)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateAnnouncementDialog(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onCreate: (title: String, message: String, category: AnnouncementCategory, pinned: Boolean) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(AnnouncementCategory.TOURNAMENT) }
    var pinned by remember { mutableStateOf(true) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        title = { Text("New Announcement", style = MaterialTheme.typography.headlineSmall, color = PureWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Headline") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it.take(600) },
                    label = { Text("Announcement Body") },
                    minLines = 3,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnnouncementCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonPrimary,
                                selectedLabelColor = PureWhite,
                            ),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Pin to Top of Home", style = MaterialTheme.typography.bodyMedium, color = PureWhite)
                    Switch(checked = pinned, onCheckedChange = { pinned = it })
                }
                if (localError != null) {
                    Text(localError!!, style = MaterialTheme.typography.bodySmall, color = RejectedRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    localError = when {
                        title.trim().length < 3 -> "Headline must be at least 3 chars."
                        message.trim().length < 5 -> "Message must be at least 5 chars."
                        else -> null
                    }
                    if (localError == null) onCreate(title, message, category, pinned)
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            ) {
                Text("POST", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SilverText) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SendNotificationDialog(
    tournaments: List<Tournament>,
    registrations: List<Registration>,
    allUserIds: List<String>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSend: (targetUids: List<String>, title: String, message: String, type: NotificationType, tournamentId: String?) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(NotificationType.TOURNAMENT_REMINDER) }
    var selectedTournament by remember { mutableStateOf<Tournament?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonSurface,
        title = { Text("Send Player Notification", style = MaterialTheme.typography.headlineSmall, color = PureWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Audience", style = MaterialTheme.typography.labelMedium, color = SilverText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = selectedTournament == null,
                        onClick = { selectedTournament = null },
                        label = { Text("All Players (${allUserIds.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CrimsonPrimary,
                            selectedLabelColor = PureWhite,
                        ),
                    )
                    tournaments.take(6).forEach { tour ->
                        FilterChip(
                            selected = selectedTournament?.id == tour.id,
                            onClick = { selectedTournament = tour },
                            label = { Text(tour.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonPrimary,
                                selectedLabelColor = PureWhite,
                            ),
                        )
                    }
                }
                Text("Alert Type", style = MaterialTheme.typography.labelMedium, color = SilverText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        NotificationType.TOURNAMENT_REMINDER,
                        NotificationType.SCHEDULE_UPDATE,
                        NotificationType.ROOM_PUBLISHED,
                        NotificationType.RESULT_ANNOUNCEMENT,
                        NotificationType.GENERAL,
                    ).forEach { nt ->
                        FilterChip(
                            selected = type == nt,
                            onClick = { type = nt },
                            label = { Text(nt.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonPrimary,
                                selectedLabelColor = PureWhite,
                            ),
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Notification Title") },
                    singleLine = true,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it.take(400) },
                    label = { Text("Message") },
                    minLines = 2,
                    colors = adminFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (localError != null) {
                    Text(localError!!, style = MaterialTheme.typography.bodySmall, color = RejectedRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val targets = if (selectedTournament == null) {
                        allUserIds
                    } else {
                        registrations.filter { it.tournamentId == selectedTournament!!.id }.map { it.userId }.distinct()
                    }
                    localError = when {
                        targets.isEmpty() -> "No recipients found for this audience."
                        title.trim().length < 3 -> "Enter a title (min 3 chars)."
                        message.trim().length < 3 -> "Enter a message."
                        else -> null
                    }
                    if (localError == null) {
                        onSend(targets, title, message, type, selectedTournament?.id)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            ) {
                Text("SEND", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SilverText) }
        },
    )
}
