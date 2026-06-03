package com.micomposed.launcher.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Legacy entry point; delegates to [LauncherSetupScreen]. */
@Composable
fun OnboardingScreen(
    onSetDefaultLauncher: () -> Unit,
    onContinue: () -> Unit,
    isDefaultLauncher: Boolean,
    onOpenHomeSettings: () -> Unit = onSetDefaultLauncher,
    onRefreshDefaultStatus: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    LauncherSetupScreen(
        isDefaultLauncher = isDefaultLauncher,
        onSetDefaultLauncher = onSetDefaultLauncher,
        onOpenHomeSettings = onOpenHomeSettings,
        onRefreshDefaultStatus = onRefreshDefaultStatus,
        onComplete = onContinue,
        modifier = modifier,
    )
}
