package com.example.avtopark.`data`.db

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BusDao_Impl(
  __db: RoomDatabase,
) : BusDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfBusEntity: EntityInsertAdapter<BusEntity>

  private val __deleteAdapterOfBusEntity: EntityDeleteOrUpdateAdapter<BusEntity>

  private val __updateAdapterOfBusEntity: EntityDeleteOrUpdateAdapter<BusEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfBusEntity = object : EntityInsertAdapter<BusEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `buses` (`id`,`boardNumber`,`model`,`year`,`mileageKm`,`capacity`,`state`,`photoUrl`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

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
    }
    this.__deleteAdapterOfBusEntity = object : EntityDeleteOrUpdateAdapter<BusEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `buses` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: BusEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfBusEntity = object : EntityDeleteOrUpdateAdapter<BusEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `buses` SET `id` = ?,`boardNumber` = ?,`model` = ?,`year` = ?,`mileageKm` = ?,`capacity` = ?,`state` = ?,`photoUrl` = ? WHERE `id` = ?"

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
    }
  }

  public override suspend fun insert(bus: BusEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfBusEntity.insertAndReturnId(_connection, bus)
    _result
  }

  public override suspend fun delete(bus: BusEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfBusEntity.handle(_connection, bus)
  }

  public override suspend fun update(bus: BusEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfBusEntity.handle(_connection, bus)
  }

  public override fun observeAll(): Flow<List<BusEntity>> {
    val _sql: String = "SELECT * FROM buses ORDER BY id ASC"
    return createFlow(__db, false, arrayOf("buses")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBoardNumber: Int = getColumnIndexOrThrow(_stmt, "boardNumber")
        val _columnIndexOfModel: Int = getColumnIndexOrThrow(_stmt, "model")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMileageKm: Int = getColumnIndexOrThrow(_stmt, "mileageKm")
        val _columnIndexOfCapacity: Int = getColumnIndexOrThrow(_stmt, "capacity")
        val _columnIndexOfState: Int = getColumnIndexOrThrow(_stmt, "state")
        val _columnIndexOfPhotoUrl: Int = getColumnIndexOrThrow(_stmt, "photoUrl")
        val _result: MutableList<BusEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BusEntity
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
          _item = BusEntity(_tmpId,_tmpBoardNumber,_tmpModel,_tmpYear,_tmpMileageKm,_tmpCapacity,_tmpState,_tmpPhotoUrl)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeByState(state: String?): Flow<List<BusEntity>> {
    val _sql: String = "SELECT * FROM buses WHERE (? IS NULL OR state = ?) ORDER BY id ASC"
    return createFlow(__db, false, arrayOf("buses")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (state == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, state)
        }
        _argIndex = 2
        if (state == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindText(_argIndex, state)
        }
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBoardNumber: Int = getColumnIndexOrThrow(_stmt, "boardNumber")
        val _columnIndexOfModel: Int = getColumnIndexOrThrow(_stmt, "model")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMileageKm: Int = getColumnIndexOrThrow(_stmt, "mileageKm")
        val _columnIndexOfCapacity: Int = getColumnIndexOrThrow(_stmt, "capacity")
        val _columnIndexOfState: Int = getColumnIndexOrThrow(_stmt, "state")
        val _columnIndexOfPhotoUrl: Int = getColumnIndexOrThrow(_stmt, "photoUrl")
        val _result: MutableList<BusEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BusEntity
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
          _item = BusEntity(_tmpId,_tmpBoardNumber,_tmpModel,_tmpYear,_tmpMileageKm,_tmpCapacity,_tmpState,_tmpPhotoUrl)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun byId(id: Long): BusEntity? {
    val _sql: String = "SELECT * FROM buses WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBoardNumber: Int = getColumnIndexOrThrow(_stmt, "boardNumber")
        val _columnIndexOfModel: Int = getColumnIndexOrThrow(_stmt, "model")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMileageKm: Int = getColumnIndexOrThrow(_stmt, "mileageKm")
        val _columnIndexOfCapacity: Int = getColumnIndexOrThrow(_stmt, "capacity")
        val _columnIndexOfState: Int = getColumnIndexOrThrow(_stmt, "state")
        val _columnIndexOfPhotoUrl: Int = getColumnIndexOrThrow(_stmt, "photoUrl")
        val _result: BusEntity?
        if (_stmt.step()) {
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
          _result = BusEntity(_tmpId,_tmpBoardNumber,_tmpModel,_tmpYear,_tmpMileageKm,_tmpCapacity,_tmpState,_tmpPhotoUrl)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun all(): List<BusEntity> {
    val _sql: String = "SELECT * FROM buses ORDER BY id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBoardNumber: Int = getColumnIndexOrThrow(_stmt, "boardNumber")
        val _columnIndexOfModel: Int = getColumnIndexOrThrow(_stmt, "model")
        val _columnIndexOfYear: Int = getColumnIndexOrThrow(_stmt, "year")
        val _columnIndexOfMileageKm: Int = getColumnIndexOrThrow(_stmt, "mileageKm")
        val _columnIndexOfCapacity: Int = getColumnIndexOrThrow(_stmt, "capacity")
        val _columnIndexOfState: Int = getColumnIndexOrThrow(_stmt, "state")
        val _columnIndexOfPhotoUrl: Int = getColumnIndexOrThrow(_stmt, "photoUrl")
        val _result: MutableList<BusEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BusEntity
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
          _item = BusEntity(_tmpId,_tmpBoardNumber,_tmpModel,_tmpYear,_tmpMileageKm,_tmpCapacity,_tmpState,_tmpPhotoUrl)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun count(): Int {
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

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
