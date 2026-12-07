package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.data.firestore.signOutUser
import com.example.data.model.UserProfile
import com.example.ui.components.EsportsCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ApprovedContainer
import com.example.ui.theme.ApprovedGreen
import com.example.ui.theme.CarbonSurface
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    isBusy: Boolean,
    actionError: String?,
    onSaveProfile: (displayName: String, inGameName: String, freeFireUid: String, bio: String?) -> Unit,
    onVerifyOrganizerAccess: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignedOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var showEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = "PLAYER PROFILE",
                style = MaterialTheme.typography.headlineLarge,
                color = PureWhite,
            )
        }

        // Player Identity Card
        item {
            EsportsCard(borderColor = CrimsonPrimary.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (!profile?.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profile?.photoUrl,
                            contentDescription = "Player avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, CrimsonPrimary, CircleShape),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CrimsonContainer)
                                .border(2.dp, CrimsonPrimary, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.inGameName?.ifBlank { profile.displayName } ?: "Player",
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite,
                        )
                        Text(
                            text = "UID: ${profile?.freeFireUid?.ifBlank { "Not set" } ?: "Not set"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmberHighlight,
                        )
                        Text(
                            text = profile?.email.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSteel,
                        )
                    }
                }

                if (!profile?.bio.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = profile?.bio.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverText,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { showEditDialog = true },
                    border = BorderStroke(1.dp, CrimsonPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("EDIT FREE FIRE PROFILE", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Career Stats & Badges
        item {
            SectionHeader(title = "Career Stats & Badges")
            Spacer(modifier = Modifier.height(8.dp))
            EsportsCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatNumberColumn(label = "MATCHES", value = (profile?.totalMatches ?: 0L).toString())
                    StatNumberColumn(label = "KILLS", value = (profile?.totalKills ?: 0L).toString())
                    StatNumberColumn(label = "WINS", value = (profile?.totalWins ?: 0L).toString())
                }
                Spacer(modifier = Modifier.height(12.dp))
                val badges = profile?.badges.orEmpty()
                if (badges.isEmpty()) {
                    Text(
                        text = "Compete in community tournaments to earn verified achievement badges.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSteel,
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        badges.forEach { badge ->
                            AchievementBadgeChip(badge = badge)
                        }
                    }
                }
            }
        }

        // Role-Based Organizer Access Section
        item {
            SectionHeader(title = "Tournament Staff Portal")
            Spacer(modifier = Modifier.height(8.dp))
            EsportsCard(
                borderColor = if (isAdmin) ApprovedGreen.copy(alpha = 0.6f) else HairlineBorder,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = if (isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = if (isAdmin) ApprovedGreen else MutedSteel,
                        modifier = Modifier.size(26.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAdmin) "Organizer Permissions Verified" else "Role-Based Staff Access",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                        )
                        Text(
                            text = if (isAdmin) {
                                "Manage tournaments, approve rosters, publish private Room IDs, and crown winners."
                            } else {
                                "Strictly restricted to authorized Last Chance administrators verified by Firebase security rules."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSteel,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isAdmin) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ApprovedContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "ADMIN ROLE ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ApprovedGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenAdminDashboard,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_admin_dashboard_button"),
                    ) {
                        Text("OPEN ADMIN DASHBOARD", style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    if (actionError != null) {
                        Text(
                            text = actionError,
                            style = MaterialTheme.typography.bodySmall,
                            color = RejectedRed,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    OutlinedButton(
                        onClick = onVerifyOrganizerAccess,
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_organizer_button"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PureWhite, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("VERIFY ORGANIZER ACCESS", style = MaterialTheme.typography.labelLarge, color = SilverText)
                    }
                }
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = {
                    signOutUser(credentialManager, scope, onSignOutComplete = onSignedOut)
                },
                border = BorderStroke(1.dp, RejectedRed.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RejectedRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("SIGN OUT", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showEditDialog && profile != null) {
        EditProfileDialog(
            profile = profile,
            isBusy = isBusy,
            onDismiss = { showEditDialog = false },
            onSave = { display, ign, uid, bio ->
                onSaveProfile(display, ign, uid, bio)
                showEditDialog = false
            },
        )
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (displayName: String, inGameName: String, freeFireUid: String, bio: String?) -> Unit,
) {
    var displayName by remember(profile) { mutableStateOf(profile.displayName) }
    var ign by remember(profile) { mutableStateOf(profile.inGameName) }
    var ffUid by remember(profile) { mutableStateOf(profile.freeFireUid) }
    var bio by remember(profile) { mutableStateOf(profile.bio.orEmpty()) }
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
            Text("Edit Player Profile", style = MaterialTheme.typography.headlineSmall, color = PureWhite)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(60) },
                    label = { Text("Display Name") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = ign,
                    onValueChange = { ign = it.take(32) },
                    label = { Text("Free Fire In-Game Name") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it.filter { c -> c.isDigit() }.take(20) },
                    label = { Text("Free Fire UID") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(160) },
                    label = { Text("Role / Bio") },
                    singleLine = true,
                    colors = fieldColors,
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
                        displayName.trim().isEmpty() -> "Display name is required."
                        ign.trim().length < 2 -> "Free Fire IGN must be at least 2 characters."
                        ffUid.trim().length < 5 -> "Free Fire UID must be 5–20 digits."
                        else -> null
                    }
                    if (localError == null) {
                        onSave(displayName, ign, ffUid, bio)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
            ) {
                Text("SAVE", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SilverText)
            }
        },
    )
}
