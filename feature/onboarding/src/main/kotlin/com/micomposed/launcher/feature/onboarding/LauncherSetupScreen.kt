package com.micomposed.launcher.feature.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

private enum class SetupStep {
    Welcome,
    DefaultHome,
    Ready,
}

@Composable
fun LauncherSetupScreen(
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onRefreshDefaultStatus: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    val steps = SetupStep.entries
    val currentStep = steps[stepIndex.coerceIn(steps.indices)]

    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            onRefreshDefaultStatus()
        }
    }

    LaunchedEffect(isDefaultLauncher) {
        if (isDefaultLauncher && currentStep == SetupStep.DefaultHome) {
            stepIndex = SetupStep.Ready.ordinal
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
        ) {
            Text(
                text = stringResource(R.string.setup_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (stepIndex + 1).toFloat() / steps.size },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(16.dp))
            SetupStepIndicator(
                currentIndex = stepIndex,
                labels =
                    listOf(
                        stringResource(R.string.setup_step_label_welcome),
                        stringResource(R.string.setup_step_label_default),
                        stringResource(R.string.setup_step_label_ready),
                    ),
            )
            Spacer(modifier = Modifier.height(24.dp))

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "setup_step",
            ) { step ->
                when (step) {
                    SetupStep.Welcome -> WelcomeStepContent()
                    SetupStep.DefaultHome ->
                        DefaultHomeStepContent(
                            isDefaultLauncher = isDefaultLauncher,
                            onSetDefaultLauncher = onSetDefaultLauncher,
                            onOpenHomeSettings = onOpenHomeSettings,
                            onRefreshDefaultStatus = onRefreshDefaultStatus,
                        )
                    SetupStep.Ready -> ReadyStepContent()
                }
            }

            SetupActions(
                currentStep = currentStep,
                isDefaultLauncher = isDefaultLauncher,
                onBack = { if (stepIndex > 0) stepIndex -= 1 },
                onNext = { if (stepIndex < steps.lastIndex) stepIndex += 1 },
                onSetDefaultLauncher = onSetDefaultLauncher,
                onComplete = onComplete,
            )
        }
    }
}

@Composable
private fun SetupStepIndicator(
    currentIndex: Int,
    labels: List<String>,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        labels.forEachIndexed { index, label ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier =
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (index <= currentIndex) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                },
                            ),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color =
                        if (index == currentIndex) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        },
                )
            }
        }
    }
}

@Composable
private fun WelcomeStepContent() {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Filled.RocketLaunch,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.setup_welcome_headline),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.setup_welcome_body),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
        )
    }
}

@Composable
private fun DefaultHomeStepContent(
    isDefaultLauncher: Boolean,
    onSetDefaultLauncher: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onRefreshDefaultStatus: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
    ) {
        Text(
            text = stringResource(R.string.setup_step_default_title),
            style = MaterialTheme.typography.headlineSmall,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.setup_step_default_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
        )
        Spacer(modifier = Modifier.height(20.dp))

        DefaultLauncherStatusCard(isDefaultLauncher = isDefaultLauncher)

        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.setup_step_default_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (!isDefaultLauncher) {
            Button(
                onClick = onSetDefaultLauncher,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.setup_action_choose_home))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onOpenHomeSettings,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.setup_action_home_settings))
            }
            Spacer(modifier = Modifier.height(8.dp))
            FilledTonalButton(
                onClick = onRefreshDefaultStatus,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.setup_action_check_again))
            }
        }
    }
}

@Composable
private fun DefaultLauncherStatusCard(isDefaultLauncher: Boolean) {
    val statusText =
        if (isDefaultLauncher) {
            stringResource(R.string.setup_status_default_active)
        } else {
            stringResource(R.string.setup_status_default_missing)
        }
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics { contentDescription = statusText },
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (isDefaultLauncher) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                    },
            ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector =
                    if (isDefaultLauncher) {
                        Icons.Filled.CheckCircle
                    } else {
                        Icons.Filled.Warning
                    },
                contentDescription = null,
                tint =
                    if (isDefaultLauncher) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    },
            )
            Spacer(modifier = Modifier.size(12.dp))
            Column {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun ReadyStepContent() {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = Icons.Outlined.Home,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.setup_step_ready_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.setup_step_ready_body),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
        )
    }
}

@Composable
private fun SetupActions(
    currentStep: SetupStep,
    isDefaultLauncher: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onComplete: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        when (currentStep) {
            SetupStep.Welcome -> {
                Button(
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.setup_action_next))
                }
            }
            SetupStep.DefaultHome -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.setup_action_back))
                    }
                    Button(
                        onClick = onNext,
                        enabled = isDefaultLauncher,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.setup_action_next))
                    }
                }
                if (!isDefaultLauncher) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.setup_status_default_missing),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                }
            }
            SetupStep.Ready -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.setup_action_back))
                    }
                    Button(
                        onClick = onComplete,
                        enabled = isDefaultLauncher,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.setup_action_get_started))
                    }
                }
            }
        }
    }
}
