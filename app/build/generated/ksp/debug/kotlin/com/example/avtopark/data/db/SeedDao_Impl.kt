package com.example.avtopark.`data`.db

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SeedDao_Impl(
  __db: RoomDatabase,
) : SeedDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfBusEntity: EntityUpsertAdapter<BusEntity>

  private val __upsertAdapterOfRouteEntity: EntityUpsertAdapter<RouteEntity>

  private val __upsertAdapterOfDriverEntity: EntityUpsertAdapter<DriverEntity>

  private val __upsertAdapterOfDriverRouteEntity: EntityUpsertAdapter<DriverRouteEntity>
  init {
    this.__db = __db
    this.__upsertAdapterOfBusEntity = EntityUpsertAdapter<BusEntity>(object : EntityInsertAdapter<BusEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `buses` (`id`,`boardNumber`,`model`,`year`,`mileageKm`,`capacity`,`state`,`photoUrl`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: BusEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.boardNumber)
        statement.bindText(3, entity.model)
        statement.bindLong(4, entity.year.toLong())
        statement.bindLong(5, entity.mileageKm.toLong())
        statement.bindLong(6, entity.capacity.toLong())
        statement.bindText(7, entity.state)
        statement.bindText(8, entity.photoUrl)
      }
    }, object : EntityDeleteOrUpdateAdapter<BusEntity>() {
      protected override fun createQuery(): String = "UPDATE `buses` SET `id` = ?,`boardNumber` = ?,`model` = ?,`year` = ?,`mileageKm` = ?,`capacity` = ?,`state` = ?,`photoUrl` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: BusEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.boardNumber)
        statement.bindText(3, entity.model)
        statement.bindLong(4, entity.year.toLong())
        statement.bindLong(5, entity.mileageKm.toLong())
        statement.bindLong(6, entity.capacity.toLong())
        statement.bindText(7, entity.state)
        statement.bindText(8, entity.photoUrl)
        statement.bindLong(9, entity.id)
      }
    })
    this.__upsertAdapterOfRouteEntity = EntityUpsertAdapter<RouteEntity>(object : EntityInsertAdapter<RouteEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `routes` (`id`,`number`,`name`,`description`,`lengthKm`,`stopsCount`,`lat`,`lon`,`endLat`,`endLon`,`intervalMin`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: RouteEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.number)
        statement.bindText(3, entity.name)
        statement.bindText(4, entity.description)
        statement.bindDouble(5, entity.lengthKm)
        statement.bindLong(6, entity.stopsCount.toLong())
        statement.bindDouble(7, entity.lat)
        statement.bindDouble(8, entity.lon)
        statement.bindDouble(9, entity.endLat)
        statement.bindDouble(10, entity.endLon)
        statement.bindLong(11, entity.intervalMin.toLong())
      }
    }, object : EntityDeleteOrUpdateAdapter<RouteEntity>() {
      protected override fun createQuery(): String = "UPDATE `routes` SET `id` = ?,`number` = ?,`name` = ?,`description` = ?,`lengthKm` = ?,`stopsCount` = ?,`lat` = ?,`lon` = ?,`endLat` = ?,`endLon` = ?,`intervalMin` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: RouteEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.number)
        statement.bindText(3, entity.name)
        statement.bindText(4, entity.description)
        statement.bindDouble(5, entity.lengthKm)
        statement.bindLong(6, entity.stopsCount.toLong())
        statement.bindDouble(7, entity.lat)
        statement.bindDouble(8, entity.lon)
        statement.bindDouble(9, entity.endLat)
        statement.bindDouble(10, entity.endLon)
        statement.bindLong(11, entity.intervalMin.toLong())
        statement.bindLong(12, entity.id)
      }
    })
    this.__upsertAdapterOfDriverEntity = EntityUpsertAdapter<DriverEntity>(object : EntityInsertAdapter<DriverEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `drivers` (`id`,`fullName`,`phone`,`license`,`experienceYears`,`salary`,`busId`,`bonusPercent`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: DriverEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.fullName)
        statement.bindText(3, entity.phone)
        statement.bindText(4, entity.license)
        statement.bindLong(5, entity.experienceYears.toLong())
        statement.bindLong(6, entity.salary.toLong())
        val _tmpBusId: Long? = entity.busId
        if (_tmpBusId == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpBusId)
        }
        statement.bindLong(8, entity.bonusPercent.toLong())
      }
    }, object : EntityDeleteOrUpdateAdapter<DriverEntity>() {
      protected override fun createQuery(): String = "UPDATE `drivers` SET `id` = ?,`fullName` = ?,`phone` = ?,`license` = ?,`experienceYears` = ?,`salary` = ?,`busId` = ?,`bonusPercent` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: DriverEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.fullName)
        statement.bindText(3, entity.phone)
        statement.bindText(4, entity.license)
        statement.bindLong(5, entity.experienceYears.toLong())
        statement.bindLong(6, entity.salary.toLong())
        val _tmpBusId: Long? = entity.busId
        if (_tmpBusId == null) {
          statement.bindNull(7)
        } else {
          statement.bindLong(7, _tmpBusId)
        }
        statement.bindLong(8, entity.bonusPercent.toLong())
        statement.bindLong(9, entity.id)
      }
    })
    this.__upsertAdapterOfDriverRouteEntity = EntityUpsertAdapter<DriverRouteEntity>(object : EntityInsertAdapter<DriverRouteEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `driver_routes` (`driverId`,`routeId`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: DriverRouteEntity) {
        statement.bindLong(1, entity.driverId)
        statement.bindLong(2, entity.routeId)
      }
    }, object : EntityDeleteOrUpdateAdapter<DriverRouteEntity>() {
      protected override fun createQuery(): String = "UPDATE `driver_routes` SET `driverId` = ?,`routeId` = ? WHERE `driverId` = ? AND `routeId` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: DriverRouteEntity) {
        statement.bindLong(1, entity.driverId)
        statement.bindLong(2, entity.routeId)
        statement.bindLong(3, entity.driverId)
        statement.bindLong(4, entity.routeId)
      }
    })
  }

  public override suspend fun upsertBuses(buses: List<BusEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfBusEntity.upsert(_connection, buses)
  }

  public override suspend fun upsertRoutes(routes: List<RouteEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfRouteEntity.upsert(_connection, routes)
  }

  public override suspend fun upsertDrivers(drivers: List<DriverEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfDriverEntity.upsert(_connection, drivers)
  }

  public override suspend fun upsertLinks(links: List<DriverRouteEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfDriverRouteEntity.upsert(_connection, links)
  }

  public override suspend fun busCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM buses"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun routeCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM routes"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun driverCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM drivers"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
