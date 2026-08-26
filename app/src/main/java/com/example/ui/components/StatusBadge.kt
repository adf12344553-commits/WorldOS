package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun StatusBadge(
  text: String,
  statusType: String = "SUCCESS",
  modifier: Modifier = Modifier
) {
  val (bgColor, textColor) = when (statusType.uppercase()) {
    "SUCCESS", "AVAILABLE", "COMPLETED", "WON", "PAID" -> Emerald100 to EmeraldDark
    "WARNING", "RESERVED", "COOKING", "PROPOSAL", "PENDING", "CLEANING" -> Amber100 to AmberGlow
    "ERROR", "CANCELLED", "LOST", "MAINTENANCE", "LOW" -> Rose100 to RoseDark
    "OCCUPIED", "BILLING", "NEGOTIATION", "IN_PROGRESS", "ACTIVE" -> Indigo100 to Indigo700
    "VIP", "SPECIAL" -> Purple100 to Color(0xFF7E22CE)
    else -> Color(0xFFF1F5F9) to Color(0xFF475569)
  }

  Box(
    modifier = modifier
      .background(bgColor, RoundedCornerShape(20.dp))
      .padding(horizontal = 8.dp, vertical = 2.dp)
  ) {
    Text(
      text = text.uppercase(),
      color = textColor,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.4.sp
    )
  }
}

