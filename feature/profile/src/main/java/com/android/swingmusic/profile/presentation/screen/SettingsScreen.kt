package com.android.swingmusic.profile.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.android.swingmusic.common.presentation.navigator.CommonNavigator
import com.android.swingmusic.profile.presentation.component.AdminSection
import com.android.swingmusic.profile.presentation.component.ProfileTopBar
import com.android.swingmusic.profile.presentation.component.SettingsGroup
import com.android.swingmusic.profile.presentation.component.SettingsGroupDivider
import com.android.swingmusic.profile.presentation.component.SettingsRow
import com.android.swingmusic.profile.presentation.event.SettingsUiEffect
import com.android.swingmusic.profile.presentation.event.SettingsUiEvent
import com.android.swingmusic.profile.presentation.state.SettingsUiState
import com.android.swingmusic.profile.presentation.util.formatBytes
import com.android.swingmusic.profile.presentation.viewmodel.SettingsViewModel
import com.android.swingmusic.player.audio.AudioEqualizerManager
import com.android.swingmusic.player.audio.EqualizerState
import com.android.swingmusic.uicomponent.presentation.theme.SwingMusicTheme
import com.android.swingmusic.uicomponent.presentation.theme.CajuTheme
import com.android.swingmusic.uicomponent.presentation.theme.ThemePreferences
import com.android.swingmusic.uicomponent.presentation.util.ObserverAsEvent
import com.ramcosta.composedestinations.annotation.Destination
import java.util.Locale

@Destination
@Composable
internal fun SettingsScreen(
    navigator: CommonNavigator,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onEvent(SettingsUiEvent.OnScreenResumed)
    }

    ObserverAsEvent(viewModel.uiEffect) { effect ->
        when (effect) {
            SettingsUiEffect.NavigateBack -> navigator.navigateBack()
            SettingsUiEffect.NavigateToAccount -> navigator.gotoAccountSettings()
            SettingsUiEffect.NavigateToLyrics -> navigator.gotoLyricsSettings()
            SettingsUiEffect.NavigateToStorage -> navigator.gotoStorageSettings()
            SettingsUiEffect.NavigateToAbout -> navigator.gotoAbout()
            SettingsUiEffect.NavigateToLibraryManagement -> navigator.gotoLibraryManagement()
        }
    }

    SettingsScreenContent(uiState = uiState, onEvent = viewModel::onEvent)
}

@Composable
private fun SettingsScreenContent(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit
) {
    val context = LocalContext.current
    val selectedTheme = ThemePreferences.selectedTheme
    val equalizerState by AudioEqualizerManager.state.collectAsState()
    var showThemePicker by remember { mutableStateOf(false) }
    var showEqualizer by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { ProfileTopBar(title = "Settings", onBack = { onEvent(SettingsUiEvent.OnBackClicked) }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsGroup {
                SettingsRow(
                    icon = Icons.Rounded.Person,
                    title = "Account",
                    subtitle = "Username, password",
                    onClick = { onEvent(SettingsUiEvent.OnAccountClicked) }
                )
                SettingsGroupDivider()
                SettingsRow(
                    icon = Icons.Rounded.Palette,
                    title = "Tema",
                    subtitle = selectedTheme.label,
                    onClick = { showThemePicker = true }
                )
                SettingsGroupDivider()
                SettingsRow(
                    icon = Icons.Rounded.Equalizer,
                    title = "Equalizador",
                    subtitle = if (equalizerState.isAvailable) {
                        if (equalizerState.isEnabled) "Ativado" else "Desativado"
                    } else {
                        "Reproduza uma faixa para conectar"
                    },
                    onClick = { showEqualizer = true }
                )
                SettingsGroupDivider()
                SettingsRow(
                    icon = Icons.Rounded.Lyrics,
                    title = "Lyrics",
                    subtitle = "Plugin, auto-download, synced",
                    onClick = { onEvent(SettingsUiEvent.OnLyricsClicked) }
                )
                SettingsGroupDivider()
                SettingsRow(
                    icon = Icons.Rounded.Storage,
                    title = "Storage",
                    subtitle = uiState.imageCacheBytes?.let { "Image cache · ${formatBytes(it)}" }
                        ?: "Image cache",
                    onClick = { onEvent(SettingsUiEvent.OnStorageClicked) }
                )
            }

            if (uiState.isAdmin) {
                AdminSection(title = "Server") {
                    SettingsGroup {
                        SettingsRow(
                            icon = Icons.Rounded.Sync,
                            title = "Library management",
                            subtitle = "Scan, root folders",
                            onClick = { onEvent(SettingsUiEvent.OnLibraryManagementClicked) }
                        )
                    }
                }
            }

            SettingsGroup {
                SettingsRow(
                    icon = Icons.Rounded.Info,
                    title = "About",
                    subtitle = "Version ${uiState.appVersion} · report a problem",
                    onClick = { onEvent(SettingsUiEvent.OnAboutClicked) }
                )
            }
        }
    }

    if (showThemePicker) {
        ThemePickerDialog(
            selectedTheme = selectedTheme,
            onDismiss = { showThemePicker = false },
            onThemeSelected = { theme ->
                ThemePreferences.select(context, theme)
                showThemePicker = false
            }
        )
    }

    if (showEqualizer) {
        EqualizerDialog(
            state = equalizerState,
            onDismiss = { showEqualizer = false }
        )
    }
}

