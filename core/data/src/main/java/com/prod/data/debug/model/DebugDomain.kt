package com.prod.data.debug.model

enum class DebugDomain(
    val storageKey: String,
    val title: String,
    val description: String
) {
    PROFILE(
        storageKey = "profile",
        title = "Профиль",
        description = "Чтение и обновление профиля"
    ),
    MATCHING(
        storageKey = "matching",
        title = "Мэтчинг",
        description = "Рекомендации, лайки и репорты"
    ),
    CHATS(
        storageKey = "chats",
        title = "Чаты",
        description = "Список матчей, чат и сокеты"
    ),
    STREAK(
        storageKey = "streak",
        title = "Стрик",
        description = "Статус дневной активности"
    );
}
