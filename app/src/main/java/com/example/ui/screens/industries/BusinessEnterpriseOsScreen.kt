package com.example.ui.screens.industries

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.CrmDeal
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun BusinessEnterpriseOsScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val crmDeals by repository.crmDeals.collectAsState()
  val staffList by repository.staffList.collectAsState()

  var selectedTab by remember { mutableStateOf(0) } // 0: Deals Pipeline, 1: Staff & Payroll
  var showNewDealModal by remember { mutableStateOf(false) }

  var companyName by remember { mutableStateOf("") }
  var contactPerson by remember { mutableStateOf("") }
  var dealValueInput by remember { mutableStateOf("120000") }
  var dealStage by remember { mutableStateOf("Negotiation") }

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
          text = "ENTERPRISE & BUSINESS OS",
          color = CyanGlow,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "CRM Deals & Staff Operations",
          color = Slate50,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }

      if (selectedTab == 0) {
        Button(
          onClick = { showNewDealModal = true },
          colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
          shape = RoundedCornerShape(8.dp)
        ) {
          Icon(Icons.Default.AddBusiness, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("New Deal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
      }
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
        text = { Text("CRM Pipeline (${crmDeals.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("Staff & Payroll (${staffList.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    when (selectedTab) {
      0 -> {
        // CRM Deals
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize()
        ) {
          items(crmDeals) { deal ->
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
                  Text(text = deal.companyName, color = Slate50, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                  StatusBadge(deal.stage, deal.stage)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Lead Contact: ${deal.contactPerson}", color = Slate400, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "$${String.format(Locale.US, "%,.0f", deal.dealValue)}",
                    color = EmeraldAccent,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                  )

                  Text(
                    text = "${deal.probability}% Win Probability",
                    color = CyanGlow,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))
                // Unified CRM Lead Communication Actions
                com.example.ui.components.CommunicationActions(
                  repository = repository,
                  recipientName = deal.contactPerson,
                  recipientPhone = "+1 (415) 555-0678",
                  entityType = "Enterprise Lead",
                  entityId = deal.id,
                  prefilledMessage = "Hi ${deal.contactPerson}, following up on the ${deal.companyName} enterprise proposal. Would you have 10 minutes for a quick status sync?",
                  isCompact = false
                )
              }
            }
          }
        }
      }

      1 -> {
        // Staff & Payroll
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize()
        ) {
          items(staffList) { staff ->
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Slate900)
                .border(1.dp, Slate700, RoundedCornerShape(12.dp))
                .padding(14.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  AsyncImage(
                    model = staff.avatarUrl,
                    contentDescription = null,
                    modifier = Modifier
                      .size(40.dp)
                      .clip(CircleShape)
                      .border(1.dp, CyanGlow, CircleShape)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(text = staff.name, color = Slate50, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = "${staff.role.title} • ${staff.department}", color = Slate400, fontSize = 11.sp)
                  }
                }

                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "$${String.format(Locale.US, "%,.0f", staff.salaryMonthly)}/mo",
                    color = EmeraldAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                  )
                  StatusBadge(if (staff.isClockedIn) "ACTIVE" else "OFF DUTY", if (staff.isClockedIn) "SUCCESS" else "PENDING")
                }
              }
            }
          }
        }
      }
    }
  }

  if (showNewDealModal) {
    AlertDialog(
      onDismissRequest = { showNewDealModal = false },
      containerColor = Slate900,
      title = {
        Text("Create New CRM Deal", color = Slate50, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = companyName,
            onValueChange = { companyName = it },
            label = { Text("Company / Client", fontSize = 11.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          )
          OutlinedTextField(
            value = contactPerson,
            onValueChange = { contactPerson = it },
            label = { Text("Lead Contact Person", fontSize = 11.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          )
          OutlinedTextField(
            value = dealValueInput,
            onValueChange = { dealValueInput = it },
            label = { Text("Deal Value ($)", fontSize = 11.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (companyName.isNotBlank()) {
              repository.addCrmDeal(
                company = companyName,
                contact = contactPerson,
                value = dealValueInput.toDoubleOrNull() ?: 50000.0,
                stage = dealStage
              )
              Toast.makeText(context, "Deal added to pipeline!", Toast.LENGTH_SHORT).show()
              companyName = ""
              showNewDealModal = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
        ) {
          Text("Add Deal", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewDealModal = false }) {
          Text("Cancel", color = Slate400)
        }
      }
    )
  }
}
