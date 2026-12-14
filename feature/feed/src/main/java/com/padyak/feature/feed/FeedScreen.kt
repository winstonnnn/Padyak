package com.padyak.feature.feed

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.padyak.core.common.format.Formatters
import com.padyak.core.designsystem.component.PadyakAvatar
import com.padyak.core.designsystem.component.RouteMap
import com.padyak.core.designsystem.component.StatBlock
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme
import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.Pace
import com.padyak.core.domain.model.RidePost
import com.padyak.core.domain.model.RideStats
import com.padyak.core.domain.model.RoutePoint

/** Connects the ViewModel to the screen. Navigation is passed in as lambdas. */
@Composable
fun FeedRoute(
    onOpenGroupRide: (String) -> Unit,
    viewModel: FeedViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is FeedEffect.OpenGroupRide -> onOpenGroupRide(effect.rideId)
            }
        }
    }

    FeedScreen(state = state, onIntent = viewModel::onIntent)
}

/** Stateless screen: draws [state] and reports user actions through [onIntent]. */
@Composable
fun FeedScreen(
    state: FeedState,
    onIntent: (FeedIntent) -> Unit,
) {
    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { FeedHeader() }

        state.upcomingRide?.let { ride ->
            item {
                UpcomingRideCard(
                    ride = ride,
                    onClick = { onIntent(FeedIntent.UpcomingRideClicked(ride.id)) },
                )
            }
        }

        if (state.posts.isEmpty()) {
            item {
                Text(
                    text = "No rides yet. Record a ride and post it to start the feed!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PadyakColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                )
            }
        }

        items(state.posts, key = { it.id }) { post ->
            RidePostCard(
                post = post,
                onRideOnClick = { onIntent(FeedIntent.RideOnClicked(post.id)) },
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun FeedHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = buildAnnotatedString {
                append("padyak")
                withStyle(SpanStyle(color = PadyakColors.Emerald)) { append(".") }
            },
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.weight(1f),
        )
        OutlinedIconButton(
            onClick = { /* Notifications: coming after v1 */ },
            border = BorderStroke(1.dp, PadyakColors.Border),
        ) {
            Icon(Icons.Outlined.Notifications, contentDescription = "Notifications")
        }
    }
}

@Composable
private fun UpcomingRideCard(ride: GroupRide, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        color = PadyakColors.Ink,
        onClick = onClick,
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = ride.dateLabel,
                style = MaterialTheme.typography.labelMedium,
                color = PadyakColors.Mint,
            )
            Text(
                text = ride.title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.padding(top = 6.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${ride.distanceKm} km · ${ride.pace.label} pace · ${ride.joinedCount} joined",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFC9CFC9),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = PadyakColors.Emerald),
                ) {
                    Text(if (ride.isJoinedByMe) "Joined" else "Join")
                }
            }
        }
    }
}

@Composable
private fun RidePostCard(post: RidePost, onRideOnClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        color = PadyakColors.Surface,
        border = BorderStroke(1.dp, PadyakColors.Border),
    ) {
        Column {
            // Author
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PadyakAvatar(initials = post.authorInitials)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                    Text(
                        post.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = PadyakColors.TextSecondary,
                    )
                }
            }

            Text(
                text = post.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            post.stats?.let { stats ->
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatBlock("Distance", "${Formatters.oneDecimal(stats.distanceKm)} km", Modifier.weight(1f))
                    StatBlock("Time", Formatters.shortDuration(stats.movingTimeSeconds), Modifier.weight(1f))
                    StatBlock("Avg speed", "${Formatters.oneDecimal(stats.averageSpeedKmh)} km/h", Modifier.weight(1f))
                }
            }

            if (post.route.isNotEmpty()) {
                RouteMap(
                    points = post.route.map { Offset(it.x, it.y) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp),
                )
            }

            // Actions
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionPill(
                    text = "Ride on · ${post.rideOnCount}",
                    background = if (post.isRideOnByMe) PadyakColors.Emerald else PadyakColors.MintTint,
                    textColor = if (post.isRideOnByMe) Color.White else PadyakColors.EmeraldDeep,
                    onClick = onRideOnClick,
                    modifier = Modifier.weight(1f),
                )
                ActionPill(
                    text = "Comment · ${post.commentCount}",
                    background = PadyakColors.Chip,
                    textColor = PadyakColors.Ink,
                    onClick = { /* Comments: coming after v1 */ },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ActionPill(
    text: String,
    background: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(44.dp)
            .background(background, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = textColor)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
private fun FeedScreenPreview() {
    PadyakTheme {
        FeedScreen(
            state = FeedState(
                isLoading = false,
                upcomingRide = GroupRide(
                    id = "1", title = "Dagupan → Bolinao coastal", hostName = "Dagupan Pedal Crew",
                    dayLabel = "SAT", timeLabel = "5:30", dateLabel = "THIS SATURDAY · 5:30 AM",
                    distanceKm = 68, pace = Pace.MODERATE, paceRange = "22–26 km/h", climbMeters = 310,
                    joinedCount = 12, isJoinedByMe = false, isNoDrop = true, stops = emptyList(), route = emptyList(),
                ),
                posts = listOf(
                    RidePost(
                        id = "p1", authorName = "Jao Reyes", authorInitials = "JR",
                        subtitle = "Dagupan Pedal Crew · 2h ago", title = "Sunrise loop sa Lingayen Gulf",
                        stats = RideStats(42.6, 6480, 23.7, 41.2, 286),
                        route = listOf(RoutePoint(0.1f, 0.8f), RoutePoint(0.5f, 0.5f), RoutePoint(0.9f, 0.2f)),
                        rideOnCount = 38, commentCount = 6, isRideOnByMe = false,
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}
