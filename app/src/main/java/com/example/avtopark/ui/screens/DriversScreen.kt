package com.example.avtopark.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.avtopark.data.Payroll
import com.example.avtopark.data.db.DriverWithBus
import com.example.avtopark.data.db.RouteEntity
import com.example.avtopark.ui.common.EmptyState
import com.example.avtopark.ui.common.InitialsBadge

/**
 * Водители автопарка: закреплённый автобус, известные маршруты и премия.
 * Группировка — по маршруту (требование варианта 5).
 */
@Composable
fun DriversScreen(
    drivers: List<DriverWithBus>,
    routes: List<RouteEntity>,
    selectedRouteId: Long?,
    onRouteFilter: (Long?) -> Unit,
    canEdit: Boolean,
    onOpenDriver: (DriverWithBus) -> Unit,
    onAdd: () -> Unit,
    onEdit: (DriverWithBus) -> Unit,
    onDelete: (DriverWithBus) -> Unit
) {
    var driverToDelete by remember { mutableStateOf<DriverWithBus?>(null) }

    val filtered = remember(drivers, selectedRouteId) {
        if (selectedRouteId == null) drivers
        else drivers.filter { d -> d.routes.any { it.id == selectedRouteId } }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Группировка по маршруту",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChipCustom(
                            label = "Все (${drivers.size})",
                            selected = selectedRouteId == null,
                            onClick = { onRouteFilter(null) }
                        )
                    }
                    items(routes, key = { it.id }) { route ->
                        FilterChipCustom(
                            label = "№ ${route.number}",
                            selected = selectedRouteId == route.id,
                            onClick = {
                                onRouteFilter(if (selectedRouteId == route.id) null else route.id)
                            }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyState(
                        title = "Водителей нет",
                        hint = "Измените фильтр по маршруту или добавьте водителя"
                    )
                }
            }

            items(filtered, key = { it.driver.id }) { item ->
                DriverCard(
                    item = item,
                    canEdit = canEdit,
                    onOpen = { onOpenDriver(item) },
                    onEdit = { onEdit(item) },
                    onDelete = { driverToDelete = item }
                )
            }
        }

        if (canEdit) {
            FloatingActionButton(
                onClick = onAdd,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Добавить водителя")
            }
        }
    }

    driverToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { driverToDelete = null },
            title = { Text("Удалить водителя?") },
            text = { Text("«${item.driver.fullName}» и его связи с маршрутами будут удалены из базы данных.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(item)
                    driverToDelete = null
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { driverToDelete = null }) { Text("Отмена") }
            }
        )
    }
}

/** Карточка водителя: ФИО, автобус, маршруты, премия. */
@Composable
fun DriverCard(
    item: DriverWithBus,
    canEdit: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val driver = item.driver
    val initials = remember(driver.fullName) {
        driver.fullName.split(' ')
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
    }
    val total = Payroll.total(driver.salary, driver.bonusPercent, driver.experienceYears)

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsBadge(text = initials, size = 46)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = driver.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Стаж ${driver.experienceYears} лет · ${driver.license}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (canEdit) {
                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(
                                Icons.Filled.Edit,
                                contentDescription = "Изменить",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Удалить",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Автобус:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = item.bus?.let { "№ ${it.id} · ${it.boardNumber} · ${it.model}" }
                            ?: "не закреплён",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Маршруты: " + if (item.routes.isEmpty()) "нет"
                else item.routes.joinToString(", ") { "№${it.number}" },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "К выплате: ${Payroll.money(total)} (премия ${driver.bonusPercent} % за автобус)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
