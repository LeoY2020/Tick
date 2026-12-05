package com.tick.app.android.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.tick.app.android.model.Goal
import com.tick.app.android.model.TaskItem

@Database(
    entities = [Goal::class, TaskItem::class, AIChatSession::class, Settings::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun goalDao(): GoalDao
    abstract fun taskDao(): TaskDao
    abstract fun aiChatDao(): AIChatDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }
        }

        fun build(context: Context): AppDatabase {
            val app = context.applicationContext
            // 已获得所有文件访问权限时，把数据库放到公共目录 Documents/Tick，卸载重装不丢失。
            val dbContext = if (PersistentStorage.hasAccess() && PersistentStorage.ensureDir()) {
                PersistentStorage.externalContext(app)
            } else {
                app
            }
            return Room.databaseBuilder(dbContext, AppDatabase::class.java, PersistentStorage.DB_NAME)
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}