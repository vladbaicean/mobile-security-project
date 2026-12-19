package be.howest.ms.group15.carrental.ui.route

import androidx.compose.runtime.Composable
import be.howest.ms.group15.carrental.data.CarsRepository
import be.howest.ms.group15.carrental.ui.viewmodel.CarsViewModel
import be.howest.ms.group15.carrental.ui.screen.CarsScreen
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue


@Composable
fun CarsRoute(
    carsRepository: CarsRepository,
    onCarClick: (Int) -> Unit,
    onReservationsClick: () -> Unit
) {
    val factory = remember(carsRepository){
        viewModelFactory{
            initializer{
                CarsViewModel(carsRepository)
            }
        }
    }

    val carsViewModel: CarsViewModel = viewModel(factory = factory)
    val uiState by carsViewModel.uiState.collectAsState()

    CarsScreen(
        uiState = uiState,
        onRetry = carsViewModel::loadCars,
        onCarClick = onCarClick,
        onReservationsClick = onReservationsClick
    )
}