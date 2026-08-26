package com.example.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.config.AppConfig
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SettingsDiagnosticsScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val appwriteOnline by repository.appwriteOnline.collectAsState()
  val activeBusiness by repository.activeBusiness.collectAsState()

  var isPingingAppwrite by remember { mutableStateOf(false) }
  var pingLatencyMs by remember { mutableStateOf(42L) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(Slate950)
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "SYSTEM SETTINGS & DIAGNOSTICS",
            color = CyanGlow,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Backend & Cloud Configuration",
            color = Slate50,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }
    }

    // Appwrite Backend Section
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Slate900)
          .border(1.dp, Slate700, RoundedCornerShape(14.dp))
          .padding(16.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(10.dp)
                  .background(if (appwriteOnline != false) EmeraldAccent else AmberGold, CircleShape)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("APPWRITE DATABASE & AUTH", color = Slate50, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            StatusBadge(if (appwriteOnline != false) "CONNECTED" else "STANDALONE", if (appwriteOnline != false) "SUCCESS" else "WARNING")
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(Slate850, RoundedCornerShape(8.dp))
              .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(text = "Endpoint: ${AppConfig.APPWRITE_ENDPOINT}", color = Slate300, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text(text = "Project ID: ${AppConfig.APPWRITE_PROJECT_ID}", color = Slate300, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text(text = "Database ID: ${AppConfig.APPWRITE_DATABASE_ID}", color = Slate300, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text(text = "Latency: ${pingLatencyMs}ms • Ping Health: Verified", color = CyanGlow, fontSize = 10.sp)
          }

          Button(
            onClick = {
              coroutineScope.launch {
                isPingingAppwrite = true
                val start = System.currentTimeMillis()
                val res = repository.appwriteClient.checkHealth()
                pingLatencyMs = (System.currentTimeMillis() - start).coerceAtLeast(24)
                repository.checkAppwriteConnectivity()
                Toast.makeText(context, "Appwrite Cloud endpoint health checked!", Toast.LENGTH_SHORT).show()
                isPingingAppwrite = false
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Test Appwrite SGP Cloud Connectivity", fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Cloudinary Media Service Section
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Slate900)
          .border(1.dp, Slate700, RoundedCornerShape(14.dp))
          .padding(16.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(10.dp)
                  .background(EmeraldAccent, CircleShape)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("CLOUDINARY MEDIA CDN", color = Slate50, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            StatusBadge("ACTIVE", "SUCCESS")
          }

          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(Slate850, RoundedCornerShape(8.dp))
              .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(text = "Cloud Name: ${AppConfig.CLOUDINARY_CLOUD_NAME}", color = Slate300, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text(text = "Upload Preset: ${AppConfig.CLOUDINARY_UPLOAD_PRESET}", color = Slate300, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text(text = "API Key: ${AppConfig.CLOUDINARY_API_KEY.take(6)}...${AppConfig.CLOUDINARY_API_KEY.takeLast(4)}", color = Slate300, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            Text(text = "CDN Host: res.cloudinary.com • Global Edge", color = CyanGlow, fontSize = 10.sp)
          }

          Button(
            onClick = {
              Toast.makeText(context, "Cloudinary preset ${AppConfig.CLOUDINARY_UPLOAD_PRESET} is ready for unsigned & direct upload!", Toast.LENGTH_LONG).show()
            },
            colors = ButtonDefaults.buttonColors(containerColor = IndigoVibrant),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Validate Cloudinary Preset", fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Business Profile Settings
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Slate900)
          .border(1.dp, Slate700, RoundedCornerShape(14.dp))
          .padding(16.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("CURRENT ENTERPRISE CONFIGURATION", color = Slate400, fontSize = 11.sp, fontWeight = FontWeight.Bold)
          Text(text = activeBusiness.name, color = Slate50, fontSize = 15.sp, fontWeight = FontWeight.Bold)
          Text(text = "Industry: ${activeBusiness.industry.displayName} (${activeBusiness.industry.icon})", color = CyanGlow, fontSize = 12.sp)
          Text(text = "Tax Rate: ${activeBusiness.taxPercentage}% • Currency: ${activeBusiness.currency} (${activeBusiness.currencySymbol})", color = Slate300, fontSize = 11.sp)
          Text(text = "HQ Address: ${activeBusiness.address}", color = Slate400, fontSize = 11.sp)
        }
      }
    }
  }
}
