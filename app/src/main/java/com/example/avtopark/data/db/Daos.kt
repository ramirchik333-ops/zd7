package com.example.avtopark.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Доступ к таблице автобусов. */
@Dao
interface BusDao {

    @Query("SELECT * FROM buses ORDER BY id ASC")
    fun observeAll(): Flow<List<BusEntity>>

    /** Группировка по состоянию: [state] = null — все состояния. */
    @Query("SELECT * FROM buses WHERE (:state IS NULL OR state = :state) ORDER BY id ASC")
    fun observeByState(state: String?): Flow<List<BusEntity>>

    @Query("SELECT * FROM buses WHERE id = :id")
    suspend fun byId(id: Long): BusEntity?

    @Query("SELECT * FROM buses ORDER BY id ASC")
    suspend fun all(): List<BusEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bus: BusEntity): Long

    @Update
    suspend fun update(bus: BusEntity)

    @Delete
    suspend fun delete(bus: BusEntity)

    @Query("SELECT COUNT(*) FROM buses")
    suspend fun count(): Int
}

/** Доступ к таблице маршрутов. */
@Dao
interface RouteDao {

    @Query("SELECT * FROM routes ORDER BY number ASC")
    fun observeAll(): Flow<List<RouteEntity>>

    /** Поиск по маршруту для главного экрана. */
    @Query(
        """
        SELECT * FROM routes
        WHERE (:query = '' OR number LIKE '%' || :query || '%' OR name LIKE '%' || :query || '%')
        ORDER BY number ASC
        """
    )
    fun search(query: String): Flow<List<RouteEntity>>

    @Transaction
    @Query("SELECT * FROM routes ORDER BY number ASC")
    fun observeWithDrivers(): Flow<List<RouteWithDrivers>>

    @Query("SELECT * FROM routes WHERE id = :id")
    suspend fun byId(id: Long): RouteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(route: RouteEntity): Long

    @Update
    suspend fun update(route: RouteEntity)

    @Delete
    suspend fun delete(route: RouteEntity)

    @Query("SELECT COUNT(*) FROM routes")
    suspend fun count(): Int
}

/** Доступ к таблице водителей и связи «водитель — маршрут». */
@Dao
interface DriverDao {

    @Transaction
    @Query("SELECT * FROM drivers ORDER BY fullName ASC")
    fun observeWithBus(): Flow<List<DriverWithBus>>

    @Query("SELECT * FROM drivers ORDER BY fullName ASC")
    fun observeAll(): Flow<List<DriverEntity>>

    @Query("SELECT * FROM drivers WHERE id = :id")
    suspend fun byId(id: Long): DriverEntity?

    @Query("SELECT * FROM drivers WHERE busId = :busId ORDER BY fullName ASC")
    suspend fun byBus(busId: Long): List<DriverEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(driver: DriverEntity): Long

    @Update
    suspend fun update(driver: DriverEntity)

    @Delete
    suspend fun delete(driver: DriverEntity)

    @Query("SELECT COUNT(*) FROM drivers")
    suspend fun count(): Int

    @Query("SELECT routeId FROM driver_routes WHERE driverId = :driverId")
    suspend fun routeIds(driverId: Long): List<Long>

    @Query("DELETE FROM driver_routes WHERE driverId = :driverId")
    suspend fun clearRoutes(driverId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun linkRoute(link: DriverRouteEntity)

    @Query("SELECT COUNT(*) FROM driver_routes WHERE routeId = :routeId")
    suspend fun driversOnRoute(routeId: Long): Int

    /** Сохраняет водителя и его маршруты одной транзакцией. */
    @Transaction
    suspend fun saveDriverWithRoutes(driver: DriverEntity, routeIds: List<Long>): Long {
        val id = if (driver.id == 0L) insert(driver) else {
            update(driver)
            driver.id
        }
        clearRoutes(id)
        routeIds.forEach { linkRoute(DriverRouteEntity(id, it)) }
        return id
    }

    @Transaction
    suspend fun deleteDriverWithRoutes(driver: DriverEntity) {
        clearRoutes(driver.id)
        delete(driver)
    }
}

/** Служебные операции заполнения базы. */
@Dao
interface SeedDao {

    @Query("SELECT COUNT(*) FROM buses")
    suspend fun busCount(): Int

    @Query("SELECT COUNT(*) FROM routes")
    suspend fun routeCount(): Int

    @Query("SELECT COUNT(*) FROM drivers")
    suspend fun driverCount(): Int

    @Upsert
    suspend fun upsertBuses(buses: List<BusEntity>)

    @Upsert
    suspend fun upsertRoutes(routes: List<RouteEntity>)

    @Upsert
    suspend fun upsertDrivers(drivers: List<DriverEntity>)

    @Upsert
    suspend fun upsertLinks(links: List<DriverRouteEntity>)
}
