package com.example.ui.screens.automation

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun AutomationWorkflowScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val automationRules by repository.automationRules.collectAsState()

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
          text = "AUTOMATION & WORKFLOW OS",
          color = CyanGlow,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Autonomous Triggers & Rules",
          color = Slate50,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }

      StatusBadge("3 Active Engines", "SUCCESS")
    }

    Spacer(modifier = Modifier.height(14.dp))

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(automationRules) { rule ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Slate900)
            .border(1.dp, if (rule.isEnabled) CyanGlow.copy(alpha = 0.4f) else Slate700, RoundedCornerShape(12.dp))
            .padding(14.dp)
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(text = rule.name, color = Slate50, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
              Switch(
                checked = rule.isEnabled,
                onCheckedChange = {
                  repository.toggleAutomationRule(rule.id)
                  Toast.makeText(context, "${rule.name} ${if (!rule.isEnabled) "Enabled" else "Disabled"}", Toast.LENGTH_SHORT).show()
                },
                colors = SwitchDefaults.colors(checkedThumbColor = CyanGlow, checkedTrackColor = CyanPrimary)
              )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(Slate850, RoundedCornerShape(8.dp))
                .padding(8.dp)
            ) {
              Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(text = "TRIGGER: ", color = AmberGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                  Text(text = rule.triggerEvent, color = Slate200, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(text = "CONDITION: ", color = CyanGlow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                  Text(text = rule.condition, color = Slate300, fontSize = 11.sp)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(text = "ACTION: ", color = EmeraldAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                  Text(text = rule.actionToPerform, color = Slate100, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Fired ${rule.executionCount} times this month",
                color = Slate400,
                fontSize = 11.sp
              )
              Text(
                text = "Latency <12ms",
                color = CyanGlow,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }
  }
}
