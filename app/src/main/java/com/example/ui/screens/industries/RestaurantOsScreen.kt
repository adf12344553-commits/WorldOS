package com.example.ui.screens.industries

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.data.model.DiningTable
import com.example.data.model.TableStatus
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun RestaurantOsScreen(
  repository: WorldOsRepository,
  onOpenPos: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val diningTables by repository.diningTables.collectAsState()
  val kitchenTickets by repository.kitchenTickets.collectAsState()
  val activeBusiness by repository.activeBusiness.collectAsState()

  var selectedTab by remember { mutableStateOf(0) } // 0: Tables Map, 1: KDS Queue, 2: Floor Stats
  var selectedTableForAction by remember { mutableStateOf<DiningTable?>(null) }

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
          text = "RESTAURANT & CAFE OS",
          color = CyanGlow,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Floor Operations & KDS",
          color = Slate50,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }

      Button(
        onClick = onOpenPos,
        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
        shape = RoundedCornerShape(8.dp)
      ) {
        Icon(Icons.Default.PointOfSale, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Launch POS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Sub-Tabs
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = Slate900,
      contentColor = CyanGlow,
      modifier = Modifier
        .clip(RoundedCornerShape(10.dp))
        .border(1.dp, Slate700, RoundedCornerShape(10.dp))
    ) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("Tables Map (${diningTables.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("Kitchen Display (${kitchenTickets.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    when (selectedTab) {
      0 -> {
        // Tables Grid View
        LazyVerticalGrid(
          columns = GridCells.Fixed(2),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize()
        ) {
          items(diningTables) { table ->
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { selectedTableForAction = table }
                .background(Slate900)
                .border(
                  1.dp,
                  when (table.status) {
                    TableStatus.AVAILABLE -> EmeraldAccent.copy(alpha = 0.5f)
                    TableStatus.OCCUPIED -> IndigoVibrant.copy(alpha = 0.6f)
                    TableStatus.BILLING -> AmberGold.copy(alpha = 0.8f)
                    TableStatus.RESERVED -> PurpleNeon.copy(alpha = 0.6f)
                    TableStatus.CLEANING -> RoseCoral.copy(alpha = 0.5f)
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
                  Text(text = table.tableNumber, color = Slate50, fontSize = 15.sp, fontWeight = FontWeight.Black)
                  StatusBadge(table.status.label, table.status.name)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "${table.floorSection} • ${table.capacity} Seats", color = Slate400, fontSize = 11.sp)
                Text(text = "Server: ${table.waiterName}", color = Slate200, fontSize = 10.sp)

                if (table.currentBillTotal > 0) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "Bill: $${String.format(Locale.US, "%.2f", table.currentBillTotal)}",
                    color = CyanGlow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }
          }
        }
      }

      1 -> {
        // KDS Kitchen Queue
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize()
        ) {
          items(kitchenTickets) { ticket ->
            val timeAgo = (System.currentTimeMillis() - ticket.timestamp) / 60000
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Slate900)
                .border(1.dp, if (ticket.priority == "VIP") AmberGold else Slate700, RoundedCornerShape(12.dp))
                .padding(14.dp)
            ) {
              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = ticket.orderNumber, color = Slate50, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "• ${ticket.tableOrRoom}", color = CyanGlow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                  }
                  StatusBadge("${timeAgo}m ago", if (ticket.priority == "VIP") "VIP" else "WARNING")
                }

                Spacer(modifier = Modifier.height(8.dp))

                ticket.items.forEach { item ->
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    Box(modifier = Modifier.size(6.dp).background(CyanGlow, RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = item, color = Slate200, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                  }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End
                ) {
                  Button(
                    onClick = {
                      Toast.makeText(context, "Ticket ${ticket.orderNumber} marked as Plated / Ready!", Toast.LENGTH_SHORT).show()
                      repository.addNotification("Kitchen Ready", "${ticket.orderNumber} for ${ticket.tableOrRoom} is ready to serve", "ORDER")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                    shape = RoundedCornerShape(6.dp)
                  ) {
                    Text("Mark Ready & Bump Ticket", color = Slate950, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  // Table Status Action Dialog
  if (selectedTableForAction != null) {
    val table = selectedTableForAction!!
    AlertDialog(
      onDismissRequest = { selectedTableForAction = null },
      containerColor = Slate900,
      title = {
        Text("Manage ${table.tableNumber} (${table.floorSection})", color = Slate50, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Update Table Status:", color = Slate400, fontSize = 12.sp)

          if (table.status == TableStatus.RESERVED || table.status == TableStatus.OCCUPIED) {
            // Table VIP Guest Direct Communication
            com.example.ui.components.CommunicationActions(
              repository = repository,
              recipientName = "Table ${table.tableNumber} Guest",
              recipientPhone = "+1 (212) 555-0911",
              entityType = "Customer",
              entityId = table.id,
              prefilledMessage = "Hello, your dining reservation at Epicure Bistro for Table ${table.tableNumber} is ready. We look forward to hosting you!",
              isCompact = false
            )
            Spacer(modifier = Modifier.height(4.dp))
          }

          TableStatus.values().forEach { st ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                  repository.updateTableStatus(table.id, st)
                  Toast.makeText(context, "${table.tableNumber} updated to ${st.label}", Toast.LENGTH_SHORT).show()
                  selectedTableForAction = null
                }
                .background(if (table.status == st) Slate800 else Slate850)
                .padding(10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = st.label, color = Slate50, fontSize = 12.sp)
              StatusBadge(st.label, st.name)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { selectedTableForAction = null }) {
          Text("Close", color = CyanGlow)
        }
      }
    )
  }
}
