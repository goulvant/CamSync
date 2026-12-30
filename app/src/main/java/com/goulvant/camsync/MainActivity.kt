package com.goulvant.camsync

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goulvant.camsync.data.AppSettings
import com.goulvant.camsync.data.SettingsRepository
import com.goulvant.camsync.engine.ClapPhase
import com.goulvant.camsync.engine.ClapSequenceController
import com.goulvant.camsync.engine.DisplayRefreshController
import com.goulvant.camsync.engine.LowLatencyBeepPlayer
import com.goulvant.camsync.ui.clap.ClapSequenceOverlay
import com.goulvant.camsync.ui.home.HomeScreen
import com.goulvant.camsync.ui.settings.SettingsScreen
import com.goulvant.camsync.ui.theme.CamSyncTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var settingsRepository: SettingsRepository
    private lateinit var displayController: DisplayRefreshController
    private lateinit var beepPlayer: LowLatencyBeepPlayer
    private lateinit var clapController: ClapSequenceController

    private var latestSettings: AppSettings = AppSettings()
    private var isInSettingsScreen: Boolean = false
    private var onAudioErrorNotify: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        settingsRepository = SettingsRepository(applicationContext)
        displayController = DisplayRefreshController(this)
        beepPlayer = LowLatencyBeepPlayer()
        clapController = ClapSequenceController(
            displayController = displayController,
            beepPlayer = beepPlayer,
            onClapFinished = { /* automatically returns to HomeScreen */ },
            onAudioUnavailable = { onAudioErrorNotify?.invoke() }
        )

        setContent {
            CamSyncTheme {
                val scope = rememberCoroutineScope()
                val snackbarHostState = remember { SnackbarHostState() }
                val settings by settingsRepository.settingsFlow.collectAsStateWithLifecycle(
                    initialValue = AppSettings()
                )
                val clapPhase by clapController.phase.collectAsStateWithLifecycle()
                var showSettings by remember { mutableStateOf(false) }

                LaunchedEffect(snackbarHostState) {
                    onAudioErrorNotify = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Audio indisponible : clap visuel exécuté sans bip.")
                        }
                    }
                }

                fun saveSetting(block: suspend () -> Boolean) {
                    scope.launch {
                        if (!block()) {
                            snackbarHostState.showSnackbar("Erreur d’enregistrement des réglages.")
                        }
                    }
                }

                LaunchedEffect(settings) {
                    latestSettings = settings
                }
                LaunchedEffect(showSettings) {
                    isInSettingsScreen = showSettings
                }

                // Enter/exit immersive fullscreen automatically during the clap sequence
                val isClapActive = clapPhase !is ClapPhase.Idle
                LaunchedEffect(isClapActive) {
                    setImmersiveFullscreen(isClapActive)
                }

                // Back button cancels active clap or closes settings
                BackHandler(enabled = isClapActive || showSettings) {
                    if (isClapActive) {
                        clapController.cancel()
                    } else if (showSettings) {
                        showSettings = false
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    if (showSettings) {
                        SettingsScreen(
                            settings = settings,
                            onBack = { showSettings = false },
                            onCountdownStyleChange = { style ->
                                saveSetting { settingsRepository.updateCountdownStyle(style) }
                            },
                            onShowDataScreenChange = { enabled ->
                                saveSetting { settingsRepository.updateShowDataScreen(enabled) }
                            },
                            onShowSlateBeforeChange = { enabled ->
                                saveSetting { settingsRepository.updateShowSlateBefore(enabled) }
                            },
                            onSlateBeforeSecondsChange = { sec ->
                                saveSetting { settingsRepository.updateSlateBeforeSeconds(sec) }
                            },
                            onShowSlateAfterChange = { enabled ->
                                saveSetting { settingsRepository.updateShowSlateAfter(enabled) }
                            },
                            onSlateAfterSecondsChange = { sec ->
                                saveSetting { settingsRepository.updateSlateAfterSeconds(sec) }
                            },
                            onUseCustomBrightnessChange = { enabled ->
                                saveSetting { settingsRepository.updateUseCustomBrightness(enabled) }
                            },
                            onClapBrightnessPercentChange = { percent ->
                                saveSetting { settingsRepository.updateClapBrightnessPercent(percent) }
                            },
                            onVolumeKeyTriggerChange = { enabled ->
                                saveSetting { settingsRepository.updateVolumeKeyTrigger(enabled) }
                            },
                            onStartDelayChange = { seconds ->
                                saveSetting { settingsRepository.updateStartDelaySeconds(seconds) }
                            },
                            onBeepFrequencyChange = { hz ->
                                saveSetting { settingsRepository.updateBeepFrequencyHz(hz) }
                            },
                            onTestBeep = { hz ->
                                if (beepPlayer.prepare(durationMs = 80.0, frequencyHz = hz)) {
                                    beepPlayer.play()
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Impossible d’initialiser le bip audio.")
                                    }
                                }
                            },
                            onAudioOffsetChange = { offsetMs ->
                                saveSetting { settingsRepository.updateAudioOffsetMs(offsetMs) }
                            }
                        )
                    } else {
                        val currentHz = remember(settings.actionCamFps) {
                            displayController.getActiveRefreshRate()
                        }
                        HomeScreen(
                            settings = settings,
                            currentScreenHz = currentHz,
                            onFpsChange = { fps ->
                                saveSetting { settingsRepository.updateActionCamFps(fps) }
                            },
                            onDelayChange = { seconds ->
                                saveSetting { settingsRepository.updateStartDelaySeconds(seconds) }
                            },
                            onFlightInfoChange = { info ->
                                saveSetting { settingsRepository.updateFlightInfo(info) }
                            },
                            onStartClap = {
                                clapController.start(settings)
                            },
                            onOpenSettings = {
                                showSettings = true
                            }
                        )
                    }

                    if (isClapActive) {
                        ClapSequenceOverlay(
                            phase = clapPhase,
                            settings = settings,
                            onCancel = { clapController.cancel() }
                        )
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (
            (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) &&
            latestSettings.volumeKeyTriggerEnabled &&
            !isInSettingsScreen
        ) {
            if (event?.repeatCount == 0) {
                if (clapController.phase.value is ClapPhase.Idle) {
                    clapController.start(latestSettings)
                } else {
                    clapController.cancel()
                }
            }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onPause() {
        super.onPause()
        clapController.cancel()
    }

    override fun onDestroy() {
        onAudioErrorNotify = null
        super.onDestroy()
        clapController.release()
    }

    private fun setImmersiveFullscreen(enabled: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (enabled) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
