@file:Suppress("unused", "unused", "unused")

package be.howest.ms.group15.carrental.data

import be.howest.ms.group15.carrental.data.local.ReservationEntity
import be.howest.ms.group15.carrental.data.local.ReservationsDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ReservationsRepository(
    private val reservationsDao: ReservationsDao
) {
    private val insertMutex = Mutex()
    fun getAllReservations(): Flow<List<ReservationEntity>> =
        reservationsDao.getAllReservations()
    /*
    Why Flow?
    It doesn't necessarily run the database query on each call.
    The query runs each time something collects the flow,
    and Room re-emits a new list whenever the table changes.
    */
    suspend fun getReservationById(id: Int): ReservationEntity? =
        reservationsDao.getReservationById(id)

    suspend fun insertReservation(reservation: ReservationEntity): Boolean =
        insertMutex.withLock {
            val reservations = getAllReservations().first()

            if (reservations.any { it.carId == reservation.carId }) {
                false
            } else {
                reservationsDao.insertReservation(reservation)
                true
            }
        }

    suspend fun updateReservation(reservation: ReservationEntity) =
        reservationsDao.updateReservation(reservation)

    suspend fun deleteReservation(reservation: ReservationEntity) =
        reservationsDao.deleteReservation(reservation)

    suspend fun deleteReservationById(id: Int) =
        reservationsDao.deleteReservationById(id)

    suspend fun clearReservations() =
        reservationsDao.clearReservations()
}
