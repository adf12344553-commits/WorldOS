package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.AiCertaintyLevel
import com.example.data.ai.AiSafetyEngine
import com.example.data.ai.AiToolType
import com.example.data.document.DocumentEngine
import com.example.data.model.*
import com.example.data.remote.cloudinary.CloudinaryMediaService
import com.example.data.repository.WorldOsRepository
import com.example.data.security.AppPermission
import com.example.data.security.RbacSecurityEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WorldOsProductionAuditTest {

  private lateinit var context: Context
  private lateinit var repository: WorldOsRepository

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    repository = WorldOsRepository(context)
  }

  @Test
  fun `test tenant isolation prevents unauthorized cross-tenant operations`() {
    val user = UserSession(
      userId = "u1",
      email = "manager@epicure.com",
      name = "Sarah",
      role = UserRole.MANAGER,
      organizationId = "org_apex",
      activeBusinessId = "biz_epicure",
      activeBranchId = "br_flagship"
    )

    // Valid access to same business
    val validCheck = RbacSecurityEngine.validateTenantAccess(user, "biz_epicure", "br_flagship")
    assertTrue("Should allow access to active business", validCheck.isSuccess)

    // Cross-tenant access blocked
    val invalidCheck = RbacSecurityEngine.validateTenantAccess(user, "biz_lumina", "br_resort_main")
    assertTrue("Should reject cross-tenant business access", invalidCheck.isFailure)
  }

  @Test
  fun `test granular RBAC permissions across distinct employee roles`() {
    val cashier = UserSession(
      userId = "c1",
      name = "Cashier John",
      email = "john@pos.com",
      role = UserRole.CASHIER,
      organizationId = "org_apex",
      activeBusinessId = "biz_epicure",
      activeBranchId = "br_flagship"
    )

    val doctor = UserSession(
      userId = "d1",
      name = "Dr. Hayes",
      email = "dr.hayes@aura.com",
      role = UserRole.DOCTOR,
      organizationId = "org_apex",
      activeBusinessId = "biz_aura",
      activeBranchId = "br_aura_main"
    )

    val owner = UserSession(
      userId = "o1",
      name = "Alex Vance",
      email = "alex@apex.com",
      role = UserRole.OWNER,
      organizationId = "org_apex",
      activeBusinessId = "biz_epicure",
      activeBranchId = "br_flagship"
    )

    // Cashier tests
    assertTrue("Cashier should have POS_CHECKOUT", RbacSecurityEngine.hasPermission(cashier, AppPermission.POS_CHECKOUT))
    assertFalse("Cashier must NOT have HEALTHCARE_RECORDS_READ", RbacSecurityEngine.hasPermission(cashier, AppPermission.HEALTHCARE_RECORDS_READ))
    assertFalse("Cashier must NOT have FINANCE_APPROVE", RbacSecurityEngine.hasPermission(cashier, AppPermission.FINANCE_APPROVE))

    // Doctor tests
    assertTrue("Doctor should have HEALTHCARE_RECORDS_READ", RbacSecurityEngine.hasPermission(doctor, AppPermission.HEALTHCARE_RECORDS_READ))
    assertTrue("Doctor should have HEALTHCARE_RECORDS_WRITE", RbacSecurityEngine.hasPermission(doctor, AppPermission.HEALTHCARE_RECORDS_WRITE))
    assertFalse("Doctor must NOT have POS_CHECKOUT", RbacSecurityEngine.hasPermission(doctor, AppPermission.POS_CHECKOUT))

    // Owner tests
    assertTrue("Owner should have full access", RbacSecurityEngine.hasPermission(owner, AppPermission.VIEW_DASHBOARD))
    assertTrue("Owner should have full access", RbacSecurityEngine.hasPermission(owner, AppPermission.MANAGE_SETTINGS))
    assertTrue("Owner should have full access", RbacSecurityEngine.hasPermission(owner, AppPermission.FINANCE_APPROVE))
  }

  @Test
  fun `test POS sale transaction integrity, tax calculation, stock reduction and invoice creation`() {
    val initialProduct = repository.products.value.first()
    val initialStock = initialProduct.stockQuantity

    // Add to cart
    repository.addToCart(initialProduct, 2)
    assertEquals(1, repository.cartItems.value.size)
    assertEquals(2, repository.cartItems.value.first().quantity)

    // Complete POS checkout
    val completedOrder = repository.completeSale("Lord Sterling", PaymentMethod.CARD, "Table T-01")

    assertNotNull(completedOrder)
    assertEquals("Lord Sterling", completedOrder.customerName)
    assertTrue(completedOrder.total > 0)
    assertEquals(0, repository.cartItems.value.size)

    // Verify stock reduction
    val updatedProduct = repository.products.value.first { it.id == initialProduct.id }
    assertEquals(initialStock - 2, updatedProduct.stockQuantity)

    // Verify invoice created
    val invoice = repository.invoices.value.first { it.orderId == completedOrder.id }
    assertNotNull(invoice)
    assertEquals(completedOrder.total, invoice.amountDue, 0.01)
    assertTrue(invoice.isPaid)
  }

  @Test
  fun `test AI Safety Engine tool classification and write confirmation layer`() {
    val readTool = AiSafetyEngine.registeredTools.first { it.toolType == AiToolType.READ }
    assertFalse(readTool.requiresConfirmation)

    val writeTool = AiSafetyEngine.registeredTools.first { it.toolType == AiToolType.WRITE_SAFE || it.toolType == AiToolType.WRITE_CRITICAL }
    assertTrue(writeTool.requiresConfirmation)

    val user = repository.currentUser.value
    val preview = AiSafetyEngine.previewWriteTool(user, "trigger_po_draft", mapOf("sku" to "SKU-WAG-01", "quantity" to 20))
    assertTrue(preview.isSuccess)
    assertTrue(preview.getOrThrow().requiresUserApproval)
    assertEquals(AiCertaintyLevel.PREDICTIVE_RECOMMENDATION, preview.getOrThrow().certainty)
  }

  @Test
  fun `test Cloudinary file validation safeguards against oversized or invalid files`() = runBlocking {
    val service = CloudinaryMediaService()

    // Test oversized bytes (> 10MB)
    val oversizedBytes = ByteArray(11 * 1024 * 1024)
    val resultOversized = service.uploadImageBytes(oversizedBytes, "huge.jpg")
    assertTrue(resultOversized.isFailure)

    // Test invalid extension
    val invalidExtBytes = ByteArray(1024)
    val resultInvalidExt = service.uploadImageBytes(invalidExtBytes, "malicious_script.exe")
    assertTrue(resultInvalidExt.isFailure)
  }

  @Test
  fun `test DocumentEngine generates compliant invoices and receipts`() {
    val product = repository.products.value.first()
    val cartItem = CartItem(product = product, quantity = 2, selectedModifiers = listOf("Extra Truffle"))
    val subtotal = product.price * 2
    val tax = subtotal * 0.08875
    val total = subtotal + tax

    val order = Order(
      id = "ord_doc_test",
      orderNumber = "ORD-9999",
      businessId = "biz_epicure",
      branchId = "br_flagship",
      customerName = "Evelyn Reed",
      items = listOf(cartItem),
      subtotal = subtotal,
      tax = tax,
      total = total,
      paymentMethod = PaymentMethod.CARD,
      status = OrderStatus.COMPLETED,
      createdAt = System.currentTimeMillis()
    )

    val invoice = Invoice(
      id = "inv_doc_test",
      invoiceNumber = "INV-9999",
      businessId = "biz_epicure",
      orderId = order.id,
      customerName = order.customerName,
      amountDue = total,
      taxAmount = tax,
      isPaid = true
    )

    val doc = DocumentEngine.generateInvoiceDocument(order, invoice, repository.activeBusiness.value)
    assertEquals("TAX INVOICE", doc.documentType)
    assertEquals("INV-9999", doc.documentNumber)
    assertEquals(1, doc.lineItems.size)
    assertTrue(doc.verificationQrData.contains("ORD-9999") || doc.verificationQrData.contains("INV-9999"))
  }

  @Test
  fun `test Communication OS wa me deep link generation and template variable interpolation`() {
    val phone = "+1 (212) 555-0911"
    val template = "Hello {{customerName}}, your order {{orderNumber}} at {{businessName}} is ready."
    val rendered = com.example.data.communication.CommunicationEngine.renderTemplate(
      template,
      mapOf(
        "customerName" to "Lord Sterling",
        "orderNumber" to "ORD-101",
        "businessName" to "Epicure Grand Lounge"
      )
    )

    assertEquals("Hello Lord Sterling, your order ORD-101 at Epicure Grand Lounge is ready.", rendered)

    val waUrl = com.example.data.communication.CommunicationEngine.buildWhatsAppUrl(phone, rendered)
    assertTrue("Should contain clean phone number without formatting", waUrl.contains("12125550911"))
    assertTrue("Should contain wa.me domain", waUrl.startsWith("https://wa.me/"))
  }

  @Test
  fun `test Communication OS timeline event logging and truthful status`() {
    val initialSize = repository.communicationTimeline.value.size

    repository.logCommunicationEvent(
      entityType = "Customer",
      entityId = "c1",
      recipientName = "Lord Sterling",
      recipientPhone = "+12125550911",
      channel = CommunicationChannel.PHONE_CALL,
      summary = "Native dialer opened for reservation confirmation",
      status = CommunicationStatus.INITIATED
    )

    assertEquals(initialSize + 1, repository.communicationTimeline.value.size)
    val latest = repository.communicationTimeline.value.first()
    assertEquals(CommunicationStatus.INITIATED, latest.status)
    assertEquals("Lord Sterling", latest.recipientName)
    assertEquals(CommunicationChannel.PHONE_CALL, latest.channel)
  }

  @Test
  fun `test follow-up task creation and completion lifecycle`() {
    val initialTasks = repository.followUpTasks.value.size

    repository.scheduleFollowUpTask(
      entityType = "Customer",
      entityId = "c1",
      contactName = "Lord Sterling",
      contactPhone = "+12125550911",
      title = "Call Lord Sterling for VIP wine selection",
      channel = CommunicationChannel.PHONE_CALL,
      scheduledTimestamp = System.currentTimeMillis() + 86400000L
    )

    assertEquals(initialTasks + 1, repository.followUpTasks.value.size)
    val createdTask = repository.followUpTasks.value.first()
    assertFalse(createdTask.isCompleted)

    repository.completeFollowUpTask(createdTask.id)
    val updatedTask = repository.followUpTasks.value.first { it.id == createdTask.id }
    assertTrue(updatedTask.isCompleted)
  }
}
