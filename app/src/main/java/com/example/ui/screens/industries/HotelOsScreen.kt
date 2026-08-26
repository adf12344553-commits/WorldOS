package com.example.ui.screens.industries

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.data.model.HotelRoom
import com.example.data.model.RoomStatus
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun HotelOsScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val hotelRooms by repository.hotelRooms.collectAsState()
  val activeBusiness by repository.activeBusiness.collectAsState()

  var selectedRoomForAction by remember { mutableStateOf<HotelRoom?>(null) }
  var checkInGuestName by remember { mutableStateOf("") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Slate950)
      .padding(14.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "HOTEL & RESORT OS",
          color = CyanGlow,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Front Desk & Room Inventory",
          color = Slate50,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }
      StatusBadge("Occupancy: 83%", "SUCCESS")
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Rooms Grid
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(hotelRooms) { room ->
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { selectedRoomForAction = room }
            .background(Slate900)
            .border(
              1.dp,
              when (room.status) {
                RoomStatus.AVAILABLE -> EmeraldAccent.copy(alpha = 0.5f)
                RoomStatus.OCCUPIED -> IndigoVibrant.copy(alpha = 0.6f)
                RoomStatus.RESERVED -> AmberGold.copy(alpha = 0.7f)
                RoomStatus.CLEANING -> RoseCoral.copy(alpha = 0.5f)
                RoomStatus.MAINTENANCE -> Slate600
              },
              RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = room.roomNumber, color = Slate50, fontSize = 14.sp, fontWeight = FontWeight.Bold)
              StatusBadge(room.status.label, room.status.name)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = room.type, color = Slate400, fontSize = 11.sp, maxLines = 1)
            Text(
              text = "$${String.format(Locale.US, "%.0f", room.ratePerNight)}/night",
              color = CyanGlow,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )

            if (room.currentGuestName.isNotBlank()) {
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Guest: ${room.currentGuestName}",
                color = Slate200,
                fontSize = 11.sp,
                maxLines = 1
              )
            }
          }
        }
      }
    }
  }

  // Room Management & Check-In Dialog
  if (selectedRoomForAction != null) {
    val room = selectedRoomForAction!!
    AlertDialog(
      onDismissRequest = { selectedRoomForAction = null },
      containerColor = Slate900,
      title = {
        Text("Room ${room.roomNumber} - ${room.type}", color = Slate50, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Rate: $${room.ratePerNight}/night • Floor ${room.floor}", color = Slate400, fontSize = 12.sp)

          if (room.status == RoomStatus.AVAILABLE) {
            Text("Guest Check-In:", color = CyanGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
              value = checkInGuestName,
              onValueChange = { checkInGuestName = it },
              placeholder = { Text("Enter guest full name", color = Slate400, fontSize = 12.sp) },
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CyanGlow,
                unfocusedBorderColor = Slate700,
                focusedTextColor = Slate50,
                unfocusedTextColor = Slate50
              ),
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(8.dp)
            )

            Button(
              onClick = {
                if (checkInGuestName.isNotBlank()) {
                  repository.updateRoomStatus(room.id, RoomStatus.OCCUPIED, checkInGuestName)
                  Toast.makeText(context, "$checkInGuestName checked into ${room.roomNumber}", Toast.LENGTH_SHORT).show()
                  checkInGuestName = ""
                  selectedRoomForAction = null
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text("Complete Guest Check-In", fontWeight = FontWeight.Bold)
            }
          } else if (room.status == RoomStatus.OCCUPIED) {
            Text("Current Guest: ${room.currentGuestName}", color = Slate50, fontSize = 13.sp, fontWeight = FontWeight.Bold)

            // Direct Communication with Guest
            com.example.ui.components.CommunicationActions(
              repository = repository,
              recipientName = room.currentGuestName,
              recipientPhone = "+1 (212) 555-0812",
              entityType = "Guest",
              entityId = room.id,
              prefilledMessage = "Dear ${room.currentGuestName}, this is Lumina Resort Front Desk. Please let us know if you require housekeeping or room dining for Suite ${room.roomNumber}.",
              isCompact = false
            )

            Spacer(modifier = Modifier.height(4.dp))
            Button(
              onClick = {
                repository.updateRoomStatus(room.id, RoomStatus.CLEANING, "")
                Toast.makeText(context, "${room.roomNumber} checked out! Sent to Housekeeping.", Toast.LENGTH_SHORT).show()
                selectedRoomForAction = null
              },
              colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text("Check-Out & Send to Housekeeping", color = Slate950, fontWeight = FontWeight.Bold)
            }
          } else {
            Button(
              onClick = {
                repository.updateRoomStatus(room.id, RoomStatus.AVAILABLE, "")
                Toast.makeText(context, "${room.roomNumber} marked Available!", Toast.LENGTH_SHORT).show()
                selectedRoomForAction = null
              },
              colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text("Mark Housekeeping Complete / Available", color = Slate950, fontWeight = FontWeight.Bold)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { selectedRoomForAction = null }) {
          Text("Close", color = Slate400)
        }
      }
    )
  }
}
