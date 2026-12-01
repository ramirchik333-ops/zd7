package com.example.avtopark.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.avtopark.data.MapPhoto
import com.example.avtopark.data.db.RouteEntity
import com.example.avtopark.ui.common.EmptyState
import com.example.avtopark.ui.common.InitialsBadge
import com.example.avtopark.ui.theme.PurpleGradient
import kotlinx.coroutines.flow.Flow

/**
 * Главный экран автопарка: поиск по маршруту, список маршрутов с фотографией
 * участка маршрута с Яндекс.Карт, добавление, редактирование и удаление.
 */
@Composable
fun RoutesScreen(
    routes: List<RouteEntity>,
    query: String,
    onQueryChange: (String) -> Unit,
    driversOnRoute: Map<Long, Int>,
    apiKey: String,
    canEdit: Boolean,
    onOpenRoute: (RouteEntity) -> Unit,
    onAdd: () -> Unit,
    onEdit: (RouteEntity) -> Unit,
    onDelete: (RouteEntity) -> Unit
) {
    var routeToDelete by remember { mutableStateOf<RouteEntity?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Поиск по номеру или названию маршрута") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Очистить")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(
                    text = if (query.isBlank()) "Маршруты автопарка · ${routes.size}"
                    else "Найдено: ${routes.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (routes.isEmpty()) {
                item {
                    EmptyState(
                        title = "Маршруты не найдены",
                        hint = "Измените запрос или добавьте новый маршрут"
                    )
                }
            }

            items(routes, key = { it.id }) { route ->
                RouteCard(
                    route = route,
                    driversCount = driversOnRoute[route.id] ?: 0,
                    apiKey = apiKey,
                    canEdit = canEdit,
                    onOpen = { onOpenRoute(route) },
                    onEdit = { onEdit(route) },
                    onDelete = { routeToDelete = route }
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
                Icon(Icons.Filled.Add, contentDescription = "Добавить маршрут")
            }
        }
    }

    routeToDelete?.let { route ->
        AlertDialog(
            onDismissRequest = { routeToDelete = null },
            title = { Text("Удалить маршрут №${route.number}?") },
            text = { Text("Маршрут «${route.name}» и его связи с водителями будут удалены из базы данных.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(route)
                    routeToDelete = null
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { routeToDelete = null }) { Text("Отмена") }
            }
        )
    }
}

/** Карточка маршрута: фото с Яндекс.Карт, номер, название и число водителей. */
@Composable
fun RouteCard(
    route: RouteEntity,
    driversCount: Int,
    apiKey: String,
    canEdit: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var bitmap by remember(route.id) { mutableStateOf<android.graphics.Bitmap?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    // Фотография маршрута загружается один раз и кешируется на диск.
    LaunchedEffect(route.id, route.lat, route.lon, route.endLat, route.endLon, apiKey) {
        bitmap = MapPhoto.bitmap(context, route, apiKey)
    }

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .background(Brush.linearGradient(PurpleGradient))
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Карта маршрута №${route.number}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Place,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Карта маршрута загружается",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "№ ${route.number}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (canEdit) {
                    Row {
                        RoundIconButton(
                            icon = Icons.Filled.Edit,
                            description = "Изменить маршрут",
                            onClick = onEdit
                        )
                        Spacer(Modifier.width(8.dp))
                        RoundIconButton(
                            icon = Icons.Filled.Delete,
                            description = "Удалить маршрут",
                            onClick = onDelete
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = route.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${route.lengthKm} км · ${route.stopsCount} остановок · интервал ${route.intervalMin} мин",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsBadge(text = driversCount.toString(), size = 28)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        driversCount == 0 -> "Маршрут не закреплён ни за одним водителем"
                        driversCount == 1 -> "1 водитель знает маршрут"
                        else -> "$driversCount водителей знают маршрут"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RoundIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.92f))
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = description,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
