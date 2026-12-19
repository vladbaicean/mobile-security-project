package be.howest.ms.group15.carrental.ui.route

import androidx.compose.runtime.Composable
import be.howest.ms.group15.carrental.data.CarsRepository
import be.howest.ms.group15.carrental.ui.viewmodel.CarDetailViewModel
import be.howest.ms.group15.carrental.ui.screen.CarDetailScreen
import be.howest.ms.group15.carrental.data.ReservationsRepository
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue


@Composable
fun CarDetailRoute(
    carsRepository: CarsRepository,
    reservationsRepository: ReservationsRepository,
    carId: Int,
    onBackClick: () -> Unit,
) {
    val factory = remember(carsRepository, reservationsRepository, carId){
        viewModelFactory{
            initializer{
                CarDetailViewModel(carsRepository, reservationsRepository, carId)
            }
        }
    }

    val carDetailViewModel: CarDetailViewModel = viewModel(key = "car-detail-$carId", factory = factory)
    val uiState by carDetailViewModel.uiState.collectAsState()

    val reservations by reservationsRepository.getAllReservations().collectAsState(initial = emptyList())

    val alreadyReserved = reservations.any { it.carId == carId }

    CarDetailScreen(
        uiState = uiState,
        onRetry = carDetailViewModel::loadCars,
        onBackClick = onBackClick,
        onReserve = carDetailViewModel::addToReservations,
        alreadyReserved = alreadyReserved,
        isReservationsFull = uiState.isReservationsFull
    )

}