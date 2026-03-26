package com.prod.data.repository.onboarding

import android.content.SharedPreferences
import com.prod.domain.onboarding.entity.OnboardingStep
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals

class OnboardingRepositoryImplTest {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor
    private lateinit var repository: OnboardingRepositoryImpl

    @Before
    fun before() {
        sharedPreferences = mockk()
        editor = mockk(relaxed = true)

        every { sharedPreferences.edit() } returns editor
        every { editor.putString(any(), any()) } returns editor

        repository = OnboardingRepositoryImpl(sharedPreferences)
    }

    @Test
    fun `update step saves step name with expected key`() {
        repository.updateStep(OnboardingStep.SECOND)

        verify(exactly = 1) { editor.putString(KEY, OnboardingStep.SECOND.name) }
        verify(exactly = 1) { editor.apply() }
    }

    @Test
    fun `get step returns saved step when it exists`() {
        every { sharedPreferences.getString(KEY, null) } returns OnboardingStep.COMPLETED.name
        val result = repository.getStep()
        assertEquals(OnboardingStep.COMPLETED, result)
    }

    @Test
    fun `get step returns first when no step was saved`() {
        every { sharedPreferences.getString(KEY, null) } returns null
        val result = repository.getStep()
        assertEquals(OnboardingStep.FIRST, result)
    }

    @Test
    fun `get step falls back to first when stored value is invalid`() {
        every { sharedPreferences.getString(KEY, null) } returns "BROKEN_VALUE"
        val result = repository.getStep()
        assertEquals(OnboardingStep.FIRST, result)
    }

    private companion object {
        const val KEY = "onboarding_step"
    }
}