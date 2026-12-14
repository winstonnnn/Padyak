package com.padyak.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.padyak.core.designsystem.component.PrimaryButton
import com.padyak.core.designsystem.theme.PadyakColors
import com.padyak.core.designsystem.theme.PadyakTheme

@Composable
fun AuthRoute(viewModel: AuthViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AuthScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun AuthScreen(
    state: AuthState,
    onIntent: (AuthIntent) -> Unit,
) {
    val isSignUp = state.mode == AuthMode.SIGN_UP

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                append("padyak")
                withStyle(SpanStyle(color = PadyakColors.Emerald)) { append(".") }
            },
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 32.dp),
        )
        Text(
            text = if (isSignUp) "Create your rider account" else "Welcome back, rider",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = "Ride together. Ride safe.",
            style = MaterialTheme.typography.bodyMedium,
            color = PadyakColors.TextSecondary,
        )

        if (isSignUp) {
            AuthField("Your name", state.name, { onIntent(AuthIntent.NameChanged(it)) })
            AuthField("Town (e.g. Alcala)", state.location, { onIntent(AuthIntent.LocationChanged(it)) })
            AuthField("Ride club (optional)", state.clubName, { onIntent(AuthIntent.ClubChanged(it)) })
        }
        AuthField(
            label = "Email",
            value = state.email,
            onValueChange = { onIntent(AuthIntent.EmailChanged(it)) },
            keyboardType = KeyboardType.Email,
        )
        AuthField(
            label = "Password",
            value = state.password,
            onValueChange = { onIntent(AuthIntent.PasswordChanged(it)) },
            keyboardType = KeyboardType.Password,
            isPassword = true,
        )

        state.errorMessage?.let { message ->
            Text(message, color = PadyakColors.SosRed, style = MaterialTheme.typography.bodySmall)
        }

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).size(40.dp))
        } else {
            PrimaryButton(
                text = if (isSignUp) "Create account" else "Sign in",
                onClick = { onIntent(AuthIntent.SubmitClicked) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        TextButton(
            onClick = { onIntent(AuthIntent.SwitchModeClicked) },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(
                text = if (isSignUp) "Already have an account? Sign in" else "New to Padyak? Create an account",
                color = PadyakColors.EmeraldDark,
            )
        }
    }
}

@Composable
private fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F7F4)
@Composable
private fun AuthScreenPreview() {
    PadyakTheme {
        AuthScreen(state = AuthState(mode = AuthMode.SIGN_UP), onIntent = {})
    }
}
