package com.padyak.feature.grouprides.create

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.padyak.core.designsystem.component.PrimaryButton
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme
import com.padyak.core.domain.model.Pace
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CreateGroupRideRoute(
    onCreated: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: CreateGroupRideViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is CreateGroupRideEffect.Created -> onCreated(effect.rideId)
                CreateGroupRideEffect.GoBack -> onBack()
            }
        }
    }

    CreateGroupRideScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun CreateGroupRideScreen(
    state: CreateGroupRideState,
    onIntent: (CreateGroupRideIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onIntent(CreateGroupRideIntent.BackClicked) }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
            }
            Text("Create group ride", style = MaterialTheme.typography.titleLarge)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FormField("Ride name (e.g. Sunday kape ride)", state.title, { onIntent(CreateGroupRideIntent.TitleChanged(it)) })

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PickerButton(
                    label = "Date",
                    value = state.date.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)),
                    onClick = { onIntent(CreateGroupRideIntent.DateClicked) },
                    modifier = Modifier.weight(1f),
                )
                PickerButton(
                    label = "Start time",
                    value = state.time.format(DateTimeFormatter.ofPattern("h:mm a", Locale.US)),
                    onClick = { onIntent(CreateGroupRideIntent.TimeClicked) },
                    modifier = Modifier.weight(1f),
                )
            }

            FormField("Meet-up place (e.g. Alcala town plaza)", state.meetUpPlace, { onIntent(CreateGroupRideIntent.MeetUpChanged(it)) })
            FormField("Finish (optional)", state.finishPlace, { onIntent(CreateGroupRideIntent.FinishChanged(it)) })
            FormField(
                label = "Distance (km)",
                value = state.distanceKm,
                onValueChange = { onIntent(CreateGroupRideIntent.DistanceChanged(it)) },
                keyboardType = KeyboardType.Number,
            )

            Text("Pace", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pace.entries.forEach { pace ->
                    FilterChip(
                        selected = pace == state.pace,
                        onClick = { onIntent(CreateGroupRideIntent.PaceSelected(pace)) },
                        label = { Text(pace.label) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = PadyakColors.Surface,
                            selectedContainerColor = PadyakColors.Ink,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("No-drop ride", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "The group waits for everyone. Nobody gets left behind.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PadyakColors.TextSecondary,
                    )
                }
                Switch(
                    checked = state.isNoDrop,
                    onCheckedChange = { onIntent(CreateGroupRideIntent.NoDropToggled(it)) },
                    colors = SwitchDefaults.colors(checkedTrackColor = PadyakColors.Emerald),
                )
            }

            state.errorMessage?.let { Text(it, color = PadyakColors.SosRed, style = MaterialTheme.typography.bodySmall) }
        }

        PrimaryButton(
            text = if (state.isSaving) "Creating..." else "Create ride",
            onClick = { onIntent(CreateGroupRideIntent.CreateClicked) },
            enabled = !state.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        )
    }

    if (state.showDatePicker) {
        RideDatePickerDialog(
            initialDate = state.date,
            onPicked = { onIntent(CreateGroupRideIntent.DatePicked(it)) },
        )
    }
    if (state.showTimePicker) {
        RideTimePickerDialog(
            initialTime = state.time,
            onPicked = { onIntent(CreateGroupRideIntent.TimePicked(it)) },
        )
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PickerButton(label: String, value: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PadyakColors.BorderStrong),
        modifier = modifier.height(64.dp),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = PadyakColors.TextSecondary)
            Text(value, style = MaterialTheme.typography.bodyLarge, color = PadyakColors.Ink)
        }
    }
}

/** Material date picker. It works in UTC days, so we convert to and from LocalDate here. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RideDatePickerDialog(initialDate: LocalDate, onPicked: (LocalDate?) -> Unit) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
    )
    DatePickerDialog(
        onDismissRequest = { onPicked(null) },
        confirmButton = {
            TextButton(onClick = {
                val picked = pickerState.selectedDateMillis?.let {
                    Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                }
                onPicked(picked)
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = { onPicked(null) }) { Text("Cancel") } },
    ) {
        DatePicker(state = pickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RideTimePickerDialog(initialTime: LocalTime, onPicked: (LocalTime?) -> Unit) {
    val pickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = false,
    )
    AlertDialog(
        onDismissRequest = { onPicked(null) },
        confirmButton = {
            TextButton(onClick = { onPicked(LocalTime.of(pickerState.hour, pickerState.minute)) }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = { onPicked(null) }) { Text("Cancel") } },
        text = { TimePicker(state = pickerState) },
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
private fun CreateGroupRidePreview() {
    PadyakTheme {
        CreateGroupRideScreen(
            state = CreateGroupRideState(title = "Sunday kape ride", meetUpPlace = "Alcala town plaza", distanceKm = "30"),
            onIntent = {},
        )
    }
}
