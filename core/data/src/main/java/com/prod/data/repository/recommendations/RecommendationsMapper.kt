package com.prod.data.repository.recommendations

import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.generated.models.RecommendationCompatibilityDto
import com.prod.data.remote.generated.models.RecommendationItemDto
import com.prod.data.remote.generated.models.RecommendationParallelDto
import com.prod.data.remote.generated.models.RecommendationTagDto
import com.prod.data.remote.generated.models.RecommendationUserDto
import com.prod.data.remote.generated.models.RecommendationsDataDto
import com.prod.data.repository.auth.AuthMapper
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.PublicProfile
import com.prod.domain.recommendations.model.ActivityOverlap
import com.prod.domain.recommendations.model.Compatibility
import com.prod.domain.recommendations.model.Recommendation
import com.prod.domain.recommendations.model.RecommendationFeed

internal object RecommendationsMapper {

    fun recommendationsDataToDomain(
        api: RecommendationsDataDto,
        photoUrlResolver: PhotoUrlResolver? = null
    ): RecommendationFeed = RecommendationFeed(
        recommendations = api.candidates.map { candidateToDomain(it, photoUrlResolver) },
        remainingToday = api.dailyRemaining
    )

    fun candidateToDomain(
        api: RecommendationItemDto,
        photoUrlResolver: PhotoUrlResolver? = null
    ): Recommendation = Recommendation(
        profile = publicProfileToDomain(api.user, photoUrlResolver),
        compatibility = compatibilityToDomain(api.compatibility),
        isInterestedInYou = api.isInterestedInYou
    )

    fun publicProfileToDomain(
        api: RecommendationUserDto,
        photoUrlResolver: PhotoUrlResolver? = null
    ): PublicProfile = PublicProfile(
        id = api.id,
        name = api.name,
        age = api.age,
        gender = AuthMapper.genderToDomain(api.gender),
        photoUrl = api.photoUrl?.let { photoUrlResolver?.resolve(it) ?: it }.orEmpty(),
        bio = api.bio,
        tags = api.tags.map { lifestyleTagToDomain(it) }
    )

    fun compatibilityToDomain(api: RecommendationCompatibilityDto): Compatibility = Compatibility(
        score = api.score?.toFloat(),
        sharedTags = api.commonTags.map { lifestyleTagToDomain(it) },
        profileOnlyTags = api.userUniqueTags.map { lifestyleTagToDomain(it) },
        recommendationOnlyTags = api.candidateUniqueTags.map { lifestyleTagToDomain(it) },
        overlaps = api.parallels.map { timeParallelToDomain(it) }
    )

    private fun lifestyleTagToDomain(api: RecommendationTagDto): LifestyleTag = LifestyleTag(
        tag = api.tag,
        label = api.label,
        emoji = api.emoji
    )

    private fun timeParallelToDomain(api: RecommendationParallelDto): ActivityOverlap = ActivityOverlap(
        slot = periodStringToSlot(api.period),
        label = api.periodLabel,
        profileActivity = api.userActivity,
        recommendationActivity = api.candidateActivity,
        aligned = api.match
    )

    private fun periodStringToSlot(period: String): ActivityOverlap.Slot = when (period.uppercase()) {
        "MORNING" -> ActivityOverlap.Slot.MORNING
        "AFTERNOON" -> ActivityOverlap.Slot.AFTERNOON
        "EVENING" -> ActivityOverlap.Slot.EVENING
        "FRIDAY" -> ActivityOverlap.Slot.FRIDAY
        "WEEKEND" -> ActivityOverlap.Slot.WEEKEND
        else -> ActivityOverlap.Slot.MORNING
    }
}
