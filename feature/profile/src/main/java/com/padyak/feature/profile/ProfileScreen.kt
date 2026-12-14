package com.padyak.feature.profile

import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.padyak.core.common.format.Formatters
import com.padyak.core.designsystem.component.PadyakAvatar
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme
import com.padyak.core.domain.model.RecentRide
import com.padyak.core.domain.model.UserProfile

@Composable
fun ProfileRoute(
    onOpenSafety: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ProfileEffect.OpenSafety -> onOpenSafety()
                is ProfileEffect.ShowMessage ->
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    ProfileScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun ProfileScreen(
    state: ProfileState,
    onIntent: (ProfileIntent) -> Unit,
) {
    val profile = state.profile
    if (profile == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ProfileHeader(profile, onSettingsClick = { onIntent(ProfileIntent.SettingsClicked) })
        MonthCard(profile)
        if (state.isCrashDetectionOn) {
            SafetyCard(
                contactCount = state.emergencyContactCount,
                onClick = { onIntent(ProfileIntent.SafetyCardClicked) },
            )
        }
        PlusCard(onStartTrial = { onIntent(ProfileIntent.StartTrialClicked) })

        Text("Recent rides", style = MaterialTheme.typography.titleSmall)
        if (profile.recentRides.isEmpty()) {
            Text(
                "No rides yet. Tap the green button to record your first one!",
                style = MaterialTheme.typography.bodySmall,
                color = PadyakColors.TextSecondary,
            )
        }
        profile.recentRides.forEach { RecentRideRow(it) }

        TextButton(
            onClick = { onIntent(ProfileIntent.SignOutClicked) },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text("Sign out", color = PadyakColors.SosRed)
        }
    }
}

@Composable
private fun ProfileHeader(profile: UserProfile, onSettingsClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PadyakAvatar(initials = profile.initials, size = 64.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(profile.name, style = MaterialTheme.typography.titleLarge)
            Text(
                listOf(profile.location, profile.clubName).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = PadyakColors.TextSecondary,
            )
            Text(
                "${profile.followers} followers · ${profile.following} following",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        OutlinedIconButton(onClick = onSettingsClick, border = BorderStroke(1.dp, PadyakColors.Border)) {
            Icon(Icons.Outlined.Settings, contentDescription = "Settings")
        }
    }
}

@Composable
private fun MonthCard(profile: UserProfile) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PadyakColors.Surface,
        border = BorderStroke(1.dp, PadyakColors.Border),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row {
                Text("This month", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text(profile.monthLabel, style = MaterialTheme.typography.bodySmall, color = PadyakColors.TextSecondary)
            }
            Row(Modifier.padding(top = 10.dp)) {
                BigStat(profile.monthlyDistanceKm.toString(), "km", Modifier.weight(1f))
                BigStat(profile.monthlyRides.toString(), "rides", Modifier.weight(1f))
                BigStat(Formatters.thousands(profile.monthlyClimbMeters), "m climbed", Modifier.weight(1f))
            }
            WeeklyChart(
                weeklyKm = profile.weeklyDistanceKm,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

@Composable
private fun BigStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = PadyakColors.TextSecondary)
    }
}

/** Simple bar chart: one bar per day, height relative to the longest day. */
@Composable
private fun WeeklyChart(weeklyKm: List<Int>, modifier: Modifier = Modifier) {
    val days = listOf("M", "T", "W", "T", "F", "S", "S")
    val maxKm = (weeklyKm.maxOrNull() ?: 0).coerceAtLeast(1)
    val maxBarHeight = 44f

    Row(
        modifier = modifier.fillMaxWidth().height(64.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        weeklyKm.forEachIndexed { index, km ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                val barHeight = (km.toFloat() / maxKm * maxBarHeight).coerceAtLeast(4f)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(barHeight.dp)
                        .background(PadyakColors.Emerald, RoundedCornerShape(4.dp)),
                )
                Text(days.getOrElse(index) { "" }, style = MaterialTheme.typography.labelSmall, color = PadyakColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun SafetyCard(contactCount: Int, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = PadyakColors.ForestTint) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Shield, contentDescription = null, tint = PadyakColors.Forest)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Crash detection is on", style = MaterialTheme.typography.titleSmall, color = PadyakColors.Forest)
                Text("$contactCount emergency contacts · Test it", style = MaterialTheme.typography.labelSmall, color = PadyakColors.Forest)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = PadyakColors.Forest)
        }
    }
}

@Composable
private fun PlusCard(onStartTrial: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PadyakColors.Ink, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text("PADYAK PLUS", style = MaterialTheme.typography.labelMedium, color = PadyakColors.Mint)
        Text(
            "Live group map, offline routes, rain alerts",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            modifier = Modifier.padding(top = 4.dp),
        )
        Button(
            onClick = onStartTrial,
            colors = ButtonDefaults.buttonColors(containerColor = PadyakColors.Emerald),
            modifier = Modifier.padding(top = 12.dp),
        ) {
            Text("Try free for 14 days · then ₱99/mo")
        }
    }
}

@Composable
private fun RecentRideRow(ride: RecentRide) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PadyakColors.Surface,
        border = BorderStroke(1.dp, PadyakColors.Border),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(ride.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(
                "${Formatters.oneDecimal(ride.distanceKm)} km",
                style = MaterialTheme.typography.bodyMedium,
                color = PadyakColors.TextSecondary,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
private fun ProfileScreenPreview() {
    PadyakTheme {
        ProfileScreen(
            state = ProfileState(
                profile = UserProfile(
                    name = "Jao Reyes", initials = "JR", location = "Dagupan", clubName = "Dagupan Pedal Crew",
                    followers = 248, following = 190, monthLabel = "Dec 2026", monthlyDistanceKm = 312,
                    monthlyRides = 14, monthlyClimbMeters = 2840, weeklyDistanceKm = listOf(12, 0, 25, 8, 0, 42, 30),
                    recentRides = listOf(RecentRide("Sunrise loop sa Lingayen Gulf", 42.6)),
                ),
                isCrashDetectionOn = true,
                emergencyContactCount = 2,
            ),
            onIntent = {},
        )
    }
}
