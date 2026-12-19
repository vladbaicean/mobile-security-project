package be.howest.ms.group15.carrental.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BankCardDto(
    @SerialName("id")
    val id: Int = 0,
    @SerialName("cardNumber")
    val cardNumber: String,
    @SerialName("cvv")
    val cvv: String,
    @SerialName("expirationDate")
    val expirationDate: String
)
