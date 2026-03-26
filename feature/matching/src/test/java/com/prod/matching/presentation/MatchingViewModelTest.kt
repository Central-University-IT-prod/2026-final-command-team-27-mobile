package com.prod.matching.presentation

import com.prod.core.testing.MainDispatcherRule
import com.prod.designkit.components.swipe.SwipeDirection
import com.prod.domain.interactions.model.ReactionAction
import com.prod.domain.interactions.model.ReactionOutcome
import com.prod.domain.interactions.usecase.ReactUseCase
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.repository.ProfileRepository
import com.prod.domain.profile.model.PublicProfile
import com.prod.domain.recommendations.model.Compatibility
import com.prod.domain.recommendations.model.Recommendation
import com.prod.domain.recommendations.model.RecommendationFeed
import com.prod.domain.recommendations.usecase.GetRecommendationsUseCase
import com.prod.domain.safety.model.Complaint
import com.prod.domain.safety.model.ComplaintReason
import com.prod.domain.safety.model.ComplaintReceipt
import com.prod.domain.safety.usecase.ReportUserUseCase
import com.prod.domain.streak.model.Streak
import com.prod.domain.streak.usecase.GetStreakUseCase
import com.prod.domain.streak.usecase.IncrementStreakUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalUuidApi::class)
class MatchingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var getRecommendationsUseCase: GetRecommendationsUseCase
    private lateinit var reactUseCase: ReactUseCase
    private lateinit var reportUserUseCase: ReportUserUseCase
    private lateinit var getStreakUseCase: GetStreakUseCase
    private lateinit var incrementStreakUseCase: IncrementStreakUseCase
    private lateinit var profileRepository: ProfileRepository
    private lateinit var viewModel: MatchingViewModel

    private val testRecommendations = listOf(
        Recommendation(
            profile = PublicProfile(
                id = Uuid.parse("00000000-0000-0000-0000-000000000001"),
                name = "Анна",
                age = 23,
                gender = Gender.FEMALE,
                photoUrl = "",
                bio = "Тест"
            ),
            compatibility = Compatibility(
                sharedTags = listOf(LifestyleTag("music", "Музыка", "🎵")),
                profileOnlyTags = emptyList(),
                recommendationOnlyTags = emptyList(),
                overlaps = emptyList()
            )
        ),
        Recommendation(
            profile = PublicProfile(
                id = Uuid.parse("00000000-0000-0000-0000-000000000002"),
                name = "Мария",
                age = 21,
                gender = Gender.FEMALE,
                photoUrl = "",
                bio = "Тест 2"
            ),
            compatibility = Compatibility(
                sharedTags = listOf(LifestyleTag("travel", "Путешествия", "✈️")),
                profileOnlyTags = emptyList(),
                recommendationOnlyTags = emptyList(),
                overlaps = emptyList()
            )
        ),
    )

    private val testFeed = RecommendationFeed(
        recommendations = testRecommendations,
        remainingToday = 10
    )

    @Before
    fun setUp() {
        getRecommendationsUseCase = mockk()
        reactUseCase = mockk()
        reportUserUseCase = mockk()
        getStreakUseCase = mockk()
        incrementStreakUseCase = mockk()
        profileRepository = mockk()
        coEvery { getRecommendationsUseCase(any()) } returns testFeed
        coEvery { reactUseCase(any()) } returns ReactionOutcome(
            status = ReactionOutcome.Status.RECORDED
        )
        coEvery { reportUserUseCase(any()) } returns ComplaintReceipt(Uuid.random())
        coEvery { getStreakUseCase() } returns Streak(count = 3, completedToday = false)
        coEvery { incrementStreakUseCase() } returns Streak(count = 4, completedToday = true)
        coEvery { profileRepository.getMyProfile() } returns mockk {
            every { lookingFor } returns listOf(Gender.FEMALE)
        }
    }

    private fun createViewModel() = runTest(mainDispatcherRule.testDispatcher.scheduler) {
        viewModel = MatchingViewModel(
            getRecommendationsUseCase,
            reactUseCase,
            reportUserUseCase,
            getStreakUseCase,
            incrementStreakUseCase,
            profileRepository
        )
        advanceUntilIdle()
    }

    @Test
    fun `initial state loads candidates from backend`() = runTest(mainDispatcherRule.testDispatcher.scheduler) {
        createViewModel()

        assertEquals(2, viewModel.state.value.candidates.size)
        assertEquals("Анна", viewModel.state.value.candidates[0].profile.name)
        assertEquals("🎵 Музыка", viewModel.state.value.candidates[0].matchReason)
        assertFalse(viewModel.state.value.isLoading)
        assertFalse(viewModel.state.value.isEmpty)
        assertFalse(viewModel.state.value.isError)
    }

    @Test
    fun `initial state shows error when backend fails`() = runTest(mainDispatcherRule.testDispatcher.scheduler) {
        coEvery { getRecommendationsUseCase(any()) } throws RuntimeException("network error")

        viewModel = MatchingViewModel(
            getRecommendationsUseCase,
            reactUseCase,
            reportUserUseCase,
            getStreakUseCase,
            incrementStreakUseCase,
            profileRepository
        )
        advanceUntilIdle()

        assertTrue(viewModel.state.value.isError)
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun `onRetry reloads candidates`() = runTest(mainDispatcherRule.testDispatcher.scheduler) {
        coEvery { getRecommendationsUseCase(any()) } throws RuntimeException("error")
        viewModel = MatchingViewModel(
            getRecommendationsUseCase,
            reactUseCase,
            reportUserUseCase,
            getStreakUseCase,
            incrementStreakUseCase,
            profileRepository
        )
        advanceUntilIdle()
        assertTrue(viewModel.state.value.isError)

        coEvery { getRecommendationsUseCase(any()) } returns testFeed
        viewModel.onRetry()
        advanceUntilIdle()

        assertFalse(viewModel.state.value.isError)
        assertEquals(2, viewModel.state.value.candidates.size)
    }

    @Test
    fun `onSwiped sends skip reaction for left swipe`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            createViewModel()
            val candidate = viewModel.state.value.candidates.first()

            viewModel.onSwiped(index = 0, direction = SwipeDirection.LEFT)
            advanceUntilIdle()

            coVerify(exactly = 1) {
                reactUseCase(
                    match { reaction ->
                        reaction.targetUserId == candidate.profile.id &&
                                reaction.action == ReactionAction.SKIP
                    }
                )
            }
        }

    @Test
    fun `initial state loads streak from backend`() = runTest(mainDispatcherRule.testDispatcher.scheduler) {
        createViewModel()

        assertEquals(3, viewModel.state.value.streak.count)
        assertFalse(viewModel.state.value.streak.completedToday)
        assertFalse(viewModel.state.value.streak.showCelebration)
    }

    @Test
    fun `onAllSwiped reloads candidates when streak already completed today`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            coEvery { getStreakUseCase() } returns Streak(count = 4, completedToday = true)
            createViewModel()

            viewModel.onAllSwiped()
            advanceUntilIdle()

            coVerify(exactly = 2) { getRecommendationsUseCase(any()) }
        }

    @Test
    fun `onAllSwiped increments streak when not completed today`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            createViewModel()

            viewModel.onAllSwiped()
            advanceUntilIdle()

            coVerify(exactly = 1) { incrementStreakUseCase() }
            assertEquals(4, viewModel.state.value.streak.count)
            assertTrue(viewModel.state.value.streak.completedToday)
            assertTrue(viewModel.state.value.streak.showCelebration)
        }

    @Test
    fun `onStreakCelebrationDismissed reloads candidates`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            createViewModel()
            viewModel.onAllSwiped()
            advanceUntilIdle()

            viewModel.onStreakCelebrationDismissed()
            advanceUntilIdle()

            assertFalse(viewModel.state.value.streak.showCelebration)
            coVerify(exactly = 2) { getRecommendationsUseCase(any()) }
        }

    @Test
    fun `onReport opens report sheet for candidate`() {
        createViewModel()
        val candidateId = Uuid.random()

        viewModel.onReport(candidateId)

        assertTrue(viewModel.state.value.report.isVisible)
        assertEquals(candidateId, viewModel.state.value.report.targetUserId)
    }

    @Test
    fun `onReasonSelected updates selected reason and clears details`() {
        createViewModel()
        viewModel.onReport(Uuid.random())
        viewModel.onDetailsChanged("Some details")

        viewModel.onReasonSelected(ComplaintReason.SPAM)

        assertEquals(ComplaintReason.SPAM, viewModel.state.value.report.selectedReason)
        assertEquals("", viewModel.state.value.report.details)
    }

    @Test
    fun `onDetailsChanged updates details when length is allowed`() {
        createViewModel()
        viewModel.onDetailsChanged("Detailed report")

        assertEquals("Detailed report", viewModel.state.value.report.details)
    }

    @Test
    fun `onDetailsChanged ignores details longer than max length`() {
        createViewModel()
        viewModel.onDetailsChanged("valid")

        viewModel.onDetailsChanged("a".repeat(301))

        assertEquals("valid", viewModel.state.value.report.details)
    }

    @Test
    fun `onSubmitReport without selected reason does nothing`() = runTest(mainDispatcherRule.testDispatcher.scheduler) {
        createViewModel()
        val initialState = viewModel.state.value

        viewModel.onSubmitReport()
        advanceUntilIdle()

        assertEquals(initialState, viewModel.state.value)
    }

    @Test
    fun `onSubmitReport with other reason and blank details does nothing`() = runTest(mainDispatcherRule.testDispatcher.scheduler) {
        createViewModel()
        viewModel.onReport(Uuid.random())
        viewModel.onReasonSelected(ComplaintReason.OTHER)

        viewModel.onSubmitReport()
        advanceUntilIdle()

        assertEquals(ComplaintReason.OTHER, viewModel.state.value.report.selectedReason)
        assertFalse(viewModel.state.value.report.isSubmitting)
        assertNull(viewModel.state.value.snackbar)
    }

    @Test
    fun `onSubmitReport sends complaint and shows success snackbar`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            createViewModel()
            val candidateId = Uuid.random()
            viewModel.onReport(candidateId)
            viewModel.onReasonSelected(ComplaintReason.SPAM)

            viewModel.onSubmitReport()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                reportUserUseCase(
                    Complaint(
                        targetUserId = candidateId,
                        reason = ComplaintReason.SPAM,
                        details = null
                    )
                )
            }
            assertEquals(ReportState(), viewModel.state.value.report)
            assertEquals(SnackbarMessage.ReportSuccess, viewModel.state.value.snackbar)
            assertEquals(SwipeDirection.LEFT, viewModel.state.value.pendingDismiss)
        }

    @Test
    fun `onSubmitReport trims details before sending complaint`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            createViewModel()
            val candidateId = Uuid.random()
            viewModel.onReport(candidateId)
            viewModel.onReasonSelected(ComplaintReason.OTHER)
            viewModel.onDetailsChanged("  details  ")

            viewModel.onSubmitReport()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                reportUserUseCase(
                    Complaint(
                        targetUserId = candidateId,
                        reason = ComplaintReason.OTHER,
                        details = "details"
                    )
                )
            }
        }

    @Test
    fun `onSubmitReport ignores repeated submit while request is in flight`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            createViewModel()
            val candidateId = Uuid.random()
            viewModel.onReport(candidateId)
            viewModel.onReasonSelected(ComplaintReason.SPAM)

            viewModel.onSubmitReport()
            viewModel.onSubmitReport()
            advanceUntilIdle()

            coVerify(exactly = 1) { reportUserUseCase(any()) }
        }

    @Test
    fun `onSubmitReport shows error snackbar when report fails`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            createViewModel()
            val candidateId = Uuid.random()
            coEvery { reportUserUseCase(any()) } throws IllegalStateException("boom")
            viewModel.onReport(candidateId)
            viewModel.onReasonSelected(ComplaintReason.SPAM)

            viewModel.onSubmitReport()
            assertTrue(viewModel.state.value.report.isSubmitting)

            advanceUntilIdle()

            assertTrue(viewModel.state.value.report.isVisible)
            assertFalse(viewModel.state.value.report.isSubmitting)
            assertEquals(ComplaintReason.SPAM, viewModel.state.value.report.selectedReason)
            assertEquals(SnackbarMessage.ReportError, viewModel.state.value.snackbar)
        }

    @Test
    fun `onDetailLike sends like reaction and schedules right dismiss`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            createViewModel()
            val candidate = viewModel.state.value.candidates.first()
            viewModel.onLearnMore(candidate)

            viewModel.onDetailLike()
            advanceUntilIdle()

            assertEquals(ProfileDetailState(), viewModel.state.value.profileDetail)
            assertEquals(SwipeDirection.RIGHT, viewModel.state.value.pendingDismiss)
            coVerify(exactly = 1) {
                reactUseCase(
                    match { reaction ->
                        reaction.targetUserId == candidate.profile.id &&
                                reaction.action == ReactionAction.LIKE
                    }
                )
            }
        }

    @Test
    fun `onDetailLike shows snackbar and does not send like when candidate gender is not allowed`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            coEvery { profileRepository.getMyProfile() } returns mockk {
                every { lookingFor } returns listOf(Gender.MALE)
            }
            createViewModel()
            val candidate = viewModel.state.value.candidates.first()
            viewModel.onLearnMore(candidate)

            viewModel.onDetailLike()
            advanceUntilIdle()

            assertEquals(SnackbarMessage.LikeRestricted, viewModel.state.value.snackbar)
            assertEquals(candidate, viewModel.state.value.profileDetail.candidate)
            coVerify(exactly = 0) {
                reactUseCase(
                    match { reaction ->
                        reaction.targetUserId == candidate.profile.id &&
                            reaction.action == ReactionAction.LIKE
                    }
                )
            }
        }

    @Test
    fun `onDetailDislike sends skip reaction and schedules left dismiss`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            createViewModel()
            val candidate = viewModel.state.value.candidates.first()
            viewModel.onLearnMore(candidate)

            viewModel.onDetailDislike()
            advanceUntilIdle()

            assertEquals(ProfileDetailState(), viewModel.state.value.profileDetail)
            assertEquals(SwipeDirection.LEFT, viewModel.state.value.pendingDismiss)
            coVerify(exactly = 1) {
                reactUseCase(
                    match { reaction ->
                        reaction.targetUserId == candidate.profile.id &&
                                reaction.action == ReactionAction.SKIP
                    }
                )
            }
        }

    @Test
    fun `onDetailLike and subsequent swipe send only one reaction`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            createViewModel()
            val candidate = viewModel.state.value.candidates.first()
            viewModel.onLearnMore(candidate)

            viewModel.onDetailLike()
            viewModel.onSwiped(index = 0, direction = SwipeDirection.RIGHT)
            advanceUntilIdle()

            coVerify(exactly = 1) {
                reactUseCase(
                    match { reaction ->
                        reaction.targetUserId == candidate.profile.id &&
                                reaction.action == ReactionAction.LIKE
                    }
                )
            }
        }

    @Test
    fun `onDismissReport resets report state`() {
        createViewModel()
        val candidateId = Uuid.random()
        viewModel.onReport(candidateId)
        viewModel.onReasonSelected(ComplaintReason.HARASSMENT)
        viewModel.onDetailsChanged("details")

        viewModel.onDismissReport()

        assertEquals(ReportState(), viewModel.state.value.report)
    }

    @Test
    fun `onSnackbarDismissed clears snackbar`() = runTest(mainDispatcherRule.testDispatcher.scheduler) {
        createViewModel()
        viewModel.onReport(Uuid.random())
        viewModel.onReasonSelected(ComplaintReason.SPAM)
        viewModel.onSubmitReport()
        advanceUntilIdle()
        assertNotNull(viewModel.state.value.snackbar)

        viewModel.onSnackbarDismissed()

        assertNull(viewModel.state.value.snackbar)
    }
}
