package com.example.avtopark.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Роли пользователя (требование варианта 5: диспетчер, водитель, пассажир).
 */
enum class Role(val title: String, val description: String) {
    DISPATCHER("Диспетчер", "Полный доступ: автобусы, маршруты, водители"),
    DRIVER("Водитель", "Свой автобус, свои маршруты и премия"),
    PASSENGER("Пассажир", "Просмотр маршрутов и расписания");

    companion object {
        fun byName(name: String?): Role = entries.firstOrNull { it.name == name } ?: PASSENGER
    }
}

/** Данные авторизованного пользователя. */
data class UserSession(
    val login: String,
    val email: String,
    val role: Role
)

/**
 * Авторизация и выбор режима работы с сохранением в SharedPreferences
 * (требование варианта 5: «сохранением через Shared Preference»).
 */
class AuthStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Регистрация: сохраняем пару «логин → запись» в SharedPreferences. */
    fun register(login: String, email: String, password: String, role: Role): Result<Unit> {
        val key = "user_$login"
        if (prefs.contains(key)) {
            return Result.failure(IllegalArgumentException("Логин «$login» уже занят"))
        }
        prefs.edit()
            .putString("${key}_email", email)
            .putString("${key}_password", password)
            .putString("${key}_role", role.name)
            .apply()
        return Result.success(Unit)
    }

    /** Вход с проверкой логина, пароля и соответствия роли. */
    fun login(login: String, password: String, role: Role): Result<UserSession> {
        val key = "user_$login"
        if (!prefs.contains(key)) {
            return Result.failure(IllegalArgumentException("Пользователь не найден"))
        }
        val savedPassword = prefs.getString("${key}_password", null)
        if (savedPassword != password) {
            return Result.failure(IllegalArgumentException("Неверный пароль"))
        }
        val savedRole = Role.byName(prefs.getString("${key}_role", null))
        if (savedRole != role) {
            return Result.failure(IllegalArgumentException("Пользователь зарегистрирован как «${savedRole.title}»"))
        }
        val session = UserSession(login, prefs.getString("${key}_email", "") ?: "", savedRole)
        saveSession(session)
        return Result.success(session)
    }

    fun saveSession(session: UserSession) {
        prefs.edit()
            .putString(KEY_ACTIVE_LOGIN, session.login)
            .putString(KEY_ACTIVE_EMAIL, session.email)
            .putString(KEY_ACTIVE_ROLE, session.role.name)
            .apply()
    }

    fun currentSession(): UserSession? {
        val login = prefs.getString(KEY_ACTIVE_LOGIN, null) ?: return null
        return UserSession(
            login = login,
            email = prefs.getString(KEY_ACTIVE_EMAIL, "") ?: "",
            role = Role.byName(prefs.getString(KEY_ACTIVE_ROLE, null))
        )
    }

    fun logout() {
        prefs.edit()
            .remove(KEY_ACTIVE_LOGIN)
            .remove(KEY_ACTIVE_EMAIL)
            .remove(KEY_ACTIVE_ROLE)
            .apply()
    }

    /** Ключ Яндекс.Карт можно заменить в настройках, если текущий не подходит. */
    fun apiKey(): String = prefs.getString(KEY_API, DEFAULT_API_KEY) ?: DEFAULT_API_KEY

    fun setApiKey(key: String) {
        prefs.edit().putString(KEY_API, key).apply()
    }

    fun isKeyDisabled(): Boolean = prefs.getBoolean(KEY_API_DISABLED, false)

    fun disableKey() {
        prefs.edit().putBoolean(KEY_API_DISABLED, true).apply()
    }

    companion object {
        private const val PREFS_NAME = "avtopark_auth"
        private const val KEY_ACTIVE_LOGIN = "active_login"
        private const val KEY_ACTIVE_EMAIL = "active_email"
        private const val KEY_ACTIVE_ROLE = "active_role"
        private const val KEY_API = "yandex_api_key"
        private const val KEY_API_DISABLED = "yandex_api_key_disabled"

        /** Ключ, выданный для мобильного приложения. */
        const val DEFAULT_API_KEY = "903dd728-9dad-43f5-bb74-8c5a9afb7172"

        /** Демонстрационная учётная запись диспетчера, создаётся при первом запуске. */
        fun seedDemoUser(context: Context) {
            val store = AuthStore(context)
            store.register("dispatcher", "dispatcher@avtopark.ru", "Avtopark123", Role.DISPATCHER)
            store.register("driver", "driver@avtopark.ru", "Avtopark123", Role.DRIVER)
            store.register("passenger", "passenger@avtopark.ru", "Avtopark123", Role.PASSENGER)
        }

        /** Проверка корректности e-mail. */
        fun isValidEmail(email: String): Boolean =
            Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$").matches(email.trim())

        /** Логин: латиница/цифры/подчёркивание, от 4 до 16 символов. */
        fun isValidLogin(login: String): Boolean =
            Regex("^[A-Za-z0-9_]{4,16}$").matches(login.trim())

        /** Пароль: минимум 8 символов, буквы и цифры. */
        fun isValidPassword(password: String): Boolean =
            password.length >= 8 &&
                password.any { it.isLetter() } &&
                password.any { it.isDigit() }
    }
}
