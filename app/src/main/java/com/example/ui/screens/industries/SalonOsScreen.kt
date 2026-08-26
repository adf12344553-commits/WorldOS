package com.example.ui.screens.industries

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SalonBooking
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun SalonOsScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val salonBookings by repository.salonBookings.collectAsState()

  var showNewBookingModal by remember { mutableStateOf(false) }
  var clientName by remember { mutableStateOf("") }
  var serviceName by remember { mutableStateOf("Balayage & Olaplex Treatment") }
  var stylistName by remember { mutableStateOf("Master Stylist Jacques") }
  var chairNumber by remember { mutableStateOf("Chair 02") }
  var scheduledTime by remember { mutableStateOf("02:30 PM") }
  var priceInput by remember { mutableStateOf("280") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Slate950)
      .padding(14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "SALON & SPA OS",
          color = CyanGlow,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Stylist Appointments & Chairs",
          color = Slate50,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }

      Button(
        onClick = { showNewBookingModal = true },
        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
        shape = RoundedCornerShape(8.dp)
      ) {
        Icon(Icons.Default.ContentCut, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("New Booking", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(salonBookings) { booking ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Slate900)
            .border(1.dp, Slate700, RoundedCornerShape(12.dp))
            .padding(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = booking.clientName, color = Slate50, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(booking.chairNumber, "OCCUPIED")
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(text = booking.serviceName, color = CyanGlow, fontSize = 12.sp, fontWeight = FontWeight.Medium)
              Text(text = "Stylist: ${booking.stylistName} • ${booking.scheduledTime}", color = Slate400, fontSize = 11.sp)
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "$${String.format(Locale.US, "%.0f", booking.price)}",
                color = EmeraldAccent,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.height(4.dp))
              // Compact Communication Actions for Client
              com.example.ui.components.CommunicationActions(
                repository = repository,
                recipientName = booking.clientName,
                recipientPhone = "+1 (212) 555-0455",
                entityType = "Stylist Client",
                entityId = booking.id,
                prefilledMessage = "Hello ${booking.clientName}, your styling appointment for ${booking.serviceName} at ${booking.scheduledTime} with ${booking.stylistName} is confirmed.",
                isCompact = true
              )
              Spacer(modifier = Modifier.height(4.dp))
              Button(
                onClick = {
                  Toast.makeText(context, "Completed service for ${booking.clientName}!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = IndigoVibrant),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
              ) {
                Text("Checkout", fontSize = 10.sp)
              }
            }
          }
        }
      }
    }
  }

  if (showNewBookingModal) {
    AlertDialog(
      onDismissRequest = { showNewBookingModal = false },
      containerColor = Slate900,
      title = {
        Text("Schedule Salon Appointment", color = Slate50, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = clientName,
            onValueChange = { clientName = it },
            label = { Text("Client Name", fontSize = 11.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          )
          OutlinedTextField(
            value = serviceName,
            onValueChange = { serviceName = it },
            label = { Text("Service Package", fontSize = 11.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
              value = chairNumber,
              onValueChange = { chairNumber = it },
              label = { Text("Chair", fontSize = 11.sp) },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(8.dp)
            )
            OutlinedTextField(
              value = scheduledTime,
              onValueChange = { scheduledTime = it },
              label = { Text("Time", fontSize = 11.sp) },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(8.dp)
            )
          }
          OutlinedTextField(
            value = priceInput,
            onValueChange = { priceInput = it },
            label = { Text("Price ($)", fontSize = 11.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (clientName.isNotBlank()) {
              repository.addSalonBooking(
                clientName = clientName,
                service = serviceName,
                stylist = stylistName,
                chair = chairNumber,
                time = scheduledTime,
                price = priceInput.toDoubleOrNull() ?: 150.0
              )
              Toast.makeText(context, "Booking created!", Toast.LENGTH_SHORT).show()
              clientName = ""
              showNewBookingModal = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
        ) {
          Text("Confirm Booking", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewBookingModal = false }) {
          Text("Cancel", color = Slate400)
        }
      }
    )
  }
}
