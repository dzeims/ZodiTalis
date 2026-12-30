package com.guntisapp.zoditalis

import android.view.View
import android.widget.DatePicker
import android.widget.TimePicker
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.Matcher
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CosmicJourneyTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun profileAndChartUseBirthdayAndOfflineBirthplace() {
        compose.onNodeWithText("Choose birthday").performClick()
        onView(isAssignableFrom(DatePicker::class.java)).perform(update(DatePicker::class.java) {
            it.updateDate(1990, 0, 1)
        })
        onView(withId(android.R.id.button1)).perform(click())
        compose.onNodeWithText("♑ Capricorn").assertIsDisplayed()
        compose.onNodeWithText("Birth chart").performClick()
        compose.onNodeWithText("Choose exact local time").performScrollTo().performClick()
        onView(isAssignableFrom(TimePicker::class.java)).perform(update(TimePicker::class.java) {
            it.hour = 12
            it.minute = 0
        })
        onView(withId(android.R.id.button1)).perform(click())
        compose.onNodeWithText("Birthplace").performScrollTo().performClick().performTextInput("Riga")
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText("Riga, Latvia").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Riga, Latvia").performScrollTo().performClick()
        compose.onNodeWithText("Calculate birth chart").performScrollTo().performClick()
        compose.waitUntil(15_000) {
            compose.onAllNodesWithText("Rising ·", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Rising ·", substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("THE TWELVE HOUSES  /  PLACIDUS").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Whole Sign").performScrollTo().performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText("THE TWELVE HOUSES  /  WHOLE SIGN").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("THE TWELVE HOUSES  /  WHOLE SIGN").performScrollTo().assertIsDisplayed()
    }

    private fun <T : View> update(type: Class<T>, action: (T) -> Unit): ViewAction = object : ViewAction {
        override fun getConstraints(): Matcher<View> = isAssignableFrom(type)
        override fun getDescription(): String = "set ${type.simpleName} value"
        override fun perform(controller: UiController, view: View) {
            action(type.cast(view) ?: error("Unexpected picker type"))
            controller.loopMainThreadUntilIdle()
        }
    }
}
