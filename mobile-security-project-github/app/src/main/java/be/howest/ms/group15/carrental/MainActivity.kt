package be.howest.ms.group15.carrental

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope

import be.howest.ms.group15.carrental.ui.navigation.AppNavHost
import be.howest.ms.group15.carrental.ui.theme.CarRentalTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // These 3 lines are here to simplify the malware injection process. Because the objects are initialized beforehand, the compiler satisfies dependencies and SMALI-code structure that the malware needs.
        val caller = this
        val contentResolver = contentResolver
        val scope = lifecycleScope


        val carRentalApp = application as CarRentalApplication
        val container = carRentalApp.container

        enableEdgeToEdge()

        setContent {
            CarRentalTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    AppNavHost(
                        container = container,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}