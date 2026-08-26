package com.example.ui.screens.finance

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
import com.example.data.model.Invoice
import com.example.data.repository.WorldOsRepository
import com.example.ui.components.DocumentPdfPreviewDialog
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun FinanceInvoicesScreen(
  repository: WorldOsRepository,
  modifier: Modifier = Modifier
) {
  val invoices by repository.invoices.collectAsState()
  val activeBusiness by repository.activeBusiness.collectAsState()

  var selectedInvoiceForPreview by remember { mutableStateOf<Invoice?>(null) }
  var filterPaidOnly by remember { mutableStateOf(false) }

  val filteredInvoices = remember(filterPaidOnly, invoices) {
    if (!filterPaidOnly) invoices
    else invoices.filter { it.isPaid }
  }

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
          text = "FINANCE & INVOICING OS",
          color = CyanGlow,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Tax Invoices & Receipts",
          color = Slate50,
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = "Paid Only", color = Slate400, fontSize = 11.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Switch(
          checked = filterPaidOnly,
          onCheckedChange = { filterPaidOnly = it },
          colors = SwitchDefaults.colors(checkedThumbColor = CyanGlow, checkedTrackColor = CyanPrimary)
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      if (filteredInvoices.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(32.dp),
            contentAlignment = Alignment.Center
          ) {
            Text("No invoices found. Complete a POS checkout to generate one.", color = Slate400, fontSize = 12.sp)
          }
        }
      }

      items(filteredInvoices) { invoice ->
        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date(invoice.createdAt))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { selectedInvoiceForPreview = invoice }
            .background(Slate900)
            .border(1.dp, Slate700, RoundedCornerShape(12.dp))
            .padding(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = invoice.invoiceNumber, color = Slate50, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(if (invoice.isPaid) "PAID" else "PENDING", if (invoice.isPaid) "PAID" else "PENDING")
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(text = "Customer: ${invoice.customerName}", color = CyanGlow, fontSize = 12.sp, fontWeight = FontWeight.Medium)
              Text(text = "$dateStr • ${invoice.itemsSummary.take(35)}...", color = Slate400, fontSize = 10.sp)
            }

            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "${activeBusiness.currencySymbol}${String.format(Locale.US, "%.2f", invoice.amountDue)}",
                color = EmeraldAccent,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
              )
              Spacer(modifier = Modifier.height(4.dp))
              // Compact Communication Action (Send Payment Link via WhatsApp)
              com.example.ui.components.CommunicationActions(
                repository = repository,
                recipientName = invoice.customerName,
                recipientPhone = "+1 (212) 555-0911",
                entityType = "Customer Invoice",
                entityId = invoice.id,
                prefilledMessage = "Dear ${invoice.customerName}, your tax invoice ${invoice.invoiceNumber} for ${activeBusiness.currencySymbol}${String.format(Locale.US, "%.2f", invoice.amountDue)} from ${activeBusiness.name} is ready. View invoice link: https://pay.worldos.io/inv/${invoice.invoiceNumber}",
                isCompact = true
              )
              Spacer(modifier = Modifier.height(4.dp))
              Button(
                onClick = { selectedInvoiceForPreview = invoice },
                colors = ButtonDefaults.buttonColors(containerColor = IndigoVibrant),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
              ) {
                Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("View PDF", fontSize = 10.sp)
              }
            }
          }
        }
      }
    }
  }

  if (selectedInvoiceForPreview != null) {
    DocumentPdfPreviewDialog(
      invoice = selectedInvoiceForPreview!!,
      business = activeBusiness,
      onDismiss = { selectedInvoiceForPreview = null }
    )
  }
}
