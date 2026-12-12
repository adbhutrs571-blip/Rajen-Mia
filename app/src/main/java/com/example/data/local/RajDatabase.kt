package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        AiMessageEntity::class,
        BookingEntity::class,
        ChatThreadEntity::class,
        ChatMessageEntity::class,
        CallLogEntity::class,
        SocialPostEntity::class,
        SocialCommentEntity::class,
        MarketOrderEntity::class,
        BusinessListingEntity::class,
        EarningLedgerEntity::class,
        ReminderEntity::class,
        SupportTicketEntity::class,
        CalendarEventEntity::class,
        FastingLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class RajDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun aiMessageDao(): AiMessageDao
    abstract fun bookingDao(): BookingDao
    abstract fun messengerDao(): MessengerDao
    abstract fun socialDao(): SocialDao
    abstract fun commerceDao(): CommerceDao
    abstract fun toolsDao(): ToolsDao
    abstract fun calendarDao(): CalendarDao

    companion object {
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `calendar_events` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `year` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `day` INTEGER NOT NULL,
                        `hour24` INTEGER NOT NULL,
                        `minute` INTEGER NOT NULL,
                        `notifyEnabled` INTEGER NOT NULL,
                        `isRecurringYearly` INTEGER NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `fasting_logs` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `hijriYear` INTEGER NOT NULL,
                        `ramadanDay` INTEGER NOT NULL,
                        `isFasted` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: RajDatabase? = null

        fun getInstance(context: Context): RajDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RajDatabase::class.java,
                    "raj_booking_ultra_db"
                )
                    .addMigrations(MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
