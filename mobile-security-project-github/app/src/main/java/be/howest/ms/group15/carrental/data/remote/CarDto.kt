package be.howest.ms.group15.carrental.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import be.howest.ms.group15.carrental.data.model.Car

@Serializable
data class CarDto(
    @SerialName("id")
    val id: Int,
    @SerialName("brand")
    val brand: String,
    @SerialName("model")
    val model: String,
    @SerialName("year")
    val year: Int,
    @SerialName("seats")
    val seats: Int,
    @SerialName("transmission")
    val transmission: String,
    @SerialName("pricePerDayCents")
    val pricePerDayCents: Int,
    @SerialName("description")
    val description: String,
    @SerialName("imageUrl")
    val imageUrl: String? = null,
    @SerialName("available")
    val available: Boolean
) {
    fun toCar(): Car = Car(
        id = id,
        brand = brand,
        model = model,
        year = year,
        seats = seats,
        transmission = transmission,
        price = pricePerDayCents / 100.0,
        description = description,
        imageUrl = imageUrl,
        available = available
    )
}
