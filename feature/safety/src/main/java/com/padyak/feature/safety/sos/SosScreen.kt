package com.padyak.feature.safety.sos

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.padyak.core.designsystem.component.PrimaryButton
import com.padyak.core.designsystem.component.SecondaryButton
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme

@Composable
fun SosRoute(
    onBack: () -> Unit,
    viewModel: SosViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SosEffect.GoBack -> onBack()
                // ACTION_DIAL opens the dialer with the number; no CALL_PHONE permission needed.
                is SosEffect.DialNumber ->
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${effect.number}")))
            }
        }
    }

    SosScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun SosScreen(
    state: SosState,
    onIntent: (SosIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PadyakColors.SosRed)
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        when (state.mode) {
            SosMode.COUNTING -> CountingContent(state, onIntent)
            SosMode.SENT -> SentContent(state, onIntent)
            SosMode.SAFE -> SafeContent(onIntent)
        }
    }
}

@Composable
private fun ColumnScope.CountingContent(state: SosState, onIntent: (SosIntent) -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("CRASH DETECTION", style = MaterialTheme.typography.labelMedium, color = PadyakColors.SosText)
        Text(
            "Are you okay?",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            "We noticed a hard stop and no movement for 60 seconds.",
            style = MaterialTheme.typography.bodyLarge,
            color = PadyakColors.SosText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }

    Box(
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .size(168.dp)
            .border(6.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(state.secondsLeft.toString(), color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Bold)
            Text("seconds", color = PadyakColors.SosText, style = MaterialTheme.typography.labelSmall)
        }
    }

    InfoCard {
        Text(
            "Then we'll send your live location to:",
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium,
        )
        val recipients = state.contactNames + listOfNotNull(state.groupName)
        Text(recipients.joinToString(" · "), color = PadyakColors.SosText, style = MaterialTheme.typography.bodyMedium)
        Text(state.locationLabel, color = PadyakColors.SosText, style = MaterialTheme.typography.bodyMedium)
    }

    Spacer(Modifier.weight(1f))
    PrimaryButton(
        text = "I'm okay, cancel",
        onClick = { onIntent(SosIntent.ImOkClicked) },
        containerColor = Color.White,
        contentColor = PadyakColors.SosRed,
        modifier = Modifier.fillMaxWidth().height(64.dp),
    )
    SecondaryButton(
        text = "Send alert now",
        onClick = { onIntent(SosIntent.SendNowClicked) },
        borderColor = Color.White,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ColumnScope.SentContent(state: SosState, onIntent: (SosIntent) -> Unit) {
    Text("Alert sent", style = MaterialTheme.typography.headlineMedium, color = Color.White)
    InfoCard {
        Text("✓ SMS with live map link to ${state.contactNames.size} contacts", color = Color.White)
        state.groupName?.let { Text("✓ $it was notified", color = Color.White) }
        Text("✓ Location updates every 15 seconds", color = Color.White)
    }
    Spacer(Modifier.weight(1f))
    PrimaryButton(
        text = "Call 911",
        onClick = { onIntent(SosIntent.CallEmergencyClicked) },
        containerColor = Color.White,
        contentColor = PadyakColors.SosRed,
        modifier = Modifier.fillMaxWidth().height(64.dp),
    )
    SecondaryButton(
        text = "I'm okay now",
        onClick = { onIntent(SosIntent.ImOkClicked) },
        borderColor = Color.White,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ColumnScope.SafeContent(onIntent: (SosIntent) -> Unit) {
    Text("Glad you're safe", style = MaterialTheme.typography.headlineMedium, color = Color.White)
    Text(
        "Your ride keeps recording. Crash detection stays on.",
        style = MaterialTheme.typography.bodyLarge,
        color = PadyakColors.SosText,
    )
    Spacer(Modifier.weight(1f))
    PrimaryButton(
        text = "Back to ride",
        onClick = { onIntent(SosIntent.BackToRideClicked) },
        containerColor = Color.White,
        contentColor = PadyakColors.SosRed,
        modifier = Modifier.fillMaxWidth().height(64.dp),
    )
    SecondaryButton(
        text = "Replay demo",
        onClick = { onIntent(SosIntent.ReplayClicked) },
        borderColor = Color.White,
        contentColor = Color.White,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun InfoCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PadyakColors.SosRedDark, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = content,
    )
}

@Preview
@Composable
private fun SosScreenPreview() {
    PadyakTheme {
        SosScreen(
            state = SosState(
                secondsLeft = 24,
                contactNames = listOf("Mama", "Kuya Ben"),
                groupName = "Dagupan Pedal Crew",
            ),
            onIntent = {},
        )
    }
}
