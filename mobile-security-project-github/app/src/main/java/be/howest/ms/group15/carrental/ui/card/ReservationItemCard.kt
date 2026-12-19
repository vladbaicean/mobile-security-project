package be.howest.ms.group15.carrental.ui.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import be.howest.ms.group15.carrental.data.local.ReservationEntity
import java.util.Locale

@Composable
fun ReservationItemCard(
    reservation: ReservationEntity,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${reservation.brand} ${reservation.model}",
                style = MaterialTheme.typography.titleMedium
            )

            val rentalTotal = reservation.price * reservation.days

            Text(
                text = "${reservation.days} rental days",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = String.format(
                    Locale.US,
                    "€%.2f",
                    rentalTotal
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            IconButton(
                onClick = onRemoveClick
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove reservation",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
