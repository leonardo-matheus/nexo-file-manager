package com.nexo.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.nexo.data.db.dao.FavoriteDao
import com.nexo.data.db.dao.RecentDao
import com.nexo.data.db.dao.SettingsDao
import com.nexo.data.db.entity.FavoriteEntity
import com.nexo.data.db.entity.RecentEntity
import com.nexo.data.db.entity.SettingsEntity

@Database(
    entities = [FavoriteEntity::class, RecentEntity::class, SettingsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NexoDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun recentDao(): RecentDao
    abstract fun settingsDao(): SettingsDao
}
