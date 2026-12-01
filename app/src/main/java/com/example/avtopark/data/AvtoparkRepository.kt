package com.example.avtopark.data

import android.content.Context
import com.example.avtopark.data.db.AvtoparkDatabase
import com.example.avtopark.data.db.BusEntity
import com.example.avtopark.data.db.DriverEntity
import com.example.avtopark.data.db.DriverWithBus
import com.example.avtopark.data.db.RouteEntity
import com.example.avtopark.data.db.RouteWithDrivers
import com.example.avtopark.data.db.SeedData
import com.example.avtopark.data.db.depreciationPercent
import kotlinx.coroutines.flow.Flow

/**
 * Единая точка доступа к базе автопарка для всех экранов приложения.
 * Экраны не работают с Room напрямую — только через репозиторий.
 */
class AvtoparkRepository(context: Context) {

    private val db = AvtoparkDatabase.get(context)
    private val busDao = db.busDao()
    private val routeDao = db.routeDao()
    private val driverDao = db.driverDao()

    /** Заполняет базу готовыми данными при первом запуске. */
    suspend fun seedIfEmpty() = SeedData.fillIfEmpty(db)

    // ---------- Автобусы ----------

    fun buses(): Flow<List<BusEntity>> = busDao.observeAll()

    fun busesByState(state: String?): Flow<List<BusEntity>> = busDao.observeByState(state)

    suspend fun bus(id: Long): BusEntity? = busDao.byId(id)

    suspend fun saveBus(bus: BusEntity): Long =
        if (bus.id == 0L) busDao.insert(bus) else { busDao.update(bus); bus.id }

    suspend fun deleteBus(bus: BusEntity) = busDao.delete(bus)

    // ---------- Маршруты ----------

    fun routes(): Flow<List<RouteEntity>> = routeDao.observeAll()

    fun searchRoutes(query: String): Flow<List<RouteEntity>> = routeDao.search(query)

    fun routesWithDrivers(): Flow<List<RouteWithDrivers>> = routeDao.observeWithDrivers()

    suspend fun route(id: Long): RouteEntity? = routeDao.byId(id)

    suspend fun saveRoute(route: RouteEntity): Long =
        if (route.id == 0L) routeDao.insert(route) else { routeDao.update(route); route.id }

    suspend fun deleteRoute(route: RouteEntity) = routeDao.delete(route)

    // ---------- Водители ----------

    fun driversWithBus(): Flow<List<DriverWithBus>> = driverDao.observeWithBus()

    fun drivers(): Flow<List<DriverEntity>> = driverDao.observeAll()

    suspend fun driver(id: Long): DriverEntity? = driverDao.byId(id)

    suspend fun driverRouteIds(driverId: Long): List<Long> = driverDao.routeIds(driverId)

    suspend fun saveDriver(driver: DriverEntity, routeIds: List<Long>): Long =
        driverDao.saveDriverWithRoutes(driver, routeIds)

    suspend fun deleteDriver(driver: DriverEntity) = driverDao.deleteDriverWithRoutes(driver)

    suspend fun driversOnRoute(routeId: Long): Int = driverDao.driversOnRoute(routeId)

    /** Итоги по автопарку для экрана статистики. */
    data class Summary(
        val busesTotal: Int,
        val busesInWork: Int,
        val busesInRepair: Int,
        val busesRetired: Int,
        val routesTotal: Int,
        val driversTotal: Int,
        val averageWear: Int
    )

    suspend fun summary(): Summary {
        val allBuses = busDao.all()
        return Summary(
            busesTotal = allBuses.size,
            busesInWork = allBuses.count { it.state == BusEntity.STATE_IN_WORK },
            busesInRepair = allBuses.count { it.state == BusEntity.STATE_IN_REPAIR },
            busesRetired = allBuses.count { it.state == BusEntity.STATE_RETIRED },
            routesTotal = routeDao.count(),
            driversTotal = driverDao.count(),
            averageWear = if (allBuses.isEmpty()) 0
            else allBuses.sumOf { it.depreciationPercent() } / allBuses.size
        )
    }
}
