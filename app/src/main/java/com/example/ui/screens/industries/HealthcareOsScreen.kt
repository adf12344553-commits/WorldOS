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
import com.example.data.model.PatientRecord
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun HealthcareOsScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val patients by repository.patients.collectAsState()

  var showNewPatientModal by remember { mutableStateOf(false) }
  var selectedPatientForRx by remember { mutableStateOf<PatientRecord?>(null) }

  // New Patient Form state
  var patientName by remember { mutableStateOf("") }
  var patientAge by remember { mutableStateOf("32") }
  var patientGender by remember { mutableStateOf("Female") }
  var patientBlood by remember { mutableStateOf("O+") }
  var patientPhone by remember { mutableStateOf("+1 (617) 555-") }
  var doctorAssigned by remember { mutableStateOf("Dr. Jonathan Hayes, MD") }
  var diagnosis by remember { mutableStateOf("Executive Consultation") }
  var prescription by remember { mutableStateOf("Rest & Vitamin D3 2000IU") }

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
          text = "HEALTHCARE & CLINIC OS",
          color = CyanGlow,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Clinical Records & E-Prescriptions",
          color = Slate50,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }

      Button(
        onClick = { showNewPatientModal = true },
        colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
        shape = RoundedCornerShape(8.dp)
      ) {
        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Admit Patient", fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(patients) { patient ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { selectedPatientForRx = patient }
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
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .background(IndigoVibrant.copy(alpha = 0.2f), CircleShape),
                  contentAlignment = Alignment.Center
                ) {
                  Text(text = patient.bloodGroup.take(2), color = CyanGlow, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(text = patient.name, color = Slate50, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                  Text(text = "${patient.gender} • Age ${patient.age} • ${patient.contactPhone}", color = Slate400, fontSize = 11.sp)
                }
              }
              StatusBadge(patient.bloodGroup, "SPECIAL")
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Doctor: ${patient.doctorAssigned}", color = Slate200, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(text = "Diagnosis: ${patient.diagnosis}", color = AmberGold, fontSize = 11.sp)

            Spacer(modifier = Modifier.height(6.dp))
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .background(Slate850, RoundedCornerShape(6.dp))
                .padding(8.dp)
            ) {
              Text(
                text = "Rx: ${patient.prescriptionSummary}",
                color = Slate300,
                fontSize = 11.sp
              )
            }

            Spacer(modifier = Modifier.height(8.dp))
            // Unified Communication OS Action Bar for Patients
            com.example.ui.components.CommunicationActions(
              repository = repository,
              recipientName = patient.name,
              recipientPhone = patient.contactPhone,
              entityType = "Patient",
              entityId = patient.id,
              prefilledMessage = "Hello ${patient.name}, this is Aura Healthcare. Following up on your prescription: ${patient.prescriptionSummary}.",
              isCompact = false
            )
          }
        }
      }
    }
  }

  // Admit Patient Dialog
  if (showNewPatientModal) {
    AlertDialog(
      onDismissRequest = { showNewPatientModal = false },
      containerColor = Slate900,
      title = {
        Text("Admit New Patient Record", color = Slate50, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = patientName,
            onValueChange = { patientName = it },
            label = { Text("Patient Full Name", fontSize = 11.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          )

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
              value = patientAge,
              onValueChange = { patientAge = it },
              label = { Text("Age", fontSize = 11.sp) },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(8.dp)
            )
            OutlinedTextField(
              value = patientBlood,
              onValueChange = { patientBlood = it },
              label = { Text("Blood Group", fontSize = 11.sp) },
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(8.dp)
            )
          }

          OutlinedTextField(
            value = diagnosis,
            onValueChange = { diagnosis = it },
            label = { Text("Clinical Diagnosis", fontSize = 11.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          )

          OutlinedTextField(
            value = prescription,
            onValueChange = { prescription = it },
            label = { Text("Prescription Summary", fontSize = 11.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (patientName.isNotBlank()) {
              repository.addPatientRecord(
                name = patientName,
                age = patientAge.toIntOrNull() ?: 30,
                gender = patientGender,
                bloodGroup = patientBlood,
                phone = patientPhone,
                doctor = doctorAssigned,
                diagnosis = diagnosis,
                prescription = prescription
              )
              Toast.makeText(context, "Patient ${patientName} admitted successfully!", Toast.LENGTH_SHORT).show()
              patientName = ""
              showNewPatientModal = false
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary)
        ) {
          Text("Save Record", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showNewPatientModal = false }) {
          Text("Cancel", color = Slate400)
        }
      }
    )
  }

  // View E-Prescription Dialog
  if (selectedPatientForRx != null) {
    val pat = selectedPatientForRx!!
    AlertDialog(
      onDismissRequest = { selectedPatientForRx = null },
      containerColor = Slate900,
      title = {
        Text("Digital E-Prescription", color = Slate50, fontSize = 16.sp, fontWeight = FontWeight.Bold)
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Patient: ${pat.name} (${pat.bloodGroup})", color = CyanGlow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          Text("Attending Physician: ${pat.doctorAssigned}", color = Slate200, fontSize = 12.sp)
          HorizontalDivider(color = Slate700)
          Text("Prescription:", color = AmberGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
          Text(pat.prescriptionSummary, color = Slate50, fontSize = 13.sp)
        }
      },
      confirmButton = {
        Button(
          onClick = {
            Toast.makeText(context, "Prescription sent to pharmacy!", Toast.LENGTH_SHORT).show()
            selectedPatientForRx = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent)
        ) {
          Text("Send to Pharmacy", color = Slate950, fontWeight = FontWeight.Bold)
        }
      }
    )
  }
}
