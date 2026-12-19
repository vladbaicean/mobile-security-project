package be.howest.ms.group15.carrental

import android.content.Context
import androidx.room.Room
import be.howest.ms.group15.carrental.data.BankCardsRepository
import be.howest.ms.group15.carrental.data.CarsRepository
import be.howest.ms.group15.carrental.data.ReservationsRepository
import be.howest.ms.group15.carrental.data.local.CarRentalDatabase
import be.howest.ms.group15.carrental.data.remote.CarApiService
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import be.howest.ms.group15.carrental.data.local.MIGRATION_1_2
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class AppContainer(private val context: Context) {

    private val baseUrl = "https://vladb.pythonanywhere.com/"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    val okHttpClient = OkHttpClient.Builder() // one minute timeout so the connection doesn't fail when the intercept it with Burp
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val carApiService: CarApiService by lazy {
        retrofit.create(CarApiService::class.java)
    }

    val carsRepository: CarsRepository by lazy {
        CarsRepository(carApiService)
    }


    private val databaseName = "car_rental_database"
    private val carRentalDatabase: CarRentalDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            CarRentalDatabase::class.java,
            databaseName,
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    val reservationsRepository: ReservationsRepository by lazy {
        ReservationsRepository(carRentalDatabase.reservationsDao())
    }

    val bankCardsRepository: BankCardsRepository by lazy {
        BankCardsRepository(carRentalDatabase.bankCardsDao())
    }
}
