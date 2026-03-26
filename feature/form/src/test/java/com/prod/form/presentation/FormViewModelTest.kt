package com.prod.form.presentation

import app.cash.turbine.test
import com.prod.core.testing.MainDispatcherRule
import com.prod.domain.matches.model.Target
import com.prod.domain.profile.model.Gender
import com.prod.domain.profile.model.Profile
import com.prod.domain.profile.model.ProfilePhoto
import com.prod.domain.profile.model.PhotoUploadSource
import com.prod.domain.profile.service.PhotoUploadSourceResolver
import com.prod.domain.profile.model.LifestyleTag
import com.prod.domain.profile.usecase.CompleteOnboardingUseCase
import com.prod.domain.profile.usecase.GetTagsUseCase
import com.prod.domain.profile.usecase.UploadPhotoUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class FormViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var uploadPhotoUseCase: UploadPhotoUseCase
    private lateinit var completeOnboardingUseCase: CompleteOnboardingUseCase
    private lateinit var photoUploadSourceResolver: PhotoUploadSourceResolver
    private lateinit var getTagsUseCase: GetTagsUseCase
    private lateinit var viewModel: FormViewModel

    private val testTags = listOf(
        LifestyleTag(tag = "sport", label = "Спорт", emoji = "⚽"),
        LifestyleTag(tag = "music", label = "Музыка", emoji = "🎵"),
        LifestyleTag(tag = "travel", label = "Путешествия", emoji = "✈️"),
        LifestyleTag(tag = "books", label = "Книги", emoji = "📚"),
    )

    @Before
    fun setUp() {
        uploadPhotoUseCase = mockk()
        completeOnboardingUseCase = mockk()
        photoUploadSourceResolver = mockk()
        getTagsUseCase = mockk()

        coEvery { getTagsUseCase() } returns testTags
        coEvery { photoUploadSourceResolver.resolve(any()) } returns PhotoUploadSource(
            bytes = byteArrayOf(1, 2, 3),
            fileName = "photo.jpg",
            contentType = "image/jpeg"
        )
        coEvery {
            uploadPhotoUseCase(
                photoBytes = any(),
                fileName = any(),
                contentType = any()
            )
        } returns ProfilePhoto(url = "https://cdn.test/photo.jpg")
        coEvery {
            completeOnboardingUseCase(
                name = any(),
                birthDate = any(),
                gender = any(),
                lookingFor = any(),
                bio = any(),
                lifestyleTags = any()
            )
        } returns mockk<Profile>()

        viewModel = FormViewModel(
            uploadPhotoUseCase = uploadPhotoUseCase,
            completeOnboardingUseCase = completeOnboardingUseCase,
            photoUploadSourceResolver = photoUploadSourceResolver,
            getTagsUseCase = getTagsUseCase
        )
    }

    @Test
    fun `initial state contains default personal step and loads tags from backend`() = runTest {
        advanceUntilIdle()
        assertEquals(FormStep.PERSONAL, viewModel.state.value.step)
        assertEquals(testTags, viewModel.state.value.goal.availableTags)
    }

    @Test
    fun `onNameChanged removes whitespace and clears name error`() {
        viewModel.next()
        assertTrue(viewModel.state.value.personal.nameError)

        viewModel.onNameChanged("A l e x")

        assertEquals("Alex", viewModel.state.value.personal.name)
        assertFalse(viewModel.state.value.personal.nameError)
    }

    @Test
    fun `onPhotoSelected updates photo and clears photo error`() {
        viewModel.next()
        assertTrue(viewModel.state.value.personal.photoError)

        viewModel.onPhotoSelected("content://photo")

        assertEquals("content://photo", viewModel.state.value.personal.photoUri)
        assertFalse(viewModel.state.value.personal.photoError)
    }

    @Test
    fun `next from personal with valid input advances to profile`() {
        fillValidPersonal()

        viewModel.next()

        assertEquals(FormStep.PROFILE, viewModel.state.value.step)
    }

    @Test
    fun `next from personal with invalid input shows errors`() {
        viewModel.next()

        assertEquals(FormStep.PERSONAL, viewModel.state.value.step)
        assertTrue(viewModel.state.value.personal.nameError)
        assertTrue(viewModel.state.value.personal.photoError)
    }

    @Test
    fun `onGenderSelected updates gender and clears error`() {
        moveToProfileStep()
        viewModel.next()
        assertTrue(viewModel.state.value.profile.genderError)

        viewModel.onGenderSelected(Gender.MALE)

        assertEquals(Gender.MALE, viewModel.state.value.profile.gender)
        assertFalse(viewModel.state.value.profile.genderError)
    }

    @Test
    fun `onBirthDateSelected updates birth date and clears error`() {
        moveToProfileStep()
        viewModel.next()
        assertTrue(viewModel.state.value.profile.birthDateError)

        val validBirthDate = LocalDate.now().minusYears(20)
        viewModel.onBirthDateSelected(validBirthDate)

        assertEquals(validBirthDate, viewModel.state.value.profile.birthDate)
        assertFalse(viewModel.state.value.profile.birthDateError)
    }

    @Test
    fun `onLookingForToggled adds and removes selected gender`() {
        moveToProfileStep()

        viewModel.onLookingForToggled(Gender.FEMALE)
        assertTrue(Gender.FEMALE in viewModel.state.value.profile.lookingFor)

        viewModel.onLookingForToggled(Gender.FEMALE)
        assertFalse(Gender.FEMALE in viewModel.state.value.profile.lookingFor)
    }

    @Test
    fun `onBioChanged ignores values longer than max length`() {
        moveToProfileStep()
        val tooLongBio = "a".repeat(201)

        viewModel.onBioChanged(tooLongBio)

        assertEquals("", viewModel.state.value.profile.bio)
    }

    @Test
    fun `next from profile with valid input advances to goal`() {
        moveToProfileStep()
        fillValidProfile()

        viewModel.next()

        assertEquals(FormStep.GOAL, viewModel.state.value.step)
    }

    @Test
    fun `next from profile with invalid input shows errors`() {
        moveToProfileStep()

        viewModel.next()

        assertEquals(FormStep.PROFILE, viewModel.state.value.step)
        assertTrue(viewModel.state.value.profile.genderError)
        assertTrue(viewModel.state.value.profile.lookingForError)
        assertTrue(viewModel.state.value.profile.birthDateError)
        assertTrue(viewModel.state.value.profile.bioError)
    }

    @Test
    fun `onTagToggled adds and removes selected tag`() {
        moveToGoalStep()

        viewModel.onTagToggled("music")
        assertTrue("music" in viewModel.state.value.goal.selectedTags)

        viewModel.onTagToggled("music")
        assertFalse("music" in viewModel.state.value.goal.selectedTags)
    }

    @Test
    fun `onTargetToggled adds and removes selected target`() {
        moveToGoalStep()

        viewModel.onTargetToggled(Target.RELATIONSHIPS)
        assertTrue(Target.RELATIONSHIPS in viewModel.state.value.goal.selectedTargets)

        viewModel.onTargetToggled(Target.RELATIONSHIPS)
        assertFalse(Target.RELATIONSHIPS in viewModel.state.value.goal.selectedTargets)
    }

    @Test
    fun `onFinish with invalid goal shows validation errors`() {
        moveToGoalStep()

        viewModel.onFinish()

        assertTrue(viewModel.state.value.goal.tagsError)
        assertTrue(viewModel.state.value.goal.targetError)
    }

    @Test
    fun `onFinish with valid goal uploads photo completes onboarding and emits completion event`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            moveToGoalStep()
            fillValidGoal()

            viewModel.events.test {
                viewModel.onFinish()
                advanceUntilIdle()

                assertEquals(FormEvent.FormCompleted, awaitItem())
                coVerifyOrder {
                    photoUploadSourceResolver.resolve("content://photo")
                    uploadPhotoUseCase(
                        photoBytes = any(),
                        fileName = "photo.jpg",
                        contentType = "image/jpeg"
                    )
                    completeOnboardingUseCase(
                        name = "Alex",
                        birthDate = any(),
                        gender = Gender.MALE,
                        lookingFor = listOf(Gender.FEMALE),
                        bio = "Short bio",
                        lifestyleTags = any()
                    )
                }
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `onFinish resets submitting state and exposes snackbar on failure`() =
        runTest(mainDispatcherRule.testDispatcher.scheduler) {
            moveToGoalStep()
            fillValidGoal()
            coEvery {
                completeOnboardingUseCase(
                    name = any(),
                    birthDate = any(),
                    gender = any(),
                    lookingFor = any(),
                    bio = any(),
                    lifestyleTags = any()
                )
            } throws IllegalStateException("boom")

            viewModel.onFinish()
            advanceUntilIdle()

            assertFalse(viewModel.state.value.isSubmitting)
            assertEquals(FormSnackbarMessage.SubmissionError, viewModel.state.value.snackbar)
            coVerify(exactly = 1) {
                uploadPhotoUseCase(
                    photoBytes = any(),
                    fileName = any(),
                    contentType = any()
                )
            }
        }

    @Test
    fun `back moves to previous step`() {
        moveToGoalStep()

        viewModel.back()
        assertEquals(FormStep.PROFILE, viewModel.state.value.step)

        viewModel.back()
        assertEquals(FormStep.PERSONAL, viewModel.state.value.step)
    }

    private fun fillValidPersonal() {
        viewModel.onNameChanged("Alex")
        viewModel.onPhotoSelected("content://photo")
    }

    private fun fillValidProfile() {
        viewModel.onGenderSelected(Gender.MALE)
        viewModel.onLookingForToggled(Gender.FEMALE)
        viewModel.onBirthDateSelected(LocalDate.now().minusYears(20))
        viewModel.onBioChanged("Short bio")
    }

    private fun fillValidGoal() {
        viewModel.onTagToggled("music")
        viewModel.onTagToggled("travel")
        viewModel.onTagToggled("books")
        viewModel.onTargetToggled(Target.RELATIONSHIPS)
    }

    private fun moveToProfileStep() {
        fillValidPersonal()
        viewModel.next()
        assertEquals(FormStep.PROFILE, viewModel.state.value.step)
    }

    private fun moveToGoalStep() {
        moveToProfileStep()
        fillValidProfile()
        viewModel.next()
        assertEquals(FormStep.GOAL, viewModel.state.value.step)
    }
}
