package be.howest.ms.group15.carrental.ui.screen

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import androidx.compose.material3.HorizontalDivider
import java.util.Locale

import be.howest.ms.group15.carrental.ui.card.ReservationItemCard
import be.howest.ms.group15.carrental.ui.state.ReservationsUiState

import androidx.compose.foundation.layout.Box
import be.howest.ms.group15.carrental.ui.component.SecurePhotoCameraButton

@Composable
fun ReservationsScreen(
    uiState: ReservationsUiState,
    onBackClick: () -> Unit,
    onRemoveReservation: (Int) -> Unit,
    onPhotoStored: suspend (bitmap: Bitmap) -> Unit
) {
    val grandTotal = uiState.reservations.sumOf {
        it.price * it.days
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reservations",
                    style = MaterialTheme.typography.headlineMedium
                )

                Button(onClick = onBackClick) {
                    Text("Back")
                }
            }

            SecurePhotoCameraButton(
                modifier = Modifier.align(Alignment.Center),
                onPhotoStored = onPhotoStored
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(1),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = uiState.reservations,
                key = { reservation -> reservation.id }
            ) { reservation ->
                ReservationItemCard(
                    reservation = reservation,
                    onRemoveClick = {
                        onRemoveReservation(reservation.id)
                    }
                )
            }
        }

        HorizontalDivider()

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Grand Total",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = String.format(
                    Locale.US,
                    "€%.2f",
                    grandTotal
                ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
