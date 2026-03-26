package com.prod.data.testutil

import com.prod.data.remote.generated.models.AuthTokensData
import com.prod.data.remote.generated.models.AuthTokensResponseDto
import com.prod.data.remote.generated.models.BlockResponseDto
import com.prod.data.remote.generated.models.BlockResult
import com.prod.data.remote.generated.models.Gender
import com.prod.data.remote.generated.models.HealthResponseDto
import com.prod.data.remote.generated.models.InteractionResponseDto
import com.prod.data.remote.generated.models.InteractionResult
import com.prod.data.remote.generated.models.MatchLastMessage
import com.prod.data.remote.generated.models.MatchPartner
import com.prod.data.remote.generated.models.MatchResponseDto
import com.prod.data.remote.generated.models.MatchSummary
import com.prod.data.remote.generated.models.MatchesListData
import com.prod.data.remote.generated.models.MatchesListMeta
import com.prod.data.remote.generated.models.MatchesListResponseDto
import com.prod.data.remote.generated.models.MessageItem
import com.prod.data.remote.generated.models.MessagesPage
import com.prod.data.remote.generated.models.MessagesPageMeta
import com.prod.data.remote.generated.models.MessagesResponseDto
import com.prod.data.remote.generated.models.MyProfile
import com.prod.data.remote.generated.models.ProfileResponseDto
import com.prod.data.remote.generated.models.UserProfile
import com.prod.data.remote.generated.models.UserProfileResponseDto
import com.prod.data.remote.generated.models.RecommendationCompatibilityDto
import com.prod.data.remote.generated.models.RecommendationItemDto
import com.prod.data.remote.generated.models.RecommendationParallelDto
import com.prod.data.remote.generated.models.RecommendationResponseDto
import com.prod.data.remote.generated.models.RecommendationTagDto
import com.prod.data.remote.generated.models.RecommendationUserDto
import com.prod.data.remote.generated.models.RecommendationsDataDto
import com.prod.data.remote.generated.models.ReportResponseDto
import com.prod.data.remote.generated.models.ReportResult
import com.prod.data.remote.generated.models.SendMessageResponseDto
import com.prod.data.remote.generated.models.UnmatchResponseDto
import com.prod.data.remote.generated.models.UnmatchResult
import com.prod.data.remote.generated.models.UploadPhotoResponseDto
import com.prod.data.remote.generated.models.UploadPhotoResult
import kotlinx.datetime.LocalDate
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal object RepositoryFixtures {

    val userId: Uuid = Uuid.parse("11111111-1111-1111-1111-111111111111")
    val partnerId: Uuid = Uuid.parse("22222222-2222-2222-2222-222222222222")
    val targetUserId: Uuid = Uuid.parse("33333333-3333-3333-3333-333333333333")
    val matchId: Uuid = Uuid.parse("44444444-4444-4444-4444-444444444444")
    val messageId: Uuid = Uuid.parse("55555555-5555-5555-5555-555555555555")
    val reportId: Uuid = Uuid.parse("66666666-6666-6666-6666-666666666666")

    val birthDate: LocalDate = LocalDate.parse("1996-04-12")
    val createdAt: Instant = Instant.parse("2026-03-15T10:15:30Z")
    val updatedAt: Instant = Instant.parse("2026-03-15T11:45:00Z")

    const val token = "token-123"

    fun authResponse(
        token: String = RepositoryFixtures.token,
        userId: Uuid = this.userId,
        onboardingComplete: Boolean = true
    ): AuthTokensResponseDto = AuthTokensResponseDto(
        data = AuthTokensData(
            token = token,
            userId = userId,
            onboardingComplete = onboardingComplete
        )
    )

    fun myProfile(
        id: Uuid = userId,
        email: String = "user@example.com",
        name: String = "Alex",
        birthDate: LocalDate = this.birthDate,
        gender: MyProfile.Gender = MyProfile.Gender.MALE,
        lookingFor: List<MyProfile.LookingFor> = listOf(MyProfile.LookingFor.FEMALE),
        streak: Int = 7,
        onboardingComplete: Boolean = true,
        createdAt: Instant = this.createdAt,
        age: Int = 29,
        bio: String? = "About Alex",
        photoUrl: String? = "https://example.com/photo.jpg"
    ): MyProfile = MyProfile(
        id = id,
        email = email,
        name = name,
        birthDate = birthDate,
        gender = gender,
        lookingFor = lookingFor,
        streak = streak,
        onboardingComplete = onboardingComplete,
        createdAt = createdAt,
        age = age,
        bio = bio,
        photoUrl = photoUrl,
        selectedTags = emptyList()
    )

    fun myProfileResponse(profile: MyProfile = myProfile()): ProfileResponseDto =
        ProfileResponseDto(data = profile)

    fun userProfile(
        id: Uuid = userId,
        email: String = "user@example.com",
        name: String = "Alex",
        birthDate: LocalDate = this.birthDate,
        gender: UserProfile.Gender = UserProfile.Gender.MALE,
        lookingFor: List<UserProfile.LookingFor> = listOf(UserProfile.LookingFor.FEMALE),
        streak: Int = 7,
        onboardingComplete: Boolean = true,
        createdAt: Instant = this.createdAt,
        age: Int? = 29,
        bio: String? = "About Alex",
        photoUrl: String? = "https://example.com/photo.jpg"
    ): UserProfile = UserProfile(
        id = id,
        email = email,
        name = name,
        birthDate = birthDate,
        gender = gender,
        lookingFor = lookingFor,
        streak = streak,
        onboardingComplete = onboardingComplete,
        createdAt = createdAt,
        age = age,
        bio = bio,
        photoUrl = photoUrl
    )

    fun userProfileResponse(profile: UserProfile = userProfile()): UserProfileResponseDto =
        UserProfileResponseDto(data = profile)

    fun matchPartner(
        id: Uuid = partnerId,
        name: String = "Jamie",
        age: Int = 27,
        gender: MatchPartner.Gender = MatchPartner.Gender.FEMALE,
        photoUrl: String? = "https://example.com/partner.jpg",
        bio: String? = "Partner bio"
    ): MatchPartner = MatchPartner(
        id = id,
        name = name,
        age = age,
        gender = gender,
        photoUrl = photoUrl,
        bio = bio
    )

    fun recommendationUser(
        id: Uuid = partnerId,
        name: String = "Jamie",
        age: Int = 27,
        gender: Gender = Gender.FEMALE,
        photoUrl: String? = "https://example.com/partner.jpg",
        bio: String? = "Partner bio",
        tags: List<RecommendationTagDto> = listOf(
            recommendationTag("coffee", "Coffee"),
            recommendationTag("music", "Music")
        )
    ): RecommendationUserDto = RecommendationUserDto(
        id = id,
        name = name,
        age = age,
        gender = gender,
        photoUrl = photoUrl,
        bio = bio,
        tags = tags
    )

    fun recommendationTag(
        tag: String = "coffee",
        label: String = "Coffee"
    ): RecommendationTagDto = RecommendationTagDto(
        tag = tag,
        label = label,
        emoji = tag
    )

    fun recommendationParallel(
        period: String = "MORNING",
        periodLabel: String = "Morning",
        userActivity: String = "Gym",
        candidateActivity: String = "Run",
        match: Boolean = true
    ): RecommendationParallelDto = RecommendationParallelDto(
        period = period,
        periodLabel = periodLabel,
        userActivity = userActivity,
        candidateActivity = candidateActivity,
        match = match
    )

    fun compatibility(score: Double? = 0.87): RecommendationCompatibilityDto =
        RecommendationCompatibilityDto(
            commonTags = listOf(recommendationTag("coffee", "Coffee")),
            userUniqueTags = listOf(recommendationTag("music", "Music")),
            candidateUniqueTags = listOf(recommendationTag("travel", "Travel")),
            parallels = listOf(recommendationParallel()),
            score = score
        )

    fun matchLastMessage(
        id: Uuid = messageId,
        senderId: Uuid = userId,
        senderName: String = "Alex",
        content: String = "Hello there",
        createdAt: Instant = this.createdAt
    ): MatchLastMessage = MatchLastMessage(
        id = id,
        senderId = senderId,
        senderName = senderName,
        content = content,
        createdAt = createdAt
    )

    fun messageItem(
        id: Uuid = messageId,
        senderId: Uuid = userId,
        senderName: String = "Alex",
        content: String = "Hello there",
        createdAt: Instant = this.createdAt,
        readAt: Instant? = null
    ): MessageItem = MessageItem(
        id = id,
        senderId = senderId,
        senderName = senderName,
        content = content,
        createdAt = createdAt,
        readAt = readAt
    )

    fun messagesResponse(
        messages: List<MessageItem> = listOf(messageItem()),
        total: Int = 1,
        hasMore: Boolean = false
    ): MessagesResponseDto = MessagesResponseDto(
        data = MessagesPage(
            messages = messages,
            meta = MessagesPageMeta(total = total, hasMore = hasMore)
        )
    )

    fun sendMessageResponse(message: MessageItem = messageItem()): SendMessageResponseDto =
        SendMessageResponseDto(data = message)

    fun healthResponse(
        status: String = "OK",
        db: String = "CONNECTED",
        ml: String? = "AVAILABLE",
        uptime: Long = 321,
        version: String? = "1.0.0"
    ): HealthResponseDto = HealthResponseDto(
        status = status,
        db = db,
        uptime = uptime,
        ml = ml,
        version = version
    )

    fun interactionResponse(
        result: InteractionResult.Result = InteractionResult.Result.NOTED,
        matchId: Uuid? = null
    ): InteractionResponseDto = InteractionResponseDto(
        data = InteractionResult(
            result = result,
            matchId = matchId
        )
    )

    fun matchSummary(
        id: Uuid = matchId,
        partner: MatchPartner = matchPartner(),
        status: MatchSummary.Status = MatchSummary.Status.ACTIVE,
        conversationStarters: List<String>? = listOf("Coffee or tea?"),
        createdAt: Instant = this.createdAt,
        lastMessage: MatchLastMessage? = null,
        unreadCount: Int = 2
    ): MatchSummary = MatchSummary(
        id = id,
        partner = partner,
        status = status,
        conversationStarters = conversationStarters,
        createdAt = createdAt,
        compatibility = null,
        lastMessage = lastMessage,
        unreadCount = unreadCount
    )

    fun matchListResponse(
        matches: List<MatchSummary> = listOf(matchSummary()),
        total: Int = 1,
        hasMore: Boolean = false
    ): MatchesListResponseDto = MatchesListResponseDto(
        data = MatchesListData(
            matches = matches,
            meta = MatchesListMeta(total = total, hasMore = hasMore)
        )
    )

    fun matchDetailResponse(match: MatchSummary = matchSummary()): MatchResponseDto =
        MatchResponseDto(data = match)

    fun unmatchResponse(closed: Boolean = true): UnmatchResponseDto =
        UnmatchResponseDto(
            data = UnmatchResult(closed = closed)
        )

    fun photoUploadResponse(url: String = "https://example.com/photo.png"): UploadPhotoResponseDto =
        UploadPhotoResponseDto(
            data = UploadPhotoResult(photoUrl = url)
        )

    fun recommendationItem(
        user: RecommendationUserDto = recommendationUser(),
        compatibility: RecommendationCompatibilityDto = this.compatibility(),
        isInterestedInYou: Boolean = false
    ): RecommendationItemDto = RecommendationItemDto(
        user = user,
        compatibility = compatibility,
        isInterestedInYou = isInterestedInYou
    )

    fun recommendationsResponse(
        candidates: List<RecommendationItemDto> = listOf(recommendationItem()),
        dailyRemaining: Int = 4,
        pendingLikes: Int = 0
    ): RecommendationResponseDto = RecommendationResponseDto(
        data = RecommendationsDataDto(
            candidates = candidates,
            dailyRemaining = dailyRemaining,
            pendingLikes = pendingLikes
        )
    )

    fun blockResponse(
        blocked: Boolean = true,
        matchClosed: Boolean = false
    ): BlockResponseDto = BlockResponseDto(
        data = BlockResult(
            blocked = blocked,
            matchClosed = matchClosed
        )
    )

    fun reportResponse(reportId: Uuid = this.reportId): ReportResponseDto =
        ReportResponseDto(
            data = ReportResult(reportId = reportId)
        )
}
