package com.example.smartmedmobileapplication.live

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.smartmedmobileapplication.R
import com.example.smartmedmobileapplication.ui.theme.SmartMedMobileApplicationTheme

/**
 * The "Live" tab: sign in, then show live data from the SmartMed server.
 * The ViewModel is created in SmartMedApp so you stay signed in when you switch tabs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveMonitorScreen(
    viewModel: LiveMonitorViewModel,
    modifier: Modifier = Modifier
) {
    val loginUiState = viewModel.loginUiState

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.live_title))
                        if (loginUiState.isDemoMode) {
                            DemoBadge(modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                },
                actions = {
                    if (loginUiState.isLoggedIn) {
                        IconButton(onClick = viewModel::logout) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = stringResource(R.string.logout)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        // Crossfade animation when switching between login and monitor
        Crossfade(
            targetState = loginUiState.isLoggedIn,
            label = "screenCrossfade",
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) { isLoggedIn ->
            if (isLoggedIn) {
                MonitorScreen(
                    uiState = viewModel.monitorUiState,
                    onRetry = viewModel::retry,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LoginScreen(
                    uiState = loginUiState,
                    onUsernameChange = viewModel::onUsernameChange,
                    onPasswordChange = viewModel::onPasswordChange,
                    onLoginClick = viewModel::login,
                    onDemoClick = viewModel::startDemoMode,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun DemoBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = stringResource(R.string.demo_badge),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

// ---------- Previews ----------

@Preview(showBackground = true)
@Composable
fun DemoBadgePreview() {
    SmartMedMobileApplicationTheme {
        DemoBadge()
    }
}
