package com.finradar.android.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.finradar.android.data.local.dao.AlertDao
import com.finradar.android.data.local.dao.SubscriptionDao
import com.finradar.android.data.local.entity.AlertEntity
import com.finradar.android.data.local.entity.SubscriptionEntity

@Database(
    entities = [SubscriptionEntity::class, AlertEntity::class],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun alertDao(): AlertDao

    companion object {
        const val DATABASE_NAME = "finradar_db"

        /** v3 → v4: 'type' kolonu alerts tablosuna eklenmişti. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE alerts ADD COLUMN type TEXT NOT NULL DEFAULT 'PRICE_CHANGE'"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE subscriptions ADD COLUMN currency TEXT NOT NULL DEFAULT 'TRY'"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Some v5 builds shipped without the transactions table.
                val hasTransactions = db.query(
                    "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = 'transactions'"
                ).use { it.moveToFirst() }
                if (hasTransactions) {
                    val hasCurrency = db.query("PRAGMA table_info(transactions)").use { cursor ->
                        val nameColumn = cursor.getColumnIndex("name")
                        var found = false
                        while (cursor.moveToNext()) {
                            if (cursor.getString(nameColumn) == "currency") {
                                found = true
                                break
                            }
                        }
                        found
                    }
                    if (!hasCurrency) {
                        db.execSQL(
                            "ALTER TABLE transactions ADD COLUMN currency TEXT NOT NULL DEFAULT 'TRY'"
                        )
                    }
                }
            }
        }

        /** v6 → v7: remove transaction tracking and preserve subscription history. */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE subscriptions_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        averageAmount REAL NOT NULL,
                        totalPaidAmount REAL NOT NULL DEFAULT 0.0,
                        paymentCount INTEGER NOT NULL DEFAULT 1,
                        lastPaymentDate INTEGER NOT NULL,
                        nextPaymentDate INTEGER NOT NULL,
                        category TEXT,
                        isActive INTEGER NOT NULL
                    )""".trimIndent()
                )
                db.execSQL(
                    """INSERT INTO subscriptions_new (
                        id, name, averageAmount, totalPaidAmount, paymentCount,
                        lastPaymentDate, nextPaymentDate, category, isActive
                    ) SELECT id, name, averageAmount, averageAmount, 1,
                        lastPaymentDate, nextPaymentDate, category, isActive
                    FROM subscriptions""".trimIndent()
                )
                db.execSQL("DROP TABLE subscriptions")
                db.execSQL("ALTER TABLE subscriptions_new RENAME TO subscriptions")
                db.execSQL("DROP TABLE IF EXISTS transactions")
            }
        }
    }
}
