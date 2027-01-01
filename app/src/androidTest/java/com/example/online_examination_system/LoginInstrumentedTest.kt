package com.example.online_examination_system

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.online_examination_system.view.ForgotPasswordActivity
import com.example.online_examination_system.view.LoginActivity
import com.example.online_examination_system.view.TermsActivity
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginInstrumentedTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<LoginActivity>()

    @Before
    fun setup() {
        Intents.init()
    }

    @After
    fun tearDown() {
        Intents.release()
    }

    @Test
    fun testLoginUi_acceptsInputAndDisplaysLoginButton() {
        composeRule.onNodeWithTag("email")
            .performTextInput("admin@exam.local")

        composeRule.onNodeWithTag("password")
            .performTextInput("ChangeMe@123")

        composeRule.onNodeWithTag("login")
            .assertIsDisplayed()
    }

    @Test
    fun testForgotPassword_navigatesToForgotPasswordActivity() {
        composeRule.onNodeWithTag("forgotPassword")
            .performClick()

        Intents.intended(hasComponent(ForgotPasswordActivity::class.java.name))
    }

    @Test
    fun testTerms_navigatesToTermsActivity() {
        composeRule.onNodeWithTag("terms")
            .performClick()

        Intents.intended(hasComponent(TermsActivity::class.java.name))
    }
}
