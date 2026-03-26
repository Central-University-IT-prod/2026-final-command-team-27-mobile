package com.prod.data.repository.recommendations

import com.prod.data.remote.PhotoUrlResolver
import com.prod.data.remote.TokenStorage
import com.prod.data.remote.generated.apis.RecommendationsApi
import com.prod.data.testutil.RepositoryFixtures
import com.prod.data.testutil.successResponse
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.model.PublicProfile
import com.prod.domain.recommendations.model.ActivityOverlap
import com.prod.domain.recommendations.model.Compatibility
import com.prod.domain.recommendations.model.Recommendation
import com.prod.domain.recommendations.model.RecommendationFeed
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RecommendationsRepositoryImplTest {

    private lateinit var recommendationsApi: RecommendationsApi
    private lateinit var tokenStorage: TokenStorage
    private lateinit var photoUrlResolver: PhotoUrlResolver
    private lateinit var repository: RecommendationsRepositoryImpl

    @Before
    fun setUp() {
        recommendationsApi = mockk(relaxed = true)
        tokenStorage = mockk(relaxed = true)
        photoUrlResolver = PhotoUrlResolver("https://example.com")
        every { tokenStorage.requireToken() } returns RepositoryFixtures.token
        repository = RecommendationsRepositoryImpl(recommendationsApi, tokenStorage, photoUrlResolver)
    }

    @Test
    fun `get recommendations returns mapped feed`() = runTest {
        coEvery { recommendationsApi.getRecommendations(limit = 12) } returns successResponse(
            RepositoryFixtures.recommendationsResponse(dailyRemaining = 12)
        )

        val result = repository.getRecommendations(limit = 12)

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
                remainingToday = 12
            ),
            result
        )
        verify(exactly = 1) { tokenStorage.requireToken() }
    }
}
