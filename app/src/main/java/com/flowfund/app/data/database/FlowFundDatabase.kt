package com.flowfund.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.flowfund.app.data.dao.*
import com.flowfund.app.data.entities.*

@Database(
    entities = [User::class, Category::class, Transaction::class, Budget::class, Goal::class],
    version = 1,
    exportSchema = false
)
abstract class FlowFundDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun goalDao(): GoalDao

    companion object {
        @Volatile private var INSTANCE: FlowFundDatabase? = null

        fun getInstance(context: Context): FlowFundDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    FlowFundDatabase::class.java,
                    "flowfund_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
