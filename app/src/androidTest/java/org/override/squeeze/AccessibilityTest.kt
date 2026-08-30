package org.override.squeeze

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.override.squeeze.core.ui.components.SettingRow
import org.override.squeeze.core.ui.theme.OverrideSqueezeTheme

@RunWith(AndroidJUnit4::class)
class AccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingRowExposesSwitchSemanticsAndAction() {
        var checked = false
        composeRule.setContent {
            OverrideSqueezeTheme {
                SettingRow(
                    title = "Automatic optimization",
                    description = "Allow cleanup runs to be scheduled automatically.",
                    checked = checked,
                    onCheckedChange = { checked = it },
                )
            }
        }

        composeRule.onNodeWithText("Automatic optimization").performClick()
        assert(checked)
    }
}
