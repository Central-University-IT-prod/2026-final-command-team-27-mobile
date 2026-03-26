package com.prod.data.debug.mock

import com.prod.domain.common.PageInfo
import com.prod.domain.conversations.model.Message
import com.prod.domain.conversations.model.MessageDraft
import com.prod.domain.conversations.model.MessagePage
import com.prod.domain.matches.model.Match
import com.prod.domain.matches.model.MatchState
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.PublicProfile
import com.prod.domain.recommendations.model.ActivityOverlap
import com.prod.domain.recommendations.model.Compatibility
import com.prod.domain.recommendations.model.Recommendation
import com.prod.domain.recommendations.model.RecommendationFeed
import com.prod.domain.streak.model.Streak
import kotlin.time.Instant
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate

class DebugMockDataStore {
    private val hiking = LifestyleTag("hiking", "Хайкинг", "🥾")
    private val coffee = LifestyleTag("coffee", "Кофе", "☕")
    private val music = LifestyleTag("music", "Музыка", "🎧")
    private val travel = LifestyleTag("travel", "Путешествия", "✈️")
    private val yoga = LifestyleTag("yoga", "Йога", "🧘")
    private val cinema = LifestyleTag("cinema", "Кино", "🎬")
    private val books = LifestyleTag("books", "Книги", "📚")

    private var availableTags = mutableListOf(
        hiking,
        coffee,
        music,
        travel,
        yoga,
        cinema,
        books
    )

    private var profile = Profile(
        id = Uuid.parse("00000000-0000-0000-0000-000000000101"),
        email = "debug@match.local",
        name = "Алекс",
        birthDate = LocalDate(1998, 4, 12),
        gender = Gender.MALE,
        lookingFor = listOf(Gender.FEMALE),
        streak = 12,
        onboardingComplete = true,
        createdAt = nowMinus(days = 120),
        age = 27,
        bio = "Люблю утренний кофе, прогулки по городу и спонтанные поездки.",
        photoUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=400&q=80",
        selectedTags = listOf(hiking.tag, coffee.tag, music.tag, travel.tag)
    )

    private var streak = Streak(
        count = 12,
        completedToday = true
    )

    private var recommendationRemainingToday = 17

    private val recommendations = mutableListOf(
        recommendation(
            id = "00000000-0000-0000-0000-000000000201",
            name = "София",
            age = 25,
            city = "Москва",
            bio = "Бегаю по утрам, люблю живую музыку и спонтанные поездки за город.",
            photoUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
            tags = listOf(coffee, travel, yoga),
            sharedTags = listOf(coffee, travel),
            interested = true,
            score = 0.94f
        ),
        recommendation(
            id = "00000000-0000-0000-0000-000000000202",
            name = "Марина",
            age = 24,
            city = "Санкт-Петербург",
            bio = "Ищу человека для длинных прогулок, выставок и уютных кинопросмотров.",
            photoUrl = "https://images.unsplash.com/photo-1488426862026-3ee34a7d66df?auto=format&fit=crop&w=400&q=80",
            tags = listOf(cinema, books, coffee),
            sharedTags = listOf(coffee),
            interested = false,
            score = 0.82f
        ),
        recommendation(
            id = "00000000-0000-0000-0000-000000000203",
            name = "Ева",
            age = 26,
            city = "Казань",
            bio = "Обожаю путешествия и всегда за идеи на выходные.",
            photoUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=400&q=80",
            tags = listOf(travel, music, hiking),
            sharedTags = listOf(travel, music, hiking),
            interested = true,
            score = 0.97f
        )
    )

    private val matches = mutableListOf(
        match(
            matchId = "00000000-0000-0000-0000-000000000301",
            profileId = "00000000-0000-0000-0000-000000000401",
            name = "Лиза",
            age = 24,
            photoUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=400&q=80",
            city = "Москва",
            bio = "Люблю выставки, йогу и красивые кофейни.",
            tags = listOf(yoga, coffee, cinema),
            message = "Я знаю отличное место на Патриках, хочешь вечером туда?",
            unreadCount = 3,
            createdAt = nowMinus(days = 4)
        ),
        match(
            matchId = "00000000-0000-0000-0000-000000000302",
            profileId = "00000000-0000-0000-0000-000000000402",
            name = "Аня",
            age = 27,
            photoUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=400&q=80",
            city = "Сочи",
            bio = "Хожу в походы, люблю океан и разговоры до ночи.",
            tags = listOf(hiking, travel, books),
            message = "В субботу у меня мини-трип за город, присоединишься?",
            unreadCount = 0,
            createdAt = nowMinus(days = 2)
        )
    )

