package com.prod.data.debug

import com.prod.data.debug.model.DebugDataSource
import com.prod.data.debug.model.DebugDomain

class DebugDataSourceResolver(
    private val debugPreferences: DebugPreferences
) {
    fun sourceFor(domain: DebugDomain): DebugDataSource =
        debugPreferences.currentSettings().sourceFor(domain)

    fun isMockEnabled(domain: DebugDomain): Boolean =
        debugPreferences.currentSettings().isMockEnabled(domain)

    fun isJsonPresetEnabled(domain: DebugDomain): Boolean =
        debugPreferences.currentSettings().isJsonPresetEnabled(domain)

    fun presetIdFor(domain: DebugDomain): String? =
        debugPreferences.currentSettings().presetIdFor(domain)
}
