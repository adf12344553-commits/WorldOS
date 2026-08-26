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
import com.example.data.model.InventoryStockItem
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun RetailOsScreen(
  repository: WorldOsRepository,
  onOpenPos: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val inventoryItems by repository.inventoryItems.collectAsState()
  val stockMovements by repository.stockMovements.collectAsState()

  var selectedItemForAdjust by remember { mutableStateOf<InventoryStockItem?>(null) }
  var adjustAmountInput by remember { mutableStateOf("10") }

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
          text = "RETAIL & WHOLESALE OS",
          color = CyanGlow,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "SKU Inventory & Barcode Scans",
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
        Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Scan POS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(inventoryItems) { item ->
        val isLow = item.currentQuantity <= item.minThreshold
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { selectedItemForAdjust = item }
            .background(Slate900)
            .border(1.dp, if (isLow) RoseCoral.copy(alpha = 0.6f) else Slate700, RoundedCornerShape(12.dp))
            .padding(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = item.productName, color = Slate50, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                if (isLow) {
                  Spacer(modifier = Modifier.width(6.dp))
                  StatusBadge("LOW STOCK", "ERROR")
                }
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(text = "SKU: ${item.sku} • Batch: ${item.batchNumber}", color = Slate400, fontSize = 11.sp)
              Text(text = "Cost: $${String.format(Locale.US, "%.2f", item.unitCost)} / unit", color = Slate300, fontSize = 11.sp)
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "${item.currentQuantity} units",
                color = if (isLow) RoseCoral else EmeraldAccent,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
              )
              Text(text = "Min: ${item.minThreshold}", color = Slate400, fontSize = 10.sp)
              Spacer(modifier = Modifier.height(4.dp))
              Button(
                onClick = { selectedItemForAdjust = item },
                colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
              ) {
                Text("Adjust", fontSize = 10.sp, color = CyanGlow)
              }
            }
          }
        }
      }
    }
  }

  if (selectedItemForAdjust != null) {
    val item = selectedItemForAdjust!!
    AlertDialog(
      onDismissRequest = { selectedItemForAdjust = null },
      containerColor = Slate900,
      title = {
        Text("Adjust Inventory - ${item.productName}", color = Slate50, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Current: ${item.currentQuantity} units • SKU: ${item.sku}", color = Slate400, fontSize = 12.sp)

          OutlinedTextField(
            value = adjustAmountInput,
            onValueChange = { adjustAmountInput = it },
            label = { Text("Quantity to Inward / Outward", fontSize = 11.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = {
                val qty = adjustAmountInput.toIntOrNull() ?: 10
                repository.adjustProductStock(item.productId, qty, "Warehouse Restock Inward")
                Toast.makeText(context, "Added $qty units to stock!", Toast.LENGTH_SHORT).show()
                selectedItemForAdjust = null
              },
              colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.weight(1f)
            ) {
              Text("+ Stock In", color = Slate950, fontWeight = FontWeight.Bold)
            }

            Button(
              onClick = {
                val qty = adjustAmountInput.toIntOrNull() ?: 10
                repository.adjustProductStock(item.productId, -qty, "Stock Outward / Loss")
                Toast.makeText(context, "Reduced $qty units from stock!", Toast.LENGTH_SHORT).show()
                selectedItemForAdjust = null
              },
              colors = ButtonDefaults.buttonColors(containerColor = RoseCoral),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.weight(1f)
            ) {
              Text("- Stock Out", color = Color.White, fontWeight = FontWeight.Bold)
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { selectedItemForAdjust = null }) {
          Text("Cancel", color = Slate400)
        }
      }
    )
  }
}
