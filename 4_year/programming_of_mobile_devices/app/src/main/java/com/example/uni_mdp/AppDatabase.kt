package com.example.uni_mdp

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [User::class, Record::class, GoldRate::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun recordDao(): RecordDao
    abstract fun goldRateDao(): GoldRateDao
}