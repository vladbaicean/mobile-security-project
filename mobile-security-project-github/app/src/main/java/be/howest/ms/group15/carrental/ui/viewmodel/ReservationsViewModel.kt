package be.howest.ms.group15.carrental.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.howest.ms.group15.carrental.data.BankCardsRepository
import be.howest.ms.group15.carrental.data.ReservationsRepository
import be.howest.ms.group15.carrental.data.local.BankCardEntity
import be.howest.ms.group15.carrental.ui.state.ReservationsUiState

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class ReservationsViewModel(
    private val reservationsRepository: ReservationsRepository,
    private val bankCardsRepository: BankCardsRepository
): ViewModel() {
    private val _uiState = MutableStateFlow(ReservationsUiState())

    val uiState: StateFlow<ReservationsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            reservationsRepository.getAllReservations().collect { reservations ->
                _uiState.value = ReservationsUiState(
                    reservations = reservations
                )
            }
        }
    }
    fun removeReservation(id: Int) {
        viewModelScope.launch {
            reservationsRepository.deleteReservationById(id)
        }
    }


    suspend fun addBankCard(bitmap: Bitmap): BankCardEntity {
        val demoCard = extractBankCardDetails(bitmap)
        bankCardsRepository.insertBankCard(demoCard)
        return  demoCard // Normally this functions should not return anything, but I want to show comparison between inserted and retrieved data card to prove that the encryption is staking place.
    }

    suspend fun getBankCard(id: Int): BankCardEntity {
        return bankCardsRepository.getBankCardById(id)
    }

    fun extractBankCardDetails(bitmap: Bitmap): BankCardEntity {
        // This function extracts bank card details from the given bitmap using magic 🧙‍♂️

        // For demonstration purposes, actual extraction does not exit, and we use dummy data.
        Log.w(
            "Car Rental",
            "addBankCard: Extracting bank card details from the photo. Size ${bitmap.width}x${bitmap.height}"
        )

        // Fictional credentials for a security demonstration.
        val demoCardNumber = "DEMO-CARD-${Random.nextInt(9999)}"
        val demoCvv = "000"
        val demoExpiration = "12/30"

        val demoCard = BankCardEntity(
            id = 1,
            cardNumber = demoCardNumber,
            cvv = demoCvv,
            expirationDate = demoExpiration
        )

        return demoCard
    }
}
