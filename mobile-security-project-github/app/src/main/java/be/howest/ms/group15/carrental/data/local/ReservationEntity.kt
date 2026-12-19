package be.howest.ms.group15.carrental.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val carId: Int,
    val brand: String,
    val model: String,
    val price: Double,
    val days: Int = 1
)
