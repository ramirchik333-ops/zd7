package com.example.avtopark.`data`.db

import androidx.collection.LongSparseArray
import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndex
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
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
public class DriverDao_Impl(
  __db: RoomDatabase,
) : DriverDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfDriverEntity: EntityInsertAdapter<DriverEntity>

  private val __insertAdapterOfDriverRouteEntity: EntityInsertAdapter<DriverRouteEntity>

  private val __deleteAdapterOfDriverEntity: EntityDeleteOrUpdateAdapter<DriverEntity>

  private val __updateAdapterOfDriverEntity: EntityDeleteOrUpdateAdapter<DriverEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfDriverEntity = object : EntityInsertAdapter<DriverEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `drivers` (`id`,`fullName`,`phone`,`license`,`experienceYears`,`salary`,`busId`,`bonusPercent`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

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
    }
    this.__insertAdapterOfDriverRouteEntity = object : EntityInsertAdapter<DriverRouteEntity>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `driver_routes` (`driverId`,`routeId`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: DriverRouteEntity) {
        statement.bindLong(1, entity.driverId)
        statement.bindLong(2, entity.routeId)
      }
    }
    this.__deleteAdapterOfDriverEntity = object : EntityDeleteOrUpdateAdapter<DriverEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `drivers` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: DriverEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfDriverEntity = object : EntityDeleteOrUpdateAdapter<DriverEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `drivers` SET `id` = ?,`fullName` = ?,`phone` = ?,`license` = ?,`experienceYears` = ?,`salary` = ?,`busId` = ?,`bonusPercent` = ? WHERE `id` = ?"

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
    }
  }

  public override suspend fun insert(driver: DriverEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfDriverEntity.insertAndReturnId(_connection, driver)
    _result
  }

  public override suspend fun linkRoute(link: DriverRouteEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfDriverRouteEntity.insert(_connection, link)
  }

  public override suspend fun delete(driver: DriverEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfDriverEntity.handle(_connection, driver)
  }

  public override suspend fun update(driver: DriverEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfDriverEntity.handle(_connection, driver)
  }

  public override suspend fun saveDriverWithRoutes(driver: DriverEntity, routeIds: List<Long>): Long = performInTransactionSuspending(__db) {
    super@DriverDao_Impl.saveDriverWithRoutes(driver, routeIds)
  }

  public override suspend fun deleteDriverWithRoutes(driver: DriverEntity): Unit = performInTransactionSuspending(__db) {
    super@DriverDao_Impl.deleteDriverWithRoutes(driver)
  }

  public override fun observeWithBus(): Flow<List<DriverWithBus>> {
    val _sql: String = "SELECT * FROM drivers ORDER BY fullName ASC"
    return createFlow(__db, true, arrayOf("buses", "driver_routes", "routes", "drivers")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfFullName: Int = getColumnIndexOrThrow(_stmt, "fullName")
        val _columnIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _columnIndexOfLicense: Int = getColumnIndexOrThrow(_stmt, "license")
        val _columnIndexOfExperienceYears: Int = getColumnIndexOrThrow(_stmt, "experienceYears")
        val _columnIndexOfSalary: Int = getColumnIndexOrThrow(_stmt, "salary")
        val _columnIndexOfBusId: Int = getColumnIndexOrThrow(_stmt, "busId")
        val _columnIndexOfBonusPercent: Int = getColumnIndexOrThrow(_stmt, "bonusPercent")
        val _collectionBus: LongSparseArray<BusEntity?> = LongSparseArray<BusEntity?>()
        val _collectionRoutes: LongSparseArray<MutableList<RouteEntity>> = LongSparseArray<MutableList<RouteEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long?
          if (_stmt.isNull(_columnIndexOfBusId)) {
            _tmpKey = null
          } else {
            _tmpKey = _stmt.getLong(_columnIndexOfBusId)
          }
          if (_tmpKey != null) {
            _collectionBus.put(_tmpKey, null)
          }
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfId)
          if (!_collectionRoutes.containsKey(_tmpKey_1)) {
            _collectionRoutes.put(_tmpKey_1, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipbusesAscomExampleAvtoparkDataDbBusEntity(_connection, _collectionBus)
        __fetchRelationshiproutesAscomExampleAvtoparkDataDbRouteEntity(_connection, _collectionRoutes)
        val _result: MutableList<DriverWithBus> = mutableListOf()
        while (_stmt.step()) {
          val _item: DriverWithBus
          val _tmpDriver: DriverEntity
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
          _tmpDriver = DriverEntity(_tmpId,_tmpFullName,_tmpPhone,_tmpLicense,_tmpExperienceYears,_tmpSalary,_tmpBusId,_tmpBonusPercent)
          val _tmpBus: BusEntity?
          val _tmpKey_2: Long?
          if (_stmt.isNull(_columnIndexOfBusId)) {
            _tmpKey_2 = null
          } else {
            _tmpKey_2 = _stmt.getLong(_columnIndexOfBusId)
          }
          if (_tmpKey_2 != null) {
            _tmpBus = _collectionBus.get(_tmpKey_2)
          } else {
            _tmpBus = null
          }
          val _tmpRoutesCollection: MutableList<RouteEntity>
          val _tmpKey_3: Long
          _tmpKey_3 = _stmt.getLong(_columnIndexOfId)
          _tmpRoutesCollection = checkNotNull(_collectionRoutes.get(_tmpKey_3))
          _item = DriverWithBus(_tmpDriver,_tmpBus,_tmpRoutesCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAll(): Flow<List<DriverEntity>> {
    val _sql: String = "SELECT * FROM drivers ORDER BY fullName ASC"
    return createFlow(__db, false, arrayOf("drivers")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfFullName: Int = getColumnIndexOrThrow(_stmt, "fullName")
        val _columnIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _columnIndexOfLicense: Int = getColumnIndexOrThrow(_stmt, "license")
        val _columnIndexOfExperienceYears: Int = getColumnIndexOrThrow(_stmt, "experienceYears")
        val _columnIndexOfSalary: Int = getColumnIndexOrThrow(_stmt, "salary")
        val _columnIndexOfBusId: Int = getColumnIndexOrThrow(_stmt, "busId")
        val _columnIndexOfBonusPercent: Int = getColumnIndexOrThrow(_stmt, "bonusPercent")
        val _result: MutableList<DriverEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: DriverEntity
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
          _item = DriverEntity(_tmpId,_tmpFullName,_tmpPhone,_tmpLicense,_tmpExperienceYears,_tmpSalary,_tmpBusId,_tmpBonusPercent)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun byId(id: Long): DriverEntity? {
    val _sql: String = "SELECT * FROM drivers WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfFullName: Int = getColumnIndexOrThrow(_stmt, "fullName")
        val _columnIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _columnIndexOfLicense: Int = getColumnIndexOrThrow(_stmt, "license")
        val _columnIndexOfExperienceYears: Int = getColumnIndexOrThrow(_stmt, "experienceYears")
        val _columnIndexOfSalary: Int = getColumnIndexOrThrow(_stmt, "salary")
        val _columnIndexOfBusId: Int = getColumnIndexOrThrow(_stmt, "busId")
        val _columnIndexOfBonusPercent: Int = getColumnIndexOrThrow(_stmt, "bonusPercent")
        val _result: DriverEntity?
        if (_stmt.step()) {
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
          _result = DriverEntity(_tmpId,_tmpFullName,_tmpPhone,_tmpLicense,_tmpExperienceYears,_tmpSalary,_tmpBusId,_tmpBonusPercent)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun byBus(busId: Long): List<DriverEntity> {
    val _sql: String = "SELECT * FROM drivers WHERE busId = ? ORDER BY fullName ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, busId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfFullName: Int = getColumnIndexOrThrow(_stmt, "fullName")
        val _columnIndexOfPhone: Int = getColumnIndexOrThrow(_stmt, "phone")
        val _columnIndexOfLicense: Int = getColumnIndexOrThrow(_stmt, "license")
        val _columnIndexOfExperienceYears: Int = getColumnIndexOrThrow(_stmt, "experienceYears")
        val _columnIndexOfSalary: Int = getColumnIndexOrThrow(_stmt, "salary")
        val _columnIndexOfBusId: Int = getColumnIndexOrThrow(_stmt, "busId")
        val _columnIndexOfBonusPercent: Int = getColumnIndexOrThrow(_stmt, "bonusPercent")
        val _result: MutableList<DriverEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: DriverEntity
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
          _item = DriverEntity(_tmpId,_tmpFullName,_tmpPhone,_tmpLicense,_tmpExperienceYears,_tmpSalary,_tmpBusId,_tmpBonusPercent)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun count(): Int {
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

  public override suspend fun routeIds(driverId: Long): List<Long> {
    val _sql: String = "SELECT routeId FROM driver_routes WHERE driverId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, driverId)
        val _result: MutableList<Long> = mutableListOf()
        while (_stmt.step()) {
          val _item: Long
          _item = _stmt.getLong(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun driversOnRoute(routeId: Long): Int {
    val _sql: String = "SELECT COUNT(*) FROM driver_routes WHERE routeId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, routeId)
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

  public override suspend fun clearRoutes(driverId: Long) {
    val _sql: String = "DELETE FROM driver_routes WHERE driverId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, driverId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  private fun __fetchRelationshipbusesAscomExampleAvtoparkDataDbBusEntity(_connection: SQLiteConnection, _map: LongSparseArray<BusEntity?>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, false) { _tmpMap ->
        __fetchRelationshipbusesAscomExampleAvtoparkDataDbBusEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`boardNumber`,`model`,`year`,`mileageKm`,`capacity`,`state`,`photoUrl` FROM `buses` WHERE `id` IN (")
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
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "id")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfBoardNumber: Int = 1
      val _columnIndexOfModel: Int = 2
      val _columnIndexOfYear: Int = 3
      val _columnIndexOfMileageKm: Int = 4
      val _columnIndexOfCapacity: Int = 5
      val _columnIndexOfState: Int = 6
      val _columnIndexOfPhotoUrl: Int = 7
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        if (_map.containsKey(_tmpKey)) {
          val _item_1: BusEntity?
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpBoardNumber: String
          _tmpBoardNumber = _stmt.getText(_columnIndexOfBoardNumber)
          val _tmpModel: String
          _tmpModel = _stmt.getText(_columnIndexOfModel)
          val _tmpYear: Int
          _tmpYear = _stmt.getLong(_columnIndexOfYear).toInt()
          val _tmpMileageKm: Int
          _tmpMileageKm = _stmt.getLong(_columnIndexOfMileageKm).toInt()
          val _tmpCapacity: Int
          _tmpCapacity = _stmt.getLong(_columnIndexOfCapacity).toInt()
          val _tmpState: String
          _tmpState = _stmt.getText(_columnIndexOfState)
          val _tmpPhotoUrl: String
          _tmpPhotoUrl = _stmt.getText(_columnIndexOfPhotoUrl)
          _item_1 = BusEntity(_tmpId,_tmpBoardNumber,_tmpModel,_tmpYear,_tmpMileageKm,_tmpCapacity,_tmpState,_tmpPhotoUrl)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __fetchRelationshiproutesAscomExampleAvtoparkDataDbRouteEntity(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<RouteEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshiproutesAscomExampleAvtoparkDataDbRouteEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `routes`.`id` AS `id`,`routes`.`number` AS `number`,`routes`.`name` AS `name`,`routes`.`description` AS `description`,`routes`.`lengthKm` AS `lengthKm`,`routes`.`stopsCount` AS `stopsCount`,`routes`.`lat` AS `lat`,`routes`.`lon` AS `lon`,`routes`.`endLat` AS `endLat`,`routes`.`endLon` AS `endLon`,`routes`.`intervalMin` AS `intervalMin`,_junction.`driverId` FROM `driver_routes` AS _junction INNER JOIN `routes` ON (_junction.`routeId` = `routes`.`id`) WHERE _junction.`driverId` IN (")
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
      // _junction.driverId
      val _itemKeyIndex: Int = 11
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfNumber: Int = 1
      val _columnIndexOfName: Int = 2
      val _columnIndexOfDescription: Int = 3
      val _columnIndexOfLengthKm: Int = 4
      val _columnIndexOfStopsCount: Int = 5
      val _columnIndexOfLat: Int = 6
      val _columnIndexOfLon: Int = 7
      val _columnIndexOfEndLat: Int = 8
      val _columnIndexOfEndLon: Int = 9
      val _columnIndexOfIntervalMin: Int = 10
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<RouteEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: RouteEntity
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
          _item_1 = RouteEntity(_tmpId,_tmpNumber,_tmpName,_tmpDescription,_tmpLengthKm,_tmpStopsCount,_tmpLat,_tmpLon,_tmpEndLat,_tmpEndLon,_tmpIntervalMin)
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
