package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BannerPreset
import com.example.data.model.GameMode
import com.example.data.model.RegistrationStatus
import com.example.data.model.TournamentStatus
import com.example.ui.theme.ApprovedContainer
import com.example.ui.theme.ApprovedGreen
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDeep
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.EmberHighlight
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HighSurface
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingContainer
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RejectedContainer
import com.example.ui.theme.RejectedRed
import com.example.ui.theme.SilverText

@Composable
fun LastChanceLogoMark(
    modifier: Modifier = Modifier,
    logoSize: Dp = 44.dp,
    showSubLabel: Boolean = true,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(logoSize)
                .clip(RoundedCornerShape(12.dp))
                .background(PitchBlack)
                .border(1.5.dp, CrimsonPrimary.copy(alpha = 0.85f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_last_chance_logo),
                contentDescription = "LAST CHANCE logo emblem",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(3.dp)
                    .clip(RoundedCornerShape(9.dp)),
            )
        }
        Column {
            Text(
                text = "LAST CHANCE",
                style = MaterialTheme.typography.titleLarge.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = PureWhite,
                maxLines = 1,
            )
            if (showSubLabel) {
                Text(
                    text = "INDIA ESPORTS",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.8.sp),
                    color = CrimsonPrimary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun EsportsCard(
    modifier: Modifier = Modifier,
    borderColor: Color = HairlineBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val baseModifier = modifier
        .fillMaxWidth()
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(ElevatedCard, CarbonSurface),
            ),
        )
        .border(1.dp, borderColor, shape)
    val finalModifier = if (onClick != null) {
        baseModifier.clickable(onClick = onClick)
    } else {
        baseModifier
    }
    Column(
        modifier = finalModifier.padding(16.dp),
        content = content,
    )
}

@Composable
fun TournamentBannerArtwork(
    bannerPreset: BannerPreset,
    gameMode: GameMode,
    status: TournamentStatus,
    mapName: String,
    modifier: Modifier = Modifier,
    height: Dp = 140.dp,
) {
    val (accentStart, accentEnd) = when (bannerPreset) {
        BannerPreset.CRIMSON_INFERNO -> CrimsonPrimary to Color(0xFF47080F)
        BannerPreset.BERMUDA_OPS -> Color(0xFFD92332) to Color(0xFF1F1624)
        BannerPreset.PURGATORY_DROP -> Color(0xFFE54D19) to Color(0xFF28100A)
        BannerPreset.KALAHARI_SIEGE -> Color(0xFFC98A2B) to Color(0xFF251A09)
        BannerPreset.CLASH_ARENA -> Color(0xFFE5195E) to Color(0xFF1B0C20)
    }
    val infiniteTransition = rememberInfiniteTransition(label = "banner_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "live_dot_alpha",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(accentEnd, ObsidianBlack, accentStart.copy(alpha = 0.42f)),
                ),
            )
            .border(1.dp, accentStart.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Diagonal tactical grid lines
            val step = 36f
            var x = -h
            while (x < w + h) {
                drawLine(
                    color = PureWhite.copy(alpha = 0.045f),
                    start = Offset(x, 0f),
                    end = Offset(x + h, h),
                    strokeWidth = 1.5f,
                )
                x += step
            }
            // Radar crosshair ring on right
            val center = Offset(w * 0.84f, h * 0.48f)
            drawCircle(
                color = accentStart.copy(alpha = 0.25f),
                radius = h * 0.46f,
                center = center,
                style = Stroke(width = 2.5f),
            )
            drawCircle(
                color = PureWhite.copy(alpha = 0.14f),
                radius = h * 0.28f,
                center = center,
                style = Stroke(width = 1.5f),
            )
            drawLine(
                color = accentStart.copy(alpha = 0.7f),
                start = Offset(0f, h - 2f),
                end = Offset(w, h - 2f),
                strokeWidth = 3f,
                cap = StrokeCap.Round,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ModeBadge(mode = gameMode)
                    StatusPill(
                        text = if (status == TournamentStatus.ACTIVE) "LIVE NOW" else status.label.uppercase(),
                        containerColor = when (status) {
                            TournamentStatus.ACTIVE -> CrimsonPrimary.copy(alpha = 0.9f)
                            TournamentStatus.UPCOMING -> HighSurface
                            TournamentStatus.COMPLETED -> ApprovedContainer
                        },
                        contentColor = when (status) {
                            TournamentStatus.ACTIVE -> PureWhite
                            TournamentStatus.UPCOMING -> SilverText
                            TournamentStatus.COMPLETED -> ApprovedGreen
                        },
                        dotColor = if (status == TournamentStatus.ACTIVE) PureWhite.copy(alpha = pulseAlpha) else null,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PitchBlack.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, HairlineBorder),
                ) {
                    Text(
                        text = "FREE ENTRY",
                        style = MaterialTheme.typography.labelSmall,
                        color = ApprovedGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = bannerPreset.title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmberHighlight,
                    )
                    Text(
                        text = "MAP: ${mapName.uppercase()}",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.ic_last_chance_logo),
                    contentDescription = null,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(1.dp, PureWhite.copy(alpha = 0.25f), CircleShape),
                )
            }
        }
    }
}

