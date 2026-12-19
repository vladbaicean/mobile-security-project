package be.howest.ms.group15.carrental.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `bank_cards` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `cardNumber` TEXT NOT NULL,
                `cvv` TEXT NOT NULL,
                `expirationDate` TEXT NOT NULL
            )
            """.trimIndent()
        )
    }
}