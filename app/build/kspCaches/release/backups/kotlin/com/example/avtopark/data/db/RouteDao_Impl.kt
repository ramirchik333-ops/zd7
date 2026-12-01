package com.example.avtopark.`data`.db

import androidx.collection.LongSparseArray
import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.room.util.recursiveFetchLongSparseArray
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Double
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class RouteDao_Impl(
  __db: RoomDatabase,
) : RouteDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfRouteEntity: EntityInsertAdapter<RouteEntity>

  private val __deleteAdapterOfRouteEntity: EntityDeleteOrUpdateAdapter<RouteEntity>

  private val __updateAdapterOfRouteEntity: EntityDeleteOrUpdateAdapter<RouteEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfRouteEntity = object : EntityInsertAdapter<RouteEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `routes` (`id`,`number`,`name`,`description`,`lengthKm`,`stopsCount`,`lat`,`lon`,`endLat`,`endLon`,`intervalMin`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)"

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
    }
    this.__deleteAdapterOfRouteEntity = object : EntityDeleteOrUpdateAdapter<RouteEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `routes` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: RouteEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfRouteEntity = object : EntityDeleteOrUpdateAdapter<RouteEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `routes` SET `id` = ?,`number` = ?,`name` = ?,`description` = ?,`lengthKm` = ?,`stopsCount` = ?,`lat` = ?,`lon` = ?,`endLat` = ?,`endLon` = ?,`intervalMin` = ? WHERE `id` = ?"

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
    }
  }

  public override suspend fun insert(route: RouteEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfRouteEntity.insertAndReturnId(_connection, route)
    _result
  }

  public override suspend fun delete(route: RouteEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfRouteEntity.handle(_connection, route)
  }

  public override suspend fun update(route: RouteEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfRouteEntity.handle(_connection, route)
  }

  public override fun observeAll(): Flow<List<RouteEntity>> {
    val _sql: String = "SELECT * FROM routes ORDER BY number ASC"
    return createFlow(__db, false, arrayOf("routes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfLengthKm: Int = getColumnIndexOrThrow(_stmt, "lengthKm")
        val _columnIndexOfStopsCount: Int = getColumnIndexOrThrow(_stmt, "stopsCount")
        val _columnIndexOfLat: Int = getColumnIndexOrThrow(_stmt, "lat")
        val _columnIndexOfLon: Int = getColumnIndexOrThrow(_stmt, "lon")
        val _columnIndexOfEndLat: Int = getColumnIndexOrThrow(_stmt, "endLat")
        val _columnIndexOfEndLon: Int = getColumnIndexOrThrow(_stmt, "endLon")
        val _columnIndexOfIntervalMin: Int = getColumnIndexOrThrow(_stmt, "intervalMin")
        val _result: MutableList<RouteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RouteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNumber: String
          _tmpNumber = _stmt.getText(_columnIndexOfNumber)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpLengthKm: Double
          _tmpLengthKm = _stmt.getDouble(_columnIndexOfLengthKm)
          val _tmpStopsCount: Int
          _tmpStopsCount = _stmt.getLong(_columnIndexOfStopsCount).toInt()
          val _tmpLat: Double
          _tmpLat = _stmt.getDouble(_columnIndexOfLat)
          val _tmpLon: Double
          _tmpLon = _stmt.getDouble(_columnIndexOfLon)
          val _tmpEndLat: Double
          _tmpEndLat = _stmt.getDouble(_columnIndexOfEndLat)
          val _tmpEndLon: Double
          _tmpEndLon = _stmt.getDouble(_columnIndexOfEndLon)
          val _tmpIntervalMin: Int
          _tmpIntervalMin = _stmt.getLong(_columnIndexOfIntervalMin).toInt()
          _item = RouteEntity(_tmpId,_tmpNumber,_tmpName,_tmpDescription,_tmpLengthKm,_tmpStopsCount,_tmpLat,_tmpLon,_tmpEndLat,_tmpEndLon,_tmpIntervalMin)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun search(query: String): Flow<List<RouteEntity>> {
    val _sql: String = """
        |
        |        SELECT * FROM routes
        |        WHERE (? = '' OR number LIKE '%' || ? || '%' OR name LIKE '%' || ? || '%')
        |        ORDER BY number ASC
        |        
        """.trimMargin()
    return createFlow(__db, false, arrayOf("routes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, query)
        _argIndex = 2
        _stmt.bindText(_argIndex, query)
        _argIndex = 3
        _stmt.bindText(_argIndex, query)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfLengthKm: Int = getColumnIndexOrThrow(_stmt, "lengthKm")
        val _columnIndexOfStopsCount: Int = getColumnIndexOrThrow(_stmt, "stopsCount")
        val _columnIndexOfLat: Int = getColumnIndexOrThrow(_stmt, "lat")
        val _columnIndexOfLon: Int = getColumnIndexOrThrow(_stmt, "lon")
        val _columnIndexOfEndLat: Int = getColumnIndexOrThrow(_stmt, "endLat")
        val _columnIndexOfEndLon: Int = getColumnIndexOrThrow(_stmt, "endLon")
        val _columnIndexOfIntervalMin: Int = getColumnIndexOrThrow(_stmt, "intervalMin")
        val _result: MutableList<RouteEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: RouteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNumber: String
          _tmpNumber = _stmt.getText(_columnIndexOfNumber)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpLengthKm: Double
          _tmpLengthKm = _stmt.getDouble(_columnIndexOfLengthKm)
          val _tmpStopsCount: Int
          _tmpStopsCount = _stmt.getLong(_columnIndexOfStopsCount).toInt()
          val _tmpLat: Double
          _tmpLat = _stmt.getDouble(_columnIndexOfLat)
          val _tmpLon: Double
          _tmpLon = _stmt.getDouble(_columnIndexOfLon)
          val _tmpEndLat: Double
          _tmpEndLat = _stmt.getDouble(_columnIndexOfEndLat)
          val _tmpEndLon: Double
          _tmpEndLon = _stmt.getDouble(_columnIndexOfEndLon)
          val _tmpIntervalMin: Int
          _tmpIntervalMin = _stmt.getLong(_columnIndexOfIntervalMin).toInt()
          _item = RouteEntity(_tmpId,_tmpNumber,_tmpName,_tmpDescription,_tmpLengthKm,_tmpStopsCount,_tmpLat,_tmpLon,_tmpEndLat,_tmpEndLon,_tmpIntervalMin)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeWithDrivers(): Flow<List<RouteWithDrivers>> {
    val _sql: String = "SELECT * FROM routes ORDER BY number ASC"
    return createFlow(__db, true, arrayOf("driver_routes", "drivers", "routes")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfLengthKm: Int = getColumnIndexOrThrow(_stmt, "lengthKm")
        val _columnIndexOfStopsCount: Int = getColumnIndexOrThrow(_stmt, "stopsCount")
        val _columnIndexOfLat: Int = getColumnIndexOrThrow(_stmt, "lat")
        val _columnIndexOfLon: Int = getColumnIndexOrThrow(_stmt, "lon")
        val _columnIndexOfEndLat: Int = getColumnIndexOrThrow(_stmt, "endLat")
        val _columnIndexOfEndLon: Int = getColumnIndexOrThrow(_stmt, "endLon")
        val _columnIndexOfIntervalMin: Int = getColumnIndexOrThrow(_stmt, "intervalMin")
        val _collectionDrivers: LongSparseArray<MutableList<DriverEntity>> = LongSparseArray<MutableList<DriverEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfId)
          if (!_collectionDrivers.containsKey(_tmpKey)) {
            _collectionDrivers.put(_tmpKey, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipdriversAscomExampleAvtoparkDataDbDriverEntity(_connection, _collectionDrivers)
        val _result: MutableList<RouteWithDrivers> = mutableListOf()
        while (_stmt.step()) {
          val _item: RouteWithDrivers
          val _tmpRoute: RouteEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNumber: String
          _tmpNumber = _stmt.getText(_columnIndexOfNumber)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpLengthKm: Double
          _tmpLengthKm = _stmt.getDouble(_columnIndexOfLengthKm)
          val _tmpStopsCount: Int
          _tmpStopsCount = _stmt.getLong(_columnIndexOfStopsCount).toInt()
          val _tmpLat: Double
          _tmpLat = _stmt.getDouble(_columnIndexOfLat)
          val _tmpLon: Double
          _tmpLon = _stmt.getDouble(_columnIndexOfLon)
          val _tmpEndLat: Double
          _tmpEndLat = _stmt.getDouble(_columnIndexOfEndLat)
          val _tmpEndLon: Double
          _tmpEndLon = _stmt.getDouble(_columnIndexOfEndLon)
          val _tmpIntervalMin: Int
          _tmpIntervalMin = _stmt.getLong(_columnIndexOfIntervalMin).toInt()
          _tmpRoute = RouteEntity(_tmpId,_tmpNumber,_tmpName,_tmpDescription,_tmpLengthKm,_tmpStopsCount,_tmpLat,_tmpLon,_tmpEndLat,_tmpEndLon,_tmpIntervalMin)
          val _tmpDriversCollection: MutableList<DriverEntity>
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          _tmpDriversCollection = checkNotNull(_collectionDrivers.get(_tmpKey_1))
          _item = RouteWithDrivers(_tmpRoute,_tmpDriversCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun byId(id: Long): RouteEntity? {
    val _sql: String = "SELECT * FROM routes WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfNumber: Int = getColumnIndexOrThrow(_stmt, "number")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfLengthKm: Int = getColumnIndexOrThrow(_stmt, "lengthKm")
        val _columnIndexOfStopsCount: Int = getColumnIndexOrThrow(_stmt, "stopsCount")
        val _columnIndexOfLat: Int = getColumnIndexOrThrow(_stmt, "lat")
        val _columnIndexOfLon: Int = getColumnIndexOrThrow(_stmt, "lon")
        val _columnIndexOfEndLat: Int = getColumnIndexOrThrow(_stmt, "endLat")
        val _columnIndexOfEndLon: Int = getColumnIndexOrThrow(_stmt, "endLon")
        val _columnIndexOfIntervalMin: Int = getColumnIndexOrThrow(_stmt, "intervalMin")
        val _result: RouteEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpNumber: String
          _tmpNumber = _stmt.getText(_columnIndexOfNumber)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpLengthKm: Double
          _tmpLengthKm = _stmt.getDouble(_columnIndexOfLengthKm)
          val _tmpStopsCount: Int
          _tmpStopsCount = _stmt.getLong(_columnIndexOfStopsCount).toInt()
          val _tmpLat: Double
          _tmpLat = _stmt.getDouble(_columnIndexOfLat)
          val _tmpLon: Double
          _tmpLon = _stmt.getDouble(_columnIndexOfLon)
          val _tmpEndLat: Double
          _tmpEndLat = _stmt.getDouble(_columnIndexOfEndLat)
          val _tmpEndLon: Double
          _tmpEndLon = _stmt.getDouble(_columnIndexOfEndLon)
          val _tmpIntervalMin: Int
          _tmpIntervalMin = _stmt.getLong(_columnIndexOfIntervalMin).toInt()
          _result = RouteEntity(_tmpId,_tmpNumber,_tmpName,_tmpDescription,_tmpLengthKm,_tmpStopsCount,_tmpLat,_tmpLon,_tmpEndLat,_tmpEndLon,_tmpIntervalMin)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun count(): Int {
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

  private fun __fetchRelationshipdriversAscomExampleAvtoparkDataDbDriverEntity(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<DriverEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshipdriversAscomExampleAvtoparkDataDbDriverEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `drivers`.`id` AS `id`,`drivers`.`fullName` AS `fullName`,`drivers`.`phone` AS `phone`,`drivers`.`license` AS `license`,`drivers`.`experienceYears` AS `experienceYears`,`drivers`.`salary` AS `salary`,`drivers`.`busId` AS `busId`,`drivers`.`bonusPercent` AS `bonusPercent`,_junction.`routeId` FROM `driver_routes` AS _junction INNER JOIN `drivers` ON (_junction.`driverId` = `drivers`.`id`) WHERE _junction.`routeId` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      // _junction.routeId
      val _itemKeyIndex: Int = 8
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfFullName: Int = 1
      val _columnIndexOfPhone: Int = 2
      val _columnIndexOfLicense: Int = 3
      val _columnIndexOfExperienceYears: Int = 4
      val _columnIndexOfSalary: Int = 5
      val _columnIndexOfBusId: Int = 6
      val _columnIndexOfBonusPercent: Int = 7
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<DriverEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: DriverEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpFullName: String
          _tmpFullName = _stmt.getText(_columnIndexOfFullName)
          val _tmpPhone: String
          _tmpPhone = _stmt.getText(_columnIndexOfPhone)
          val _tmpLicense: String
          _tmpLicense = _stmt.getText(_columnIndexOfLicense)
          val _tmpExperienceYears: Int
          _tmpExperienceYears = _stmt.getLong(_columnIndexOfExperienceYears).toInt()
          val _tmpSalary: Int
          _tmpSalary = _stmt.getLong(_columnIndexOfSalary).toInt()
          val _tmpBusId: Long?
          if (_stmt.isNull(_columnIndexOfBusId)) {
            _tmpBusId = null
          } else {
            _tmpBusId = _stmt.getLong(_columnIndexOfBusId)
          }
          val _tmpBonusPercent: Int
          _tmpBonusPercent = _stmt.getLong(_columnIndexOfBonusPercent).toInt()
          _item_1 = DriverEntity(_tmpId,_tmpFullName,_tmpPhone,_tmpLicense,_tmpExperienceYears,_tmpSalary,_tmpBusId,_tmpBonusPercent)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
