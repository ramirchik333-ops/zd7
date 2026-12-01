package com.example.avtopark.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Подвижной состав автопарка.
 *
 * [id] — номенклатурный номер автобуса: первичный ключ, автоматически увеличивается на 1
 * при добавлении нового автобуса (требование варианта 5).
 * [boardNumber] — бортовой (государственный) номер, [model] — модель.
 */
@Entity(tableName = "buses")
data class BusEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val boardNumber: String,
    val model: String,
    val year: Int,
    val mileageKm: Int,
    val capacity: Int,
    /** «В работе», «На ремонте», «Списан» — группировка по состоянию. */
    val state: String,
    /** Фото автобуса в сети; если пусто — показывается иконка. */
    val photoUrl: String = ""
) {
    companion object {
        const val STATE_IN_WORK = "В работе"
        const val STATE_IN_REPAIR = "На ремонте"
        const val STATE_RETIRED = "Списан"

        val STATES = listOf(STATE_IN_WORK, STATE_IN_REPAIR, STATE_RETIRED)
    }
}

/**
 * Процент амортизации автобуса.
 * Нормативный срок службы — 10 лет, нормативный пробег — 1 000 000 км.
 * Берётся наибольшее из двух значений, результат ограничен 100 %.
 */
fun BusEntity.depreciationPercent(currentYear: Int = 2026): Int {
    val age = (currentYear - year).coerceAtLeast(0)
    val byAge = age * 100.0 / 10.0
    val byMileage = mileageKm * 100.0 / 1_000_000.0
    return maxOf(byAge, byMileage).toInt().coerceIn(0, 100)
}

/** Маршрут автопарка: поиск на главном экране идёт по номеру и названию. */
@Entity(tableName = "routes", indices = [Index(value = ["number"], unique = true)])
data class RouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** Номер маршрута, например «37». */
    val number: String,
    val name: String,
    val description: String,
    val lengthKm: Double,
    val stopsCount: Int,
    /** Начальная точка маршрута — для фотографии с Яндекс.Карт. */
    val lat: Double,
    val lon: Double,
    /** Конечная точка маршрута. */
    val endLat: Double,
    val endLon: Double,
    /** Интервал движения, мин. */
    val intervalMin: Int = 10
)

/**
 * Водитель. Каждый водитель всегда ездит на одном и том же автобусе
 * ([busId]), но один автобус может быть закреплён за несколькими водителями.
 * За закреплённый автобус начисляется премия [bonusPercent].
 */
@Entity(
    tableName = "drivers",
    foreignKeys = [
        ForeignKey(
            entity = BusEntity::class,
            parentColumns = ["id"],
            childColumns = ["busId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("busId")]
)
data class DriverEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val phone: String,
    /** Водительское удостоверение. */
    val license: String,
    val experienceYears: Int,
    val salary: Int,
    val busId: Long?,
    val bonusPercent: Int = 15
)

/**
 * Связь «водитель знает маршрут» (многие ко многим):
 * каждый водитель может знать несколько маршрутов, каждый маршрут обслуживают
 * несколько водителей.
 */
@Entity(
    tableName = "driver_routes",
    primaryKeys = ["driverId", "routeId"],
    foreignKeys = [
        ForeignKey(
            entity = DriverEntity::class,
            parentColumns = ["id"],
            childColumns = ["driverId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RouteEntity::class,
            parentColumns = ["id"],
            childColumns = ["routeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("routeId")]
)
data class DriverRouteEntity(
    val driverId: Long,
    val routeId: Long
)

/** Маршрут вместе с водителями, которые его знают. */
data class RouteWithDrivers(
    @Embedded val route: RouteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = DriverRouteEntity::class,
            parentColumn = "routeId",
            entityColumn = "driverId"
        )
    )
    val drivers: List<DriverEntity>
)

/** Водитель вместе с закреплённым автобусом и известными маршрутами. */
data class DriverWithBus(
    @Embedded val driver: DriverEntity,
    @Relation(parentColumn = "busId", entityColumn = "id")
    val bus: BusEntity?,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = DriverRouteEntity::class,
            parentColumn = "driverId",
            entityColumn = "routeId"
        )
    )
    val routes: List<RouteEntity>
)
