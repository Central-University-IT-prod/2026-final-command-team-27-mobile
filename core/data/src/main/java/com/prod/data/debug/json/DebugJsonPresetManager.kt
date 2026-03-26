package com.prod.data.debug.json

import com.prod.data.debug.DebugLogger
import com.prod.data.debug.model.DebugDomain
import com.prod.data.debug.model.DebugLogLevel
import com.prod.data.debug.mock.DebugMockDataStore
import com.prod.domain.conversations.model.Message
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
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.time.Instant
import kotlin.uuid.Uuid

sealed interface DebugJsonApplyResult {
    data class Success(
        val presetId: String
    ) : DebugJsonApplyResult

    data class Error(
        val userMessage: String
    ) : DebugJsonApplyResult
}

class DebugJsonPresetManager(
    private val presetRepository: DebugJsonPresetRepository,
    private val mockDataStore: DebugMockDataStore,
    private val debugLogger: DebugLogger
) {
    private val json = Json {
        ignoreUnknownKeys = false
        isLenient = false
    }

    private val appliedPresetIds = mutableMapOf<DebugDomain, String>()

    fun getPresets(domain: DebugDomain) = presetRepository.getPresets(domain)

    fun applyPreset(
        domain: DebugDomain,
        presetId: String
    ): DebugJsonApplyResult {
        val preset = presetRepository.getPresetById(presetId)
            ?: return DebugJsonApplyResult.Error(
                userMessage = "Не удалось найти JSON-пресет для ${domain.title.lowercase()}."
            )
        if (preset.domain != domain) {
            return DebugJsonApplyResult.Error(
                userMessage = "JSON-пресет не относится к ${domain.title.lowercase()}."
            )
        }

        return runCatching {
            val content = presetRepository.readPresetContent(preset)
            when (domain) {
                DebugDomain.PROFILE -> {
                    val dto = json.decodeFromString<ProfilePresetJsonDto>(content)
                    mockDataStore.loadProfilePreset(
                        profile = dto.profile.toDomain(),
                        availableTags = dto.availableTags.map { it.toDomain() }
                    )
                }

                DebugDomain.MATCHING -> {
                    val dto = json.decodeFromString<MatchingPresetJsonDto>(content)
                    mockDataStore.loadMatchingPreset(dto.toDomain())
                }

                DebugDomain.CHATS -> {
                    val dto = json.decodeFromString<ChatsPresetJsonDto>(content)
                    val parsed = dto.toDomain()
                    mockDataStore.loadChatsPreset(
                        matches = parsed.matches,
                        messagesByMatchId = parsed.messagesByMatchId
                    )
                }

                DebugDomain.STREAK -> {
                    val dto = json.decodeFromString<StreakPresetJsonDto>(content)
                    mockDataStore.loadStreakPreset(dto.toDomain())
                }
            }

            appliedPresetIds[domain] = presetId
            debugLogger.client(
                title = "JSON Preset",
                message = "Применён JSON-пресет `${preset.title}` для ${domain.title.lowercase()}",
                source = "DebugJsonPresetManager",
                level = DebugLogLevel.SUCCESS,
                isMock = true
            )
            DebugJsonApplyResult.Success(presetId = presetId)
        }.getOrElse { error ->
            debugLogger.client(
                title = "JSON Preset Error",
                message = "Некорректный формат JSON для ${domain.title.lowercase()}",
                source = "DebugJsonPresetManager",
                level = DebugLogLevel.ERROR,
                details = error.message
            )
            DebugJsonApplyResult.Error(
                userMessage = "Некорректный формат JSON для ${domain.title.lowercase()}."
            )
        }
    }

    fun ensurePresetApplied(
        domain: DebugDomain,
        presetId: String?
    ): Boolean {
        if (presetId.isNullOrBlank()) return false
        if (appliedPresetIds[domain] == presetId) return true
        return applyPreset(domain, presetId) is DebugJsonApplyResult.Success
    }
}

private data class ParsedChatsPreset(
    val matches: List<Match>,
    val messagesByMatchId: Map<Uuid, List<Message>>
)

@Serializable
private data class ProfilePresetJsonDto(
    val availableTags: List<LifestyleTagJsonDto>,
    val profile: ProfileJsonDto
)

@Serializable
private data class MatchingPresetJsonDto(
    val remainingToday: Int,
    val recommendations: List<RecommendationJsonDto>
)

@Serializable
private data class ChatsPresetJsonDto(
    val matches: List<MatchJsonDto>,
    val messagesByMatchId: List<MessagesBucketJsonDto>
)

