package com.padyak.feature.record.summary

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.padyak.core.common.format.Formatters
import com.padyak.core.designsystem.component.PrimaryButton
import com.padyak.core.designsystem.component.RouteMap
import com.padyak.core.designsystem.component.StatCard
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme
import com.padyak.core.domain.model.FinishedRide
import com.padyak.core.domain.model.PostVisibility
import com.padyak.core.domain.model.RideStats
import com.padyak.core.domain.model.RoutePoint
import com.padyak.feature.record.map.RideMap

@Composable
fun SummaryRoute(
    onRideSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: SummaryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SummaryEffect.RideSaved -> onRideSaved()
                SummaryEffect.GoBack -> onBack()
                is SummaryEffect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    SummaryScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun SummaryScreen(
    state: SummaryState,
    onIntent: (SummaryIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onIntent(SummaryIntent.BackClicked) }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
            }
            Text("Ride saved", style = MaterialTheme.typography.titleLarge)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            val ride = state.ride
            if (ride != null) {
                if (ride.path.size >= 2) {
                    // Real map of where you rode
                    RideMap(
                        path = ride.path,
                        followRider = false,
                        interactive = false, // this screen scrolls
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                } else {
                    RouteMap(
                        points = ride.route.map { Offset(it.x, it.y) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                }
                StatsGrid(ride)
            }

            OutlinedTextField(
                value = state.title,
                onValueChange = { onIntent(SummaryIntent.TitleChanged(it)) },
                label = { Text("Ride title") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PadyakColors.Surface,
                    unfocusedContainerColor = PadyakColors.Surface,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { onIntent(SummaryIntent.AddPhotosClicked) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PadyakColors.BorderStrong),
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Text("+ Add photos", color = PadyakColors.Ink)
                }
                VisibilityPicker(
                    selected = state.visibility,
                    onSelected = { onIntent(SummaryIntent.VisibilityChanged(it)) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PrimaryButton(
                text = if (state.isSaving) "Posting..." else "Post to feed",
                onClick = { onIntent(SummaryIntent.PostClicked) },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(
                onClick = { onIntent(SummaryIntent.SavePrivatelyClicked) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Save privately", color = PadyakColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun StatsGrid(ride: FinishedRide) {
    val stats = ride.stats
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Distance", "${Formatters.oneDecimal(stats.distanceKm)} km", Modifier.weight(1f))
            StatCard("Moving", Formatters.shortDuration(stats.movingTimeSeconds), Modifier.weight(1f))
            StatCard("Avg speed", "${Formatters.oneDecimal(stats.averageSpeedKmh)} km/h", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Max speed", "${Formatters.oneDecimal(stats.maxSpeedKmh)} km/h", Modifier.weight(1f))
            StatCard("Climb", "${stats.elevationGainMeters} m", Modifier.weight(1f))
            if (ride.isPersonalRecord) {
                StatCard("New PR", "Longest", Modifier.weight(1f), highlighted = true)
            } else {
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun VisibilityPicker(
    selected: PostVisibility,
    onSelected: (PostVisibility) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, PadyakColors.BorderStrong),
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Text(selected.label, color = PadyakColors.Ink, modifier = Modifier.weight(1f))
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Who can see this ride", tint = PadyakColors.Ink)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            PostVisibility.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
private fun SummaryScreenPreview() {
    PadyakTheme {
        SummaryScreen(
            state = SummaryState(
                ride = FinishedRide(
                    stats = RideStats(42.6, 6480, 23.7, 41.2, 286),
                    route = listOf(RoutePoint(0.1f, 0.8f), RoutePoint(0.5f, 0.5f), RoutePoint(0.9f, 0.2f)),
                    isPersonalRecord = true,
                ),
                title = "Sunrise loop sa Lingayen Gulf",
            ),
            onIntent = {},
        )
    }
}
