package be.howest.ms.group15.carrental.ui.route

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import be.howest.ms.group15.carrental.data.ReservationsRepository
import be.howest.ms.group15.carrental.ui.screen.ReservationsScreen
import be.howest.ms.group15.carrental.ui.viewmodel.ReservationsViewModel

import be.howest.ms.group15.carrental.data.BankCardsRepository

@Composable
fun ReservationsRoute(
    reservationsRepository: ReservationsRepository,
    bankCardsRepository: BankCardsRepository,
    onBackClick: () -> Unit,
){
    val factory = remember(reservationsRepository) {
        viewModelFactory {
            initializer {
                ReservationsViewModel(reservationsRepository, bankCardsRepository)
            }
        }
    }

    val reservationsViewModel: ReservationsViewModel = viewModel(factory = factory)

    val uiState by reservationsViewModel.uiState.collectAsState()

    val context = LocalContext.current

    ReservationsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRemoveReservation = reservationsViewModel::removeReservation,
        onPhotoStored = { bitmap ->
            val insertedCard = reservationsViewModel.addBankCard(bitmap)
            val retrievedCard = reservationsViewModel.getBankCard(1) // this is only to demonstrate that the encryption and decryption is working
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Inserted card number: ${insertedCard.cardNumber}", Toast.LENGTH_SHORT).show()
                Toast.makeText(context, "Retrieved card number: ${retrievedCard.cardNumber}", Toast.LENGTH_SHORT).show()

            }
        }
    )
}
