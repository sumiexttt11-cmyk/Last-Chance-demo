package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Announcement
import com.example.data.model.Registration
import com.example.data.model.Tournament
import com.example.data.model.TournamentStatus
import com.example.data.model.UserProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.EsportsCard
import com.example.ui.components.LastChanceLogoMark
import com.example.ui.components.LoadingStateBox
import com.example.ui.components.NonCashRewardChip
import com.example.ui.components.RegistrationStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SlotsProgressBar
import com.example.ui.components.TournamentBannerArtwork
import com.example.ui.state.UiState
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmberHighlight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverText

@Composable
fun HomeDashboardScreen(
    profile: UserProfile?,
    tournamentsState: UiState<List<Tournament>>,
    registrationsState: UiState<List<Registration>>,
    announcementsState: UiState<List<Announcement>>,
    unreadNotifications: Int,
    onOpenNotifications: () -> Unit,
    onOpenTournaments: () -> Unit,
    onOpenMyTournaments: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenWinnersHistory: () -> Unit,
    onSelectTournament: (Tournament) -> Unit,
) {
    val tournaments = (tournamentsState as? UiState.Success)?.data.orEmpty()
    val registrationsByTournament = (registrationsState as? UiState.Success)?.data
        ?.associateBy { it.tournamentId }
        .orEmpty()
    val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()

    val featured = tournaments.filter { it.featured && it.parsedStatus != TournamentStatus.COMPLETED }
        .ifEmpty { tournaments.filter { it.parsedStatus != TournamentStatus.COMPLETED }.take(3) }
    val activeTournaments = tournaments.filter { it.parsedStatus == TournamentStatus.ACTIVE }
    val upcomingTournaments = tournaments.filter { it.parsedStatus == TournamentStatus.UPCOMING }
    val recentWinners = tournaments.filter { !it.winnerTeam.isNullOrBlank() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Top Brand Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LastChanceLogoMark(logoSize = 42.dp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (profile != null && profile.inGameName.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CarbonSurface,
                            border = BorderStroke(1.dp, HairlineBorder),
                        ) {
                            Text(
                                text = profile.inGameName,
                                style = MaterialTheme.typography.labelMedium,
                                color = SilverText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("notifications_bell_button"),
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifications > 0) {
                                    Badge(containerColor = CrimsonPrimary, contentColor = PureWhite) {
                                        Text(
                                            text = if (unreadNotifications > 9) "9+" else unreadNotifications.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = PureWhite,
                            )
                        }
                    }
                }
            }
        }

        // Quick Navigation Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickNavTile(
                    icon = Icons.Rounded.SportsEsports,
                    label = "Tournaments",
                    onClick = onOpenTournaments,
                    modifier = Modifier.weight(1f).testTag("quick_nav_tournaments"),
                )
                QuickNavTile(
                    icon = Icons.Rounded.ConfirmationNumber,
                    label = "My Matches",
                    onClick = onOpenMyTournaments,
                    modifier = Modifier.weight(1f).testTag("quick_nav_my_matches"),
                )
                QuickNavTile(
                    icon = Icons.Rounded.Leaderboard,
                    label = "Rankings",
                    onClick = onOpenLeaderboard,
                    modifier = Modifier.weight(1f).testTag("quick_nav_leaderboard"),
                )
                QuickNavTile(
                    icon = Icons.Rounded.EmojiEvents,
                    label = "Winners",
                    onClick = onOpenWinnersHistory,
                    modifier = Modifier.weight(1f).testTag("quick_nav_winners"),
                )
            }
        }

        // Tournament Announcements
        if (announcementsState is UiState.Success && announcements.isNotEmpty()) {
            item {
                SectionHeader(title = "Tournament Announcements")
            }
            items(announcements.take(3), key = { "ann_${it.id}" }) { ann ->
                EsportsCard(
                    borderColor = if (ann.pinned) CrimsonPrimary.copy(alpha = 0.65f) else HairlineBorder,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(CrimsonContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = EmberHighlight,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ann.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                            )
                            Text(
                                text = ann.parsedCategory.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmberHighlight,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = ann.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverText,
                    )
                }
            }
        }

        // Loading / Error States for Tournaments
        when (tournamentsState) {
            is UiState.Loading -> {
                item { LoadingStateBox("Loading featured tournaments...") }
            }
            is UiState.Error -> {
                item { ErrorBannerCard(message = tournamentsState.message) }
            }
            is UiState.Success -> {
                if (tournaments.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No Tournaments Scheduled Yet",
                            subtitle = "New Solo, Duo, and Squad community Free Fire cups will appear here as soon as organizers publish them.",
                            actionLabel = "Browse Tournaments",
                            onAction = onOpenTournaments,
                        )
                    }
                } else {
                    // Featured Carousel
                    if (featured.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Featured Tournaments",
                                actionLabel = "View All",
                                onActionClick = onOpenTournaments,
                            )
                        }
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(featured, key = { "feat_${it.id}" }) { tournament ->
                                    FeaturedTournamentCard(
                                        tournament = tournament,
                                        registration = registrationsByTournament[tournament.id],
                                        onClick = { onSelectTournament(tournament) },
                                    )
                                }
                            }
                        }
                    }

                    // Active Tournaments
                    if (activeTournaments.isNotEmpty()) {
                        item {
                            SectionHeader(title = "Active Tournaments")
                        }
                        items(activeTournaments, key = { "active_${it.id}" }) { tournament ->
                            CompactTournamentRowCard(
                                tournament = tournament,
                                registration = registrationsByTournament[tournament.id],
                                onClick = { onSelectTournament(tournament) },
                            )
                        }
                    }

                    // Upcoming Matches
                    if (upcomingTournaments.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Upcoming Matches",
                                actionLabel = "See All",
                                onActionClick = onOpenTournaments,
                            )
                        }
                        items(upcomingTournaments.take(5), key = { "upcoming_${it.id}" }) { tournament ->
                            CompactTournamentRowCard(
                                tournament = tournament,
                                registration = registrationsByTournament[tournament.id],
                                onClick = { onSelectTournament(tournament) },
                            )
                        }
                    }

                    // Recent Winners
                    if (recentWinners.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Recent Winners",
                                actionLabel = "History",
                                onActionClick = onOpenWinnersHistory,
                            )
                        }
                        items(recentWinners.take(3), key = { "win_${it.id}" }) { tournament ->
                            EsportsCard(
                                borderColor = ChampionGold.copy(alpha = 0.5f),
                                onClick = onOpenWinnersHistory,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(ChampionGold.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.WorkspacePremium,
                                            contentDescription = null,
                                            tint = ChampionGold,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tournament.winnerTeam.orEmpty(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ChampionGold,
                                        )
                                        Text(
                                            text = "${tournament.title} • ${tournament.parsedMode.label}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SilverText,
                                        )
                                    }
                                    Text(
                                        text = tournament.matchDate,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSteel,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickNavTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = CarbonSurface,
        border = BorderStroke(1.dp, HairlineBorder),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = EmberHighlight,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FeaturedTournamentCard(
    tournament: Tournament,
    registration: Registration?,
    onClick: () -> Unit,
) {
    EsportsCard(
        modifier = Modifier
            .width(304.dp)
            .testTag("featured_tournament_${tournament.id}"),
        borderColor = CrimsonPrimary.copy(alpha = 0.5f),
        onClick = onClick,
    ) {
        TournamentBannerArtwork(
            bannerPreset = tournament.parsedBanner,
            gameMode = tournament.parsedMode,
            status = tournament.parsedStatus,
            mapName = tournament.mapName,
            height = 122.dp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = tournament.title,
            style = MaterialTheme.typography.titleLarge,
            color = PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (tournament.subtitle.isNotBlank()) {
            Text(
                text = tournament.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSteel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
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
                text = "${tournament.matchDate} • ${tournament.matchTime}",
                style = MaterialTheme.typography.labelMedium,
                color = SilverText,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        SlotsProgressBar(
            availableSlots = tournament.availableSlots,
            maxSlots = tournament.maxSlots,
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (registration != null) {
            RegistrationStatusBadge(status = registration.parsedStatus)
        } else {
            NonCashRewardChip(rewardLabel = tournament.rewardLabel)
        }
    }
}

@Composable
fun CompactTournamentRowCard(
    tournament: Tournament,
    registration: Registration?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EsportsCard(
        modifier = modifier.testTag("tournament_card_${tournament.id}"),
        onClick = onClick,
    ) {
        TournamentBannerArtwork(
            bannerPreset = tournament.parsedBanner,
            gameMode = tournament.parsedMode,
            status = tournament.parsedStatus,
            mapName = tournament.mapName,
            height = 110.dp,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = tournament.title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (registration != null) {
                Spacer(modifier = Modifier.width(8.dp))
                RegistrationStatusBadge(status = registration.parsedStatus)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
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
                text = "${tournament.matchDate} at ${tournament.matchTime}",
                style = MaterialTheme.typography.labelMedium,
                color = SilverText,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        SlotsProgressBar(
            availableSlots = tournament.availableSlots,
            maxSlots = tournament.maxSlots,
        )
        Spacer(modifier = Modifier.height(10.dp))
        NonCashRewardChip(rewardLabel = tournament.rewardLabel)
    }
}
