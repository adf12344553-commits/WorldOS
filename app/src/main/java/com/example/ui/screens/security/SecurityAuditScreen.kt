package com.example.ui.screens.security

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserRole
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SecurityAuditScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val auditLogs by repository.auditLogs.collectAsState()
  val currentUser by repository.currentUser.collectAsState()

  var selectedTab by remember { mutableStateOf(0) } // 0: Immutable Audit Log, 1: RBAC Matrix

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
          text = "SECURITY & GOVERNANCE OS",
          color = CyanGlow,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Audit Trail & RBAC Matrix",
          color = Slate50,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }
      StatusBadge("SOC2 Verified", "SUCCESS")
    }

    Spacer(modifier = Modifier.height(10.dp))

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
        text = { Text("Audit Trail (${auditLogs.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("RBAC Roles Matrix", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    when (selectedTab) {
      0 -> {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxSize()
        ) {
          items(auditLogs) { log ->
            val dateStr = SimpleDateFormat("HH:mm:ss • MMM dd", Locale.US).format(Date(log.timestamp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Slate900)
                .border(1.dp, Slate700, RoundedCornerShape(10.dp))
                .padding(12.dp)
            ) {
              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(log.action, "VIP")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "${log.entityType}#${log.entityId.take(8)}",
                      color = CyanGlow,
                      fontSize = 11.sp,
                      fontFamily = FontFamily.Monospace
                    )
                  }
                  Text(text = dateStr, color = Slate400, fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                  text = log.details,
                  color = Slate200,
                  fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                  text = "Actor: ${log.performedBy}",
                  color = Slate400,
                  fontSize = 10.sp
                )
              }
            }
          }
        }
      }

      1 -> {
        // RBAC Permissions Grid
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxSize()
        ) {
          item {
            Text(
              text = "ROLE-BASED ACCESS CONTROL (RBAC) CAPABILITIES",
              color = Slate400,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold
            )
          }

          items(UserRole.values()) { role ->
            val isMyRole = currentUser.role == role
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (isMyRole) Slate800 else Slate900)
                .border(1.dp, if (isMyRole) CyanGlow else Slate700, RoundedCornerShape(10.dp))
                .padding(12.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = role.title, color = Slate50, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    if (isMyRole) {
                      Spacer(modifier = Modifier.width(6.dp))
                      StatusBadge("CURRENT SESSION", "SUCCESS")
                    }
                  }
                  Text(text = "Security Level: Tier ${role.ordinal + 1}", color = Slate400, fontSize = 10.sp)
                }

                Icon(
                  imageVector = if (role.ordinal < 3) Icons.Default.LockOpen else Icons.Default.Lock,
                  contentDescription = null,
                  tint = if (role.ordinal < 3) EmeraldAccent else AmberGold,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}
