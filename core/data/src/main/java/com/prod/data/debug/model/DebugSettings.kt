package com.prod.data.debug.model

data class DebugSettings(
    val sources: Map<DebugDomain, DebugDataSource> = DebugDomain.entries.associateWith {
        DebugDataSource.LIVE
    },
    val presetIds: Map<DebugDomain, String?> = DebugDomain.entries.associateWith { null }
) {
    fun sourceFor(domain: DebugDomain): DebugDataSource =
        sources[domain] ?: DebugDataSource.LIVE

    fun isMockEnabled(domain: DebugDomain): Boolean =
        sourceFor(domain) == DebugDataSource.MOCK

    fun isJsonPresetEnabled(domain: DebugDomain): Boolean =
        sourceFor(domain) == DebugDataSource.JSON_PRESET

    fun presetIdFor(domain: DebugDomain): String? =
        presetIds[domain]

    fun activeMockCount(): Int = sources.values.count { it == DebugDataSource.MOCK }

    fun activeJsonPresetCount(): Int =
        sources.values.count { it == DebugDataSource.JSON_PRESET }
}
