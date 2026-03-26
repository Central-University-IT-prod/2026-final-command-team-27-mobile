package com.prod.data.remote

import android.content.SharedPreferences
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import kotlin.uuid.Uuid

class TokenStorageTest {

    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor
    private lateinit var storage: TokenStorage

    @Before
    fun setUp() {
        sharedPreferences = mockk()
        editor = mockk(relaxed = true)

        every { sharedPreferences.edit() } returns editor
        every { editor.putString(any(), any()) } returns editor
        every { editor.remove(any()) } returns editor

        storage = TokenStorage(sharedPreferences)
    }

    @Test
    fun `getToken returns stored token`() {
        every { sharedPreferences.getString(KEY, null) } returns "saved-token"

        val result = storage.getToken()

        assertEquals("saved-token", result)
    }

    @Test
    fun `getUserId returns stored user id`() {
        every { sharedPreferences.getString(USER_ID_KEY, null) } returns USER_ID.toString()

        val result = storage.getUserId()

        assertEquals(USER_ID, result)
    }

    @Test
    fun `getUserId returns null when stored user id is invalid`() {
        every { sharedPreferences.getString(USER_ID_KEY, null) } returns "invalid-uuid"

        val result = storage.getUserId()

        assertNull(result)
    }

    @Test
    fun `saveSession stores token and user id and applies changes`() {
        storage.saveSession("new-token", USER_ID)

        verify(exactly = 1) { editor.putString(KEY, "new-token") }
        verify(exactly = 1) { editor.putString(USER_ID_KEY, USER_ID.toString()) }
        verify(exactly = 1) { editor.apply() }
    }

    @Test
    fun `clearSession removes token and user id and applies changes`() {
        storage.clearSession()

        verify(exactly = 1) { editor.remove(KEY) }
        verify(exactly = 1) { editor.remove(USER_ID_KEY) }
        verify(exactly = 1) { editor.apply() }
    }

    @Test
    fun `requireToken returns stored token`() {
        every { sharedPreferences.getString(KEY, null) } returns "required-token"

        val result = storage.requireToken()

        assertEquals("required-token", result)
    }

    @Test
    fun `requireToken throws when token is missing`() {
        every { sharedPreferences.getString(KEY, null) } returns null

        val error = assertThrows(IllegalStateException::class.java) {
            storage.requireToken()
        }

        assertEquals("Authentication required but no token available", error.message)
    }

    @Test
    fun `requireUserId returns stored user id`() {
        every { sharedPreferences.getString(USER_ID_KEY, null) } returns USER_ID.toString()

        val result = storage.requireUserId()

        assertEquals(USER_ID, result)
    }

    @Test
    fun `requireUserId throws when user id is missing`() {
        every { sharedPreferences.getString(USER_ID_KEY, null) } returns null

        val error = assertThrows(IllegalStateException::class.java) {
            storage.requireUserId()
        }

        assertEquals("Authentication required but no user id available", error.message)
    }

    private companion object {
        const val KEY = "auth_token"
        const val USER_ID_KEY = "auth_user_id"
        val USER_ID: Uuid = Uuid.parse("11111111-1111-1111-1111-111111111111")
    }
}
