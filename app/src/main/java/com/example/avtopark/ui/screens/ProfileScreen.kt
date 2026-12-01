package com.example.avtopark.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.avtopark.data.AuthStore
import com.example.avtopark.data.UserSession
import com.example.avtopark.data.db.depreciationPercent
import com.example.avtopark.ui.common.InitialsBadge
import com.example.avtopark.ui.common.InfoRow
import com.example.avtopark.ui.common.SectionHeader
import com.example.avtopark.ui.theme.PurpleGradient

/**
 * Экран профиля: текущая роль, сводка по автопарку, настройки темы,
 * ключ API Яндекс.Карт и выход из учётной записи.
 */
@Composable
fun ProfileScreen(
    session: UserSession?,
    busesCount: Int,
    routesCount: Int,
    driversCount: Int,
    averageWear: Int,
    darkTheme: Boolean,
    apiKey: String,
    canOpenCarousel: Boolean,
    onToggleTheme: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onOpenCarousel: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var keyDraft by rememberSaveable(apiKey) { mutableStateOf(apiKey) }
    var savedHint by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(PurpleGradient))
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsBadge(
                        text = session?.login?.take(2)?.uppercase() ?: "ГС",
                        size = 52
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = session?.login ?: "гость",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = session?.email.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Режим: ${session?.role?.title ?: "Пассажир"}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        SectionHeader("Сводка по автопарку", "Данные из локальной базы Room")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("Автобусы", busesCount.toString(), Modifier.weight(1f))
            StatCard("Маршруты", routesCount.toString(), Modifier.weight(1f))
            StatCard("Водители", driversCount.toString(), Modifier.weight(1f))
        }
        InfoRow("Средний износ парка", "$averageWear %")

        SectionHeader("Оформление", "Фиолетовая тема приложения")
        OutlinedButton(
            onClick = onToggleTheme,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (darkTheme) "Включить светлую тему" else "Включить тёмную тему")
        }

        SectionHeader(
            "Ключ API Яндекс.Карт",
            "Используется для фотографий маршрутов"
        )
        OutlinedTextField(
            value = keyDraft,
            onValueChange = {
                keyDraft = it
                savedHint = false
            },
            label = { Text("API-ключ") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    onSaveApiKey(keyDraft.trim())
                    savedHint = true
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Сохранить ключ") }
            OutlinedButton(
                onClick = {
                    keyDraft = AuthStore.DEFAULT_API_KEY
                    onSaveApiKey(AuthStore.DEFAULT_API_KEY)
                    savedHint = true
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) { Text("По умолчанию") }
        }
        if (savedHint) {
            Text(
                text = "Ключ сохранён. Карта маршрута загрузится при следующем открытии.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        if (canOpenCarousel) {
            SectionHeader("Карусель маршрутов", "Навигация через Carousel with MotionLayout")
            Button(
                onClick = onOpenCarousel,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.DirectionsBus, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Открыть карусель маршрутов")
            }
        }

        SectionHeader("Учётная запись")
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Выйти из аккаунта")
        }
        Text(
            text = "Сессия хранится в SharedPreferences: ${context.packageName}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
