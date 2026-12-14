package com.padyak.feature.grouprides.detail

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.padyak.core.designsystem.component.PadyakAvatar
import com.padyak.core.designsystem.component.PrimaryButton
import com.padyak.core.designsystem.component.RouteMap
import com.padyak.core.designsystem.component.SecondaryButton
import com.padyak.core.designsystem.component.StatCard
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme
import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.Pace
import com.padyak.core.domain.model.RideStop
import com.padyak.core.domain.model.RoutePoint
import com.padyak.core.domain.model.StopType

@Composable
fun GroupRideDetailRoute(
    onBack: () -> Unit,
    viewModel: GroupRideDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                GroupRideDetailEffect.GoBack -> onBack()
                is GroupRideDetailEffect.ShareText -> {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, effect.text)
                    }
                    context.startActivity(Intent.createChooser(send, "Share ride"))
                }
            }
        }
    }

    GroupRideDetailScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun GroupRideDetailScreen(
    state: GroupRideDetailState,
    onIntent: (GroupRideDetailIntent) -> Unit,
) {
    val ride = state.ride
    if (ride == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (state.isLoading) CircularProgressIndicator() else Text("Ride not found")
        }
        return
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Box {
                RouteMap(
                    points = ride.route.map { Offset(it.x, it.y) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                )
                FilledIconButton(
                    onClick = { onIntent(GroupRideDetailIntent.BackClicked) },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.White,
                        contentColor = PadyakColors.Ink,
                    ),
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(16.dp),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column {
                    Text(ride.dateLabel, style = MaterialTheme.typography.labelMedium, color = PadyakColors.EmeraldDeep)
                    Text(ride.title, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Hosted by ${ride.hostName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PadyakColors.TextSecondary,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("Distance", "${ride.distanceKm} km", Modifier.weight(1f))
                    StatCard("Pace", ride.paceRange, Modifier.weight(1f))
                    StatCard("Climb", if (ride.climbMeters > 0) "${ride.climbMeters} m" else "—", Modifier.weight(1f))
                }

                StopsCard(stops = ride.stops)

                if (ride.isNoDrop) NoDropBanner()

                RidersRow(joinedCount = ride.joinedCount)
            }
        }

        BottomBar(
            isJoined = ride.isJoinedByMe,
            onJoin = { onIntent(GroupRideDetailIntent.JoinClicked) },
            onShare = { onIntent(GroupRideDetailIntent.ShareClicked) },
        )
    }
}

@Composable
private fun StopsCard(stops: List<RideStop>) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PadyakColors.Surface,
        border = BorderStroke(1.dp, PadyakColors.Border),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            stops.forEach { stop ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val dotColor = if (stop.type == StopType.MEET_UP) PadyakColors.Forest else PadyakColors.Ink
                    Box(Modifier.size(10.dp).background(dotColor, CircleShape))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("${stop.type.label}: ") }
                            append(stop.description)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun NoDropBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PadyakColors.ForestTint, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Shield, contentDescription = null, tint = PadyakColors.Forest, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("No-drop ride. ") }
                append("Live group tracking on for everyone.")
            },
            style = MaterialTheme.typography.bodySmall,
            color = PadyakColors.Forest,
        )
    }
}

@Composable
private fun RidersRow(joinedCount: Int) {
    if (joinedCount == 0) {
        Text(
            "No one has joined yet. Be the first!",
            style = MaterialTheme.typography.bodySmall,
            color = PadyakColors.TextSecondary,
        )
        return
    }

    // We don't load rider names yet, so show plain circles for up to 3 riders.
    val shown = joinedCount.coerceAtMost(3)
    val extra = joinedCount - shown
    val colors = listOf(PadyakColors.Forest, PadyakColors.Emerald, PadyakColors.Ink)

    Row(verticalAlignment = Alignment.CenterVertically) {
        // Negative spacing makes the avatars overlap a little
        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
            repeat(shown) { index ->
                PadyakAvatar(initials = "", size = 32.dp, background = colors[index], borderColor = PadyakColors.Background)
            }
            if (extra > 0) {
                PadyakAvatar(
                    initials = "+$extra",
                    size = 32.dp,
                    background = PadyakColors.Border,
                    textColor = PadyakColors.Ink,
                    borderColor = PadyakColors.Background,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "$joinedCount ${if (joinedCount == 1) "rider" else "riders"} going",
            style = MaterialTheme.typography.bodySmall,
            color = PadyakColors.TextSecondary,
        )
    }
}

@Composable
private fun BottomBar(isJoined: Boolean, onJoin: () -> Unit, onShare: () -> Unit) {
    Column {
        HorizontalDivider(color = PadyakColors.Border)
        Row(
            modifier = Modifier
                .background(PadyakColors.Surface)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedIconButton(
                onClick = onShare,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PadyakColors.BorderStrong),
                modifier = Modifier.size(56.dp),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = "Share ride")
            }
            if (isJoined) {
                SecondaryButton(
                    text = "You're in · tap to leave",
                    onClick = onJoin,
                    modifier = Modifier.weight(1f),
                    borderColor = PadyakColors.Forest,
                    contentColor = PadyakColors.Forest,
                    containerColor = PadyakColors.ForestTint,
                )
            } else {
                PrimaryButton(text = "Join ride", onClick = onJoin, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
private fun GroupRideDetailPreview() {
    PadyakTheme {
        GroupRideDetailScreen(
            state = GroupRideDetailState(
                isLoading = false,
                ride = GroupRide(
                    id = "1", title = "Dagupan → Bolinao coastal", hostName = "Dagupan Pedal Crew",
                    dayLabel = "SAT", timeLabel = "5:30", dateLabel = "SAT, DEC 5 · 5:30 AM",
                    distanceKm = 68, pace = Pace.MODERATE, paceRange = "22–26 km/h", climbMeters = 310,
                    joinedCount = 12, isJoinedByMe = false, isNoDrop = true,
                    stops = listOf(
                        RideStop(StopType.MEET_UP, "Dagupan City Plaza, 5:15 AM"),
                        RideStop(StopType.FINISH, "Bolinao Lighthouse"),
                    ),
                    route = listOf(RoutePoint(0.9f, 0.8f), RoutePoint(0.5f, 0.6f), RoutePoint(0.1f, 0.3f)),
                ),
            ),
            onIntent = {},
        )
    }
}
