package be.howest.ms.group15.carrental.security

import android.content.Context
import com.scottyab.rootbeer.RootBeer

object RootDetector {

    fun isRooted(context: Context): Boolean {
        val rootBeer = RootBeer(context)

        return rootBeer.checkForSuBinary() ||
                rootBeer.checkSuExists() ||
                rootBeer.checkForMagiskBinary()
    }
}