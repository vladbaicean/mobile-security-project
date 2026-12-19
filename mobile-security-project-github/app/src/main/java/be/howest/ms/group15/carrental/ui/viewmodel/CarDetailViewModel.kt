package be.howest.ms.group15.carrental.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update
import be.howest.ms.group15.carrental.ui.state.CarDetailUiState
import be.howest.ms.group15.carrental.data.CarsRepository
import be.howest.ms.group15.carrental.data.ReservationsRepository
import be.howest.ms.group15.carrental.data.local.ReservationEntity
import be.howest.ms.group15.carrental.RentalConfig.MAX_RESERVED_CARS
import be.howest.ms.group15.carrental.RentalConfig.MAX_RENTAL_DAYS
import be.howest.ms.group15.carrental.RentalConfig.MIN_RENTAL_DAYS


class CarDetailViewModel(
    private val carsRepository: CarsRepository,
    private val reservationsRepository: ReservationsRepository,
    private val carId: Int
) : ViewModel() {
    private val _uiState = MutableStateFlow(CarDetailUiState())
    val uiState: StateFlow<CarDetailUiState> = _uiState.asStateFlow()

    init {
        loadCars()

        viewModelScope.launch {
            reservationsRepository.getAllReservations().collect { reservations ->
                _uiState.update {
                    it.copy(isReservationsFull = reservations.size >= MAX_RESERVED_CARS)
                }
            }
        }
    }

    fun loadCars(){
        viewModelScope.launch{
            _uiState.update{
                it.copy(
                    isLoading = true,
                    error = null
                )
            }
            try{
                val car = carsRepository.getCarById(carId)
                _uiState.update{
                    it.copy(
                        car = car,
                        isLoading = false,
                        error = if (car == null) "Car not found" else null
                    )
                }
            }
            catch(e: CancellationException){
                throw e
            }
            catch(e: Exception){
                _uiState.update{
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load car"
                    )
                }
            }
        }
    }
    fun addToReservations(carId: Int, days: Int) {
        val car = _uiState.value.car ?: return


        val cannotReserve = car.id != carId || !car.available || days !in MIN_RENTAL_DAYS..MAX_RENTAL_DAYS
        if (cannotReserve) return


        viewModelScope.launch {
            reservationsRepository.insertReservation(
                ReservationEntity(
                    carId = car.id,
                    brand = car.brand,
                    model = car.model,
                    price = car.price,
                    days = days
                )
            )
        }
    }
}