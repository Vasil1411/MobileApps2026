package com.example.fitnessmealtracker

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.rule.GrantPermissionRule
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MealsScreenUiTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val testRules: RuleChain = RuleChain.outerRule(
        GrantPermissionRule.grant(
            *listOfNotNull(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    Manifest.permission.ACTIVITY_RECOGNITION
                } else {
                    null
                }
            ).toTypedArray()
        )
    ).around(composeRule)

    @Before
    fun openMealsScreen() {
        composeRule.onNodeWithText("Храна").performClick()
        composeRule.onNodeWithText("Smart Fitness - Хранения").assertIsDisplayed()
    }

    @Test
    fun mealsScreenDisplaysMainControls() {
        composeRule.onRoot().assertIsDisplayed()
        composeRule.onNodeWithText("📷 Сканирай").assertIsDisplayed()
        composeRule.onNodeWithText("🔍 Търси име").assertIsDisplayed()
        composeRule.onNodeWithText("Продукти").assertExists()
        composeRule.onNodeWithText("Калории").assertExists()
        composeRule.onNodeWithText("Добави хранене в дневника").assertExists()
    }

    @Test
    fun searchDialogOpensAndCloses() {
        composeRule.onNodeWithText("🔍 Търси име").performClick()
        composeRule.onNodeWithText("Търсене на продукт по име").assertIsDisplayed()
        composeRule.onNodeWithText("Затвори").performClick()
    }

    @Test
    fun canTypeInProductsField() {
        composeRule.onNodeWithText("Продукти").performTextInput("Овесени ядки")
        composeRule.onNodeWithText("Овесени ядки").assertExists()
    }
}