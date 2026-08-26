package com.example.ui.screens.media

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.config.AppConfig
import com.example.data.remote.cloudinary.CloudinaryMediaAsset
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.CloudinaryImageUploadBox
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun MediaOsScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val mediaGallery by repository.mediaGallery.collectAsState()

  var selectedAssetForDetails by remember { mutableStateOf<CloudinaryMediaAsset?>(null) }
  var latestUploadUrl by remember { mutableStateOf("") }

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
          text = "CLOUDINARY MEDIA OS",
          color = CyanGlow,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Cloud Asset Manager",
          color = Slate50,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }

      Box(
        modifier = Modifier
          .background(Slate900, RoundedCornerShape(8.dp))
          .border(1.dp, Slate700, RoundedCornerShape(8.dp))
          .padding(horizontal = 8.dp, vertical = 4.dp)
      ) {
        Text(
          text = "Preset: ${AppConfig.CLOUDINARY_UPLOAD_PRESET}",
          color = EmeraldAccent,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Upload Box directly integrated with Cloudinary Service
    CloudinaryImageUploadBox(
      currentImageUrl = latestUploadUrl,
      onImageUploaded = { latestUploadUrl = it },
      repository = repository,
      category = "EnterpriseAssets",
      titleHint = "Upload New Asset to Cloudinary"
    )

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "HOSTED ASSETS IN CLOUD (${mediaGallery.size})",
      color = Slate400,
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Gallery Grid
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(mediaGallery) { asset ->
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { selectedAssetForDetails = asset }
            .background(Slate900)
            .border(1.dp, Slate700, RoundedCornerShape(12.dp))
            .padding(10.dp)
        ) {
          Column {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Slate800)
            ) {
              AsyncImage(
                model = asset.secureUrl,
                contentDescription = asset.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
              text = asset.title,
              color = Slate50,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1
            )

            Text(
              text = "${asset.category} • ${asset.sizeFormatted}",
              color = Slate400,
              fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              StatusBadge(asset.format.uppercase(), "VIP")
              IconButton(
                onClick = {
                  clipboardManager.setText(AnnotatedString(asset.secureUrl))
                  Toast.makeText(context, "CDN URL copied to clipboard!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.size(24.dp)
              ) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = CyanGlow, modifier = Modifier.size(14.dp))
              }
            }
          }
        }
      }
    }
  }

  // Asset Details Modal
  if (selectedAssetForDetails != null) {
    val asset = selectedAssetForDetails!!
    AlertDialog(
      onDismissRequest = { selectedAssetForDetails = null },
      containerColor = Slate900,
      title = {
        Text(asset.title, color = Slate50, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(160.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Slate800)
          ) {
            AsyncImage(
              model = asset.secureUrl,
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
          }

          Text("Public ID: ${asset.publicId}", color = Slate400, fontSize = 11.sp)
          Text("Dimensions: ${asset.dimensions} • Format: ${asset.format}", color = Slate400, fontSize = 11.sp)
          Text("CDN URL:", color = CyanGlow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
          Text(asset.secureUrl, color = Slate200, fontSize = 10.sp)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            clipboardManager.setText(AnnotatedString(asset.secureUrl))
            Toast.makeText(context, "Copied CDN URL!", Toast.LENGTH_SHORT).show()
            selectedAssetForDetails = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
        ) {
          Text("Copy CDN Link")
        }
      },
      dismissButton = {
        TextButton(onClick = { selectedAssetForDetails = null }) {
          Text("Close", color = Slate400)
        }
      }
    )
  }
}
