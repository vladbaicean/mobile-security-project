package be.howest.ms.group15.carrental.ui.state

import be.howest.ms.group15.carrental.data.model.Car

data class CarDetailUiState (
    val car: Car? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isReservationsFull: Boolean = true
)