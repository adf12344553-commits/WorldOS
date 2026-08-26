package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Business
import com.example.data.model.UserRole
import com.example.data.model.UserSession
import com.example.ui.theme.*

@Composable
fun GlobalTopBar(
  activeBusiness: Business,
  businesses: List<Business>,
  currentUser: UserSession,
  unreadNotificationsCount: Int,
  appwriteOnline: Boolean?,
  onSwitchBusiness: (String) -> Unit,
  onSwitchRole: (UserRole) -> Unit,
  onOpenCommandPalette: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenAiCommandCenter: () -> Unit,
  modifier: Modifier = Modifier
) {
  var showBusinessMenu by remember { mutableStateOf(false) }
  var showProfileMenu by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .fillMaxWidth()
      .background(SleekCardBg)
      .border(1.dp, SleekBorder, RoundedCornerShape(0.dp))
      .padding(horizontal = 14.dp, vertical = 10.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Left: Business Switcher & Logo
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .clip(RoundedCornerShape(14.dp))
          .clickable { showBusinessMenu = true }
          .background(SleekSubCardBg)
          .border(1.dp, SleekBorder, RoundedCornerShape(14.dp))
          .padding(horizontal = 10.dp, vertical = 6.dp)
      ) {
        Box(
          modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Indigo50),
          contentAlignment = Alignment.Center
        ) {
          Text(text = activeBusiness.industry.icon, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = activeBusiness.name,
              color = Slate900,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.widthIn(max = 140.dp)
            )
            Icon(
              imageVector = Icons.Default.ArrowDropDown,
              contentDescription = "Switch Business",
              tint = Slate500,
              modifier = Modifier.size(16.dp)
            )
          }
          Text(
            text = activeBusiness.industry.displayName,
            color = Indigo600,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      // Middle: Global Search / Command Bar Trigger
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 8.dp)
          .clip(RoundedCornerShape(14.dp))
          .clickable { onOpenCommandPalette() }
          .background(SleekInputBg)
          .border(1.dp, SleekBorder, RoundedCornerShape(14.dp))
          .padding(horizontal = 10.dp, vertical = 8.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Search,
          contentDescription = "Search",
          tint = Slate500,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Search or type Cmd+K...",
          color = Slate500,
          fontSize = 12.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Box(
          modifier = Modifier
            .background(Color.White, RoundedCornerShape(6.dp))
            .border(1.dp, SleekBorder, RoundedCornerShape(6.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
          Text(
            text = "⌘K",
            color = Slate600,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }

      // Right: AI Trigger, Notifications & Profile
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        // AI OS Action Button
        IconButton(
          onClick = onOpenAiCommandCenter,
          modifier = Modifier
            .size(36.dp)
            .background(
              Indigo600,
              RoundedCornerShape(12.dp)
            )
        ) {
          Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = "AI OS Command Center",
            tint = Color.White,
            modifier = Modifier.size(18.dp)
          )
        }

        // Notification Bell with Badge
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SleekSubCardBg)
            .border(1.dp, SleekBorder, RoundedCornerShape(12.dp))
            .clickable { onOpenNotifications() },
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Outlined.Notifications,
            contentDescription = "Notifications",
            tint = Slate700,
            modifier = Modifier.size(18.dp)
          )
          if (unreadNotificationsCount > 0) {
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(3.dp)
                .size(14.dp)
                .background(RoseCoral, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = unreadNotificationsCount.toString(),
                color = Color.White,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }

        // User Profile & Role Switcher
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable { showProfileMenu = true }
            .border(1.5.dp, Indigo600, CircleShape)
        ) {
          AsyncImage(
            model = currentUser.avatarUrl,
            contentDescription = "Profile",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        }
      }
    }
  }

  // Business Switcher Dialog
  if (showBusinessMenu) {
    AlertDialog(
      onDismissRequest = { showBusinessMenu = false },
      containerColor = SleekCardBg,
      shape = RoundedCornerShape(24.dp),
      title = {
        Text(
          text = "Select Enterprise / Business",
          color = Slate900,
          fontSize = 16.sp,
          fontWeight = FontWeight.Bold
        )
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          businesses.forEach { biz ->
            val isSelected = biz.id == activeBusiness.id
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable {
                  onSwitchBusiness(biz.id)
                  showBusinessMenu = false
                }
                .background(if (isSelected) Indigo50 else SleekSubCardBg)
                .border(
                  1.dp,
                  if (isSelected) Indigo600 else SleekBorder,
                  RoundedCornerShape(16.dp)
                )
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = biz.industry.icon, fontSize = 20.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = biz.name,
                    color = Slate900,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = "${biz.industry.displayName} • ${biz.branchesCount} Branches",
                    color = Slate500,
                    fontSize = 11.sp
                  )
                }
              }
              if (isSelected) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Active",
                  tint = Indigo600,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showBusinessMenu = false }) {
          Text("Close", color = Indigo600, fontWeight = FontWeight.Bold)
        }
      }
    )
  }

  // User Profile & Role Switcher Dialog
  if (showProfileMenu) {
    AlertDialog(
      onDismissRequest = { showProfileMenu = false },
      containerColor = SleekCardBg,
      shape = RoundedCornerShape(24.dp),
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          AsyncImage(
            model = currentUser.avatarUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .border(1.5.dp, Indigo600, CircleShape)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = currentUser.name,
              color = Slate900,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = currentUser.email,
              color = Slate500,
              fontSize = 11.sp
            )
          }
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          // Backend Health Badges
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(SleekSubCardBg, RoundedCornerShape(12.dp))
              .border(1.dp, SleekBorder, RoundedCornerShape(12.dp))
              .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .background(if (appwriteOnline != false) EmeraldAccent else AmberGold, CircleShape)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Appwrite Cloud SGP", color = Slate800, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            StatusBadge("Active", "SUCCESS")
          }

          Text(
            text = "Switch RBAC Role View:",
            color = Indigo600,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp
          )

          val roles = listOf(
            UserRole.OWNER,
            UserRole.MANAGER,
            UserRole.ACCOUNTANT,
            UserRole.DOCTOR,
            UserRole.STYLIST,
            UserRole.CHEF,
            UserRole.CASHIER
          )

          roles.forEach { role ->
            val isCurrent = currentUser.role == role
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                  onSwitchRole(role)
                  showProfileMenu = false
                }
                .background(if (isCurrent) Indigo50 else SleekSubCardBg)
                .border(1.dp, if (isCurrent) Indigo600 else SleekBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = role.title,
                color = if (isCurrent) Indigo600 else Slate800,
                fontSize = 12.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
              )
              if (isCurrent) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = null,
                  tint = Indigo600,
                  modifier = Modifier.size(14.dp)
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showProfileMenu = false }) {
          Text("Done", color = Indigo600, fontWeight = FontWeight.Bold)
        }
      }
    )
  }
}
