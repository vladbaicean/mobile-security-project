package be.howest.ms.group15.carrental.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import be.howest.ms.group15.carrental.AppContainer
import be.howest.ms.group15.carrental.ui.route.CarsRoute
import be.howest.ms.group15.carrental.ui.route.CarDetailRoute
import be.howest.ms.group15.carrental.ui.route.ReservationsRoute

import android.widget.Toast
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import be.howest.ms.group15.carrental.security.RootDetector

@Composable
fun AppNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    val context = LocalContext.current

    val isRooted by produceState<Boolean?>(initialValue = null) {
        value = withContext(Dispatchers.IO) {
            RootDetector.isRooted(context.applicationContext)
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.CARS,
        modifier = modifier
    ) {

        composable(AppRoutes.CARS) {
            CarsRoute(
                carsRepository = container.carsRepository,
                onCarClick = { carId ->
                    if(isRooted == false){
                    navController.navigate(AppRoutes.carDetail(carId))
                    }
                    else if (isRooted == true){
                        Toast.makeText(
                            context,
                            "Action blocked: Rooted device detected",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onReservationsClick = {
                    if(isRooted == false){
                    navController.navigate(AppRoutes.RESERVATIONS)
                    }
                    else if (isRooted == true){
                        Toast.makeText(
                            context,
                            "Action blocked: Rooted device detected",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )
        }

        composable(
            route = AppRoutes.CAR_DETAIL,
            arguments = listOf(
                navArgument("carId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val carId = requireNotNull(
                backStackEntry.arguments?.getInt("carId")
            )

            CarDetailRoute(
                carsRepository = container.carsRepository,
                reservationsRepository = container.reservationsRepository,
                carId = carId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.RESERVATIONS) {
            ReservationsRoute(
                reservationsRepository = container.reservationsRepository,
                bankCardsRepository = container.bankCardsRepository,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}