@Serializable
private data class StreakPresetJsonDto(
    val count: Int,
    val completedToday: Boolean
)

@Serializable
private data class MessagesBucketJsonDto(
    val matchId: String,
    val messages: List<MessageJsonDto>
)

@Serializable
private data class ProfileJsonDto(
    val id: String,
    val email: String,
    val name: String,
    val birthDate: String,
    val gender: String,
    val lookingFor: List<String>,
    val streak: Int,
    val onboardingComplete: Boolean,
    val createdAt: String,
    val age: Int? = null,
    val bio: String? = null,
    val photoUrl: String? = null,
    val selectedTags: List<String> = emptyList()
)

@Serializable
private data class PublicProfileJsonDto(
    val id: String,
    val name: String,
    val age: Int,
    val gender: String,
    val photoUrl: String,
    val city: String? = null,
    val bio: String? = null,
    val tags: List<LifestyleTagJsonDto> = emptyList()
)

@Serializable
private data class LifestyleTagJsonDto(
    val tag: String,
    val label: String,
    val emoji: String = ""
)

@Serializable
private data class RecommendationJsonDto(
    val profile: PublicProfileJsonDto,
    val compatibility: CompatibilityJsonDto,
    val isInterestedInYou: Boolean = false
)

@Serializable
private data class CompatibilityJsonDto(
    val sharedTags: List<LifestyleTagJsonDto>,
    val profileOnlyTags: List<LifestyleTagJsonDto>,
    val recommendationOnlyTags: List<LifestyleTagJsonDto>,
    val overlaps: List<ActivityOverlapJsonDto>,
    val score: Float? = null
)

@Serializable
private data class ActivityOverlapJsonDto(
    val slot: String,
    val label: String,
    val profileActivity: String,
    val recommendationActivity: String,
    val aligned: Boolean
)

@Serializable
private data class MatchJsonDto(
    val id: String,
    val profile: PublicProfileJsonDto,
    val state: String,
    val conversationStarters: List<String> = emptyList(),
    val createdAt: String,
    val compatibility: CompatibilityJsonDto? = null,
    val lastMessage: MessageJsonDto? = null,
    val unreadCount: Int? = null
)

@Serializable
private data class MessageJsonDto(
    val id: String,
    val senderId: String,
    val senderName: String,
    val content: String,
    val createdAt: String,
    val readAt: String? = null
)

private fun ProfilePresetJsonDto.validate() {
    require(availableTags.isNotEmpty()) { "availableTags must not be empty" }
    profile.validate()
}

private fun MatchingPresetJsonDto.validate() {
    require(remainingToday >= 0) { "remainingToday must be non-negative" }
    recommendations.forEach { it.validate() }
}

private fun ChatsPresetJsonDto.validate() {
    matches.forEach { it.validate() }
    messagesByMatchId.forEach { bucket ->
        require(bucket.matchId.isNotBlank()) { "matchId must not be blank" }
        bucket.messages.forEach { it.validate() }
    }
}

private fun StreakPresetJsonDto.validate() {
    require(count >= 0) { "count must be non-negative" }
}

private fun MatchingPresetJsonDto.toDomain(): RecommendationFeed {
    validate()
    return RecommendationFeed(
        recommendations = recommendations.map { it.toDomain() },
        remainingToday = remainingToday
    )
}

private fun ChatsPresetJsonDto.toDomain(): ParsedChatsPreset {
    validate()
    return ParsedChatsPreset(
        matches = matches.map { it.toDomain() },
        messagesByMatchId = messagesByMatchId.associate { bucket ->
            bucket.matchId.toUuid("matchId") to bucket.messages.map { it.toDomain() }
        }
    )
}

private fun StreakPresetJsonDto.toDomain(): Streak {
    validate()
    return Streak(
        count = count,
        completedToday = completedToday
    )
}

private fun ProfileJsonDto.validate() {
    require(name.isNotBlank()) { "profile.name must not be blank" }
    require(streak >= 0) { "profile.streak must be non-negative" }
}

private fun RecommendationJsonDto.validate() {
    profile.validate()
}

private fun MatchJsonDto.validate() {
    profile.validate()
    require(unreadCount == null || unreadCount >= 0) { "unreadCount must be non-negative" }
    lastMessage?.validate()
}

private fun MessageJsonDto.validate() {
    require(senderName.isNotBlank()) { "senderName must not be blank" }
    require(content.isNotBlank()) { "content must not be blank" }
}

