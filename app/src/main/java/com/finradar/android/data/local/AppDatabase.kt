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
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun alertDao(): AlertDao

    companion object {
        const val DATABASE_NAME = "finradar_db"

        /** v3 → v4: 'type' kolonu alerts tablosuna eklendi. */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                if (!hasColumn(db, "alerts", "type")) {
                    db.execSQL(
                        "ALTER TABLE alerts ADD COLUMN type TEXT NOT NULL DEFAULT 'PRICE_CHANGE'"
                    )
                }
            }
        }

        /** v4 → v5: Ara sürümler için geçiş (final şema v8'de normalize edilir). */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Şema normalizasyonu MIGRATION_7_8 içinde idempotent olarak yapılır
            }
        }

        /** v5 → v6: Eski Play Store (currency) şemasından geçiş. */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Şema normalizasyonu MIGRATION_7_8 içinde idempotent olarak yapılır
            }
        }

        /** v6 → v7: Önceki v6/v7 sürümlerinden geçiş. */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Şema normalizasyonu MIGRATION_7_8 içinde idempotent olarak yapılır
            }
        }

        /**
         * v7 → v8:
         * Önceki tüm sürümlerden (v3, v4, eski/yeni v5, v6, v7) gelen kullanıcıların
         * abonelik verilerini koruyarak Room v8 şemasına güvenle taşır:
         * - Kullanılmayan transactions tablosunu kaldırır
         * - subscriptions tablosunu (currency vb. eski kolonları temizleyip) güncel şemaya dönüştürür
         * - totalPaidAmount ve paymentCount kolonlarını korur veya varsayılanla doldurur
         */
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                normalizeSchema(db)
            }
        }

        private fun normalizeSchema(db: SupportSQLiteDatabase) {
            // 1. alerts tablosunu güvenceye al
            if (!hasColumn(db, "alerts", "type")) {
                db.execSQL(
                    "ALTER TABLE alerts ADD COLUMN type TEXT NOT NULL DEFAULT 'PRICE_CHANGE'"
                )
            }
            if (!hasColumn(db, "alerts", "subscriptionName")) {
                db.execSQL(
                    "ALTER TABLE alerts ADD COLUMN subscriptionName TEXT NOT NULL DEFAULT ''"
                )
            }

            // 2. transactions tablosunu kaldır (artık kullanılmıyor)
            db.execSQL("DROP TABLE IF EXISTS transactions")

            // 3. subscriptions tablosunu mevcut verileri koruyarak v8 şemasına geçir
            val totalPaidExpr = if (hasColumn(db, "subscriptions", "totalPaidAmount")) {
                "CASE WHEN totalPaidAmount > 0 THEN totalPaidAmount ELSE averageAmount END"
            } else {
                "averageAmount"
            }
            val paymentCountExpr = if (hasColumn(db, "subscriptions", "paymentCount")) {
                "CASE WHEN paymentCount > 0 THEN paymentCount ELSE 1 END"
            } else {
                "1"
            }
            val nextPayExpr = if (hasColumn(db, "subscriptions", "nextPaymentDate")) {
                "nextPaymentDate"
            } else {
                "0"
            }
            val categoryExpr = if (hasColumn(db, "subscriptions", "category")) {
                "category"
            } else {
                "NULL"
            }
            val isActiveExpr = if (hasColumn(db, "subscriptions", "isActive")) {
                "isActive"
            } else {
                "1"
            }

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `subscriptions_new` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `name` TEXT NOT NULL,
                    `averageAmount` REAL NOT NULL,
                    `totalPaidAmount` REAL NOT NULL DEFAULT 0.0,
                    `paymentCount` INTEGER NOT NULL DEFAULT 1,
                    `lastPaymentDate` INTEGER NOT NULL,
                    `nextPaymentDate` INTEGER NOT NULL,
                    `category` TEXT,
                    `isActive` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                INSERT INTO `subscriptions_new` (
                    `id`, `name`, `averageAmount`, `totalPaidAmount`, `paymentCount`,
                    `lastPaymentDate`, `nextPaymentDate`, `category`, `isActive`
                )
                SELECT
                    `id`, `name`, `averageAmount`, $totalPaidExpr, $paymentCountExpr,
                    `lastPaymentDate`, $nextPayExpr, $categoryExpr, $isActiveExpr
                FROM `subscriptions`
                """.trimIndent()
            )
            db.execSQL("DROP TABLE `subscriptions`")
            db.execSQL("ALTER TABLE `subscriptions_new` RENAME TO `subscriptions`")
        }

        private fun hasColumn(db: SupportSQLiteDatabase, table: String, column: String): Boolean {
            db.query("PRAGMA table_info(`$table`)").use { cursor ->
                val nameIndex = cursor.getColumnIndex("name")
                if (nameIndex == -1) return false
                while (cursor.moveToNext()) {
                    if (cursor.getString(nameIndex) == column) return true
                }
            }
            return false
        }
    }
}
