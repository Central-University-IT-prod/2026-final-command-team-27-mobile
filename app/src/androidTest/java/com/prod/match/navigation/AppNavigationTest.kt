package com.prod.match.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.prod.designkit.theme.AppTheme
import com.prod.navigation.AppNavigation
import com.prod.navigation.Route
import com.prod.navigation.rememberNavigationState
import org.junit.Rule
import org.junit.Test

class AppNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    object TestTags {
        const val ONBOARDING = "test_onboarding"
        const val LOGIN = "test_login"
        const val REGISTER = "test_register"
        const val FORM = "test_form"
        const val MAIN = "test_main"
        const val CHAT_DETAIL = "test_chat_detail"
        const val MEETUP_VERIFY = "test_meetup_verify"
        const val MEETUP_LOCATION = "test_meetup_location"
    }

    @Test
    fun startDestination_onboarding_showsOnboardingScreen() {
        composeTestRule.setContent {
            AppTheme {
                val navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Onboarding,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.ONBOARDING).assertIsDisplayed()
    }

    @Test
    fun startDestination_authLogin_showsLoginScreen() {
        composeTestRule.setContent {
            AppTheme {
                val navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Auth.Root,
                    authStartDestination = Route.Auth.Login,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.LOGIN).assertIsDisplayed()
    }

    @Test
    fun startDestination_authForm_showsFormScreen() {
        composeTestRule.setContent {
            AppTheme {
                val navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Auth.Root,
                    authStartDestination = Route.Auth.Form,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.FORM).assertIsDisplayed()
    }

    @Test
    fun startDestination_main_showsMainScreen() {
        composeTestRule.setContent {
            AppTheme {
                val navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Main.Root,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.MAIN).assertIsDisplayed()
    }

    @Test
    fun onboarding_navigateToAuth_showsLogin() {
        lateinit var navState: com.prod.navigation.NavigationState
        composeTestRule.setContent {
            AppTheme {
                navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Onboarding,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.runOnUiThread {
            navState.navigateToAuth()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(TestTags.LOGIN).assertIsDisplayed()
    }

    @Test
    fun auth_navigateToMain_showsMainScreen() {
        lateinit var navState: com.prod.navigation.NavigationState
        composeTestRule.setContent {
            AppTheme {
                navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Auth.Root,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.runOnUiThread {
            navState.navigateToMain()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(TestTags.MAIN).assertIsDisplayed()
    }

    @Test
    fun auth_navigateToForm_showsFormScreen() {
        lateinit var navState: com.prod.navigation.NavigationState
        composeTestRule.setContent {
            AppTheme {
                navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Auth.Root,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.runOnUiThread {
            navState.navigateToForm()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(TestTags.FORM).assertIsDisplayed()
    }

    @Test
    fun main_openChat_showsChatDetail() {
        lateinit var navState: com.prod.navigation.NavigationState
        composeTestRule.setContent {
            AppTheme {
                navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Main.Root,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.runOnUiThread {
            navState.openChat("test-match-id")
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(TestTags.CHAT_DETAIL).assertIsDisplayed()
    }

    @Test
    fun main_openMeetupVerify_showsVerifyScreen() {
        lateinit var navState: com.prod.navigation.NavigationState
        composeTestRule.setContent {
            AppTheme {
                navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Main.Root,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.runOnUiThread {
            navState.openMeetupVerify("test-match-id")
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(TestTags.MEETUP_VERIFY).assertIsDisplayed()
    }

    @Test
    fun main_logoutFlow_returnsToLogin() {
        lateinit var navState: com.prod.navigation.NavigationState
        composeTestRule.setContent {
            AppTheme {
                navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Main.Root,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.MAIN).assertIsDisplayed()

        composeTestRule.runOnUiThread {
            navState.navigateAfterLogout()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(TestTags.LOGIN).assertIsDisplayed()
    }

    @Test
    fun chatDetail_popBackStack_returnsToMain() {
        lateinit var navState: com.prod.navigation.NavigationState
        composeTestRule.setContent {
            AppTheme {
                navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Main.Root,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.runOnUiThread {
            navState.openChat("test-id")
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.CHAT_DETAIL).assertIsDisplayed()

        composeTestRule.runOnUiThread {
            navState.popBackStack()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(TestTags.MAIN).assertIsDisplayed()
    }

    @Test
    fun fullFlow_onboarding_to_auth_to_main_to_chat_to_back() {
        lateinit var navState: com.prod.navigation.NavigationState
        composeTestRule.setContent {
            AppTheme {
                navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Onboarding,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.ONBOARDING).assertIsDisplayed()

        composeTestRule.runOnUiThread { navState.navigateToAuth() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.LOGIN).assertIsDisplayed()

        composeTestRule.runOnUiThread { navState.navigateToMain() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.MAIN).assertIsDisplayed()

        composeTestRule.runOnUiThread { navState.openChat("some-match") }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.CHAT_DETAIL).assertIsDisplayed()

        composeTestRule.runOnUiThread { navState.popBackStack() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.MAIN).assertIsDisplayed()
    }

    @Test
    fun fullFlow_onboarding_to_auth_to_form_to_main() {
        lateinit var navState: com.prod.navigation.NavigationState
        composeTestRule.setContent {
            AppTheme {
                navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Onboarding,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.onNodeWithTag(TestTags.ONBOARDING).assertIsDisplayed()

        composeTestRule.runOnUiThread { navState.navigateToAuth() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.LOGIN).assertIsDisplayed()

        composeTestRule.runOnUiThread { navState.navigateToForm() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.FORM).assertIsDisplayed()

        composeTestRule.runOnUiThread { navState.navigateToMain() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.MAIN).assertIsDisplayed()
    }

    @Test
    fun main_openChat_thenMeetupVerify_thenBackTwice_returnsToMain() {
        lateinit var navState: com.prod.navigation.NavigationState
        composeTestRule.setContent {
            AppTheme {
                navState = rememberNavigationState()
                AppNavigation(
                    state = navState,
                    startDestination = Route.Main.Root,
                    onboardingScreen = { Box(Modifier.testTag(TestTags.ONBOARDING)) { Text("Onboarding") } },
                    loginScreen = { Box(Modifier.testTag(TestTags.LOGIN)) { Text("Login") } },
                    registerScreen = { Box(Modifier.testTag(TestTags.REGISTER)) { Text("Register") } },
                    formScreen = { Box(Modifier.testTag(TestTags.FORM)) { Text("Form") } },
                    mainTabsScreen = { Box(Modifier.testTag(TestTags.MAIN)) { Text("Main") } },
                    chatDetailScreen = { Box(Modifier.testTag(TestTags.CHAT_DETAIL)) { Text("Chat") } },
                    meetupVerifyScreen = { Box(Modifier.testTag(TestTags.MEETUP_VERIFY)) { Text("Verify") } }
                )
            }
        }

        composeTestRule.runOnUiThread { navState.openChat("match-1") }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.CHAT_DETAIL).assertIsDisplayed()

        composeTestRule.runOnUiThread { navState.openMeetupVerify("match-1") }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.MEETUP_VERIFY).assertIsDisplayed()

        composeTestRule.runOnUiThread { navState.popBackStack() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.CHAT_DETAIL).assertIsDisplayed()

        composeTestRule.runOnUiThread { navState.popBackStack() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag(TestTags.MAIN).assertIsDisplayed()
    }
}
