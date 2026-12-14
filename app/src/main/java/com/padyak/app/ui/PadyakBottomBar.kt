package com.padyak.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.feature.feed.navigation.FEED_ROUTE
import com.padyak.feature.grouprides.navigation.GROUP_RIDES_ROUTE
import com.padyak.feature.profile.navigation.PROFILE_ROUTE
import com.padyak.feature.safety.navigation.SAFETY_ROUTE

enum class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    Feed(FEED_ROUTE, "Feed", Icons.Outlined.Home),
    Rides(GROUP_RIDES_ROUTE, "Rides", Icons.Outlined.Groups),
    Safety(SAFETY_ROUTE, "Safety", Icons.Outlined.Shield),
    Profile(PROFILE_ROUTE, "Profile", Icons.Outlined.Person),
}

/** Feed · Rides · [Record] · Safety · Profile */
@Composable
fun PadyakBottomBar(
    currentTab: BottomTab?,
    onTabClick: (BottomTab) -> Unit,
    onRecordClick: () -> Unit,
) {
    Column(Modifier.background(PadyakColors.Surface)) {
        HorizontalDivider(color = PadyakColors.Border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TabItem(BottomTab.Feed, currentTab, onTabClick)
            TabItem(BottomTab.Rides, currentTab, onTabClick)
            RecordButton(onClick = onRecordClick)
            TabItem(BottomTab.Safety, currentTab, onTabClick)
            TabItem(BottomTab.Profile, currentTab, onTabClick)
        }
    }
}

@Composable
private fun TabItem(tab: BottomTab, currentTab: BottomTab?, onClick: (BottomTab) -> Unit) {
    val selected = tab == currentTab
    val color = if (selected) PadyakColors.EmeraldDark else PadyakColors.TextSecondary

    Column(
        modifier = Modifier
            .widthIn(min = 56.dp)
            .clickable(role = Role.Tab) { onClick(tab) }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(tab.icon, contentDescription = null, tint = color)
        Text(
            text = tab.label,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

/** The big green circle in the middle that starts a ride. */
@Composable
private fun RecordButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .offset(y = (-14).dp)
            .size(60.dp)
            .border(4.dp, PadyakColors.Background, CircleShape)
            .background(PadyakColors.Emerald, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Record ride" },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(18.dp).background(Color.White, CircleShape))
    }
}
