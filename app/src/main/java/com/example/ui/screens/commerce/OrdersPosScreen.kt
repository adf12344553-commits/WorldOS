package com.example.ui.screens.commerce

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Invoice
import com.example.data.model.Order
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.DocumentPdfPreviewDialog
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun OrdersPosScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val products by repository.products.collectAsState()
  val cartItems by repository.cartItems.collectAsState()
  val activeBusiness by repository.activeBusiness.collectAsState()
  val orders by repository.orders.collectAsState()

  var selectedCategory by remember { mutableStateOf("ALL") }
  var customerNameInput by remember { mutableStateOf("") }
  var selectedPaymentMethod by remember { mutableStateOf(PaymentMethod.CARD) }
  var showCheckoutModal by remember { mutableStateOf(false) }
  var generatedInvoiceForPreview by remember { mutableStateOf<Invoice?>(null) }

  val categories = remember(products) {
    listOf("ALL") + products.map { it.category }.distinct()
  }

  val filteredProducts = remember(selectedCategory, products) {
    if (selectedCategory == "ALL") products
    else products.filter { it.category.equals(selectedCategory, ignoreCase = true) }
  }

  val subtotal = remember(cartItems) { cartItems.sumOf { it.subtotal } }
  val taxAmount = remember(subtotal, activeBusiness) { subtotal * (activeBusiness.taxPercentage / 100.0) }
  val grandTotal = remember(subtotal, taxAmount) { subtotal + taxAmount }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(SleekBgCanvas)
      .padding(16.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "POINT OF SALE (POS) TERMINAL",
          color = Slate500,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.6.sp
        )
        Text(
          text = "Live Cart & Checkout",
          color = Slate900,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }

      if (cartItems.isNotEmpty()) {
        Button(
          onClick = { showCheckoutModal = true },
          colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text(
            text = "Pay $${String.format(Locale.US, "%.2f", grandTotal)}",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Category Filter Chips
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      items(categories) { cat ->
        val isSelected = selectedCategory == cat
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { selectedCategory = cat }
            .background(if (isSelected) Indigo600 else SleekSubCardBg)
            .border(1.dp, if (isSelected) Indigo600 else SleekBorder, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Text(
            text = cat,
            color = if (isSelected) Color.White else Slate700,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Product Grid + Quick Add
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f)
    ) {
      items(filteredProducts) { prod ->
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable {
              repository.addToCart(prod, 1)
              Toast.makeText(context, "Added ${prod.name} to cart", Toast.LENGTH_SHORT).show()
            }
            .background(SleekCardBg)
            .border(1.dp, SleekBorder, RoundedCornerShape(20.dp))
            .padding(12.dp)
        ) {
          Column {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(95.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(SleekInputBg)
            ) {
              AsyncImage(
                model = prod.imageUrl,
                contentDescription = prod.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = prod.name, color = Slate900, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(text = prod.category, color = Slate500, fontSize = 11.sp)

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "$${String.format(Locale.US, "%.2f", prod.price)}",
                color = Slate900,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
              )
              Box(
                modifier = Modifier
                  .size(28.dp)
                  .background(Indigo600, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(16.dp))
              }
            }
          }
        }
      }
    }

    // Active Cart Bar (Sticky Footer if items exist)
    if (cartItems.isNotEmpty()) {
      Spacer(modifier = Modifier.height(10.dp))
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(SleekCardBg)
          .border(1.dp, Indigo600.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
          .padding(14.dp)
      ) {
        Column {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Cart: ${cartItems.sumOf { it.quantity }} items",
              color = Slate900,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold
            )
            TextButton(onClick = { repository.clearCart() }) {
              Text("Clear Cart", color = RoseDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }

          cartItems.take(3).forEachIndexed { idx, item ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "${item.quantity}x ${item.product.name}",
                color = Slate800,
                fontSize = 12.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f)
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "$${String.format(Locale.US, "%.2f", item.subtotal)}",
                  color = Slate900,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                  onClick = { repository.updateCartItemQuantity(idx, item.quantity - 1) },
                  modifier = Modifier.size(20.dp)
                ) {
                  Icon(Icons.Default.RemoveCircleOutline, contentDescription = null, tint = Slate400, modifier = Modifier.size(16.dp))
                }
              }
            }
          }
        }
      }
    }
  }

  // Checkout Dialog
  if (showCheckoutModal) {
    AlertDialog(
      onDismissRequest = { showCheckoutModal = false },
      containerColor = SleekCardBg,
      shape = RoundedCornerShape(24.dp),
      title = {
        Text("Finalize POS Transaction", color = Slate900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = customerNameInput,
            onValueChange = { customerNameInput = it },
            label = { Text("Customer / Guest Name", fontSize = 11.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          Text("Select Payment Method:", color = Slate600, fontSize = 11.sp, fontWeight = FontWeight.Bold)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf(PaymentMethod.CARD, PaymentMethod.CASH, PaymentMethod.UPI, PaymentMethod.BANK_TRANSFER).forEach { pm ->
              val isSelected = selectedPaymentMethod == pm
              Box(
                modifier = Modifier
                  .weight(1f)
                  .clip(RoundedCornerShape(12.dp))
                  .clickable { selectedPaymentMethod = pm }
                  .background(if (isSelected) Indigo600 else SleekSubCardBg)
                  .border(1.dp, if (isSelected) Indigo600 else SleekBorder, RoundedCornerShape(12.dp))
                  .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = pm.label.take(6),
                  color = if (isSelected) Color.White else Slate700,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }

          HorizontalDivider(color = SleekBorder)

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Subtotal:", color = Slate600, fontSize = 12.sp)
            Text("$${String.format(Locale.US, "%.2f", subtotal)}", color = Slate900, fontSize = 12.sp)
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Tax (${activeBusiness.taxPercentage}%):", color = Slate600, fontSize = 12.sp)
            Text("$${String.format(Locale.US, "%.2f", taxAmount)}", color = Slate900, fontSize = 12.sp)
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Grand Total Due:", color = Slate900, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
              "${activeBusiness.currencySymbol}${String.format(Locale.US, "%.2f", grandTotal)}",
              color = Indigo600,
              fontSize = 16.sp,
              fontWeight = FontWeight.Black
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val order = repository.completeSale(
              customerName = customerNameInput,
              paymentMethod = selectedPaymentMethod
            )
            Toast.makeText(context, "Sale completed! Order ${order.orderNumber}", Toast.LENGTH_SHORT).show()
            showCheckoutModal = false
            customerNameInput = ""

            // Find generated invoice for instant preview
            val inv = repository.invoices.value.find { it.orderId == order.id }
            if (inv != null) {
              generatedInvoiceForPreview = inv
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Confirm & Pay", color = Color.White, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showCheckoutModal = false }) {
          Text("Cancel", color = Slate500)
        }
      }
    )
  }

  // Auto Invoice Viewer
  if (generatedInvoiceForPreview != null) {
    DocumentPdfPreviewDialog(
      invoice = generatedInvoiceForPreview!!,
      business = activeBusiness,
      onDismiss = { generatedInvoiceForPreview = null }
    )
  }
}
