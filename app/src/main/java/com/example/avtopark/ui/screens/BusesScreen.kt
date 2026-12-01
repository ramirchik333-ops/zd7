package com.example.avtopark.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.DirectionsBus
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.avtopark.data.db.BusEntity
import com.example.avtopark.data.db.depreciationPercent
import com.example.avtopark.ui.common.EmptyState
import com.example.avtopark.ui.common.InitialsBadge
import com.example.avtopark.ui.common.StateChip
import com.example.avtopark.ui.common.WearBar
import com.example.avtopark.ui.theme.PurpleGradient

/**
 * Подвижной состав автопарка с группировкой по состоянию
 * (требование варианта 5) и процентом амортизации.
 */
@Composable
fun BusesScreen(
    buses: List<BusEntity>,
    selectedState: String?,
    onStateChange: (String?) -> Unit,
    canEdit: Boolean,
    onOpenBus: (BusEntity) -> Unit,
    onAdd: () -> Unit,
    onEdit: (BusEntity) -> Unit,
    onDelete: (BusEntity) -> Unit
) {
    var busToDelete by remember { mutableStateOf<BusEntity?>(null) }

    val grouped = remember(buses, selectedState) {
        val filtered = if (selectedState == null) buses else buses.filter { it.state == selectedState }
        filtered.groupBy { it.state }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Группировка по состоянию",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChipCustom(
                            label = "Все (${buses.size})",
                            selected = selectedState == null,
                            onClick = { onStateChange(null) }
                        )
                    }
                    items(BusEntity.STATES) { state ->
                        val count = buses.count { it.state == state }
                        FilterChipCustom(
                            label = "$state ($count)",
                            selected = selectedState == state,
                            onClick = { onStateChange(if (selectedState == state) null else state) }
                        )
                    }
                }
            }

            if (grouped.isEmpty()) {
                item { EmptyState(title = "Автобусов нет", hint = "Добавьте первый автобус в автопарк") }
            }

            grouped.forEach { (state, list) ->
                item(key = "header_$state") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = list.size.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                items(list, key = { it.id }) { bus ->
                    BusCard(
                        bus = bus,
                        canEdit = canEdit,
                        onOpen = { onOpenBus(bus) },
                        onEdit = { onEdit(bus) },
                        onDelete = { busToDelete = bus }
                    )
                }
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
                Icon(Icons.Filled.Add, contentDescription = "Добавить автобус")
            }
        }
    }

    busToDelete?.let { bus ->
        AlertDialog(
            onDismissRequest = { busToDelete = null },
            title = { Text("Удалить автобус №${bus.id}?") },
            text = { Text("«${bus.model}» (${bus.boardNumber}) будет удалён. Водители останутся без закреплённого автобуса.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(bus)
                    busToDelete = null
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { busToDelete = null }) { Text("Отмена") }
            }
        )
    }
}

/** Карточка автобуса: номер, модель, состояние и амортизация. */
@Composable
fun BusCard(
    bus: BusEntity,
    canEdit: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val wear = bus.depreciationPercent()
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(PurpleGradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.DirectionsBus,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bus.model,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "№ ${bus.id} · ${bus.boardNumber} · ${bus.year} г.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StateChip(state = bus.state)
            }

            Spacer(Modifier.height(12.dp))
            WearBar(percent = wear)

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Пробег ${"%,d".format(bus.mileageKm).replace(',', ' ')} км · ${bus.capacity} мест",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
        }
    }
}

/** Фильтр-переключатель в виде «таблетки». */
@Composable
fun FilterChipCustom(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}
