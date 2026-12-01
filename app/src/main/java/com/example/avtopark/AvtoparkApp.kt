package com.example.avtopark

import android.app.Application
import com.example.avtopark.data.AuthStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Точка входа приложения: готовит демонстрационные учётные записи и
 * заполняет базу автопарка при первом запуске.
 */
class AvtoparkApp : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        AuthStore.seedDemoUser(this)
        val repository = com.example.avtopark.data.AvtoparkRepository(this)
        applicationScope.launch { repository.seedIfEmpty() }
    }
}
