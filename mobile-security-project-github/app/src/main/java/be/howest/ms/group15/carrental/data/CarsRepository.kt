package be.howest.ms.group15.carrental.data

import be.howest.ms.group15.carrental.data.model.Car
import be.howest.ms.group15.carrental.data.remote.CarApiService

class CarsRepository(
    private val carApiService: CarApiService,
) {
    suspend fun getCars(): List<Car> {
        return carApiService.getCars().map { it.toCar() }
    }

    suspend fun getCarById(id: Int): Car? {
        return carApiService.getCarById(id)?.toCar()
    }
}
