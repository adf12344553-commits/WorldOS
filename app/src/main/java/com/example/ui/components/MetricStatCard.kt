package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun MetricStatCard(
  title: String,
  value: String,
  deltaText: String,
  isPositive: Boolean = true,
  icon: ImageVector? = null,
  accentColor: Color = Indigo600,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .background(SleekCardBg, RoundedCornerShape(24.dp))
      .border(1.dp, SleekBorder, RoundedCornerShape(24.dp))
      .padding(16.dp)
  ) {
    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = title.uppercase(),
          color = Slate500,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.6.sp
        )
        if (icon != null) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .background(accentColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = value,
        color = Slate900,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        val badgeBg = if (isPositive) Emerald100 else Rose100
        val badgeColor = if (isPositive) EmeraldDark else RoseDark
        val prefix = if (isPositive) "↑ " else "↓ "

        Box(
          modifier = Modifier
            .background(badgeBg, RoundedCornerShape(20.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
          Text(
            text = "$prefix$deltaText",
            color = badgeColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
          )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "vs prior period",
          color = Slate400,
          fontSize = 10.sp
        )
      }
    }
  }
}

