package com.padyak.feature.record.record

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.padyak.core.common.format.Formatters
import com.padyak.core.designsystem.component.PrimaryButton
import com.padyak.core.designsystem.component.RouteMap
import com.padyak.core.designsystem.component.SecondaryButton
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme
import com.padyak.core.domain.model.LaggingRider
import com.padyak.core.domain.model.RideSession
import com.padyak.core.domain.model.RoutePoint
import com.padyak.core.domain.model.TrackingStatus

@Composable
fun RecordRoute(
    onOpenSummary: () -> Unit,
    onBack: () -> Unit,
    viewModel: RecordViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                RecordEffect.OpenSummary -> onOpenSummary()
                RecordEffect.GoBack -> onBack()
            }
        }
    }

    RecordScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun RecordScreen(
    state: RecordState,
    onIntent: (RecordIntent) -> Unit,
) {
    val session = state.session

    Column(modifier = Modifier.fillMaxSize().background(PadyakColors.MapGround)) {
        // Map area with the top bar and group banner on top of it
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            RouteMap(
                points = session.route.map { Offset(it.x, it.y) },
                modifier = Modifier.fillMaxSize(),
                showRoads = true,
                showCurrentPosition = true,
            )
            RecordTopBar(
                status = session.status,
                onMinimize = { onIntent(RecordIntent.MinimizeClicked) },
                modifier = Modifier.align(Alignment.TopCenter),
            )
            session.laggingRider?.let { rider ->
                GroupBanner(
                    groupSize = session.groupSize,
                    rider = rider,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }

        StatsSheet(state = state, onIntent = onIntent)
    }
}

@Composable
private fun RecordTopBar(
    status: TrackingStatus,
    onMinimize: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledIconButton(
            onClick = onMinimize,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White, contentColor = PadyakColors.Ink),
        ) {
            Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = "Minimize")
        }
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier
                .background(PadyakColors.Ink, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val isRecording = status == TrackingStatus.RECORDING
            Box(
                Modifier
                    .size(8.dp)
                    .background(if (isRecording) PadyakColors.Mint else PadyakColors.TextOnDarkMuted, CircleShape),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (isRecording) "Recording · GPS strong" else "Paused",
                color = Color.White,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.size(40.dp)) // keeps the pill centered
    }
}

@Composable
private fun GroupBanner(groupSize: Int, rider: LaggingRider, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(10.dp).background(PadyakColors.AlertDot, CircleShape))
            Spacer(Modifier.width(10.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("Group · $groupSize riders. ") }
                    append("${rider.name} is ${Formatters.oneDecimal(rider.distanceBehindKm)} km behind.")
                },
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "Wait up",
                style = MaterialTheme.typography.labelMedium,
                color = PadyakColors.EmeraldDeep,
            )
        }
    }
}

@Composable
private fun StatsSheet(state: RecordState, onIntent: (RecordIntent) -> Unit) {
    val session = state.session
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PadyakColors.Ink, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("MOVING TIME", style = MaterialTheme.typography.labelMedium, color = PadyakColors.TextOnDarkMuted)
        Text(
            text = Formatters.clock(session.elapsedSeconds),
            style = MaterialTheme.typography.displayLarge,
            color = Color.White,
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            DarkStat(Formatters.oneDecimal(session.distanceKm), "km", Modifier.weight(1f))
            DarkStat(Formatters.oneDecimal(session.currentSpeedKmh), "km/h now", Modifier.weight(1f))
            DarkStat(session.elevationGainMeters.toString(), "m climb", Modifier.weight(1f))
        }

        if (state.isCrashDetectionOn) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = PadyakColors.Mint,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Crash detection on · Live share to ${state.liveShareContactCount} contacts",
                    style = MaterialTheme.typography.labelSmall,
                    color = PadyakColors.Mint,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (session.status == TrackingStatus.PAUSED) {
                SecondaryButton(
                    text = "Resume",
                    onClick = { onIntent(RecordIntent.ResumeClicked) },
                    modifier = Modifier.weight(1f),
                    borderColor = PadyakColors.InkBorder,
                    contentColor = Color.White,
                    containerColor = PadyakColors.InkSoft,
                )
            } else {
                SecondaryButton(
                    text = "Pause",
                    onClick = { onIntent(RecordIntent.PauseClicked) },
                    modifier = Modifier.weight(1f),
                    borderColor = PadyakColors.InkBorder,
                    contentColor = Color.White,
                    containerColor = PadyakColors.InkSoft,
                )
            }
            PrimaryButton(
                text = "Finish ride",
                onClick = { onIntent(RecordIntent.FinishClicked) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DarkStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(label, color = PadyakColors.TextOnDarkMuted, style = MaterialTheme.typography.labelSmall)
    }
}

@Preview
@Composable
private fun RecordScreenPreview() {
    PadyakTheme {
        RecordScreen(
            state = RecordState(
                session = RideSession(
                    status = TrackingStatus.RECORDING,
                    elapsedSeconds = 3138,
                    distanceKm = 18.4,
                    currentSpeedKmh = 24.1,
                    elevationGainMeters = 112,
                    route = listOf(RoutePoint(0.15f, 0.88f), RoutePoint(0.4f, 0.6f), RoutePoint(0.64f, 0.4f)),
                    groupSize = 6,
                    laggingRider = LaggingRider("Carlo", 1.2),
                ),
                isCrashDetectionOn = true,
                liveShareContactCount = 2,
            ),
            onIntent = {},
        )
    }
}