@Composable
fun ModeBadge(mode: GameMode, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = CrimsonContainer,
        border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.6f)),
    ) {
        Text(
            text = mode.wireValue,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = PureWhite,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = containerColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun RegistrationStatusBadge(status: RegistrationStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        RegistrationStatus.APPROVED -> ApprovedContainer to ApprovedGreen
        RegistrationStatus.PENDING -> PendingContainer to PendingAmber
        RegistrationStatus.REJECTED -> RejectedContainer to RejectedRed
    }
    StatusPill(
        text = status.label.uppercase(),
        containerColor = bg,
        contentColor = fg,
        dotColor = fg,
        modifier = modifier,
    )
}

@Composable
fun NonCashRewardChip(rewardLabel: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ChampionGold.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, ChampionGold.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.MilitaryTech,
                contentDescription = null,
                tint = ChampionGold,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = rewardLabel,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = ChampionGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SlotsProgressBar(
    availableSlots: Long,
    maxSlots: Long,
    modifier: Modifier = Modifier,
) {
    val safeMax = maxSlots.coerceAtLeast(1L)
    val filled = (safeMax - availableSlots).coerceIn(0L, safeMax)
    val progress = filled.toFloat() / safeMax.toFloat()
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "$filled / $safeMax Registered",
                style = MaterialTheme.typography.bodySmall,
                color = MutedSteel,
            )
            Text(
                text = if (availableSlots <= 0L) "SLOTS FULL" else "$availableSlots Slots Left",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (availableSlots <= 0L) RejectedRed else ApprovedGreen,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = if (availableSlots <= 0L) RejectedRed else CrimsonPrimary,
            trackColor = HighSurface,
        )
    }
}

@Composable
fun LoadingStateBox(
    message: String = "Syncing arena data...",
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(
                color = CrimsonPrimary,
                trackColor = HighSurface,
                strokeWidth = 3.dp,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSteel,
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.SportsEsports,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    EsportsCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(CrimsonContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmberHighlight,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = PureWhite,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSteel,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ErrorBannerCard(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    EsportsCard(
        modifier = modifier,
        borderColor = RejectedRed.copy(alpha = 0.6f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Error",
                tint = RejectedRed,
                modifier = Modifier.size(28.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Connection Issue",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSteel,
                )
            }
            if (onRetry != null) {
                OutlinedButton(
                    onClick = onRetry,
                    border = BorderStroke(1.dp, CrimsonPrimary),
                    modifier = Modifier.testTag("retry_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Retry",
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Retry", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(CrimsonPrimary),
            )
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                ),
                color = PureWhite,
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = EmberHighlight,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}
