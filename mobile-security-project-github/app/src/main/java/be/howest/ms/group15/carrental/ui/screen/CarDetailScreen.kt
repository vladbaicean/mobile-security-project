package be.howest.ms.group15.carrental.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

import be.howest.ms.group15.carrental.RentalConfig.MAX_RENTAL_DAYS
import be.howest.ms.group15.carrental.RentalConfig.MIN_RENTAL_DAYS

import be.howest.ms.group15.carrental.ui.state.CarDetailUiState
import coil3.compose.AsyncImage
import java.util.Locale

@Composable
fun CarDetailScreen(
    uiState: CarDetailUiState,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    onReserve: (Int, Int) -> Unit,
    alreadyReserved: Boolean,
    isReservationsFull: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        OutlinedButton(onClick = onBackClick) {
            Text("Back")
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        else if (uiState.error != null) {
            Text(
                text = uiState.error,
                color = MaterialTheme.colorScheme.error
            )

            Button(onClick = onRetry) {
                Text("Retry")
            }
        }

        else {
            val car = uiState.car

            if (car != null) {

                var rentalDays by rememberSaveable(car.id) {
                    mutableIntStateOf(1)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (!car.imageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = car.imageUrl,
                            contentDescription = "${car.brand} ${car.model}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("No image available")
                    }
                }

                Text(
                    text = "${car.brand} ${car.model}",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = car.description
                )

                Text("Year: ${car.year}")
                Text("Seats: ${car.seats}")
                Text("Transmission: ${car.transmission}")

                Text(
                    text = if (car.available) "Not Rented" else "Rented",
                    color = if (car.available)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )

                Text(
                    text = String.format(
                        Locale.US,
                        "€%.2f / day",
                        car.price
                    ),
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Rental duration",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { rentalDays-- },
                        enabled = rentalDays > MIN_RENTAL_DAYS
                    ) {
                        Text("-")
                    }

                    Text("$rentalDays days")

                    OutlinedButton(
                        onClick = { rentalDays++ },
                        enabled = rentalDays < MAX_RENTAL_DAYS
                    ) {
                        Text("+")
                    }
                }

                Text(
                    text = String.format(
                        Locale.US,
                        "Total: €%.2f",
                        car.price * rentalDays
                    ),
                    style = MaterialTheme.typography.titleMedium
                )

                val canReserve = car.available && !isReservationsFull && !alreadyReserved

                val buttonText = if (alreadyReserved) "Reserved" else "Reserve"

                Button(
                    onClick = {
                        onReserve(car.id, rentalDays)
                    },
                    enabled = canReserve,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(buttonText)
                }
            }
        }
    }
}