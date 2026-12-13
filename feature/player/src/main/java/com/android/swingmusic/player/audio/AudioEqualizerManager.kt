package com.android.swingmusic.player.audio

import android.content.Context
import android.media.audiofx.Equalizer
import androidx.media3.common.C
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import kotlin.math.roundToInt

data class EqualizerBand(
    val index: Int,
    val centerFrequencyHz: Int,
    val levelMillibels: Int
)

data class EqualizerState(
    val isAvailable: Boolean = false,
    val isEnabled: Boolean = false,
    val bands: List<EqualizerBand> = emptyList(),
    val minLevelMillibels: Int = -1500,
    val maxLevelMillibels: Int = 1500,
    val presets: List<String> = emptyList(),
    val selectedPreset: Int? = null,
    val errorMessage: String? = "Inicie a reprodução para ativar o equalizador."
)

object AudioEqualizerManager {
    private const val PREFERENCES_NAME = "cajumusic_equalizer"
    private const val ENABLED_KEY = "enabled"
    private const val PRESET_KEY = "preset"
    private const val BAND_KEY_PREFIX = "band_"

    private val lock = Any()
    private val mutableState = MutableStateFlow(EqualizerState())
    private var equalizer: Equalizer? = null
    private var sessionId: Int? = null
    private var preferences: android.content.SharedPreferences? = null

    val state: StateFlow<EqualizerState> = mutableState.asStateFlow()

    fun attach(context: Context, audioSessionId: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET) return

        synchronized(lock) {
            if (sessionId == audioSessionId && equalizer != null) return
            releaseEffect()

            var effect: Equalizer? = null
            try {
                val appContext = context.applicationContext
                val prefs = appContext.getSharedPreferences(
                    PREFERENCES_NAME,
                    Context.MODE_PRIVATE
                )
                val createdEffect = Equalizer(0, audioSessionId)
                effect = createdEffect
                val range = createdEffect.bandLevelRange
                val bandCount = createdEffect.numberOfBands.toInt()
                if (bandCount == 0) {
                    createdEffect.release()
                    mutableState.value = EqualizerState(
                        errorMessage = "O dispositivo não disponibilizou bandas de equalização."
                    )
                    return
                }

                val presetCount = createdEffect.numberOfPresets.toInt()
                val presets = (0 until presetCount).map {
                    createdEffect.getPresetName(it.toShort())
                }
                val savedPreset = prefs.getInt(PRESET_KEY, -1)
                    .takeIf { it in presets.indices }
                if (savedPreset != null) createdEffect.usePreset(savedPreset.toShort())

                val bands = (0 until bandCount).map { index ->
                    val defaultLevel = createdEffect.getBandLevel(index.toShort()).toInt()
                    val level = prefs.getInt("$BAND_KEY_PREFIX$index", defaultLevel)
                        .coerceIn(range[0].toInt(), range[1].toInt())
                    createdEffect.setBandLevel(index.toShort(), level.toShort())
                    EqualizerBand(
                        index = index,
                        centerFrequencyHz = createdEffect.getCenterFreq(index.toShort()) / 1000,
                        levelMillibels = level
                    )
                }
                val enabled = prefs.getBoolean(ENABLED_KEY, false)
                createdEffect.enabled = enabled

                this.equalizer = createdEffect
                this.sessionId = audioSessionId
                this.preferences = prefs
                mutableState.value = EqualizerState(
                    isAvailable = true,
                    isEnabled = enabled,
                    bands = bands,
                    minLevelMillibels = range[0].toInt(),
                    maxLevelMillibels = range[1].toInt(),
                    presets = presets,
                    selectedPreset = savedPreset,
                    errorMessage = null
                )
            } catch (error: IllegalArgumentException) {
                effect?.release()
                setUnavailable(error)
            } catch (error: IllegalStateException) {
                effect?.release()
                setUnavailable(error)
            } catch (error: UnsupportedOperationException) {
                effect?.release()
                setUnavailable(error)
            } catch (error: SecurityException) {
                effect?.release()
                setUnavailable(error)
            }
        }
    }

    fun setEnabled(enabled: Boolean) {
        synchronized(lock) {
            val effect = equalizer ?: return
            try {
                effect.enabled = enabled
                preferences?.edit()?.putBoolean(ENABLED_KEY, enabled)?.apply()
                mutableState.value = mutableState.value.copy(
                    isEnabled = enabled,
                    errorMessage = null
                )
            } catch (error: IllegalArgumentException) {
                setOperationError()
            } catch (error: IllegalStateException) {
                setOperationError()
            } catch (error: UnsupportedOperationException) {
                setOperationError()
            } catch (error: SecurityException) {
                setOperationError()
            }
        }
    }

    fun setBandLevel(index: Int, levelMillibels: Float) {
        synchronized(lock) {
            val effect = equalizer ?: return
            val currentState = mutableState.value
            if (currentState.bands.none { it.index == index }) return
            val level = levelMillibels.roundToInt()
                .coerceIn(currentState.minLevelMillibels, currentState.maxLevelMillibels)
            try {
                effect.setBandLevel(index.toShort(), level.toShort())
                preferences?.edit()
                    ?.putInt("$BAND_KEY_PREFIX$index", level)
                    ?.putInt(PRESET_KEY, -1)
                    ?.apply()
                mutableState.value = currentState.copy(
                    bands = currentState.bands.map {
                        if (it.index == index) it.copy(levelMillibels = level) else it
                    },
                    selectedPreset = null,
                    errorMessage = null
                )
            } catch (error: IllegalArgumentException) {
                setOperationError()
            } catch (error: IllegalStateException) {
                setOperationError()
            } catch (error: UnsupportedOperationException) {
                setOperationError()
            } catch (error: SecurityException) {
                setOperationError()
            }
        }
    }

    fun selectPreset(index: Int) {
        synchronized(lock) {
            val effect = equalizer ?: return
            if (index !in mutableState.value.presets.indices) return

            try {
                effect.usePreset(index.toShort())
                val currentState = mutableState.value
                val bands = currentState.bands.map { band ->
                    val level = effect.getBandLevel(band.index.toShort()).toInt()
                    preferences?.edit()
                        ?.putInt("$BAND_KEY_PREFIX${band.index}", level)
                        ?.apply()
                    band.copy(levelMillibels = level)
                }
                preferences?.edit()?.putInt(PRESET_KEY, index)?.apply()
                mutableState.value = currentState.copy(
                    bands = bands,
                    selectedPreset = index,
                    errorMessage = null
                )
            } catch (error: IllegalArgumentException) {
                setOperationError()
            } catch (error: IllegalStateException) {
                setOperationError()
            } catch (error: UnsupportedOperationException) {
                setOperationError()
            } catch (error: SecurityException) {
                setOperationError()
            }
        }
    }

    fun detach() {
        synchronized(lock) {
            releaseEffect()
            mutableState.value = EqualizerState()
        }
    }

    private fun setUnavailable(error: Throwable) {
        Timber.w(error, "Android audio equalizer could not be attached")
        releaseEffect()
        mutableState.value = EqualizerState(
            errorMessage = "O equalizador não é compatível com esta saída de áudio."
        )
    }

    private fun setOperationError() {
        Timber.w("Android audio equalizer operation failed")
        mutableState.value = mutableState.value.copy(
            errorMessage = "Não foi possível aplicar o ajuste de equalização."
        )
    }

    private fun releaseEffect() {
        equalizer?.release()
        equalizer = null
        sessionId = null
        preferences = null
    }
}
