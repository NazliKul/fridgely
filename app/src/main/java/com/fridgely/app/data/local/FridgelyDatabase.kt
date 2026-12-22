package com.fridgely.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [UserEntity::class, FoodItemEntity::class, AppSettingsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FridgelyDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun foodItemDao(): FoodItemDao
    abstract fun appSettingsDao(): AppSettingsDao
}