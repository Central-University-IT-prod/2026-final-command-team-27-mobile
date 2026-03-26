package com.prod.data.debug.json

import android.content.Context
import com.prod.data.debug.json.model.DebugJsonPreset
import com.prod.data.debug.model.DebugDomain

class DebugJsonPresetRepository(
    private val context: Context
) {
    private val presets = listOf(
        DebugJsonPreset(
            id = "profile_default",
            domain = DebugDomain.PROFILE,
            title = "Профиль по умолчанию",
            assetPath = "debug-json/profile/default.json"
        ),
        DebugJsonPreset(
            id = "profile_rich",
            domain = DebugDomain.PROFILE,
            title = "Насыщенный профиль",
            assetPath = "debug-json/profile/rich_profile.json"
        ),
        DebugJsonPreset(
            id = "matching_default",
            domain = DebugDomain.MATCHING,
            title = "Базовая лента",
            assetPath = "debug-json/matching/default_feed.json"
        ),
        DebugJsonPreset(
            id = "matching_empty",
            domain = DebugDomain.MATCHING,
            title = "Пустая лента",
            assetPath = "debug-json/matching/empty_feed.json"
        ),
        DebugJsonPreset(
            id = "chats_default",
            domain = DebugDomain.CHATS,
            title = "Список чатов",
            assetPath = "debug-json/chats/default_chats.json"
        ),
        DebugJsonPreset(
            id = "chats_empty",
            domain = DebugDomain.CHATS,
            title = "Пустые чаты",
            assetPath = "debug-json/chats/empty_chats.json"
        ),
        DebugJsonPreset(
            id = "streak_active",
            domain = DebugDomain.STREAK,
            title = "Активный стрик",
            assetPath = "debug-json/streak/active.json"
        ),
        DebugJsonPreset(
            id = "streak_zero",
            domain = DebugDomain.STREAK,
            title = "Нулевой стрик",
            assetPath = "debug-json/streak/zero.json"
        )
    )

    fun getPresets(domain: DebugDomain): List<DebugJsonPreset> =
        presets.filter { it.domain == domain }

    fun getPresetById(id: String): DebugJsonPreset? =
        presets.firstOrNull { it.id == id }

    fun readPresetContent(preset: DebugJsonPreset): String =
        context.assets.open(preset.assetPath).bufferedReader().use { it.readText() }
}