    private val messagesByMatchId = mutableMapOf(
        Uuid.parse("00000000-0000-0000-0000-000000000301") to mutableListOf(
            incomingMessage(
                id = "00000000-0000-0000-0000-000000000501",
                senderId = "00000000-0000-0000-0000-000000000401",
                senderName = "Лиза",
                content = "Привет! Как проходит неделя?",
                createdAt = nowMinus(hours = 5)
            ),
            ownMessage(
                id = "00000000-0000-0000-0000-000000000502",
                content = "Привет! Очень активно, но на вечер уже готов к отдыху.",
                createdAt = nowMinus(hours = 4)
            ),
            incomingMessage(
                id = "00000000-0000-0000-0000-000000000503",
                senderId = "00000000-0000-0000-0000-000000000401",
                senderName = "Лиза",
                content = "Я знаю отличное место на Патриках, хочешь вечером туда?",
                createdAt = nowMinus(hours = 2)
            )
        ),
        Uuid.parse("00000000-0000-0000-0000-000000000302") to mutableListOf(
            incomingMessage(
                id = "00000000-0000-0000-0000-000000000504",
                senderId = "00000000-0000-0000-0000-000000000402",
                senderName = "Аня",
                content = "В субботу у меня мини-трип за город, присоединишься?",
                createdAt = nowMinus(hours = 18)
            )
        )
    )

    fun getProfile(): Profile = profile

    fun updateProfile(transform: (Profile) -> Profile): Profile {
        profile = transform(profile)
        return profile
    }

    fun getAvailableTags(): List<LifestyleTag> = listOf(
        *availableTags.toTypedArray()
    )

    fun getStreak(): Streak = streak

    fun incrementStreak(): Streak {
        streak = streak.copy(
            count = streak.count + 1,
            completedToday = true
        )
        return streak
    }

    fun getRecommendationFeed(limit: Int? = null): RecommendationFeed {
        val visible = limit?.let { recommendations.take(it) } ?: recommendations
        return RecommendationFeed(
            recommendations = visible,
            remainingToday = recommendationRemainingToday
        )
    }

    fun loadProfilePreset(
        profile: Profile,
        availableTags: List<LifestyleTag>
    ) {
        this.profile = profile
        this.availableTags.clear()
        this.availableTags.addAll(availableTags)
    }

    fun loadMatchingPreset(feed: RecommendationFeed) {
        recommendations.clear()
        recommendations.addAll(feed.recommendations)
        recommendationRemainingToday = feed.remainingToday
    }

    fun loadChatsPreset(
        matches: List<Match>,
        messagesByMatchId: Map<Uuid, List<Message>>
    ) {
        this.matches.clear()
        this.matches.addAll(matches)
        this.messagesByMatchId.clear()
        messagesByMatchId.forEach { (matchId, messages) ->
            this.messagesByMatchId[matchId] = messages.toMutableList()
        }
    }

    fun loadStreakPreset(streak: Streak) {
        this.streak = streak
    }

    fun getMatches(limit: Int? = null): List<Match> =
        limit?.let { matches.take(it) } ?: matches.toList()

    fun getMatch(matchId: Uuid): Match =
        matches.firstOrNull { it.id == matchId }
            ?: error("Mock match $matchId was not found")

    fun closeMatch(matchId: Uuid) {
        matches.removeAll { it.id == matchId }
        messagesByMatchId.remove(matchId)
    }

    fun getMessages(matchId: Uuid, after: Instant?, limit: Int?): MessagePage {
        val allMessages = messagesByMatchId[matchId].orEmpty()
            .sortedBy(Message::createdAt)
        val filtered = after?.let { boundary ->
            allMessages.filter { it.createdAt > boundary }
        } ?: allMessages
        val visible = limit?.let { filtered.takeLast(it) } ?: filtered

        return MessagePage(
            messages = visible,
            pageInfo = PageInfo(
                total = filtered.size,
                hasMore = limit != null && filtered.size > limit
            )
        )
    }

