package be.howest.ms.group15.carrental

import android.app.Application

class CarRentalApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
