package com.padyak.feature.grouprides.list

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme
import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.Pace

@Composable
fun GroupRidesRoute(
    onOpenRide: (String) -> Unit,
    onCreateRide: () -> Unit,
    viewModel: GroupRidesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is GroupRidesEffect.OpenRide -> onOpenRide(effect.rideId)
                GroupRidesEffect.OpenCreateRide -> onCreateRide()
            }
        }
    }

    GroupRidesScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun GroupRidesScreen(
    state: GroupRidesState,
    onIntent: (GroupRidesIntent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Group rides", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Upcoming rides",
                        style = MaterialTheme.typography.bodySmall,
                        color = PadyakColors.TextSecondary,
                    )
                }
                Button(
                    onClick = { onIntent(GroupRidesIntent.CreateClicked) },
                    colors = ButtonDefaults.buttonColors(containerColor = PadyakColors.Ink),
                ) {
                    Text("+ Create")
                }
            }
        }

        item {
            PaceFilters(
                selected = state.selectedPace,
                onSelected = { onIntent(GroupRidesIntent.PaceSelected(it)) },
            )
        }

        if (state.rides.isEmpty()) {
            item {
                Text(
                    "No group rides yet. Tap \"+ Create\" to start one!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PadyakColors.TextSecondary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                )
            }
        }

        items(state.rides, key = { it.id }) { ride ->
            GroupRideCard(ride = ride, onClick = { onIntent(GroupRidesIntent.RideClicked(ride.id)) })
        }
    }
}

@Composable
private fun PaceFilters(selected: Pace?, onSelected: (Pace?) -> Unit) {
    // null means "All"
    val options: List<Pace?> = listOf(null) + Pace.entries

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(options) { pace ->
            FilterChip(
                selected = pace == selected,
                onClick = { onSelected(pace) },
                label = { Text(pace?.label ?: "All") },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = PadyakColors.Surface,
                    selectedContainerColor = PadyakColors.Ink,
                    selectedLabelColor = Color.White,
                ),
            )
        }
    }
}

@Composable
private fun GroupRideCard(ride: GroupRide, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        color = PadyakColors.Surface,
        border = BorderStroke(1.dp, PadyakColors.Border),
    ) {
        Row(modifier = Modifier.padding(14.dp)) {
            // Date badge
            Column(
                modifier = Modifier
                    .width(56.dp)
                    .background(PadyakColors.MintTint, RoundedCornerShape(12.dp))
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(ride.dayLabel, style = MaterialTheme.typography.labelSmall, color = PadyakColors.EmeraldDeep)
                Text(
                    ride.timeLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = PadyakColors.EmeraldDeep,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(ride.title, style = MaterialTheme.typography.titleSmall)
                Text(ride.hostName, style = MaterialTheme.typography.labelSmall, color = PadyakColors.TextSecondary)
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Tag("${ride.distanceKm} km")
                    Tag(ride.pace.label)
                    Tag(
                        text = "${ride.joinedCount} joined",
                        background = PadyakColors.ForestTint,
                        textColor = PadyakColors.Forest,
                    )
                }
            }
        }
    }
}

@Composable
private fun Tag(
    text: String,
    background: Color = PadyakColors.Chip,
    textColor: Color = PadyakColors.Ink,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = textColor,
        modifier = Modifier
            .background(background, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
private fun GroupRidesScreenPreview() {
    PadyakTheme {
        GroupRidesScreen(
            state = GroupRidesState(
                rides = listOf(
                    GroupRide(
                        id = "1", title = "Dagupan → Bolinao coastal", hostName = "Dagupan Pedal Crew",
                        dayLabel = "SAT", timeLabel = "5:30", dateLabel = "", distanceKm = 68,
                        pace = Pace.MODERATE, paceRange = "", climbMeters = 310, joinedCount = 12,
                        isJoinedByMe = false, isNoDrop = true, stops = emptyList(), route = emptyList(),
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}