    fun sendMessage(matchId: Uuid, draft: MessageDraft): Message {
        val newMessage = ownMessage(
            id = Uuid.random().toString(),
            content = draft.content,
            createdAt = Instant.fromEpochMilliseconds(System.currentTimeMillis())
        )
        val current = messagesByMatchId.getOrPut(matchId) { mutableListOf() }
        current += newMessage

        matches.replaceAll { match ->
            if (match.id == matchId) {
                match.copy(lastMessage = newMessage, unreadCount = 0)
            } else {
                match
            }
        }

        return newMessage
    }

    private fun recommendation(
        id: String,
        name: String,
        age: Int,
        city: String,
        bio: String,
        photoUrl: String,
        tags: List<LifestyleTag>,
        sharedTags: List<LifestyleTag>,
        interested: Boolean,
        score: Float
    ): Recommendation {
        return Recommendation(
            profile = PublicProfile(
                id = Uuid.parse(id),
                name = name,
                age = age,
                gender = Gender.FEMALE,
                photoUrl = photoUrl,
                city = city,
                bio = bio,
                tags = tags
            ),
            compatibility = Compatibility(
                sharedTags = sharedTags,
                profileOnlyTags = getAvailableTags().filter { it.tag in profile.selectedTags && it !in sharedTags },
                recommendationOnlyTags = tags.filter { candidateTag ->
                    sharedTags.none { it.tag == candidateTag.tag }
                },
                overlaps = listOf(
                    ActivityOverlap(
                        slot = ActivityOverlap.Slot.MORNING,
                        label = "Утро",
                        profileActivity = "Кофе",
                        recommendationActivity = "Пробежка",
                        aligned = true
                    ),
                    ActivityOverlap(
                        slot = ActivityOverlap.Slot.WEEKEND,
                        label = "Выходные",
                        profileActivity = "Мини-путешествия",
                        recommendationActivity = "Новые места",
                        aligned = true
                    )
                ),
                score = score
            ),
            isInterestedInYou = interested
        )
    }

    private fun match(
        matchId: String,
        profileId: String,
        name: String,
        age: Int,
        photoUrl: String,
        city: String,
        bio: String,
        tags: List<LifestyleTag>,
        message: String,
        unreadCount: Int,
        createdAt: Instant
    ): Match {
        return Match(
            id = Uuid.parse(matchId),
            profile = PublicProfile(
                id = Uuid.parse(profileId),
                name = name,
                age = age,
                gender = Gender.FEMALE,
                photoUrl = photoUrl,
                city = city,
                bio = bio,
                tags = tags
            ),
            state = MatchState.ACTIVE,
            conversationStarters = listOf(
                "Какой у тебя идеальный вечер?",
                "Куда бы ты уехала на выходные?",
                "Что сейчас больше всего вдохновляет?"
            ),
            createdAt = createdAt,
            compatibility = Compatibility(
                sharedTags = tags.take(2),
                profileOnlyTags = listOf(hiking, music),
                recommendationOnlyTags = tags.drop(1),
                overlaps = emptyList(),
                score = 0.91f
            ),
            lastMessage = incomingMessage(
                id = Uuid.random().toString(),
                senderId = profileId,
                senderName = name,
                content = message,
                createdAt = createdAt
            ),
            unreadCount = unreadCount
        )
    }

    private fun ownMessage(
        id: String,
        content: String,
        createdAt: Instant
    ): Message {
        return Message(
            id = Uuid.parse(id),
            senderId = profile.id,
            senderName = profile.name,
            content = content,
            createdAt = createdAt,
            readAt = createdAt
        )
    }

    private fun incomingMessage(
        id: String,
        senderId: String,
        senderName: String,
        content: String,
        createdAt: Instant
    ): Message {
        return Message(
            id = Uuid.parse(id),
            senderId = Uuid.parse(senderId),
            senderName = senderName,
            content = content,
            createdAt = createdAt,
            readAt = null
        )
    }

    private fun nowMinus(days: Int = 0, hours: Int = 0): Instant {
        val millis = System.currentTimeMillis() -
            days * 24L * 60L * 60L * 1000L -
            hours * 60L * 60L * 1000L
        return Instant.fromEpochMilliseconds(millis)
    }
}