private fun PublicProfileJsonDto.validate() {
    require(name.isNotBlank()) { "publicProfile.name must not be blank" }
    require(age >= 18) { "publicProfile.age must be at least 18" }
}

private fun ProfileJsonDto.toDomain(): Profile {
    validate()
    return Profile(
        id = id.toUuid("profile.id"),
        email = email.requireValue("profile.email"),
        name = name.requireValue("profile.name"),
        birthDate = birthDate.toLocalDate("profile.birthDate"),
        gender = gender.toGender("profile.gender"),
        lookingFor = lookingFor.map { it.toGender("profile.lookingFor") },
        streak = streak,
        onboardingComplete = onboardingComplete,
        createdAt = createdAt.toInstant("profile.createdAt"),
        age = age,
        bio = bio,
        photoUrl = photoUrl,
        selectedTags = selectedTags
    )
}

private fun LifestyleTagJsonDto.toDomain(): LifestyleTag =
    LifestyleTag(
        tag = tag.requireValue("tag"),
        label = label.requireValue("label"),
        emoji = emoji
    )

private fun PublicProfileJsonDto.toDomain(): PublicProfile {
    validate()
    return PublicProfile(
        id = id.toUuid("publicProfile.id"),
        name = name.requireValue("publicProfile.name"),
        age = age,
        gender = gender.toGender("publicProfile.gender"),
        photoUrl = photoUrl.requireValue("publicProfile.photoUrl"),
        city = city,
        bio = bio,
        tags = tags.map { it.toDomain() }
    )
}

private fun RecommendationJsonDto.toDomain(): Recommendation {
    validate()
    return Recommendation(
        profile = profile.toDomain(),
        compatibility = compatibility.toDomain(),
        isInterestedInYou = isInterestedInYou
    )
}

private fun CompatibilityJsonDto.toDomain(): Compatibility =
    Compatibility(
        sharedTags = sharedTags.map { it.toDomain() },
        profileOnlyTags = profileOnlyTags.map { it.toDomain() },
        recommendationOnlyTags = recommendationOnlyTags.map { it.toDomain() },
        overlaps = overlaps.map { it.toDomain() },
        score = score
    )

private fun ActivityOverlapJsonDto.toDomain(): ActivityOverlap =
    ActivityOverlap(
        slot = runCatching {
            ActivityOverlap.Slot.valueOf(slot.uppercase())
        }.getOrElse { error("Unknown activity overlap slot: $slot") },
        label = label.requireValue("activityOverlap.label"),
        profileActivity = profileActivity.requireValue("activityOverlap.profileActivity"),
        recommendationActivity = recommendationActivity.requireValue("activityOverlap.recommendationActivity"),
        aligned = aligned
    )

private fun MatchJsonDto.toDomain(): Match {
    validate()
    return Match(
        id = id.toUuid("match.id"),
        profile = profile.toDomain(),
        state = runCatching { MatchState.valueOf(state.uppercase()) }
            .getOrElse { error("Unknown match state: $state") },
        conversationStarters = conversationStarters,
        createdAt = createdAt.toInstant("match.createdAt"),
        compatibility = compatibility?.toDomain(),
        lastMessage = lastMessage?.toDomain(),
        unreadCount = unreadCount
    )
}

private fun MessageJsonDto.toDomain(): Message {
    validate()
    return Message(
        id = id.toUuid("message.id"),
        senderId = senderId.toUuid("message.senderId"),
        senderName = senderName.requireValue("message.senderName"),
        content = content.requireValue("message.content"),
        createdAt = createdAt.toInstant("message.createdAt"),
        readAt = readAt?.toInstant("message.readAt")
    )
}

private fun String.requireValue(field: String): String {
    require(isNotBlank()) { "$field must not be blank" }
    return this
}

private fun String.toUuid(field: String): Uuid =
    runCatching { Uuid.parse(this) }
        .getOrElse { error("Invalid UUID in $field: $this") }

private fun String.toInstant(field: String): Instant =
    runCatching { Instant.parse(this) }
        .getOrElse { error("Invalid instant in $field: $this") }

private fun String.toLocalDate(field: String): LocalDate =
    runCatching { LocalDate.parse(this) }
        .getOrElse { error("Invalid date in $field: $this") }

private fun String.toGender(field: String): Gender =
    runCatching {
        Gender.valueOf(uppercase())
    }.getOrElse { error("Invalid gender in $field: $this") }
