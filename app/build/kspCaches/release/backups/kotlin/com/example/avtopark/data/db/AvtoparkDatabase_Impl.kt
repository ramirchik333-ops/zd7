package com.example.avtopark.`data`.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AvtoparkDatabase_Impl : AvtoparkDatabase() {
  private val _busDao: Lazy<BusDao> = lazy {
    BusDao_Impl(this)
  }

  private val _routeDao: Lazy<RouteDao> = lazy {
    RouteDao_Impl(this)
  }

  private val _driverDao: Lazy<DriverDao> = lazy {
    DriverDao_Impl(this)
  }

  private val _seedDao: Lazy<SeedDao> = lazy {
    SeedDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "c3cf6ce11a5d97fee4a44de1075e27b0", "2b1cfe4913d7fba10ad1021df08eaedc") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `buses` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `boardNumber` TEXT NOT NULL, `model` TEXT NOT NULL, `year` INTEGER NOT NULL, `mileageKm` INTEGER NOT NULL, `capacity` INTEGER NOT NULL, `state` TEXT NOT NULL, `photoUrl` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `routes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `number` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `lengthKm` REAL NOT NULL, `stopsCount` INTEGER NOT NULL, `lat` REAL NOT NULL, `lon` REAL NOT NULL, `endLat` REAL NOT NULL, `endLon` REAL NOT NULL, `intervalMin` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_routes_number` ON `routes` (`number`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `drivers` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `fullName` TEXT NOT NULL, `phone` TEXT NOT NULL, `license` TEXT NOT NULL, `experienceYears` INTEGER NOT NULL, `salary` INTEGER NOT NULL, `busId` INTEGER, `bonusPercent` INTEGER NOT NULL, FOREIGN KEY(`busId`) REFERENCES `buses`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_drivers_busId` ON `drivers` (`busId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `driver_routes` (`driverId` INTEGER NOT NULL, `routeId` INTEGER NOT NULL, PRIMARY KEY(`driverId`, `routeId`), FOREIGN KEY(`driverId`) REFERENCES `drivers`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`routeId`) REFERENCES `routes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_driver_routes_routeId` ON `driver_routes` (`routeId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'c3cf6ce11a5d97fee4a44de1075e27b0')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `buses`")
        connection.execSQL("DROP TABLE IF EXISTS `routes`")
        connection.execSQL("DROP TABLE IF EXISTS `drivers`")
        connection.execSQL("DROP TABLE IF EXISTS `driver_routes`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsBuses: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsBuses.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBuses.put("boardNumber", TableInfo.Column("boardNumber", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBuses.put("model", TableInfo.Column("model", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBuses.put("year", TableInfo.Column("year", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBuses.put("mileageKm", TableInfo.Column("mileageKm", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBuses.put("capacity", TableInfo.Column("capacity", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBuses.put("state", TableInfo.Column("state", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBuses.put("photoUrl", TableInfo.Column("photoUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysBuses: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesBuses: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoBuses: TableInfo = TableInfo("buses", _columnsBuses, _foreignKeysBuses, _indicesBuses)
        val _existingBuses: TableInfo = read(connection, "buses")
        if (!_infoBuses.equals(_existingBuses)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |buses(com.example.avtopark.data.db.BusEntity).
              | Expected:
              |""".trimMargin() + _infoBuses + """
              |
              | Found:
              |""".trimMargin() + _existingBuses)
        }
        val _columnsRoutes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRoutes.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("number", TableInfo.Column("number", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("description", TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("lengthKm", TableInfo.Column("lengthKm", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("stopsCount", TableInfo.Column("stopsCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("lat", TableInfo.Column("lat", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("lon", TableInfo.Column("lon", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("endLat", TableInfo.Column("endLat", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("endLon", TableInfo.Column("endLon", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutes.put("intervalMin", TableInfo.Column("intervalMin", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRoutes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesRoutes: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesRoutes.add(TableInfo.Index("index_routes_number", true, listOf("number"), listOf("ASC")))
        val _infoRoutes: TableInfo = TableInfo("routes", _columnsRoutes, _foreignKeysRoutes, _indicesRoutes)
        val _existingRoutes: TableInfo = read(connection, "routes")
        if (!_infoRoutes.equals(_existingRoutes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |routes(com.example.avtopark.data.db.RouteEntity).
              | Expected:
              |""".trimMargin() + _infoRoutes + """
              |
              | Found:
              |""".trimMargin() + _existingRoutes)
        }
        val _columnsDrivers: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsDrivers.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDrivers.put("fullName", TableInfo.Column("fullName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDrivers.put("phone", TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDrivers.put("license", TableInfo.Column("license", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDrivers.put("experienceYears", TableInfo.Column("experienceYears", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDrivers.put("salary", TableInfo.Column("salary", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDrivers.put("busId", TableInfo.Column("busId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDrivers.put("bonusPercent", TableInfo.Column("bonusPercent", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysDrivers: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysDrivers.add(TableInfo.ForeignKey("buses", "SET NULL", "NO ACTION", listOf("busId"), listOf("id")))
        val _indicesDrivers: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesDrivers.add(TableInfo.Index("index_drivers_busId", false, listOf("busId"), listOf("ASC")))
        val _infoDrivers: TableInfo = TableInfo("drivers", _columnsDrivers, _foreignKeysDrivers, _indicesDrivers)
        val _existingDrivers: TableInfo = read(connection, "drivers")
        if (!_infoDrivers.equals(_existingDrivers)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |drivers(com.example.avtopark.data.db.DriverEntity).
              | Expected:
              |""".trimMargin() + _infoDrivers + """
              |
              | Found:
              |""".trimMargin() + _existingDrivers)
        }
        val _columnsDriverRoutes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsDriverRoutes.put("driverId", TableInfo.Column("driverId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsDriverRoutes.put("routeId", TableInfo.Column("routeId", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysDriverRoutes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysDriverRoutes.add(TableInfo.ForeignKey("drivers", "CASCADE", "NO ACTION", listOf("driverId"), listOf("id")))
        _foreignKeysDriverRoutes.add(TableInfo.ForeignKey("routes", "CASCADE", "NO ACTION", listOf("routeId"), listOf("id")))
        val _indicesDriverRoutes: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesDriverRoutes.add(TableInfo.Index("index_driver_routes_routeId", false, listOf("routeId"), listOf("ASC")))
        val _infoDriverRoutes: TableInfo = TableInfo("driver_routes", _columnsDriverRoutes, _foreignKeysDriverRoutes, _indicesDriverRoutes)
        val _existingDriverRoutes: TableInfo = read(connection, "driver_routes")
        if (!_infoDriverRoutes.equals(_existingDriverRoutes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |driver_routes(com.example.avtopark.data.db.DriverRouteEntity).
              | Expected:
              |""".trimMargin() + _infoDriverRoutes + """
              |
              | Found:
              |""".trimMargin() + _existingDriverRoutes)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "buses", "routes", "drivers", "driver_routes")
  }

  public override fun clearAllTables() {
    super.performClear(true, "buses", "routes", "drivers", "driver_routes")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(BusDao::class, BusDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(RouteDao::class, RouteDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(DriverDao::class, DriverDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(SeedDao::class, SeedDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun busDao(): BusDao = _busDao.value

  public override fun routeDao(): RouteDao = _routeDao.value

  public override fun driverDao(): DriverDao = _driverDao.value

  public override fun seedDao(): SeedDao = _seedDao.value
}
