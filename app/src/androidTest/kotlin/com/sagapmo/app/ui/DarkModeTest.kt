package com.sagapmo.app.ui

import android.content.Context
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import com.sagapmo.app.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DarkModeTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun darkModeSwitchPersistsAndSurvivesActivityRecreation() {
        val prefs = compose.activity.getPreferences(Context.MODE_PRIVATE)
        val hadPreference = prefs.contains("dark_mode")
        compose.onNodeWithContentDescription("Settings").performClick()
        val toggle = compose.onNodeWithTag("setting-dark-mode")
        val initiallyDark = toggle.fetchSemanticsNode().config[SemanticsProperties.ToggleableState] == ToggleableState.On
        try {
            toggle.performClick()
            if (initiallyDark) toggle.assertIsOff() else toggle.assertIsOn()
            assertEquals(!initiallyDark, prefs.getBoolean("dark_mode", initiallyDark))
            compose.activityRule.scenario.recreate()
            if (initiallyDark) toggle.assertIsOff() else toggle.assertIsOn()
            toggle.performClick()
            if (initiallyDark) toggle.assertIsOn() else toggle.assertIsOff()
            assertEquals(initiallyDark, prefs.getBoolean("dark_mode", !initiallyDark))
            compose.onNodeWithText("Done").performClick()
        } finally {
            if (!hadPreference) prefs.edit().remove("dark_mode").apply()
        }
    }
}
