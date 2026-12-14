package com.padyak.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.padyak.core.common.format.Formatters
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme
import com.padyak.core.domain.model.RideSession
import com.padyak.core.domain.model.TrackingStatus

/** "● Recording · 12.4 km · 00:32:10   Open" — tap to go back to the Record screen. */
@Composable
fun RecordingBar(ride: RideSession, onClick: () -> Unit) {
    val isPaused = ride.status == TrackingStatus.PAUSED

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PadyakColors.Ink)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .background(if (isPaused) PadyakColors.TextOnDarkMuted else PadyakColors.Mint, CircleShape),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = "${if (isPaused) "Paused" else "Recording"} · " +
                "${Formatters.oneDecimal(ride.distanceKm)} km · ${Formatters.clock(ride.elapsedSeconds)}",
            color = Color.White,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        Text("Open", color = PadyakColors.Mint, style = MaterialTheme.typography.labelMedium)
    }
}

@Preview
@Composable
private fun RecordingBarPreview() {
    PadyakTheme {
        RecordingBar(
            ride = RideSession(status = TrackingStatus.RECORDING, distanceKm = 12.4, elapsedSeconds = 1930),
            onClick = {},
        )
    }
}
