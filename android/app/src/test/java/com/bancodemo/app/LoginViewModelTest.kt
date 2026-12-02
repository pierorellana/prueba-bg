package com.bancodemo.app

import com.bancodemo.app.data.AppException
import com.bancodemo.app.data.session.SessionRepository
import com.bancodemo.app.ui.login.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class FakeSessionRepository : SessionRepository {
        var calls = 0
        override suspend fun login(username: String, password: String) {
            calls++
            if (username != "demo" || password != "demo123") throw AppException.Unauthorized()
        }
    }

    @Test
    fun validCredentials_logIn() {
        val repository = FakeSessionRepository()
        val viewModel = LoginViewModel(repository)

        viewModel.onUsernameChange("demo")
        viewModel.onPasswordChange("demo123")
        viewModel.submit()

        assertTrue(viewModel.uiState.value.loggedIn)
        assertEquals(1, repository.calls)
    }

    @Test
    fun wrongCredentials_showError() {
        val viewModel = LoginViewModel(FakeSessionRepository())

        viewModel.onUsernameChange("demo")
        viewModel.onPasswordChange("otra")
        viewModel.submit()

        val state = viewModel.uiState.value
        assertFalse(state.loggedIn)
        assertFalse(state.isSubmitting)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun emptyFields_doNotCallBackend() {
        val repository = FakeSessionRepository()
        val viewModel = LoginViewModel(repository)

        viewModel.submit()

        assertEquals(0, repository.calls)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }
}
