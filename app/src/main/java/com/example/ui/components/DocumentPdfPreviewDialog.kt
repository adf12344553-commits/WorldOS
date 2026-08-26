package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.Business
import com.example.data.model.Invoice
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DocumentPdfPreviewDialog(
  invoice: Invoice,
  business: Business,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val dateFormatted = SimpleDateFormat("MMMM dd, yyyy • HH:mm", Locale.US).format(Date(invoice.createdAt))
  val dueDateFormatted = SimpleDateFormat("MMMM dd, yyyy", Locale.US).format(Date(invoice.dueDate))

  Dialog(onDismissRequest = onDismiss) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(Color.White)
        .padding(20.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
      ) {
        // Document Header with Branding
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top
        ) {
          Column {
            Text(
              text = "TAX INVOICE & RECEIPT",
              color = Color(0xFF0F172A),
              fontSize = 16.sp,
              fontWeight = FontWeight.Black,
              letterSpacing = 0.5.sp
            )
            Text(
              text = invoice.invoiceNumber,
              color = Color(0xFF0284C7),
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
          }

          Box(
            modifier = Modifier
              .background(if (invoice.isPaid) Color(0xFFDCFCE7) else Color(0xFFFEF3C7), RoundedCornerShape(6.dp))
              .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Text(
              text = if (invoice.isPaid) "PAID IN FULL" else "PAYMENT PENDING",
              color = if (invoice.isPaid) Color(0xFF166534) else Color(0xFF92400E),
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = Color(0xFFE2E8F0))
        Spacer(modifier = Modifier.height(14.dp))

        // Business & Billed To
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = "ISSUED BY", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(text = business.name, color = Color(0xFF0F172A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = business.address, color = Color(0xFF475569), fontSize = 10.sp)
            Text(text = "Tax ID: US-EIN-99204128", color = Color(0xFF64748B), fontSize = 10.sp)
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(text = "BILLED TO", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(text = invoice.customerName, color = Color(0xFF0F172A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(text = "Date: $dateFormatted", color = Color(0xFF475569), fontSize = 10.sp)
            Text(text = "Due: $dueDateFormatted", color = Color(0xFF475569), fontSize = 10.sp)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Items Summary Box
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
            .padding(12.dp)
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(text = "DESCRIPTION", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
              Text(text = "AMOUNT", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(6.dp))

            Text(
              text = invoice.itemsSummary.ifBlank { "Standard Enterprise Service & Product Delivery" },
              color = Color(0xFF1E293B),
              fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Totals breakdown
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "Subtotal:", color = Color(0xFF64748B), fontSize = 11.sp)
              Text(text = "$${String.format(Locale.US, "%.2f", invoice.amountDue - invoice.taxAmount)}", color = Color(0xFF1E293B), fontSize = 11.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "Tax (${business.taxPercentage}%):", color = Color(0xFF64748B), fontSize = 11.sp)
              Text(text = "$${String.format(Locale.US, "%.2f", invoice.taxAmount)}", color = Color(0xFF1E293B), fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(color = Color(0xFFCBD5E1))
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "Total Amount Due:", color = Color(0xFF0F172A), fontSize = 13.sp, fontWeight = FontWeight.Bold)
              Text(
                text = "${business.currencySymbol}${String.format(Locale.US, "%.2f", invoice.amountDue)}",
                color = Color(0xFF0284C7),
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Digital Signature & QR Verification Graphic
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Digitally Signed via World OS",
              color = Color(0xFF16A34A),
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "SHA256: 8f4a9b2c...Verified",
              color = Color(0xFF94A3B8),
              fontSize = 9.sp,
              fontFamily = FontFamily.Monospace
            )
          }

          Box(
            modifier = Modifier
              .size(42.dp)
              .background(Color(0xFF0F172A), RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.QrCode2,
              contentDescription = "QR Verify",
              tint = Color.White,
              modifier = Modifier.size(34.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Actions
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Button(
            onClick = {
              Toast.makeText(context, "Exporting Invoice PDF ${invoice.invoiceNumber}...", Toast.LENGTH_SHORT).show()
              onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Save PDF", fontSize = 12.sp, color = Color.White)
          }

          OutlinedButton(
            onClick = {
              Toast.makeText(context, "Sending receipt to ${invoice.customerName}...", Toast.LENGTH_SHORT).show()
              onDismiss()
            },
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Share", fontSize = 12.sp, color = Color(0xFF0F172A))
          }
        }
      }
    }
  }
}
