package com.example.online_examination_system

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.online_examination_system.repository.UserRepo
import com.example.online_examination_system.viewmodel.UserViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class UserViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Test
    fun login_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Login successful")
            null
        }.`when`(repo).login(eq("admin@exam.local"), eq("ChangeMe@123"), any())

        var successResult = false
        var messageResult = ""

        viewModel.login("admin@exam.local", "ChangeMe@123") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Login successful", messageResult)
        verify(repo).login(eq("admin@exam.local"), eq("ChangeMe@123"), any())
    }

    @Test
    fun login_failure_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Invalid credentials")
            null
        }.`when`(repo).login(eq("wrong@exam.local"), eq("wrong123"), any())

        var successResult = true
        var messageResult = ""

        viewModel.login("wrong@exam.local", "wrong123") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertFalse(successResult)
        assertEquals("Invalid credentials", messageResult)
        verify(repo).login(eq("wrong@exam.local"), eq("wrong123"), any())
    }

    @Test
    fun forgetPassword_success_test() {
        val repo = mock<UserRepo>()
        val viewModel = UserViewModel(repo)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Reset email sent")
            null
        }.`when`(repo).forgetPassword(eq("admin@exam.local"), any())

        var successResult = false
        var messageResult = ""

        viewModel.forgetPassword("admin@exam.local") { success, msg ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Reset email sent", messageResult)
        verify(repo).forgetPassword(eq("admin@exam.local"), any())
    }
}
