package com.prod.data.debug.json.model

import com.prod.data.debug.model.DebugDomain

data class DebugJsonPreset(
    val id: String,
    val domain: DebugDomain,
    val title: String,
    val assetPath: String
)
