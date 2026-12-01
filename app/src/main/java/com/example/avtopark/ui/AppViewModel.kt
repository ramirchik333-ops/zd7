package com.example.avtopark.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.avtopark.data.AuthStore
import com.example.avtopark.data.AvtoparkRepository
import com.example.avtopark.data.Role
import com.example.avtopark.data.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Состояние сессии: авторизация, выбранная роль и тема.
 * Хранится в ViewModel, поэтому переживает поворот экрана и смену вкладок.
 */
class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val authStore = AuthStore(application)
    val repository = AvtoparkRepository(application)

    private val _session = MutableStateFlow(authStore.currentSession())
    val session: StateFlow<UserSession?> = _session.asStateFlow()

    private val _darkTheme = MutableStateFlow(false)
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val apiKey: String get() = authStore.apiKey()

    init {
        viewModelScope.launch { repository.seedIfEmpty() }
    }

    fun toggleTheme() {
        _darkTheme.value = !_darkTheme.value
    }

    fun setTheme(dark: Boolean) {
        _darkTheme.value = dark
    }

    /** Вход: возвращает null при успехе или текст ошибки. */
    fun login(login: String, password: String, role: Role): String? {
        val result = authStore.login(login.trim(), password, role)
        return result.fold(
            onSuccess = { session ->
                _session.value = session
                _error.value = null
                null
            },
            onFailure = { it.message ?: "Не удалось войти" }
        )
    }

    /** Регистрация: возвращает null при успехе или текст ошибки. */
    fun register(login: String, email: String, password: String, role: Role): String? {
        val result = authStore.register(login.trim(), email.trim(), password, role)
        return result.fold(
            onSuccess = {
                _session.value = UserSession(login.trim(), email.trim(), role)
                authStore.saveSession(UserSession(login.trim(), email.trim(), role))
                _error.value = null
                null
            },
            onFailure = { it.message ?: "Не удалось зарегистрироваться" }
        )
    }

    fun logout() {
        authStore.logout()
        _session.value = null
    }

    fun clearError() {
        _error.value = null
    }

    fun setApiKey(key: String) = authStore.setApiKey(key)

    fun userLogin(): String = _session.value?.login ?: "гость"

    fun userRole(): Role = _session.value?.role ?: Role.PASSENGER
}
