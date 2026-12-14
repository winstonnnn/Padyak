package com.padyak.feature.safety.settings

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.padyak.core.designsystem.component.PrimaryButton
import com.padyak.core.designsystem.component.SecondaryButton
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme
import com.padyak.core.domain.model.EmergencyContact

@Composable
fun SafetySettingsRoute(viewModel: SafetySettingsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> viewModel.onIntent(SafetySettingsIntent.SmsPermissionChecked(granted)) }

    // Check SMS permission every time the screen is shown (it can change in Settings).
    LifecycleResumeEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) ==
            PackageManager.PERMISSION_GRANTED
        viewModel.onIntent(SafetySettingsIntent.SmsPermissionChecked(granted))
        onPauseOrDispose { }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SafetySettingsEffect.RequestSmsPermission -> smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
            }
        }
    }

    SafetySettingsScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun SafetySettingsScreen(
    state: SafetySettingsState,
    onIntent: (SafetySettingsIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Safety", style = MaterialTheme.typography.headlineMedium)

        CrashDetectionCard(
            isOn = state.isCrashDetectionOn,
            onToggle = { onIntent(SafetySettingsIntent.CrashDetectionToggled(it)) },
        )

        if (state.isCrashDetectionOn && !state.isSmsAllowed) {
            WarningCard(
                text = "Allow SMS so Padyak can text your contacts after a crash.",
                buttonText = "Allow SMS",
                onClick = { onIntent(SafetySettingsIntent.AllowSmsClicked) },
            )
        }
        if (!state.isLoading && state.contacts.isEmpty()) {
            WarningCard(text = "Add at least one emergency contact below.")
        }

        Text("Emergency contacts", style = MaterialTheme.typography.titleSmall)
        state.contacts.forEach { contact ->
            ContactRow(contact = contact, onRemove = { onIntent(SafetySettingsIntent.RemoveContactClicked(contact)) })
        }

        AddContactForm(state = state, onIntent = onIntent)

        SecondaryButton(
            text = "Test crash alert",
            onClick = { onIntent(SafetySettingsIntent.TestAlertClicked) },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "A test shows the countdown but never sends any text.",
            style = MaterialTheme.typography.bodySmall,
            color = PadyakColors.TextSecondary,
        )
    }
}

@Composable
private fun CrashDetectionCard(isOn: Boolean, onToggle: (Boolean) -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = PadyakColors.ForestTint) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = PadyakColors.Forest)
                Spacer(Modifier.width(10.dp))
                Text(
                    "Crash detection",
                    style = MaterialTheme.typography.titleSmall,
                    color = PadyakColors.Forest,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = isOn,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(checkedTrackColor = PadyakColors.Emerald),
                )
            }
            Text(
                "While you record a ride: if you crash and don't move for 60 seconds, Padyak counts down " +
                    "30 seconds, then texts your location to your emergency contacts.",
                style = MaterialTheme.typography.bodySmall,
                color = PadyakColors.Forest,
            )
        }
    }
}

@Composable
private fun WarningCard(text: String, buttonText: String? = null, onClick: () -> Unit = {}) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFF4E5),
        border = BorderStroke(1.dp, Color(0xFFF5C98B)),
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6B3E00))
            if (buttonText != null) {
                PrimaryButton(text = buttonText, onClick = onClick, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun ContactRow(contact: EmergencyContact, onRemove: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PadyakColors.Surface,
        border = BorderStroke(1.dp, PadyakColors.Border),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(contact.name, style = MaterialTheme.typography.titleSmall)
                Text(contact.phone, style = MaterialTheme.typography.bodySmall, color = PadyakColors.TextSecondary)
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Outlined.Close, contentDescription = "Remove ${contact.name}")
            }
        }
    }
}

@Composable
private fun AddContactForm(state: SafetySettingsState, onIntent: (SafetySettingsIntent) -> Unit) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = state.newName,
            onValueChange = { onIntent(SafetySettingsIntent.NewNameChanged(it)) },
            label = { Text("Name (e.g. Mama)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.newPhone,
            onValueChange = { onIntent(SafetySettingsIntent.NewPhoneChanged(it)) },
            label = { Text("Mobile number (e.g. 09171234567)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth(),
        )
        state.addContactError?.let { Text(it, color = PadyakColors.SosRed, style = MaterialTheme.typography.bodySmall) }
        PrimaryButton(
            text = "Add contact",
            onClick = { onIntent(SafetySettingsIntent.AddContactClicked) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
private fun SafetySettingsPreview() {
    PadyakTheme {
        SafetySettingsScreen(
            state = SafetySettingsState(
                isLoading = false,
                isSmsAllowed = false,
                contacts = listOf(EmergencyContact("Mama", "09171234567")),
            ),
            onIntent = {},
        )
    }
}
