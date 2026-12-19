package be.howest.ms.group15.carrental.data.model

data class Car(
    val id: Int,
    val brand: String,
    val model: String,
    val year: Int,
    val seats: Int,
    val transmission: String,
    val price: Double,
    val description: String,
    val imageUrl: String?,
    val available: Boolean
)
