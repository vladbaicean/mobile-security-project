package be.howest.ms.group15.carrental.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

interface CarApiService {
    @GET("api/cars")
    suspend fun getCars(): List<CarDto>

    @GET("api/cars/{id}")
    suspend fun getCarById(@Path("id") id: Int): CarDto?
}
