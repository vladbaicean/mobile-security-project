package be.howest.ms.group15.carrental.ui.state

import be.howest.ms.group15.carrental.data.model.Car

data class CarsUiState(
    val cars: List<Car> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)