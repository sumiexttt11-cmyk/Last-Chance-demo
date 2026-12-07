package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import com.example.data.model.UserProfile
import com.example.ui.components.EsportsCard
import com.example.ui.components.LastChanceLogoMark
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RejectedRed

@Composable
fun OnboardingProfileScreen(
    profile: UserProfile,
    isBusy: Boolean,
    errorMessage: String?,
    onSaveProfile: (displayName: String, inGameName: String, freeFireUid: String, bio: String?) -> Unit,
) {
    var displayName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var inGameName by remember(profile.inGameName) { mutableStateOf(profile.inGameName) }
    var freeFireUid by remember(profile.freeFireUid) { mutableStateOf(profile.freeFireUid) }
    var bio by remember(profile.bio) { mutableStateOf(profile.bio.orEmpty()) }
    var localError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CrimsonPrimary,
        unfocusedBorderColor = HairlineBorder,
        focusedTextColor = PureWhite,
        unfocusedTextColor = PureWhite,
        focusedLabelColor = CrimsonPrimary,
        unfocusedLabelColor = MutedSteel,
        cursorColor = CrimsonPrimary,
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .safeDrawingPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .widthIn(max = 540.dp)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.Center,
        ) {
            LastChanceLogoMark(logoSize = 48.dp)
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = "COMPLETE PLAYER REGISTRATION",
                style = MaterialTheme.typography.headlineMedium,
                color = PureWhite,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Link your Free Fire In-Game Name and UID to register for Solo, Duo, and Squad lobbies.",
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSteel,
            )
            Spacer(modifier = Modifier.height(20.dp))

            EsportsCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Player Name") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_display_name_input"),
                    )
                    OutlinedTextField(
                        value = inGameName,
                        onValueChange = { inGameName = it },
                        label = { Text("Free Fire In-Game Name (IGN)") },
                        placeholder = { Text("e.g. LC_Phantom") },
                        leadingIcon = { Icon(Icons.Rounded.SportsEsports, contentDescription = null) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_ign_input"),
                    )
                    OutlinedTextField(
                        value = freeFireUid,
                        onValueChange = { input ->
                            freeFireUid = input.filter { it.isDigit() }.take(20)
                        },
                        label = { Text("Free Fire UID") },
                        placeholder = { Text("e.g. 2849102938") },
                        leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_uid_input"),
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it.take(160) },
                        label = { Text("Preferred Role / Bio (Optional)") },
                        placeholder = { Text("e.g. Rusher • Sniper • IGL") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    val shownError = localError ?: errorMessage
                    if (shownError != null) {
                        Text(
                            text = shownError,
                            style = MaterialTheme.typography.bodySmall,
                            color = RejectedRed,
                        )
                    }

                    Button(
                        onClick = {
                            localError = when {
                                displayName.trim().isEmpty() -> "Enter your display name."
                                inGameName.trim().length < 2 -> "Enter your Free Fire In-Game Name (min 2 chars)."
                                freeFireUid.trim().length < 5 -> "Enter a valid numeric Free Fire UID (5–20 digits)."
                                else -> null
                            }
                            if (localError == null) {
                                onSaveProfile(displayName, inGameName, freeFireUid, bio)
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_onboarding_profile_button"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = PureWhite,
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("ENTER THE ARENA", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
