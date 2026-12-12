package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.i18n.AppLanguage
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.RajDatabase
import com.example.data.local.SessionPreferences
import com.example.data.repository.AuthRepository
import com.example.data.repository.BookingRepository
import com.example.ui.viewmodel.AppViewModel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: RajDatabase
    private lateinit var prefs: SessionPreferences
    private lateinit var authRepo: AuthRepository
    private lateinit var bookingRepo: BookingRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, RajDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        prefs = SessionPreferences(context)
        authRepo = AuthRepository(db.userDao(), prefs)
        bookingRepo = BookingRepository(db.bookingDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `read app name and slogan from resources`() {
        assertEquals("RAJ BOOKING ULTRA", context.getString(R.string.app_name))
        assertEquals(
            "One Phone. One App. Your Entire Digital World.",
            context.getString(R.string.app_slogan)
        )
    }

    @Test
    fun `register and login user persists securely in room`() = runTest {
        val regResult = authRepo.register(
            fullName = "Rajen Mia",
            identifier = "rajen@example.com",
            country = "Bangladesh",
            language = AppLanguage.BENGALI,
            password = "StrongPassword123",
            confirmPassword = "StrongPassword123"
        )
        assertTrue(regResult.isSuccess)

        val duplicateResult = authRepo.register(
            fullName = "Duplicate",
            identifier = "rajen@example.com",
            country = "Bangladesh",
            language = AppLanguage.ENGLISH,
            password = "StrongPassword123",
            confirmPassword = "StrongPassword123"
        )
        assertTrue(duplicateResult.isFailure)

        val wrongPass = authRepo.login("rajen@example.com", "WrongPass")
        assertTrue(wrongPass.isFailure)

        val validLogin = authRepo.login("rajen@example.com", "StrongPassword123")
        assertTrue(validLogin.isSuccess)
        assertEquals("Rajen Mia", validLogin.getOrThrow().fullName)
    }

    @Test
    fun `cuj login demo user navigate booking ai and profile`() {
        val viewModel = AppViewModel(
            authRepository = authRepo,
            aiMessageDao = db.aiMessageDao(),
            aiRepository = PlaceholderAiRepository(),
            bookingRepository = bookingRepo,
            sessionPreferences = prefs,
            splashDelayMs = 0L
        )

        composeTestRule.setContent {
            RajBookingUltraApp(viewModel = viewModel)
        }
        composeTestRule.waitForIdle()

        // Login screen is displayed
        composeTestRule.onNodeWithTag("login_screen").assertIsDisplayed()

        // Demo Login -> Home Screen
        composeTestRule.onNodeWithTag("demo_login_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeTestRule.onNodeWithTag("home_screen").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }

        // Navigate to Global Booking tab
        composeTestRule.onNodeWithTag("nav_tab_booking").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("global_booking_screen").assertIsDisplayed()

        // Navigate to RAJ AI tab
        composeTestRule.onNodeWithTag("nav_tab_raj_ai").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("raj_ai_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ai_firebase_notice").assertIsDisplayed()

        // Send a message in RAJ AI
        composeTestRule.onNodeWithTag("ai_input_field").performTextInput("Hello RAJ AI")
        composeTestRule.onNodeWithTag("ai_send_button").performClick()
        composeTestRule.waitForIdle()

        // Navigate to Profile tab
        composeTestRule.onNodeWithTag("nav_tab_profile").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_screen").assertIsDisplayed()
    }
}
