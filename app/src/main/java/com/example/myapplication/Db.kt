package com.example.myapplication

import android.content.Context
import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Delete
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.room3.Update
import androidx.room3.AutoMigration
import androidx.sqlite.driver.AndroidSQLiteDriver
import java.time.LocalDateTime

//import kotlinx.datetime.LocalDateTime

@Entity
data class BalanceMonthly(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    @ColumnInfo(name = "month") val month: Short,
    @ColumnInfo(name = "year") val year: Int,
    @ColumnInfo(name = "fixValueGroupId") val fixValueGroupId: Long,
    )

@Entity
data class FixValueGroup(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    @ColumnInfo(name = "name") val name: String,
//    @ColumnInfo(name = "active") val active: Boolean,
)

@Entity
data class FixValue(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    @ColumnInfo(name = "valueGroupId") val valueGroupId: Long,
    @ColumnInfo(name = "value") val value: Float?,
    @ColumnInfo(name = "description") val description: String,
    @ColumnInfo(name = "notice") val notice: String,
    @ColumnInfo(name = "income") val income: Boolean,
    @ColumnInfo(name = "expense") val expense: Boolean,
    @ColumnInfo(name = "monthly") val monthly: Boolean,
    @ColumnInfo(name = "quarterly") val quarterly: Boolean,
    @ColumnInfo(name = "semiannual") val semiannual: Boolean,
    @ColumnInfo(name = "yearly") val yearly: Boolean,
    )

@Entity
data class VariableValue(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    @ColumnInfo(name = "balanceMonthlyId") val balanceMonthlyId: Long,
    @ColumnInfo(name = "value") val value: Float?,
    @ColumnInfo(name = "description") val description: String,
    @ColumnInfo(name = "notice") val notice: String,
    @ColumnInfo(name = "income") val income: Boolean,
    @ColumnInfo(name = "expense") val expense: Boolean,
    @ColumnInfo(name = "date") val date: Long
)

@Dao
interface BalanceDao {

    @Query(
        """
        SELECT * FROM BalanceMonthly
        WHERE year LIKE :year AND month LIKE :month
        """
    )
    suspend fun findBalanceByYearAndMonth(year: Int, month: Short): BalanceMonthly?

    @Query(
        """
        SELECT * FROM BalanceMonthly
        WHERE uid LIKE :id 
        """
    )
    suspend fun findBalanceById(id: Long): BalanceMonthly?

    @Query(
        """
        SELECT * FROM VariableValue
        WHERE balanceMonthlyId = :balanceId
        ORDER BY date DESC
        """
    )
    suspend fun findElementsByBalanceId(balanceId: Long): Array<VariableValue>

    @Query(
        """
        SELECT * FROM VariableValue
        WHERE uid = :id
        ORDER BY date DESC
        """
    )
    suspend fun findElementsById(id: Long): VariableValue


    @Query(
        """
            SELECT * FROM FixValueGroup
        """
    )
    suspend fun findFixValueGroups(): Array<FixValueGroup>

    @Query(
        """
        SELECT * FROM FixValueGroup
        WHERE uid = :groupId
        """
    )
    suspend fun findFixValueGroupById(groupId: Long): FixValueGroup?

    @Query(
        """
        SELECT * FROM FixValue
        WHERE valueGroupId = :groupId
        """
    )
    suspend fun findFixValuesByGroupId(groupId: Long): Array<FixValue>

    @Query(
        """
        SELECT * FROM FixValue
        WHERE uid = :id
        """
    )
    suspend fun findFixValueById(id: Long): FixValue


    @Insert
    suspend fun insertBalance(balance: BalanceMonthly): Long
    @Insert
    suspend fun insertVariableValue(variableValue: VariableValue): Long
    @Insert
    suspend fun insertFixValueGroup(fixValueGroup: FixValueGroup): Long
    @Insert
    suspend fun insertFixValue(fixValue: FixValue): Long





    @Update
    suspend fun updateElement(variableValue: VariableValue)
    @Update
    suspend fun updateFixValue(fixValue: FixValue)
    @Update
    suspend fun updateFixValueGroup(fixValueGroup: FixValueGroup)
    @Query(
        """
            UPDATE BalanceMonthly
            SET fixValueGroupId = :fixValueGroupId
            WHERE uid = :balanceId
        """
    )
    suspend fun updateBalanceFixGroupId(balanceId: Long, fixValueGroupId: Long)
}


@Database(
    entities = [BalanceMonthly::class, VariableValue::class, FixValue::class, FixValueGroup::class],
    version = 8)
abstract class AppDatabase : RoomDatabase() {
    abstract fun balanceDao(): BalanceDao
}



