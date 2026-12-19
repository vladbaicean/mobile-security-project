package be.howest.ms.group15.carrental.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ReservationEntity::class, BankCardEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class CarRentalDatabase : RoomDatabase() {

    abstract fun reservationsDao(): ReservationsDao
    abstract fun bankCardsDao(): BankCardsDao
}
