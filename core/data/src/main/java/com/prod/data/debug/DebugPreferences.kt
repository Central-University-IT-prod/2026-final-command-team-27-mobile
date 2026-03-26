package com.prod.data.debug

import android.content.SharedPreferences
import androidx.core.content.edit
import com.prod.data.debug.model.DebugDataSource
import com.prod.data.debug.model.DebugDomain
import com.prod.data.debug.model.DebugSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val DEBUG_PREFS_PREFIX = "debug_source_"
private const val DEBUG_JSON_PRESET_PREFIX = "debug_json_preset_"

interface DebugPreferences {
    val settings: StateFlow<DebugSettings>

    fun currentSettings(): DebugSettings

    fun updateSource(domain: DebugDomain, source: DebugDataSource)

    fun updateJsonPreset(domain: DebugDomain, presetId: String?)

    fun reset()
}

class SharedPrefsDebugPreferences(
    private val sharedPreferences: SharedPreferences
) : DebugPreferences {
    private val _settings = MutableStateFlow(readSettings())

    override val settings: StateFlow<DebugSettings> = _settings.asStateFlow()

    override fun currentSettings(): DebugSettings = _settings.value

    override fun updateSource(domain: DebugDomain, source: DebugDataSource) {
        sharedPreferences.edit {
            putString(prefKey(domain), source.name)
        }
        _settings.value = _settings.value.copy(
            sources = _settings.value.sources + (domain to source)
        )
    }

    override fun updateJsonPreset(domain: DebugDomain, presetId: String?) {
        sharedPreferences.edit {
            if (presetId == null) {
                remove(jsonPresetKey(domain))
            } else {
                putString(jsonPresetKey(domain), presetId)
            }
        }
        _settings.value = _settings.value.copy(
            presetIds = _settings.value.presetIds + (domain to presetId)
        )
    }

    override fun reset() {
        sharedPreferences.edit {
            DebugDomain.entries.forEach { domain ->
                remove(prefKey(domain))
                remove(jsonPresetKey(domain))
            }
        }
        _settings.value = readSettings()
    }

    private fun readSettings(): DebugSettings {
        return DebugSettings(
            sources = DebugDomain.entries.associateWith { domain ->
                sharedPreferences
                    .getString(prefKey(domain), DebugDataSource.LIVE.name)
                    ?.let(DebugDataSource::valueOf)
                    ?: DebugDataSource.LIVE
            },
            presetIds = DebugDomain.entries.associateWith { domain ->
                sharedPreferences.getString(jsonPresetKey(domain), null)
            }
        )
    }

    private fun prefKey(domain: DebugDomain): String =
        DEBUG_PREFS_PREFIX + domain.storageKey

    private fun jsonPresetKey(domain: DebugDomain): String =
        DEBUG_JSON_PRESET_PREFIX + domain.storageKey
}
