package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.config.AppConfig
import com.example.data.repository.WorldOsRepository
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun CloudinaryImageUploadBox(
  currentImageUrl: String,
  onImageUploaded: (String) -> Unit,
  repository: WorldOsRepository,
  category: String = "Products",
  titleHint: String = "Upload Product Image",
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val clipboardManager = LocalClipboardManager.current

  var isUploading by remember { mutableStateOf(false) }
  var uploadedUrl by remember { mutableStateOf(currentImageUrl) }
  var customUrlInput by remember { mutableStateOf("") }
  var showUrlInput by remember { mutableStateOf(false) }

  // Sample HD Assets for quick 1-tap testing
  val quickSampleImages = listOf(
    "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=600&q=80",
    "https://images.unsplash.com/photo-1544025162-d76694265947?w=600&q=80",
    "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=600&q=80",
    "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=600&q=80"
  )

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(SleekCardBg, RoundedCornerShape(20.dp))
      .border(1.dp, SleekBorder, RoundedCornerShape(20.dp))
      .padding(14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .background(Indigo50, RoundedCornerShape(8.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.CloudUpload,
            contentDescription = null,
            tint = Indigo600,
            modifier = Modifier.size(16.dp)
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = titleHint,
          color = Slate900,
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .background(Indigo50, RoundedCornerShape(12.dp))
            .border(1.dp, Indigo100, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
          Text(
            text = "Cloud: ${AppConfig.CLOUDINARY_CLOUD_NAME}",
            color = Indigo700,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Preview or Upload Area
    if (uploadedUrl.isNotBlank()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(140.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(SleekInputBg)
      ) {
        AsyncImage(
          model = uploadedUrl,
          contentDescription = "Uploaded Asset",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )
        // Overlay tags
        Box(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(8.dp)
            .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
            .border(1.dp, SleekBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
          Text(
            text = "Preset: ${AppConfig.CLOUDINARY_UPLOAD_PRESET}",
            color = EmeraldDark,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
          )
        }
        IconButton(
          onClick = {
            clipboardManager.setText(AnnotatedString(uploadedUrl))
            Toast.makeText(context, "Cloudinary URL copied to clipboard!", Toast.LENGTH_SHORT).show()
          },
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(8.dp)
            .size(32.dp)
            .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
            .border(1.dp, SleekBorder, RoundedCornerShape(8.dp))
        ) {
          Icon(
            imageVector = Icons.Default.ContentCopy,
            contentDescription = "Copy URL",
            tint = Slate700,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    } else {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(110.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(SleekInputBg)
          .border(1.dp, SleekBorder, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
      ) {
        if (isUploading) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Indigo600, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Uploading to Cloudinary API...", color = Slate500, fontSize = 11.sp)
          }
        } else {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(12.dp)
          ) {
            Icon(
              imageVector = Icons.Default.AddPhotoAlternate,
              contentDescription = null,
              tint = Slate400,
              modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("No media selected yet", color = Slate500, fontSize = 11.sp)
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Action Buttons: Simulated Camera Capture / Unsplash Asset to Cloudinary / Manual URL
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Button(
        onClick = {
          coroutineScope.launch {
            isUploading = true
            val chosen = quickSampleImages.random()
            val result = repository.cloudinaryService.uploadFromUrl(chosen, "world_os_$category")
            if (result.isSuccess) {
              val url = result.getOrNull()?.secureUrl ?: chosen
              uploadedUrl = url
              onImageUploaded(url)
              repository.addMediaAsset(titleHint, category, url)
              Toast.makeText(context, "Asset linked & uploaded to Cloudinary!", Toast.LENGTH_SHORT).show()
            } else {
              uploadedUrl = chosen
              onImageUploaded(chosen)
            }
            isUploading = false
          }
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = Indigo600
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(vertical = 10.dp)
      ) {
        Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Upload Asset", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }

      OutlinedButton(
        onClick = { showUrlInput = !showUrlInput },
        colors = ButtonDefaults.outlinedButtonColors(
          contentColor = Indigo600
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, SleekBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(vertical = 10.dp)
      ) {
        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Custom URL", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
      }
    }

    AnimatedVisibility(visible = showUrlInput) {
      Column(modifier = Modifier.padding(top = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          OutlinedTextField(
            value = customUrlInput,
            onValueChange = { customUrlInput = it },
            placeholder = { Text("https://res.cloudinary.com/...", fontSize = 11.sp, color = Slate400) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = Indigo600,
              unfocusedBorderColor = SleekBorder,
              focusedTextColor = Slate900,
              unfocusedTextColor = Slate900,
              focusedContainerColor = SleekInputBg,
              unfocusedContainerColor = SleekInputBg
            ),
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(12.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Button(
            onClick = {
              if (customUrlInput.isNotBlank()) {
                uploadedUrl = customUrlInput
                onImageUploaded(customUrlInput)
                repository.addMediaAsset(titleHint, category, customUrlInput)
                showUrlInput = false
              }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Indigo600)
          ) {
            Text("Set", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
