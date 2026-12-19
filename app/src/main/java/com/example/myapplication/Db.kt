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
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    @ColumnInfo(name = "month") val month: Short,
    @ColumnInfo(name = "year") val year: Int,
    @ColumnInfo(name = "fixValueId") val fixValueId: Int,
    )

@Entity
data class FixValueGroup(
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "active") val active: Boolean,
)

@Entity
data class FixValue(
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    @ColumnInfo(name = "valueGroupId") val valueGroupId: Int,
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
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    @ColumnInfo(name = "balanceMonthlyId") val balanceMonthlyId: Int,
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
        SELECT * FROM VariableValue
        WHERE balanceMonthlyId = :balanceId
        ORDER BY date DESC
        """
    )
    suspend fun findElementsByBalanceId(balanceId: Int): Array<VariableValue>

    @Query(
        """
        SELECT * FROM VariableValue
        WHERE uid = :id
        ORDER BY date DESC
        """
    )
    suspend fun findElementsById(id: Int): VariableValue

    @Query(
        """
        SELECT * FROM FixValueGroup
        WHERE active = 1
        """
    )
    suspend fun findActiveFixValueGroup(): FixValueGroup?

    @Query(
        """
        SELECT * FROM FixValue
        WHERE valueGroupId = :groupId
        """
    )
    suspend fun findFixValuesByGroupId(groupId: Int): Array<FixValue>

    @Query(
        """
        SELECT * FROM FixValue
        WHERE uid = :id
        """
    )
    suspend fun findFixValueById(id: Int): FixValue


    @Insert
    suspend fun insertBalance(balance: BalanceMonthly)
    @Insert
    suspend fun insertVariableValue(variableValue: VariableValue)
    @Insert
    suspend fun insertFixValueGroup(fixValueGroup: FixValueGroup)
    @Insert
    suspend fun insertFixValue(fixValue: FixValue)




    @Update
    suspend fun updateElement(variableValue: VariableValue)
    @Update
    suspend fun updateFixValue(fixValue: FixValue)
}


// ------------------------------------------------
//@Entity
//data class User(
//    @PrimaryKey val uid: Int,
//    @ColumnInfo(name = "first_name") val firstName: String,
//    @ColumnInfo(name = "last_name") val lastName: String
//)
//
//@Dao
//interface UserDao {
//    @Query("SELECT * FROM user")
//    suspend fun getAll(): List<User>
//
//    @Query("SELECT * FROM user WHERE uid IN (:userIds)")
//    suspend fun loadAllByIds(userIds: IntArray): List<User>
//
//    @Query(
//        """
//        SELECT * FROM user
//        WHERE first_name LIKE :first AND last_name LIKE :last LIMIT 1
//        """
//    )
//    suspend fun findByName(first: String, last: String): User
//
//    @Insert
//    suspend fun insertAll(vararg users: User)
//
//    @Delete
//    suspend fun delete(user: User)
//}

@Database(
    entities = [BalanceMonthly::class, VariableValue::class, FixValue::class, FixValueGroup::class],
    version = 4)
abstract class AppDatabase : RoomDatabase() {
//    abstract fun userDao(): UserDao
    abstract fun balanceDao(): BalanceDao
}



