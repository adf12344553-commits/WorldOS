package com.example.data.document

import com.example.data.model.Business
import com.example.data.model.CartItem
import com.example.data.model.Invoice
import com.example.data.model.Order
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DocumentLineItem(
  val description: String,
  val quantity: Int,
  val unitPrice: Double,
  val total: Double
)

data class GeneratedDocument(
  val documentId: String,
  val documentNumber: String,
  val documentType: String, // "TAX INVOICE", "POS RECEIPT", "PURCHASE ORDER", "GUEST FOLIO", "CLINICAL SUMMARY"
  val businessName: String,
  val businessAddress: String,
  val businessTaxId: String,
  val customerName: String,
  val customerContact: String,
  val issueDateFormatted: String,
  val dueDateFormatted: String,
  val lineItems: List<DocumentLineItem>,
  val subtotal: Double,
  val taxAmount: Double,
  val discountAmount: Double,
  val grandTotal: Double,
  val currencySymbol: String,
  val paymentStatus: String,
  val notes: String = "Thank you for your business. Generated securely by World OS Document Engine.",
  val verificationQrData: String
)

object DocumentEngine {

  private val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US)
  private val shortDateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)

  /**
   * Generates a standardized, professional invoice document from an order.
   */
  fun generateInvoiceDocument(
    order: Order,
    invoice: Invoice,
    business: Business
  ): GeneratedDocument {
    val lineItems = order.items.map { cartItem ->
      DocumentLineItem(
        description = cartItem.product.name + if (cartItem.selectedModifiers.isNotEmpty()) " (${cartItem.selectedModifiers.joinToString(", ")})" else "",
        quantity = cartItem.quantity,
        unitPrice = cartItem.product.price,
        total = cartItem.subtotal
      )
    }

    val issueDate = dateFormat.format(Date(invoice.createdAt))
    val dueDate = shortDateFormat.format(Date(invoice.dueDate))

    return GeneratedDocument(
      documentId = invoice.id,
      documentNumber = invoice.invoiceNumber,
      documentType = "TAX INVOICE",
      businessName = business.name,
      businessAddress = business.address,
      businessTaxId = "TAX-REG-${business.id.uppercase().take(8)}",
      customerName = invoice.customerName,
      customerContact = invoice.customerEmail.ifBlank { order.customerPhone.ifBlank { "N/A" } },
      issueDateFormatted = issueDate,
      dueDateFormatted = dueDate,
      lineItems = lineItems,
      subtotal = order.subtotal,
      taxAmount = order.tax,
      discountAmount = order.discount,
      grandTotal = order.total,
      currencySymbol = business.currencySymbol,
      paymentStatus = if (invoice.isPaid) "PAID IN FULL" else "PENDING PAYMENT",
      verificationQrData = "WORLDOS-VERIFY:${invoice.invoiceNumber}:${business.id}:${order.total}"
    )
  }

  /**
   * Generates a thermal-style POS receipt document.
   */
  fun generateReceiptDocument(
    order: Order,
    business: Business
  ): GeneratedDocument {
    val lineItems = order.items.map {
      DocumentLineItem(
        description = it.product.name,
        quantity = it.quantity,
        unitPrice = it.product.price,
        total = it.subtotal
      )
    }

    return GeneratedDocument(
      documentId = "rcpt_${order.id}",
      documentNumber = "RCPT-${order.orderNumber}",
      documentType = "SALES RECEIPT",
      businessName = business.name,
      businessAddress = business.address,
      businessTaxId = "TAX-REG-${business.id.uppercase().take(8)}",
      customerName = order.customerName,
      customerContact = order.customerPhone.ifBlank { "Walk-in" },
      issueDateFormatted = dateFormat.format(Date(order.createdAt)),
      dueDateFormatted = "N/A",
      lineItems = lineItems,
      subtotal = order.subtotal,
      taxAmount = order.tax,
      discountAmount = order.discount,
      grandTotal = order.total,
      currencySymbol = business.currencySymbol,
      paymentStatus = "PAID (${order.paymentMethod.label})",
      notes = "Point of Sale Transaction Completed at Branch. Keep for your records.",
      verificationQrData = "WORLDOS-RECEIPT:${order.orderNumber}:${order.total}"
    )
  }
}
