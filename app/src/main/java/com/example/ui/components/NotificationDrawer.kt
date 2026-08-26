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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.NotificationItem
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NotificationDrawer(
  notifications: List<NotificationItem>,
  onDismiss: () -> Unit,
  onMarkAllRead: () -> Unit
) {
  var selectedCategory by remember { mutableStateOf("ALL") }

  val filteredNotifications = remember(selectedCategory, notifications) {
    if (selectedCategory == "ALL") notifications
    else notifications.filter { it.type.equals(selectedCategory, ignoreCase = true) }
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
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(32.dp)
                .background(Indigo50, RoundedCornerShape(8.dp)),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Indigo600, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Notification Center",
              color = Slate900,
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold
            )
          }

          TextButton(onClick = onMarkAllRead) {
            Text("Mark all read", color = Indigo600, fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filter Pills
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          listOf("ALL", "AI", "ORDER", "SECURITY", "SYSTEM").forEach { cat ->
            val isSelected = selectedCategory == cat
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .clickable { selectedCategory = cat }
                .background(if (isSelected) Indigo600 else SleekSubCardBg)
                .border(1.dp, if (isSelected) Indigo600 else SleekBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
              Text(
                text = cat,
                color = if (isSelected) Color.White else Slate600,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 360.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          if (filteredNotifications.isEmpty()) {
            item {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(24.dp),
                contentAlignment = Alignment.Center
              ) {
                Text("No notifications in this category", color = Slate500, fontSize = 12.sp)
              }
            }
          }

          items(filteredNotifications) { item ->
            val timeStr = SimpleDateFormat("HH:mm", Locale.US).format(Date(item.timestamp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(if (item.isRead) SleekSubCardBg else Indigo50.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .border(1.dp, if (item.isRead) SleekBorder else Indigo600.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(12.dp)
            ) {
              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  StatusBadge(item.type, item.type)
                  Text(text = timeStr, color = Slate400, fontSize = 10.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = item.title,
                  color = Slate900,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = item.message,
                  color = Slate600,
                  fontSize = 11.sp
                )
              }
            }
          }
        }
      }
    }
  }
}
