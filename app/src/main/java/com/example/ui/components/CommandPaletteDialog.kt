package com.example.ui.components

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Product
import com.example.ui.theme.*

data class CommandAction(
  val title: String,
  val category: String,
  val icon: ImageVector,
  val destinationRoute: String
)

@Composable
fun CommandPaletteDialog(
  products: List<Product>,
  onDismiss: () -> Unit,
  onNavigateTo: (String) -> Unit
) {
  var searchQuery by remember { mutableStateOf("") }

  val defaultActions = remember {
    listOf(
      CommandAction("New POS Transaction / Order", "Commerce", Icons.Default.PointOfSale, "pos"),
      CommandAction("Universal WhatsApp & Calling Hub", "Communication OS", Icons.Default.Chat, "communication"),
      CommandAction("Create New Product & Upload Image", "Products", Icons.Default.AddBox, "products"),
      CommandAction("Ask AI OS for Business Diagnostic", "AI OS", Icons.Default.AutoAwesome, "ai"),
      CommandAction("Trigger Automation Workflow", "Automation", Icons.Default.Bolt, "automation"),
      CommandAction("Open Restaurant Table & KDS View", "RestaurantOS", Icons.Default.Restaurant, "restaurant"),
      CommandAction("Open Hotel Room Grid & Folios", "HotelOS", Icons.Default.Hotel, "hotel"),
      CommandAction("Admit Patient & E-Prescription", "HealthcareOS", Icons.Default.MedicalServices, "healthcare"),
      CommandAction("Book Stylist Chair & Package", "SalonOS", Icons.Default.ContentCut, "salon"),
      CommandAction("Scan Barcode & Check SKU Stock", "RetailOS", Icons.Default.QrCodeScanner, "retail"),
      CommandAction("View CRM Deals Pipeline", "EnterpriseOS", Icons.Default.BusinessCenter, "enterprise"),
      CommandAction("Manage Cloudinary Media Gallery", "Media OS", Icons.Default.PhotoLibrary, "media"),
      CommandAction("Review PDF Invoices & Receipts", "Finance", Icons.Default.ReceiptLong, "invoices"),
      CommandAction("Security Audit Trail & RBAC Matrix", "Security", Icons.Default.Security, "security"),
      CommandAction("Appwrite & Cloudinary System Diagnostics", "Settings", Icons.Default.Settings, "settings")
    )
  }

  val filteredActions = remember(searchQuery) {
    if (searchQuery.isBlank()) defaultActions
    else defaultActions.filter {
      it.title.contains(searchQuery, ignoreCase = true) ||
          it.category.contains(searchQuery, ignoreCase = true)
    }
  }

  val filteredProducts = remember(searchQuery, products) {
    if (searchQuery.length < 2) emptyList()
    else products.filter {
      it.name.contains(searchQuery, ignoreCase = true) ||
          it.category.contains(searchQuery, ignoreCase = true) ||
          it.sku.contains(searchQuery, ignoreCase = true)
    }
  }

  Dialog(onDismissRequest = onDismiss) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(SleekCardBg)
        .border(1.dp, SleekBorder, RoundedCornerShape(24.dp))
        .padding(18.dp)
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Search Input
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Type a command or search entities...", color = Slate400, fontSize = 13.sp) },
          leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null, tint = Indigo600)
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Default.Close, contentDescription = "Clear", tint = Slate400)
              }
            }
          },
          singleLine = true,
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Indigo600,
            unfocusedBorderColor = SleekBorder,
            focusedTextColor = Slate900,
            unfocusedTextColor = Slate900,
            focusedContainerColor = SleekInputBg,
            unfocusedContainerColor = SleekInputBg
          ),
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 380.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          if (filteredProducts.isNotEmpty()) {
            item {
              Text(
                text = "MATCHING INVENTORY PRODUCTS",
                color = Indigo600,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(vertical = 4.dp)
              )
            }
            items(filteredProducts) { prod ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .clickable {
                    onNavigateTo("products")
                    onDismiss()
                  }
                  .background(SleekSubCardBg)
                  .border(1.dp, SleekBorder, RoundedCornerShape(12.dp))
                  .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column {
                  Text(text = prod.name, color = Slate900, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                  Text(text = "${prod.category} • SKU: ${prod.sku}", color = Slate500, fontSize = 11.sp)
                }
                Text(
                  text = "$${String.format("%.2f", prod.price)}",
                  color = EmeraldAccent,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp
                )
              }
            }
          }

          item {
            Text(
              text = "COMMANDS & DESTINATIONS",
              color = Slate500,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 0.5.sp,
              modifier = Modifier.padding(vertical = 4.dp)
            )
          }

          items(filteredActions) { action ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  onNavigateTo(action.destinationRoute)
                  onDismiss()
                }
                .background(SleekSubCardBg)
                .border(1.dp, SleekBorder, RoundedCornerShape(12.dp))
                .padding(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .background(Indigo50, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = action.icon,
                  contentDescription = null,
                  tint = Indigo600,
                  modifier = Modifier.size(18.dp)
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = action.title,
                  color = Slate900,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold
                )
                Text(
                  text = action.category,
                  color = Slate500,
                  fontSize = 10.sp
                )
              }
              Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Slate400,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }
    }
  }
}
