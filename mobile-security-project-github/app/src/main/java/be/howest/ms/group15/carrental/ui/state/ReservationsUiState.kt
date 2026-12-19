@file:Suppress("unused")

package be.howest.ms.group15.carrental.ui.state

import be.howest.ms.group15.carrental.data.local.ReservationEntity

@Suppress("unused")
data class ReservationsUiState(
    val reservations: List<ReservationEntity> = emptyList()
)
