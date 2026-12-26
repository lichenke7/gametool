package com.lck.gametool.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// 1. 在 entities 中注册 LotteryRecord::class
// 2. 如果之前已有数据库版本（如 version = 1），记得升级版本号，如改为 version = 2
@Database(
    entities = [Friend::class, LotteryRecord::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun friendDao(): FriendDao
    abstract fun lotteryDao(): LotteryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "game_tool_database" // 数据库文件名
                )
                    // 在开发测试阶段，如果版本升级不想写 Migration，可以取消下面这行的注释（注意：这会清空已有数据重建表）
                    // .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}