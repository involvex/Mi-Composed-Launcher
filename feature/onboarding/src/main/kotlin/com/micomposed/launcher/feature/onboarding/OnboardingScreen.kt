package com.micomposed.launcher.feature.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(
    onSetDefaultLauncher: () -> Unit,
    onContinue: () -> Unit,
    isDefaultLauncher: Boolean,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Mi-Composed Launcher",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "POCO-inspired home screen with full control over icons and themes — without ads or vendor lock-in.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 16.dp),
        )
        if (!isDefaultLauncher) {
            Button(onClick = onSetDefaultLauncher) {
                Text("Set as default home app")
            }
        } else {
            Text(
                "Default launcher active",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        Button(
            onClick = onContinue,
            enabled = isDefaultLauncher,
            modifier = Modifier.padding(top = 16.dp),
        ) {
            Text("Continue")
        }
    }
}
