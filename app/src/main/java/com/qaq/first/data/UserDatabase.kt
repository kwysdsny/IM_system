package com.qaq.first.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [User::class, Message::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class UserDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun messageDao(): MessageDao

    companion object {
        @Volatile
        private var INSTANCE: UserDatabase? = null

        // 定义从版本 1 到版本 2 的迁移脚本
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 创建消息表
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS `messages` (" +
                            "`id` INTEGER PRIMARY KEY NOT NULL, " +
                            "`sender` TEXT NOT NULL, " +
                            "`receiver` TEXT NOT NULL, " +
                            "`content` TEXT NOT NULL, " +
                            "`timestamp` INTEGER NOT NULL, " +
                            "`type` TEXT NOT NULL, " +
                            "`status` TEXT NOT NULL)"
                )
            }
        }

        // 定义从版本 2 到版本 3 的迁移脚本（用于解决数据库结构不匹配问题）
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 添加 createdAt 字段到 users 表
                database.execSQL("ALTER TABLE `users` ADD COLUMN `createdAt` INTEGER")
            }
        }

        // 定义从版本 3 到版本 4 的迁移脚本（用于解决可能存在的其他结构问题）
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // 这是一个空的迁移脚本，主要用于解决版本哈希不匹配的问题
            }
        }

        fun getDatabase(context: Context): UserDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UserDatabase::class.java,
                    "user_database"
                )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4) // 添加所有迁移脚本
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}