@Composable
private fun ThemePickerDialog(
    selectedTheme: CajuTheme,
    onDismiss: () -> Unit,
    onThemeSelected: (CajuTheme) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Escolher tema") },
        text = {
            Column {
                CajuTheme.values().forEach { theme ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onThemeSelected(theme) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedTheme == theme,
                            onClick = { onThemeSelected(theme) }
                        )
                        Text(theme.label)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}

@Composable
private fun EqualizerDialog(
    state: EqualizerState,
    onDismiss: () -> Unit
) {
    var showPresets by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Equalizador") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (!state.isAvailable) {
                    Text(
                        text = state.errorMessage
                            ?: "O equalizador fica disponível durante a reprodução.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Equalizador ligado")
                        Switch(
                            checked = state.isEnabled,
                            onCheckedChange = AudioEqualizerManager::setEnabled
                        )
                    }

                    if (state.presets.isNotEmpty()) {
                        androidx.compose.foundation.layout.Box {
                            TextButton(onClick = { showPresets = true }) {
                                Text(
                                    state.selectedPreset?.let(state.presets::get)
                                        ?: "Personalizado"
                                )
                            }
                            DropdownMenu(
                                expanded = showPresets,
                                onDismissRequest = { showPresets = false }
                            ) {
                                state.presets.forEachIndexed { index, preset ->
                                    DropdownMenuItem(
                                        text = { Text(preset) },
                                        onClick = {
                                            AudioEqualizerManager.selectPreset(index)
                                            showPresets = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    state.bands.forEach { band ->
                        val frequency = if (band.centerFrequencyHz >= 1000) {
                            String.format(
                                Locale.ROOT,
                                "%.1f kHz",
                                band.centerFrequencyHz / 1000f
                            )
                        } else {
                            "${band.centerFrequencyHz} Hz"
                        }
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(frequency)
                                Text(
                                    String.format(
                                        Locale.ROOT,
                                        "%.1f dB",
                                        band.levelMillibels / 100f
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Slider(
                                value = band.levelMillibels.toFloat(),
                                onValueChange = {
                                    AudioEqualizerManager.setBandLevel(band.index, it)
                                },
                                valueRange = state.minLevelMillibels.toFloat()..
                                    state.maxLevelMillibels.toFloat(),
                                enabled = state.isEnabled
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fechar")
            }
        }
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0A)
@Composable
private fun SettingsScreenContentPreview() {
    SwingMusicTheme {
        SettingsScreenContent(
            uiState = SettingsUiState(appVersion = "1.0.0", imageCacheBytes = 48L * 1024 * 1024),
            onEvent = {}
        )
    }
}
