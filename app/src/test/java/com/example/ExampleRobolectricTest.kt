package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.SessionPreferences
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createEmptyComposeRule()

  @Before
  fun resetSession() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    SessionPreferences(context).setActiveUserId(null)
  }

  @Test
  fun `app launches to AuthScreen with demo login buttons`() {
    ActivityScenario.launch(MainActivity::class.java).use {
      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithTag("demo_login_buyer").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithTag("demo_login_buyer").assertIsDisplayed()
      composeTestRule.onNodeWithTag("demo_login_seller").assertIsDisplayed()
      composeTestRule.onNodeWithTag("demo_login_admin").assertIsDisplayed()
    }
  }

  @Test
  fun `demo buyer login navigates to ExploreScreen and opens bundle detail`() {
    ActivityScenario.launch(MainActivity::class.java).use {
      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithTag("demo_login_buyer").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithTag("demo_login_buyer").performClick()

      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithTag("featured_bundle_card").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithTag("featured_bundle_card").assertIsDisplayed()
      composeTestRule.onNodeWithTag("explore_search_input").assertExists()

      composeTestRule.onNodeWithTag("featured_bundle_card").performClick()
      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithText("Transparent Revenue Split").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithText("Transparent Revenue Split").assertIsDisplayed()
    }
  }

  @Test
  fun `buyer tabs and demo support chat open cleanly`() {
    ActivityScenario.launch(MainActivity::class.java).use {
      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithTag("demo_login_buyer").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithTag("demo_login_buyer").performClick()

      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithTag("explore_whatsapp_button").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithTag("explore_whatsapp_button").performClick()
      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithText("Simulated Demo Chat • Instant Replies").fetchSemanticsNodes().isNotEmpty()
      }
      // Rapid consecutive taps must not trigger duplicate LazyColumn key crashes.
      composeTestRule.onNodeWithText("Payment help").performClick()
      composeTestRule.onNodeWithText("Download issue").performClick()
      composeTestRule.onNodeWithText("Seller payout split").performClick()
    }
  }

  @Test
  fun `upload and buyer library tabs render cleanly`() {
    ActivityScenario.launch(MainActivity::class.java).use {
      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithTag("demo_login_buyer").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithTag("demo_login_buyer").performClick()

      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithText("Sell").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithText("Sell").performClick()
      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithText("Upload & Sell Original Video").fetchSemanticsNodes().isNotEmpty()
      }

      composeTestRule.onNodeWithText("Library").performClick()
      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithText("Buyer Library").fetchSemanticsNodes().isNotEmpty()
      }
    }
  }

  @Test
  fun `demo admin login opens Admin Control Center cleanly`() {
    ActivityScenario.launch(MainActivity::class.java).use {
      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithTag("demo_login_admin").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithTag("demo_login_admin").performClick()

      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithText("Admin Control Center").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithText("Admin Control Center").assertIsDisplayed()
    }
  }

  @Test
  fun `demo seller login opens Seller Studio cleanly`() {
    ActivityScenario.launch(MainActivity::class.java).use {
      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithTag("demo_login_seller").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithTag("demo_login_seller").performClick()

      composeTestRule.waitUntil(timeoutMillis = 10_000) {
        composeTestRule.onAllNodesWithText("Seller Studio").fetchSemanticsNodes().isNotEmpty()
      }
      composeTestRule.onNodeWithText("Seller Studio").assertIsDisplayed()
    }
  }

  @Test
  fun `concurrent seedCatalog calls are safe and idempotent`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = AppDatabase.getInstance(context)
    val dao = db.marketplaceDao()

    listOf(
      async { AppDatabase.seedCatalog(dao) },
      async { AppDatabase.seedCatalog(dao) },
      async { AppDatabase.seedCatalog(dao) }
    ).awaitAll()

    assertTrue(dao.countVideos() >= 8)
    assertEquals(1, dao.countAdmins())
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }
}
