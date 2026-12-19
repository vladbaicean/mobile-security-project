package be.howest.ms.group15.carrental.ui.navigation

object AppRoutes {
    const val CARS = "cars"
    const val CAR_DETAIL = "cars/{carId}"
    const val RESERVATIONS = "reservations"

    fun carDetail(carId: Int): String {
        return "cars/$carId"
    }
}