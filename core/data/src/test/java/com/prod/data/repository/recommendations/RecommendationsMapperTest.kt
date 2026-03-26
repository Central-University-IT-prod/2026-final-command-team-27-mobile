package com.prod.data.repository.recommendations

import com.prod.data.remote.generated.models.RecommendationCompatibilityDto
import com.prod.data.testutil.RepositoryFixtures
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.PublicProfile
import com.prod.domain.recommendations.model.ActivityOverlap
import com.prod.domain.recommendations.model.Compatibility
import com.prod.domain.recommendations.model.Recommendation
import com.prod.domain.recommendations.model.RecommendationFeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RecommendationsMapperTest {

    @Test
    fun `publicProfileToDomain maps profile fields`() {
        val result = RecommendationsMapper.publicProfileToDomain(
            RepositoryFixtures.recommendationUser(
                gender = com.prod.data.remote.generated.models.Gender.MALE,
                bio = null
            )
        )

        assertEquals(
            PublicProfile(
                id = RepositoryFixtures.partnerId,
                name = "Jamie",
                age = 27,
                gender = Gender.MALE,
                photoUrl = "https://example.com/partner.jpg",
                bio = null,
                tags = listOf(
                    LifestyleTag(tag = "coffee", label = "Coffee", emoji = "coffee"),
                    LifestyleTag(tag = "music", label = "Music", emoji = "music")
                )
            ),
            result
        )
    }

    @Test
    fun `compatibilityToDomain maps all overlap periods and nullable score`() {
        val result = RecommendationsMapper.compatibilityToDomain(
            RecommendationCompatibilityDto(
                commonTags = listOf(RepositoryFixtures.recommendationTag("coffee", "Coffee")),
                userUniqueTags = listOf(RepositoryFixtures.recommendationTag("music", "Music")),
                candidateUniqueTags = listOf(RepositoryFixtures.recommendationTag("travel", "Travel")),
                parallels = listOf(
                    RepositoryFixtures.recommendationParallel(period = "MORNING", periodLabel = "Morning"),
                    RepositoryFixtures.recommendationParallel(period = "AFTERNOON", periodLabel = "Afternoon"),
                    RepositoryFixtures.recommendationParallel(period = "EVENING", periodLabel = "Evening"),
                    RepositoryFixtures.recommendationParallel(period = "FRIDAY", periodLabel = "Friday"),
                    RepositoryFixtures.recommendationParallel(period = "WEEKEND", periodLabel = "Weekend")
                ),
                score = null
            )
        )

        assertNull(result.score)
        assertEquals(
            listOf(
                ActivityOverlap.Slot.MORNING,
                ActivityOverlap.Slot.AFTERNOON,
                ActivityOverlap.Slot.EVENING,
                ActivityOverlap.Slot.FRIDAY,
                ActivityOverlap.Slot.WEEKEND
            ),
            result.overlaps.map { it.slot }
        )
        assertEquals(LifestyleTag(tag = "coffee", label = "Coffee", emoji = "coffee"), result.sharedTags.single())
        assertEquals(LifestyleTag(tag = "music", label = "Music", emoji = "music"), result.profileOnlyTags.single())
        assertEquals(LifestyleTag(tag = "travel", label = "Travel", emoji = "travel"), result.recommendationOnlyTags.single())
    }

    @Test
    fun `recommendationsDataToDomain maps feed`() {
        val result = RecommendationsMapper.recommendationsDataToDomain(
            RepositoryFixtures.recommendationsResponse(dailyRemaining = 9).data
        )

        assertEquals(
            RecommendationFeed(
                recommendations = listOf(
                    Recommendation(
                        profile = PublicProfile(
                            id = RepositoryFixtures.partnerId,
                            name = "Jamie",
                            age = 27,
                            gender = Gender.FEMALE,
                            photoUrl = "https://example.com/partner.jpg",
                            bio = "Partner bio",
                            tags = listOf(
                                LifestyleTag(tag = "coffee", label = "Coffee", emoji = "coffee"),
                                LifestyleTag(tag = "music", label = "Music", emoji = "music")
                            )
                        ),
                        compatibility = Compatibility(
                            score = 0.87f,
                            sharedTags = listOf(LifestyleTag(tag = "coffee", label = "Coffee", emoji = "coffee")),
                            profileOnlyTags = listOf(LifestyleTag(tag = "music", label = "Music", emoji = "music")),
                            recommendationOnlyTags = listOf(LifestyleTag(tag = "travel", label = "Travel", emoji = "travel")),
                            overlaps = listOf(
                                ActivityOverlap(
                                    slot = ActivityOverlap.Slot.MORNING,
                                    label = "Morning",
                                    profileActivity = "Gym",
                                    recommendationActivity = "Run",
                                    aligned = true
                                )
                            )
                        )
                    )
                ),
                remainingToday = 9
            ),
            result
        )
    }
}
