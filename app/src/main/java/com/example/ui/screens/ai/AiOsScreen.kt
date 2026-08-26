package com.example.ui.screens.ai

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiInsight
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun AiOsScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val activeBusiness by repository.activeBusiness.collectAsState()
  val aiInsights by repository.aiInsights.collectAsState()

  var userPromptInput by remember { mutableStateOf("") }
  var isProcessingAi by remember { mutableStateOf(false) }
  var selectedInsightToExecute by remember { mutableStateOf<AiInsight?>(null) }

  val sampleQueries = listOf(
    "Analyze today's gross margin by category",
    "Identify slow-moving stock before weekend rush",
    "Forecast guest room demand pacing for next 14 days",
    "Generate VIP dining perk for inactive high-LTV customers"
  )

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(Slate950)
      .padding(14.dp)
  ) {
    // Header Banner
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(
          Brush.horizontalGradient(
            listOf(IndigoDark, Slate900)
          )
        )
        .border(1.dp, IndigoVibrant.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
        .padding(16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = CyanNeon, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("WORLD AI OS • AUTONOMOUS INTELLIGENCE", color = CyanNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Active Context: ${activeBusiness.name}",
            color = Slate50,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Live telemetry linked to Appwrite DB & Cloudinary media",
            color = Slate400,
            fontSize = 11.sp
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Interactive AI Prompt Input Box
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedTextField(
        value = userPromptInput,
        onValueChange = { userPromptInput = it },
        placeholder = { Text("Ask AI to analyze data, draft campaigns, or forecast...", color = Slate400, fontSize = 12.sp) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = CyanGlow,
          unfocusedBorderColor = Slate700,
          focusedTextColor = Slate50,
          unfocusedTextColor = Slate50,
          focusedContainerColor = Slate900,
          unfocusedContainerColor = Slate900
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Button(
        onClick = {
          if (userPromptInput.isNotBlank()) {
            isProcessingAi = true
            Toast.makeText(context, "AI OS running neural business analytics...", Toast.LENGTH_SHORT).show()
            repository.addNotification("AI Query Processed", "Analyzed business telemetry for '$userPromptInput'", "AI")
            userPromptInput = ""
            isProcessingAi = false
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
      ) {
        Icon(Icons.Default.Send, contentDescription = "Run Query", modifier = Modifier.size(16.dp))
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Quick Query Chips
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      items(sampleQueries) { query ->
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { userPromptInput = query }
            .background(Slate850)
            .border(1.dp, Slate700, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
          Text(text = query, color = Slate200, fontSize = 11.sp)
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text(
      text = "HIGH-CONFIDENCE ACTIONABLE INSIGHTS",
      color = Slate400,
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.5.sp
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Insights List
    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(aiInsights) { insight ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Slate900)
            .border(1.dp, Slate700, RoundedCornerShape(12.dp))
            .padding(14.dp)
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              StatusBadge(insight.category, "WARNING")
              Text(
                text = insight.impactScore,
                color = EmeraldAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
              )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
              text = insight.title,
              color = Slate50,
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
              text = insight.summary,
              color = Slate200,
              fontSize = 12.sp,
              lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(Slate850, RoundedCornerShape(6.dp))
                .padding(8.dp)
            ) {
              Column {
                Text(text = "EVIDENCE & IMPACT:", color = CyanGlow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(text = insight.whyItMatters, color = Slate400, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "RECOMMENDED ACTION:", color = AmberGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(text = insight.recommendation, color = Slate200, fontSize = 11.sp)
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Button(
                onClick = { selectedInsightToExecute = insight },
                colors = ButtonDefaults.buttonColors(containerColor = IndigoVibrant),
                shape = RoundedCornerShape(8.dp)
              ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(insight.actionButtonLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }
    }
  }

  // Execution Confirmation Modal
  if (selectedInsightToExecute != null) {
    val target = selectedInsightToExecute!!
    AlertDialog(
      onDismissRequest = { selectedInsightToExecute = null },
      containerColor = Slate900,
      title = {
        Text("Approve AI Autonomous Action", color = Slate50, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column {
          Text(text = target.title, color = CyanGlow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.height(6.dp))
          Text(text = target.recommendation, color = Slate200, fontSize = 12.sp)
          Spacer(modifier = Modifier.height(8.dp))
          Text(text = "Projected Impact: ${target.impactScore}", color = EmeraldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            repository.logAudit("EXECUTE_AI_ACTION", "AiInsight", target.id, "Approved: ${target.recommendation}")
            repository.addNotification("AI Action Applied", target.title, "AI")
            Toast.makeText(context, "AI Recommendation Approved & Executed!", Toast.LENGTH_SHORT).show()
            selectedInsightToExecute = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
        ) {
          Text("Approve & Execute", color = Slate950, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { selectedInsightToExecute = null }) {
          Text("Cancel", color = Slate400)
        }
      }
    )
  }
}
