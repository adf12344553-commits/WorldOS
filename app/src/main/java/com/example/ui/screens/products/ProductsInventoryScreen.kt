package com.example.ui.screens.products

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Product
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.CloudinaryImageUploadBox
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun ProductsInventoryScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val products by repository.products.collectAsState()
  val activeBusiness by repository.activeBusiness.collectAsState()

  var showCreateProductModal by remember { mutableStateOf(false) }

  // Create Product Form State
  var newName by remember { mutableStateOf("") }
  var newCategory by remember { mutableStateOf("Main Courses") }
  var newPrice by remember { mutableStateOf("45.00") }
  var newStock by remember { mutableStateOf("25") }
  var newSku by remember { mutableStateOf("SKU-${(100..999).random()}") }
  var newImageUrl by remember { mutableStateOf("https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&q=80") }
  var newDescription by remember { mutableStateOf("") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(SleekBgCanvas)
      .padding(16.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "PRODUCT CATALOG & INVENTORY",
          color = Slate500,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.6.sp
        )
        Text(
          text = "Active Items (${products.size})",
          color = Slate900,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }

      Button(
        onClick = { showCreateProductModal = true },
        colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
        shape = RoundedCornerShape(12.dp)
      ) {
        Icon(Icons.Default.AddBox, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Add Product", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(products) { prod ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(SleekCardBg)
            .border(1.dp, SleekBorder, RoundedCornerShape(20.dp))
            .padding(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
              Box(
                modifier = Modifier
                  .size(56.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(SleekInputBg)
              ) {
                AsyncImage(
                  model = prod.imageUrl,
                  contentDescription = prod.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(text = prod.name, color = Slate900, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(text = "${prod.category} • SKU: ${prod.sku}", color = Slate500, fontSize = 11.sp)
                Text(
                  text = "Stock: ${prod.stockQuantity} units in branch",
                  color = if (prod.stockQuantity <= prod.minStockThreshold) RoseDark else Slate700,
                  fontSize = 11.sp,
                  fontWeight = if (prod.stockQuantity <= prod.minStockThreshold) FontWeight.SemiBold else FontWeight.Normal
                )
              }
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "${activeBusiness.currencySymbol}${String.format(Locale.US, "%.2f", prod.price)}",
                color = Slate900,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
              )
              Spacer(modifier = Modifier.height(4.dp))
              StatusBadge(if (prod.stockQuantity > prod.minStockThreshold) "IN STOCK" else "LOW", if (prod.stockQuantity > prod.minStockThreshold) "SUCCESS" else "ERROR")
            }
          }
        }
      }
    }
  }

  // Create Product with Cloudinary Image Upload Modal
  if (showCreateProductModal) {
    AlertDialog(
      onDismissRequest = { showCreateProductModal = false },
      containerColor = SleekCardBg,
      shape = RoundedCornerShape(24.dp),
      title = {
        Text("Create Product & Upload Media", color = Slate900, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          // Cloudinary Upload Box
          CloudinaryImageUploadBox(
            currentImageUrl = newImageUrl,
            onImageUploaded = { newImageUrl = it },
            repository = repository,
            category = "Products",
            titleHint = "Upload to Cloudinary"
          )

          OutlinedTextField(
            value = newName,
            onValueChange = { newName = it },
            label = { Text("Product Name", fontSize = 11.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
              value = newCategory,
              onValueChange = { newCategory = it },
              label = { Text("Category", fontSize = 11.sp) },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
              value = newPrice,
              onValueChange = { newPrice = it },
              label = { Text("Price ($)", fontSize = 11.sp) },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp)
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
              value = newStock,
              onValueChange = { newStock = it },
              label = { Text("Initial Stock", fontSize = 11.sp) },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp)
            )
            OutlinedTextField(
              value = newSku,
              onValueChange = { newSku = it },
              label = { Text("SKU Code", fontSize = 11.sp) },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp)
            )
          }

          OutlinedTextField(
            value = newDescription,
            onValueChange = { newDescription = it },
            label = { Text("Description", fontSize = 11.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newName.isNotBlank()) {
              repository.addProduct(
                name = newName,
                category = newCategory,
                price = newPrice.toDoubleOrNull() ?: 10.0,
                stock = newStock.toIntOrNull() ?: 20,
                imageUrl = newImageUrl,
                sku = newSku,
                description = newDescription
              )
              Toast.makeText(context, "Product $newName saved and media linked!", Toast.LENGTH_SHORT).show()
              newName = ""
              showCreateProductModal = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
          shape = RoundedCornerShape(12.dp)
        ) {
          Text("Save to Catalog", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateProductModal = false }) {
          Text("Cancel", color = Slate500)
        }
      }
    )
  }
}
