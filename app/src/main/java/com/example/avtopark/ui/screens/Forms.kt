package com.example.avtopark.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.avtopark.data.db.BusEntity
import com.example.avtopark.data.db.DriverEntity
import com.example.avtopark.data.db.RouteEntity
import com.example.avtopark.ui.common.SectionHeader

/**
 * Форма добавления и редактирования маршрута (требование варианта 5:
 * «Редактирование, удаление, добавление автобусов и маршрутов»).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteFormSheet(
    initial: RouteEntity?,
    onDismiss: () -> Unit,
    onSave: (RouteEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var number by rememberSaveable(initial?.id) { mutableStateOf(initial?.number ?: "") }
    var name by rememberSaveable(initial?.id) { mutableStateOf(initial?.name ?: "") }
    var description by rememberSaveable(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var length by rememberSaveable(initial?.id) { mutableStateOf(initial?.lengthKm?.toString() ?: "") }
    var stops by rememberSaveable(initial?.id) { mutableStateOf(initial?.stopsCount?.toString() ?: "") }
    var interval by rememberSaveable(initial?.id) { mutableStateOf(initial?.intervalMin?.toString() ?: "10") }
    var lat by rememberSaveable(initial?.id) { mutableStateOf(initial?.lat?.toString() ?: "56.838011") }
    var lon by rememberSaveable(initial?.id) { mutableStateOf(initial?.lon?.toString() ?: "60.597474") }
    var endLat by rememberSaveable(initial?.id) { mutableStateOf(initial?.endLat?.toString() ?: "56.790100") }
    var endLon by rememberSaveable(initial?.id) { mutableStateOf(initial?.endLon?.toString() ?: "60.545100") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader(
                title = if (initial == null) "Новый маршрут" else "Маршрут №${initial.number}",
                subtitle = "Координаты нужны для фотографии маршрута с Яндекс.Карт"
            )
            OutlinedTextField(
                value = number, onValueChange = { number = it.filter(Char::isDigit) },
                label = { Text("Номер маршрута") }, singleLine = true,
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Название маршрута") }, singleLine = true,
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description, onValueChange = { description = it },
                label = { Text("Описание") }, minLines = 2,
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = length, onValueChange = { length = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Длина, км") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = stops, onValueChange = { stops = it.filter(Char::isDigit) },
                    label = { Text("Остановок") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = interval, onValueChange = { interval = it.filter(Char::isDigit) },
                label = { Text("Интервал движения, мин") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = lat, onValueChange = { lat = it },
                    label = { Text("Широта начала") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lon, onValueChange = { lon = it },
                    label = { Text("Долгота начала") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = endLat, onValueChange = { endLat = it },
                    label = { Text("Широта конца") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = endLon, onValueChange = { endLon = it },
                    label = { Text("Долгота конца") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)
                )
            }

            error?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text("Отмена")
                }
                Button(
                    onClick = {
                        val lengthValue = length.toDoubleOrNull()
                        val stopsValue = stops.toIntOrNull()
                        val intervalValue = interval.toIntOrNull() ?: 10
                        val latValue = lat.toDoubleOrNull()
                        val lonValue = lon.toDoubleOrNull()
                        val endLatValue = endLat.toDoubleOrNull()
                        val endLonValue = endLon.toDoubleOrNull()
                        error = when {
                            number.isBlank() -> "Укажите номер маршрута"
                            name.isBlank() -> "Укажите название маршрута"
                            lengthValue == null || lengthValue <= 0 -> "Длина маршрута должна быть числом больше нуля"
                            stopsValue == null || stopsValue <= 0 -> "Укажите количество остановок"
                            latValue == null || lonValue == null -> "Проверьте координаты начала маршрута"
                            endLatValue == null || endLonValue == null -> "Проверьте координаты конца маршрута"
                            else -> null
                        }
                        if (error == null) {
                            onSave(
                                RouteEntity(
                                    id = initial?.id ?: 0,
                                    number = number,
                                    name = name,
                                    description = description,
                                    lengthKm = lengthValue!!,
                                    stopsCount = stopsValue!!,
                                    lat = latValue!!,
                                    lon = lonValue!!,
                                    endLat = endLatValue!!,
                                    endLon = endLonValue!!,
                                    intervalMin = intervalValue
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Сохранить")
                }
            }
        }
    }
}

/** Форма добавления и редактирования автобуса. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusFormSheet(
    initial: BusEntity?,
    onDismiss: () -> Unit,
    onSave: (BusEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var boardNumber by rememberSaveable(initial?.id) { mutableStateOf(initial?.boardNumber ?: "") }
    var model by rememberSaveable(initial?.id) { mutableStateOf(initial?.model ?: "") }
    var year by rememberSaveable(initial?.id) { mutableStateOf(initial?.year?.toString() ?: "2020") }
    var mileage by rememberSaveable(initial?.id) { mutableStateOf(initial?.mileageKm?.toString() ?: "0") }
    var capacity by rememberSaveable(initial?.id) { mutableStateOf(initial?.capacity?.toString() ?: "90") }
    var state by rememberSaveable(initial?.id) { mutableStateOf(initial?.state ?: BusEntity.STATE_IN_WORK) }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader(
                title = if (initial == null) "Новый автобус" else "Автобус №${initial.id}",
                subtitle = "Номенклатурный номер присваивается автоматически"
            )
            OutlinedTextField(
                value = boardNumber, onValueChange = { boardNumber = it },
                label = { Text("Бортовой номер") }, singleLine = true,
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = model, onValueChange = { model = it },
                label = { Text("Модель автобуса") }, singleLine = true,
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = year, onValueChange = { year = it.filter(Char::isDigit) },
                    label = { Text("Год выпуска") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = capacity, onValueChange = { capacity = it.filter(Char::isDigit) },
                    label = { Text("Мест") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = mileage, onValueChange = { mileage = it.filter(Char::isDigit) },
                label = { Text("Пробег, км") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Состояние",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BusEntity.STATES.forEach { item ->
                    FilterChip(
                        selected = state == item,
                        onClick = { state = item },
                        label = { Text(item, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            error?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Отмена") }
                Button(
                    onClick = {
                        val yearValue = year.toIntOrNull()
                        val mileageValue = mileage.toIntOrNull()
                        val capacityValue = capacity.toIntOrNull()
                        error = when {
                            boardNumber.isBlank() -> "Укажите бортовой номер"
                            model.isBlank() -> "Укажите модель автобуса"
                            yearValue == null || yearValue !in 1980..2026 -> "Год выпуска: от 1980 до 2026"
                            mileageValue == null || mileageValue < 0 -> "Проверьте пробег"
                            capacityValue == null || capacityValue <= 0 -> "Укажите количество мест"
                            else -> null
                        }
                        if (error == null) {
                            onSave(
                                BusEntity(
                                    id = initial?.id ?: 0,
                                    boardNumber = boardNumber,
                                    model = model,
                                    year = yearValue!!,
                                    mileageKm = mileageValue!!,
                                    capacity = capacityValue!!,
                                    state = state,
                                    photoUrl = initial?.photoUrl ?: ""
                                )
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Сохранить") }
            }
        }
    }
}

/** Форма добавления и редактирования водителя вместе с его маршрутами. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverFormSheet(
    initial: DriverEntity?,
    initialRouteIds: List<Long>,
    buses: List<BusEntity>,
    routes: List<RouteEntity>,
    onDismiss: () -> Unit,
    onSave: (DriverEntity, List<Long>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fullName by rememberSaveable(initial?.id) { mutableStateOf(initial?.fullName ?: "") }
    var phone by rememberSaveable(initial?.id) { mutableStateOf(initial?.phone ?: "+7 ") }
    var license by rememberSaveable(initial?.id) { mutableStateOf(initial?.license ?: "") }
    var experience by rememberSaveable(initial?.id) { mutableStateOf(initial?.experienceYears?.toString() ?: "5") }
    var salary by rememberSaveable(initial?.id) { mutableStateOf(initial?.salary?.toString() ?: "60000") }
    var bonus by rememberSaveable(initial?.id) { mutableStateOf(initial?.bonusPercent?.toString() ?: "15") }
    var busId by rememberSaveable(initial?.id) { mutableStateOf(initial?.busId) }
    var selectedRoutes by rememberSaveable(initial?.id) {
        mutableStateOf(initialRouteIds.toSet())
    }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader(
                title = if (initial == null) "Новый водитель" else "Водитель",
                subtitle = "Каждый водитель ездит на одном закреплённом автобусе"
            )
            OutlinedTextField(
                value = fullName, onValueChange = { fullName = it },
                label = { Text("ФИО") }, singleLine = true,
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone, onValueChange = { phone = it },
                label = { Text("Телефон") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = license, onValueChange = { license = it },
                label = { Text("Водительское удостоверение") }, singleLine = true,
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = experience, onValueChange = { experience = it.filter(Char::isDigit) },
                    label = { Text("Стаж, лет") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = salary, onValueChange = { salary = it.filter(Char::isDigit) },
                    label = { Text("Оклад, ₽") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = bonus, onValueChange = { bonus = it.filter(Char::isDigit) },
                label = { Text("Премия за автобус, %") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Закреплённый автобус",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                buses.forEach { bus ->
                    FilterChip(
                        selected = busId == bus.id,
                        onClick = { busId = if (busId == bus.id) null else bus.id },
                        label = {
                            Text(
                                "№ ${bus.id} · ${bus.boardNumber} · ${bus.model}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    )
                }
            }

            Text(
                text = "Маршруты, которые знает водитель",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                routes.forEach { route ->
                    FilterChip(
                        selected = selectedRoutes.contains(route.id),
                        onClick = {
                            selectedRoutes = if (selectedRoutes.contains(route.id)) {
                                selectedRoutes - route.id
                            } else {
                                selectedRoutes + route.id
                            }
                        },
                        label = {
                            Text("№ ${route.number} · ${route.name}", style = MaterialTheme.typography.labelSmall)
                        }
                    )
                }
            }

            error?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Отмена") }
                Button(
                    onClick = {
                        val experienceValue = experience.toIntOrNull()
                        val salaryValue = salary.toIntOrNull()
                        val bonusValue = bonus.toIntOrNull()
                        error = when {
                            fullName.isBlank() -> "Укажите ФИО водителя"
                            phone.length < 6 -> "Укажите телефон"
                            license.isBlank() -> "Укажите номер удостоверения"
                            experienceValue == null || experienceValue < 0 -> "Проверьте стаж"
                            salaryValue == null || salaryValue <= 0 -> "Проверьте оклад"
                            bonusValue == null || bonusValue !in 0..50 -> "Премия: от 0 до 50 %"
                            else -> null
                        }
                        if (error == null) {
                            onSave(
                                DriverEntity(
                                    id = initial?.id ?: 0,
                                    fullName = fullName,
                                    phone = phone,
                                    license = license,
                                    experienceYears = experienceValue!!,
                                    salary = salaryValue!!,
                                    busId = busId,
                                    bonusPercent = bonusValue!!
                                ),
                                selectedRoutes.toList()
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Сохранить") }
            }
        }
    }
}
