package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.LeaderboardAggregate
import com.example.data.model.MatchResult
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.EsportsCard
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.ModeBadge
import com.example.ui.components.SectionHeader
import com.example.ui.state.UiState
import com.example.ui.theme.BronzeRank
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmberHighlight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighSurface
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverRank
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.IconButton
import com.example.ui.theme.SilverText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LeaderboardAndWinnersScreen(
    initialTab: Int = 0,
    profile: UserProfile?,
    leaderboardState: UiState<List<LeaderboardAggregate>>,
    matchResultsState: UiState<List<MatchResult>>,
    tournamentsState: UiState<List<Tournament>>,
    onBack: (() -> Unit)? = null,
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite,
                    )
                }
            }
            Column {
                Text(
                    text = if (selectedTab == 0) "LEADERBOARD" else "WINNERS & HISTORY",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                )
                Text(
                    text = "Admin-verified kills, placements, points, and official achievements",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSteel,
                )
            }
        }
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
                text = { Text("Rankings", style = MaterialTheme.typography.labelLarge) },
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Winners & History", style = MaterialTheme.typography.labelLarge) },
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTab == 0) {
            when (leaderboardState) {
                is UiState.Loading -> LoadingStateBox("Calculating standings...")
                is UiState.Error -> ErrorBannerCard(message = leaderboardState.message)
                is UiState.Success -> {
                    val entries = leaderboardState.data
                    if (entries.isEmpty()) {
                        EmptyStateCard(
                            icon = Icons.Rounded.Leaderboard,
                            title = "Leaderboard Not Published Yet",
                            subtitle = "Verified kills, placements, and rankings will appear here once organizers publish match results.",
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp),
                        ) {
                            if (entries.size >= 1) {
                                item {
                                    SectionHeader(title = "Top Arena Performers")
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        entries.take(3).forEach { top ->
                                            PodiumTile(
                                                entry = top,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                Spacer(modifier = Modifier.height(6.dp))
                                SectionHeader(title = "Full Standings")
                            }
                            items(entries, key = { "rank_${it.rank}_${it.freeFireUid}_${it.playerName}" }) { row ->
                                LeaderboardRowCard(entry = row)
                            }
                        }
                    }
                }
            }
        } else {
            val tournaments = (tournamentsState as? UiState.Success)?.data.orEmpty()
            val completedTours = tournaments.filter {
                it.parsedStatus == TournamentStatus.COMPLETED || !it.winnerTeam.isNullOrBlank()
            }
            val matchResults = (matchResultsState as? UiState.Success)?.data.orEmpty()

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                // Player Statistics Overview
                if (profile != null) {
                    item {
                        SectionHeader(title = "Your Career Statistics")
                        Spacer(modifier = Modifier.height(8.dp))
                        EsportsCard(borderColor = CrimsonPrimary.copy(alpha = 0.5f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                StatNumberColumn(label = "MATCHES", value = profile.totalMatches.toString())
                                StatNumberColumn(label = "KILLS", value = profile.totalKills.toString())
                                StatNumberColumn(label = "BOOYAHS", value = profile.totalWins.toString())
                            }
                            if (profile.badges.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    profile.badges.forEach { badge ->
                                        AchievementBadgeChip(badge = badge)
                                    }
                                }
                            }
                        }
                    }
                }

                // Completed Tournament Champions
                item {
                    SectionHeader(title = "Previous Tournament Results")
                }
                if (completedTours.isEmpty() && matchResults.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.EmojiEvents,
                            title = "No Completed Tournaments Yet",
                            subtitle = "Previous tournament winners, Booyah champions, and verified match logs will appear here.",
                        )
                    }
                } else {
                    items(completedTours, key = { "hist_tour_${it.id}" }) { tour ->
                        EsportsCard(borderColor = ChampionGold.copy(alpha = 0.45f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ModeBadge(mode = tour.parsedMode)
                                Text(
                                    text = "${tour.matchDate} • ${tour.mapName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSteel,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = tour.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = ChampionGold,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = if (!tour.winnerTeam.isNullOrBlank()) {
                                        "Champion: ${tour.winnerTeam}"
                                    } else {
                                        "Completed • Check match logs below"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChampionGold,
                                )
                            }
                        }
                    }

                    if (matchResults.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            SectionHeader(title = "Official Match History")
                        }
                        items(matchResults, key = { "hist_res_${it.id}" }) { result ->
                            MatchHistoryCard(result = result)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PodiumTile(
    entry: LeaderboardAggregate,
    modifier: Modifier = Modifier,
) {
    val rankColor = when (entry.rank) {
        1 -> ChampionGold
        2 -> SilverRank
        else -> BronzeRank
    }
    EsportsCard(
        modifier = modifier,
        borderColor = rankColor.copy(alpha = 0.65f),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(rankColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "#${entry.rank}",
                    style = MaterialTheme.typography.labelLarge,
                    color = rankColor,
                )
            }
            Text(
                text = entry.playerName,
                style = MaterialTheme.typography.titleSmall,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${entry.totalPoints} PTS",
                style = MaterialTheme.typography.labelLarge,
                color = rankColor,
            )
            Text(
                text = "${entry.totalKills} Kills",
                style = MaterialTheme.typography.labelSmall,
                color = MutedSteel,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeaderboardRowCard(entry: LeaderboardAggregate) {
    val rankColor: Color = when (entry.rank) {
        1 -> ChampionGold
        2 -> SilverRank
        3 -> BronzeRank
        else -> EmberHighlight
    }
    EsportsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(HighSurface),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "#${entry.rank}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = rankColor,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.playerName,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "UID: ${entry.freeFireUid} • ${entry.teamName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSteel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.totalPoints} PTS",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = rankColor,
                )
                Text(
                    text = "${entry.totalKills} Kills • #${entry.bestPlacement} Best",
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverText,
                )
            }
        }
        if (entry.badges.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                entry.badges.forEach { badge ->
                    AchievementBadgeChip(badge = badge)
                }
            }
        }
    }
}

@Composable
private fun MatchHistoryCard(result: MatchResult) {
    EsportsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.tournamentTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                )
                Text(
                    text = "${result.playerName} (${result.teamName}) • UID ${result.freeFireUid}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSteel,
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (result.placement == 1L) ChampionGold.copy(alpha = 0.16f) else CrimsonContainer,
            ) {
                Text(
                    text = if (result.placement == 1L) "BOOYAH #1" else "RANK #${result.placement}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (result.placement == 1L) ChampionGold else PureWhite,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${result.kills} Kills • ${result.totalPoints} Total Pts",
                style = MaterialTheme.typography.labelMedium,
                color = SilverText,
            )
            Text(
                text = result.matchDate,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSteel,
            )
        }
        if (!result.badge.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            AchievementBadgeChip(badge = result.badge)
        }
    }
}

@Composable
fun AchievementBadgeChip(badge: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = PitchBlack,
        border = BorderStroke(1.dp, ChampionGold.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MilitaryTech,
                contentDescription = null,
                tint = ChampionGold,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = ChampionGold,
            )
        }
    }
}

@Composable
fun StatNumberColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = PureWhite,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedSteel,
        )
    }
}
