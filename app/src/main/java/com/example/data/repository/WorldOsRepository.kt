package com.example.data.repository

import android.content.Context
import com.example.data.ai.AiExecutionResult
import com.example.data.ai.AiSafetyEngine
import com.example.data.communication.CommunicationEngine
import com.example.data.config.AppConfig
import com.example.data.document.DocumentEngine
import com.example.data.document.GeneratedDocument
import com.example.data.local.AppDatabase
import com.example.data.local.entity.LocalAuditLogEntity
import com.example.data.local.entity.LocalBusinessEntity
import com.example.data.local.entity.LocalInvoiceEntity
import com.example.data.local.entity.LocalNotificationEntity
import com.example.data.local.entity.LocalOrderEntity
import com.example.data.local.entity.LocalProductEntity
import com.example.data.model.*
import com.example.data.remote.appwrite.AppwriteClient
import com.example.data.remote.cloudinary.CloudinaryMediaAsset
import com.example.data.remote.cloudinary.CloudinaryMediaService
import com.example.data.remote.cloudinary.CloudinaryUploadResult
import com.example.data.security.AppPermission
import com.example.data.security.RbacSecurityEngine
import com.example.data.sync.SyncHealthStatus
import com.example.data.sync.SyncQueueManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class WorldOsRepository(context: Context) {
  private val database = AppDatabase.getDatabase(context)
  private val dao = database.worldOsDao()
  val appwriteClient = AppwriteClient()
  val cloudinaryService = CloudinaryMediaService()

  private val repositoryScope = CoroutineScope(Dispatchers.IO)
  val syncQueueManager = SyncQueueManager(dao, appwriteClient, repositoryScope)
  val syncStatus: StateFlow<SyncHealthStatus> = syncQueueManager.syncStatus

  // Multi-Tenant Business & Branch State
  private val _businesses = MutableStateFlow<List<Business>>(emptyList())
  val businesses: StateFlow<List<Business>> = _businesses.asStateFlow()

  private val _activeBusiness = MutableStateFlow<Business>(
    Business(
      id = "biz_epicure",
      organizationId = "org_apex",
      name = "Epicure Grand Lounge & Bistro",
      industry = IndustryType.RESTAURANT,
      currency = "USD",
      currencySymbol = "$",
      taxPercentage = 8.875,
      logoUrl = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=500&q=80",
      address = "450 5th Avenue, Suite 1800, New York, NY",
      phone = "+1 (212) 555-0199",
      email = "manager@epicurelounge.com"
    )
  )
  val activeBusiness: StateFlow<Business> = _activeBusiness.asStateFlow()

  private val _branches = MutableStateFlow<List<Branch>>(emptyList())
  val branches: StateFlow<List<Branch>> = _branches.asStateFlow()

  private val _activeBranch = MutableStateFlow<Branch>(
    Branch("br_flagship", "biz_epicure", "Flagship Manhattan", "Midtown East", true)
  )
  val activeBranch: StateFlow<Branch> = _activeBranch.asStateFlow()

  // User Session & RBAC
  private val _currentUser = MutableStateFlow(
    UserSession(
      userId = "usr_executive_01",
      email = "alex.vance@worldos.enterprise",
      name = "Alex Vance, VP Operations",
      role = UserRole.OWNER,
      organizationId = "org_apex",
      activeBusinessId = "biz_epicure",
      activeBranchId = "br_flagship",
      avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=300&q=80"
    )
  )
  val currentUser: StateFlow<UserSession> = _currentUser.asStateFlow()

  // Commerce & Products
  private val _products = MutableStateFlow<List<Product>>(emptyList())
  val products: StateFlow<List<Product>> = _products.asStateFlow()

  private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
  val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

  private val _orders = MutableStateFlow<List<Order>>(emptyList())
  val orders: StateFlow<List<Order>> = _orders.asStateFlow()

  private val _invoices = MutableStateFlow<List<Invoice>>(emptyList())
  val invoices: StateFlow<List<Invoice>> = _invoices.asStateFlow()

  // Industry-Specific States
  // Restaurant / Cafe
  private val _diningTables = MutableStateFlow<List<DiningTable>>(emptyList())
  val diningTables: StateFlow<List<DiningTable>> = _diningTables.asStateFlow()

  private val _kitchenTickets = MutableStateFlow<List<KitchenTicket>>(emptyList())
  val kitchenTickets: StateFlow<List<KitchenTicket>> = _kitchenTickets.asStateFlow()

  // Hotel / Resort
  private val _hotelRooms = MutableStateFlow<List<HotelRoom>>(emptyList())
  val hotelRooms: StateFlow<List<HotelRoom>> = _hotelRooms.asStateFlow()

  // Healthcare / Clinic
  private val _patients = MutableStateFlow<List<PatientRecord>>(emptyList())
  val patients: StateFlow<List<PatientRecord>> = _patients.asStateFlow()

  // Salon / Spa
  private val _salonBookings = MutableStateFlow<List<SalonBooking>>(emptyList())
  val salonBookings: StateFlow<List<SalonBooking>> = _salonBookings.asStateFlow()

  // Enterprise / Business CRM
  private val _crmDeals = MutableStateFlow<List<CrmDeal>>(emptyList())
  val crmDeals: StateFlow<List<CrmDeal>> = _crmDeals.asStateFlow()

  // Inventory & Stock
  private val _inventoryItems = MutableStateFlow<List<InventoryStockItem>>(emptyList())
  val inventoryItems: StateFlow<List<InventoryStockItem>> = _inventoryItems.asStateFlow()

  private val _stockMovements = MutableStateFlow<List<StockMovement>>(emptyList())
  val stockMovements: StateFlow<List<StockMovement>> = _stockMovements.asStateFlow()

  // Staff & Customers
  private val _staffList = MutableStateFlow<List<StaffMember>>(emptyList())
  val staffList: StateFlow<List<StaffMember>> = _staffList.asStateFlow()

  private val _customers = MutableStateFlow<List<Customer>>(emptyList())
  val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

  // AI Insights
  private val _aiInsights = MutableStateFlow<List<AiInsight>>(emptyList())
  val aiInsights: StateFlow<List<AiInsight>> = _aiInsights.asStateFlow()

  // Automations
  private val _automationRules = MutableStateFlow<List<AutomationRule>>(emptyList())
  val automationRules: StateFlow<List<AutomationRule>> = _automationRules.asStateFlow()

  // Notifications
  private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
  val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

  // Communication OS Unified State Flows
  private val _whatsappIntegrationMode = MutableStateFlow<WhatsAppIntegrationMode>(WhatsAppIntegrationMode.WEB_DEEP_LINK)
  val whatsappIntegrationMode: StateFlow<WhatsAppIntegrationMode> = _whatsappIntegrationMode.asStateFlow()

  private val _communicationTimeline = MutableStateFlow<List<CommunicationTimelineEntry>>(emptyList())
  val communicationTimeline: StateFlow<List<CommunicationTimelineEntry>> = _communicationTimeline.asStateFlow()

  private val _followUpTasks = MutableStateFlow<List<FollowUpTask>>(emptyList())
  val followUpTasks: StateFlow<List<FollowUpTask>> = _followUpTasks.asStateFlow()

  private val _messageTemplates = MutableStateFlow<List<WhatsAppMessageTemplate>>(CommunicationEngine.defaultTemplates)
  val messageTemplates: StateFlow<List<WhatsAppMessageTemplate>> = _messageTemplates.asStateFlow()

  private val _contacts = MutableStateFlow<List<ContactProfile>>(emptyList())
  val contacts: StateFlow<List<ContactProfile>> = _contacts.asStateFlow()

  // Audit Logs
  private val _auditLogs = MutableStateFlow<List<AuditLogEntry>>(emptyList())
  val auditLogs: StateFlow<List<AuditLogEntry>> = _auditLogs.asStateFlow()

  // Cloudinary Media Gallery
  private val _mediaGallery = MutableStateFlow<List<CloudinaryMediaAsset>>(emptyList())
  val mediaGallery: StateFlow<List<CloudinaryMediaAsset>> = _mediaGallery.asStateFlow()

  // Appwrite Connection Status
  private val _appwriteOnline = MutableStateFlow<Boolean?>(null)
  val appwriteOnline: StateFlow<Boolean?> = _appwriteOnline.asStateFlow()

  init {
    seedInitialData()
    checkAppwriteConnectivity()
  }

  fun checkAppwriteConnectivity() {
    repositoryScope.launch {
      val result = appwriteClient.checkHealth()
      _appwriteOnline.value = result.isSuccess
    }
  }

  fun switchBusiness(businessId: String) {
    val found = _businesses.value.find { it.id == businessId } ?: return
    _activeBusiness.value = found
    val bizBranches = _branches.value.filter { it.businessId == businessId }
    if (bizBranches.isNotEmpty()) {
      _activeBranch.value = bizBranches.first()
    }
    _cartItems.value = emptyList()
    logAudit("SWITCH_BUSINESS", "Business", businessId, "Switched active business context to ${found.name}")
    generateAiInsightsForBusiness(found)
  }

  fun switchBranch(branchId: String) {
    val found = _branches.value.find { it.id == branchId } ?: return
    _activeBranch.value = found
    logAudit("SWITCH_BRANCH", "Branch", branchId, "Switched active branch to ${found.name}")
  }

  fun switchUserRole(role: UserRole) {
    _currentUser.value = _currentUser.value.copy(role = role)
    logAudit("CHANGE_ROLE", "User", _currentUser.value.userId, "Switched role view to ${role.title}")
  }

  // Cart & POS Actions
  fun addToCart(product: Product, quantity: Int = 1, modifiers: List<String> = emptyList()) {
    val current = _cartItems.value.toMutableList()
    val existingIndex = current.indexOfFirst { it.product.id == product.id && it.selectedModifiers == modifiers }
    if (existingIndex >= 0) {
      val item = current[existingIndex]
      current[existingIndex] = item.copy(quantity = item.quantity + quantity)
    } else {
      current.add(CartItem(product, quantity, modifiers))
    }
    _cartItems.value = current
  }

  fun updateCartItemQuantity(index: Int, newQuantity: Int) {
    if (index !in _cartItems.value.indices) return
    val current = _cartItems.value.toMutableList()
    if (newQuantity <= 0) {
      current.removeAt(index)
    } else {
      current[index] = current[index].copy(quantity = newQuantity)
    }
    _cartItems.value = current
  }

  fun clearCart() {
    _cartItems.value = emptyList()
  }

  fun completeSale(
    customerName: String,
    paymentMethod: PaymentMethod,
    tableOrRoom: String = ""
  ): Order {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.POS_CHECKOUT, "complete POS checkout")
    if (permCheck.isFailure) {
      logAudit("SECURITY_DENIED", "Order", "AUTH_FAIL", "Access denied completing sale for role ${_currentUser.value.role.title}")
      throw permCheck.exceptionOrNull() ?: SecurityException("Access Denied")
    }

    val business = _activeBusiness.value
    val items = _cartItems.value
    val subtotal = items.sumOf { it.subtotal }
    val tax = subtotal * (business.taxPercentage / 100.0)
    val total = subtotal + tax

    val orderNum = "ORD-" + (1000 + _orders.value.size + 1)
    val orderId = "ord_${UUID.randomUUID().toString().take(8)}"

    val newOrder = Order(
      id = orderId,
      orderNumber = orderNum,
      businessId = business.id,
      branchId = _activeBranch.value.id,
      customerName = customerName.ifBlank { "Walk-in Guest" },
      items = items,
      subtotal = subtotal,
      tax = tax,
      total = total,
      paymentMethod = paymentMethod,
      status = OrderStatus.COMPLETED,
      tableOrRoomNumber = tableOrRoom,
      createdAt = System.currentTimeMillis()
    )

    _orders.value = listOf(newOrder) + _orders.value

    // Auto generate invoice
    val invoice = Invoice(
      id = "inv_${UUID.randomUUID().toString().take(8)}",
      invoiceNumber = "INV-" + (5000 + _invoices.value.size + 1),
      businessId = business.id,
      orderId = orderId,
      customerName = newOrder.customerName,
      amountDue = total,
      taxAmount = tax,
      isPaid = true,
      paymentDate = System.currentTimeMillis(),
      itemsSummary = items.joinToString(", ") { "${it.quantity}x ${it.product.name}" }
    )
    _invoices.value = listOf(invoice) + _invoices.value

    // Record stock reduction
    items.forEach { cartItem ->
      adjustProductStock(cartItem.product.id, -cartItem.quantity, "POS Sale $orderNum")
    }

    // Push notification
    addNotification(
      title = "New Transaction ${newOrder.orderNumber}",
      message = "Completed ${business.currencySymbol}${String.format(Locale.US, "%.2f", total)} via ${paymentMethod.label}",
      type = "ORDER"
    )

    logAudit("CREATE_ORDER", "Order", orderId, "Completed sale for $orderNum total: $total")
    clearCart()

    // Enqueue order & invoice into SyncQueueManager for offline resilience and Appwrite sync
    val orderPayload = JSONObject().apply {
      put("orderNumber", newOrder.orderNumber)
      put("businessId", newOrder.businessId)
      put("branchId", newOrder.branchId)
      put("total", newOrder.total)
      put("customerName", newOrder.customerName)
      put("paymentMethod", paymentMethod.name)
      put("createdAt", newOrder.createdAt)
    }
    syncQueueManager.enqueueOperation(
      entityType = "order",
      entityId = newOrder.id,
      operation = "CREATE",
      payload = orderPayload,
      idempotencyKey = "pos_sale_${newOrder.id}"
    )

    val invoicePayload = JSONObject().apply {
      put("invoiceNumber", invoice.invoiceNumber)
      put("businessId", invoice.businessId)
      put("orderId", invoice.orderId)
      put("amountDue", invoice.amountDue)
      put("isPaid", invoice.isPaid)
    }
    syncQueueManager.enqueueOperation(
      entityType = "invoice",
      entityId = invoice.id,
      operation = "CREATE",
      payload = invoicePayload,
      idempotencyKey = "inv_${invoice.id}"
    )

    return newOrder
  }

  fun addProduct(
    name: String,
    category: String,
    price: Double,
    stock: Int,
    imageUrl: String,
    sku: String = "SKU-${(100..999).random()}",
    description: String = ""
  ) {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.PRODUCTS_CREATE, "add product to catalog")
    if (permCheck.isFailure) {
      logAudit("SECURITY_DENIED", "Product", "AUTH_FAIL", "Unauthorized attempt to create product '$name'")
      return
    }

    val business = _activeBusiness.value
    val newProduct = Product(
      id = "prod_${UUID.randomUUID().toString().take(8)}",
      businessId = business.id,
      branchId = _activeBranch.value.id,
      name = name,
      category = category,
      sku = sku,
      price = price,
      stockQuantity = stock,
      imageUrl = imageUrl.ifBlank { "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&q=80" },
      description = description
    )
    _products.value = listOf(newProduct) + _products.value

    // Also add to inventory
    val invItem = InventoryStockItem(
      id = "inv_${newProduct.id}",
      productId = newProduct.id,
      productName = newProduct.name,
      sku = newProduct.sku,
      batchNumber = "B-${(10..99).random()}",
      currentQuantity = stock,
      minThreshold = 10,
      unitCost = price * 0.6
    )
    _inventoryItems.value = listOf(invItem) + _inventoryItems.value

    logAudit("CREATE_PRODUCT", "Product", newProduct.id, "Added new product ${newProduct.name}")

    val productPayload = JSONObject().apply {
      put("name", newProduct.name)
      put("businessId", newProduct.businessId)
      put("branchId", newProduct.branchId)
      put("category", newProduct.category)
      put("price", newProduct.price)
      put("stockQuantity", newProduct.stockQuantity)
      put("sku", newProduct.sku)
    }
    syncQueueManager.enqueueOperation(
      entityType = "product",
      entityId = newProduct.id,
      operation = "CREATE",
      payload = productPayload
    )
  }

  fun adjustProductStock(productId: String, amountDelta: Int, reason: String) {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.INVENTORY_ADJUST, "adjust product stock")
    if (permCheck.isFailure) {
      logAudit("SECURITY_DENIED", "Inventory", productId, "Unauthorized stock adjustment attempt")
      return
    }

    _products.value = _products.value.map { p ->
      if (p.id == productId) {
        p.copy(stockQuantity = (p.stockQuantity + amountDelta).coerceAtLeast(0))
      } else p
    }
    _inventoryItems.value = _inventoryItems.value.map { item ->
      if (item.productId == productId) {
        item.copy(currentQuantity = (item.currentQuantity + amountDelta).coerceAtLeast(0))
      } else item
    }
    val target = _products.value.find { it.id == productId }
    if (target != null) {
      _stockMovements.value = listOf(
        StockMovement(
          id = UUID.randomUUID().toString().take(8),
          productName = target.name,
          changeAmount = amountDelta,
          reason = reason
        )
      ) + _stockMovements.value
    }
  }

  // Document & Invoice OS Generation
  fun getInvoiceDocument(orderId: String): GeneratedDocument? {
    val order = _orders.value.find { it.id == orderId } ?: return null
    val invoice = _invoices.value.find { it.orderId == orderId } ?: Invoice(
      id = "inv_${order.id}",
      invoiceNumber = "INV-${order.orderNumber}",
      businessId = order.businessId,
      orderId = order.id,
      customerName = order.customerName,
      amountDue = order.total,
      taxAmount = order.tax,
      isPaid = true
    )
    return DocumentEngine.generateInvoiceDocument(order, invoice, _activeBusiness.value)
  }

  fun getReceiptDocument(orderId: String): GeneratedDocument? {
    val order = _orders.value.find { it.id == orderId } ?: return null
    return DocumentEngine.generateReceiptDocument(order, _activeBusiness.value)
  }

  // AI Safety Tool Invocation
  fun executeAiSafetyTool(toolId: String, params: Map<String, Any> = emptyMap()): Result<AiExecutionResult> {
    return AiSafetyEngine.previewWriteTool(_currentUser.value, toolId, params)
  }

  // Cloudinary Upload & Media Addition
  suspend fun uploadMediaToCloudinary(
    imageBytes: ByteArray,
    title: String,
    category: String
  ): Result<CloudinaryUploadResult> {
    val uploadResult = cloudinaryService.uploadImageBytes(imageBytes, folder = "world_os_$category")
    if (uploadResult.isSuccess) {
      val res = uploadResult.getOrThrow()
      val asset = CloudinaryMediaAsset(
        publicId = res.publicId,
        title = title,
        category = category,
        secureUrl = res.secureUrl,
        sizeFormatted = "${res.bytes / 1024} KB",
        dimensions = "${res.width}x${res.height}",
        format = res.format
      )
      _mediaGallery.value = listOf(asset) + _mediaGallery.value
      logAudit("CLOUDINARY_UPLOAD", "Media", res.publicId, "Uploaded media $title to Cloudinary")
    }
    return uploadResult
  }

  fun addMediaAsset(title: String, category: String, url: String) {
    val asset = CloudinaryMediaAsset(
      publicId = "asset_${System.currentTimeMillis()}",
      title = title,
      category = category,
      secureUrl = url,
      sizeFormatted = "480 KB",
      dimensions = "1200x800",
      format = "jpg"
    )
    _mediaGallery.value = listOf(asset) + _mediaGallery.value
    logAudit("MEDIA_LINKED", "Media", asset.publicId, "Registered media $title")
  }

  // Industry OS Helpers
  fun updateTableStatus(tableId: String, status: TableStatus) {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.RESTAURANT_TABLES, "update table occupancy")
    if (permCheck.isFailure) {
      logAudit("SECURITY_DENIED", "RestaurantTable", tableId, "Unauthorized attempt to modify table status")
      return
    }
    _diningTables.value = _diningTables.value.map {
      if (it.id == tableId) it.copy(status = status) else it
    }
    logAudit("UPDATE_TABLE", "RestaurantTable", tableId, "Status updated to ${status.label}")
  }

  fun updateRoomStatus(roomId: String, status: RoomStatus, guestName: String = "") {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.HOTEL_ROOMS, "update hotel room status")
    if (permCheck.isFailure) {
      logAudit("SECURITY_DENIED", "HotelRoom", roomId, "Unauthorized attempt to modify room status")
      return
    }
    _hotelRooms.value = _hotelRooms.value.map {
      if (it.id == roomId) it.copy(status = status, currentGuestName = guestName) else it
    }
    logAudit("UPDATE_ROOM", "HotelRoom", roomId, "Room status updated to ${status.label}")
  }

  fun addPatientRecord(
    name: String,
    age: Int,
    gender: String,
    bloodGroup: String,
    phone: String,
    doctor: String,
    diagnosis: String,
    prescription: String
  ) {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.HEALTHCARE_RECORDS_WRITE, "add clinical patient record")
    if (permCheck.isFailure) {
      logAudit("SECURITY_DENIED", "Patient", "AUTH_FAIL", "Access denied adding healthcare record for ${_currentUser.value.role.title}")
      return
    }
    val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())
    val record = PatientRecord(
      id = "pat_${UUID.randomUUID().toString().take(8)}",
      name = name,
      age = age,
      gender = gender,
      bloodGroup = bloodGroup,
      contactPhone = phone,
      doctorAssigned = doctor,
      lastVisitDate = dateStr,
      diagnosis = diagnosis,
      prescriptionSummary = prescription
    )
    _patients.value = listOf(record) + _patients.value
    logAudit("CREATE_PATIENT", "Patient", record.id, "Registered patient ${record.name}")
    addNotification("New Patient Admitted", "Dr. $doctor assigned to ${record.name}", "HEALTHCARE")
  }

  fun addSalonBooking(
    clientName: String,
    service: String,
    stylist: String,
    chair: String,
    time: String,
    price: Double
  ) {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.SALON_BOOKINGS, "add salon booking")
    if (permCheck.isFailure) {
      logAudit("SECURITY_DENIED", "SalonBooking", "AUTH_FAIL", "Unauthorized attempt to schedule salon appointment")
      return
    }
    val booking = SalonBooking(
      id = "sb_${UUID.randomUUID().toString().take(8)}",
      clientName = clientName,
      serviceName = service,
      stylistName = stylist,
      chairNumber = chair,
      scheduledTime = time,
      price = price
    )
    _salonBookings.value = listOf(booking) + _salonBookings.value
    logAudit("SALON_BOOKING", "Booking", booking.id, "Scheduled $service for $clientName")
  }

  fun addCrmDeal(
    company: String,
    contact: String,
    value: Double,
    stage: String
  ) {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.CRM_DEALS, "create CRM deal")
    if (permCheck.isFailure) {
      logAudit("SECURITY_DENIED", "CrmDeal", "AUTH_FAIL", "Unauthorized attempt to add CRM pipeline deal")
      return
    }
    val deal = CrmDeal(
      id = "deal_${UUID.randomUUID().toString().take(8)}",
      companyName = company,
      contactPerson = contact,
      dealValue = value,
      stage = stage
    )
    _crmDeals.value = listOf(deal) + _crmDeals.value
    logAudit("CREATE_DEAL", "CRM", deal.id, "Added $stage deal with $company for $$value")
  }

  fun toggleAutomationRule(ruleId: String) {
    _automationRules.value = _automationRules.value.map {
      if (it.id == ruleId) it.copy(isEnabled = !it.isEnabled) else it
    }
  }

  fun addNotification(title: String, message: String, type: String) {
    val notif = NotificationItem(
      id = "notif_${UUID.randomUUID().toString().take(8)}",
      title = title,
      message = message,
      type = type
    )
    _notifications.value = listOf(notif) + _notifications.value
  }

  fun markAllNotificationsRead() {
    _notifications.value = _notifications.value.map { it.copy(isRead = true) }
  }

  fun logAudit(action: String, entityType: String, entityId: String, details: String) {
    val entry = AuditLogEntry(
      id = "aud_${UUID.randomUUID().toString().take(8)}",
      action = action,
      entityType = entityType,
      entityId = entityId,
      performedBy = _currentUser.value.name,
      status = "SUCCESS",
      details = details
    )
    _auditLogs.value = listOf(entry) + _auditLogs.value
  }

  // ==========================================
  // COMMUNICATION OS CORE INTEGRATION METHODS
  // ==========================================

  fun setWhatsAppIntegrationMode(mode: WhatsAppIntegrationMode) {
    _whatsappIntegrationMode.value = mode
    logAudit("COMM_CONFIG", "WhatsApp", mode.name, "Switched WhatsApp mode to ${mode.displayName}")
  }

  fun logCommunicationEvent(
    entityType: String,
    entityId: String,
    recipientName: String,
    recipientPhone: String,
    recipientEmail: String = "",
    channel: CommunicationChannel,
    summary: String,
    detailedMessage: String = "",
    status: CommunicationStatus = CommunicationStatus.INITIATED
  ) {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.COMMUNICATION_SEND, "dispatch communication")
    if (permCheck.isFailure) {
      logAudit("SECURITY_DENIED", "Communication", "AUTH_FAIL", "Unauthorized attempt to initiate communication")
      return
    }

    val entry = CommunicationTimelineEntry(
      businessId = _activeBusiness.value.id,
      branchId = _activeBranch.value.id,
      entityType = entityType,
      entityId = entityId,
      recipientName = recipientName,
      recipientPhone = recipientPhone,
      recipientEmail = recipientEmail,
      channel = channel,
      status = status,
      summary = summary,
      detailedMessage = detailedMessage,
      initiatedByUserId = _currentUser.value.userId,
      initiatedByUserName = _currentUser.value.name
    )

    _communicationTimeline.value = listOf(entry) + _communicationTimeline.value
    logAudit("COMM_INITIATED", channel.name, entry.id, "Initiated ${channel.label} for $recipientName ($entityType)")
    addNotification("Communication Dispatched", "${channel.label} initiated for $recipientName", "COMMUNICATION")
  }

  fun scheduleFollowUpTask(
    entityType: String,
    entityId: String,
    contactName: String,
    contactPhone: String,
    title: String,
    channel: CommunicationChannel,
    scheduledTimestamp: Long,
    templateId: String? = null
  ) {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.COMMUNICATION_CREATE, "schedule follow-up task")
    if (permCheck.isFailure) {
      logAudit("SECURITY_DENIED", "FollowUpTask", "AUTH_FAIL", "Unauthorized attempt to schedule follow-up")
      return
    }

    val task = FollowUpTask(
      businessId = _activeBusiness.value.id,
      title = title,
      entityType = entityType,
      entityId = entityId,
      contactName = contactName,
      contactPhone = contactPhone,
      channel = channel,
      scheduledForTimestamp = scheduledTimestamp,
      templateId = templateId,
      assignedToStaff = _currentUser.value.name
    )

    _followUpTasks.value = listOf(task) + _followUpTasks.value
    logAudit("COMM_TASK_CREATED", "FollowUpTask", task.id, "Scheduled ${channel.label} follow-up for $contactName")
  }

  fun completeFollowUpTask(taskId: String) {
    _followUpTasks.value = _followUpTasks.value.map {
      if (it.id == taskId) it.copy(isCompleted = true) else it
    }
    logAudit("COMM_TASK_COMPLETED", "FollowUpTask", taskId, "Completed follow-up task")
  }

  fun saveMessageTemplate(template: WhatsAppMessageTemplate) {
    val permCheck = RbacSecurityEngine.requirePermission(_currentUser.value, AppPermission.COMMUNICATION_CREATE, "save template")
    if (permCheck.isFailure) return

    val existingIndex = _messageTemplates.value.indexOfFirst { it.id == template.id }
    if (existingIndex >= 0) {
      val mutable = _messageTemplates.value.toMutableList()
      mutable[existingIndex] = template
      _messageTemplates.value = mutable
    } else {
      _messageTemplates.value = listOf(template) + _messageTemplates.value
    }
    logAudit("COMM_TEMPLATE_SAVED", "Template", template.id, "Saved message template: ${template.name}")
  }

  fun deleteMessageTemplate(templateId: String) {
    _messageTemplates.value = _messageTemplates.value.filterNot { it.id == templateId }
    logAudit("COMM_TEMPLATE_DELETED", "Template", templateId, "Removed message template")
  }

  private fun generateAiInsightsForBusiness(biz: Business) {
    val insights = when (biz.industry) {
      IndustryType.RESTAURANT, IndustryType.CAFE -> listOf(
        AiInsight(
          id = "ai_1",
          category = "ANOMALY",
          title = "Surge in Truffle Pasta Orders (+38%)",
          summary = "Dinner rush table turnover is averaging 42 mins. Ingredient restock recommended before weekend peak.",
          whyItMatters = "Chef inventory for black truffle oil will deplete in 18 hours at current velocity.",
          recommendation = "Auto-trigger PO to Apex Supply Partners for 12 units of Truffle Essence.",
          impactScore = "Avoids $1,800 missed gross revenue"
        ),
        AiInsight(
          id = "ai_2",
          category = "REVENUE",
          title = "Dynamic Happy Hour Margin Optimization",
          summary = "Cocktails ordered between 4 PM - 6 PM have 84% margin. Adding paired tapas increases ticket size by 26%.",
          whyItMatters = "Upsell potential identified for Tables 4, 8 and Lounge Booths.",
          recommendation = "Enable POS 'Cocktail + Bruschetta' 1-tap combo modifier on KDS.",
          impactScore = "+$940 Daily Sales"
        )
      )
      IndustryType.HOTEL -> listOf(
        AiInsight(
          id = "ai_h1",
          category = "OCCUPANCY",
          title = "Presidential & Ocean View Occupancy at 94%",
          summary = "Weekend bookings are pacing 18% ahead of seasonal average due to international tech summit.",
          whyItMatters = "Standard suites are lagging at 62% occupancy with 4 days until check-in peak.",
          recommendation = "Broadcast targeted upgrade offer ($120/night) to confirmed Deluxe guests.",
          impactScore = "+$14,200 Incremental Yield"
        )
      )
      IndustryType.HEALTHCARE -> listOf(
        AiInsight(
          id = "ai_m1",
          category = "CLINICAL",
          title = "Cardiology Queue Wait Time Reduction",
          summary = "Average patient consultation is 16.4 mins. Peak backlog occurs at 11:30 AM.",
          whyItMatters = "Optimizing triage vitals intake pre-doctor entry saves 4.2 mins per consultation.",
          recommendation = "Activate Digital Vitals Kiosk flow in HealthcareOS queue.",
          impactScore = "-28% Waiting Room Congestion"
        )
      )
      IndustryType.SALON -> listOf(
        AiInsight(
          id = "ai_s1",
          category = "BOOKING",
          title = "Master Stylist Chair Utilization at 92%",
          summary = "Saturday color treatment appointments fully booked. Thursday slots have 4 open chairs.",
          whyItMatters = "Balancing weekday load increases stylist monthly commission by 19%.",
          recommendation = "Send VIP Loyalty SMS for Thursday 15% Gloss treatment perk.",
          impactScore = "+$2,450 Weekday Revenue"
        )
      )
      IndustryType.RETAIL -> listOf(
        AiInsight(
          id = "ai_r1",
          category = "INVENTORY",
          title = "Low Stock Risk: Ultra HD Smart Monitors",
          summary = "Inventory level is 4 units (Threshold: 10). Average sales rate is 3 units/day.",
          whyItMatters = "Stockout will occur within 36 hours before scheduled supplier delivery.",
          recommendation = "Expedite delivery transfer from Central Warehouse Bay A4.",
          impactScore = "Prevents $3,400 Lost Sales"
        )
      )
      IndustryType.ENTERPRISE -> listOf(
        AiInsight(
          id = "ai_e1",
          category = "PIPELINE",
          title = "3 Enterprise Deals in Final Negotiation",
          summary = "Combined pipeline value is $248,000 with 85% close probability this fiscal quarter.",
          whyItMatters = "Contract redlines from Alpha Corp and Nexus Cloud received today.",
          recommendation = "Schedule automated executive contract sign-off task.",
          impactScore = "+$248,000 ARR Impact"
        )
      )
    }
    _aiInsights.value = insights
  }

  private fun seedInitialData() {
    // Seed Multi-Businesses
    val bizList = listOf(
      Business(
        id = "biz_epicure",
        organizationId = "org_apex",
        name = "Epicure Grand Lounge & Bistro",
        industry = IndustryType.RESTAURANT,
        currency = "USD",
        currencySymbol = "$",
        taxPercentage = 8.875,
        logoUrl = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=500&q=80",
        address = "450 5th Avenue, Suite 1800, New York, NY",
        phone = "+1 (212) 555-0199",
        email = "manager@epicurelounge.com",
        branchesCount = 3
      ),
      Business(
        id = "biz_lumina",
        organizationId = "org_apex",
        name = "Lumina Luxury Grand Resort & Spa",
        industry = IndustryType.HOTEL,
        currency = "USD",
        currencySymbol = "$",
        taxPercentage = 12.0,
        logoUrl = "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=500&q=80",
        address = "88 Coastal Highway, Maui, HI",
        phone = "+1 (808) 555-0144",
        email = "concierge@luminaresort.com",
        branchesCount = 2
      ),
      Business(
        id = "biz_aura",
        organizationId = "org_apex",
        name = "Aura Integrated Health & Diagnostics",
        industry = IndustryType.HEALTHCARE,
        currency = "USD",
        currencySymbol = "$",
        taxPercentage = 0.0,
        logoUrl = "https://images.unsplash.com/photo-1519494026892-80bbd2d6fd0d?w=500&q=80",
        address = "720 Medical Arts Center, Boston, MA",
        phone = "+1 (617) 555-0122",
        email = "clinic@aurahealth.com",
        branchesCount = 4
      ),
      Business(
        id = "biz_velvet",
        organizationId = "org_apex",
        name = "Velvet & Gold Luxury Hair Studio",
        industry = IndustryType.SALON,
        currency = "USD",
        currencySymbol = "$",
        taxPercentage = 7.5,
        logoUrl = "https://images.unsplash.com/photo-1560066984-138dadb4c035?w=500&q=80",
        address = "310 Rodeo Drive, Beverly Hills, CA",
        phone = "+1 (310) 555-0188",
        email = "appointments@velvetgold.com",
        branchesCount = 2
      ),
      Business(
        id = "biz_volt",
        organizationId = "org_apex",
        name = "Volt Electronics & Smart Retail",
        industry = IndustryType.RETAIL,
        currency = "USD",
        currencySymbol = "$",
        taxPercentage = 8.25,
        logoUrl = "https://images.unsplash.com/photo-1550009158-9ebf69173e03?w=500&q=80",
        address = "1200 Tech Boulevard, Austin, TX",
        phone = "+1 (512) 555-0177",
        email = "support@voltreatail.com",
        branchesCount = 5
      ),
      Business(
        id = "biz_apex_corp",
        organizationId = "org_apex",
        name = "Apex Global Enterprise Holdings",
        industry = IndustryType.ENTERPRISE,
        currency = "USD",
        currencySymbol = "$",
        taxPercentage = 10.0,
        logoUrl = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=500&q=80",
        address = "1 World Trade Center, New York, NY",
        phone = "+1 (212) 555-0100",
        email = "hq@apexholdings.enterprise",
        branchesCount = 8
      )
    )
    _businesses.value = bizList

    // Branches
    val branchList = listOf(
      Branch("br_flagship", "biz_epicure", "Flagship Manhattan", "Midtown East, NYC", true),
      Branch("br_brooklyn", "biz_epicure", "Brooklyn Waterfront", "DUMBO, Brooklyn"),
      Branch("br_soho", "biz_epicure", "SoHo Bistro Express", "SoHo, NYC"),
      Branch("br_resort_main", "biz_lumina", "Main Oceanfront Pavilion", "Maui Coast", true),
      Branch("br_resort_villas", "biz_lumina", "Private Lagoon Villas", "North Bay"),
      Branch("br_aura_main", "biz_aura", "Downtown Medical Tower", "Boston Central", true),
      Branch("br_aura_cambridge", "biz_aura", "Cambridge Innovation Clinic", "Cambridge"),
      Branch("br_velvet_bh", "biz_velvet", "Rodeo Drive Salon", "Beverly Hills", true),
      Branch("br_volt_austin", "biz_volt", "Domain Mega Store", "North Austin", true),
      Branch("br_apex_hq", "biz_apex_corp", "Global Executive HQ", "New York", true)
    )
    _branches.value = branchList

    // Products across categories
    val initialProducts = listOf(
      Product("p1", "biz_epicure", "br_flagship", "Wagyu Ribeye Steak A5", "Chef Specials", "SKU-WAG-01", "784930129", 94.00, 42.00, 35, 10, "https://images.unsplash.com/photo-1544025162-d76694265947?w=500&q=80", description = "Japanese A5 Wagyu with truffle butter and smoked sea salt"),
      Product("p2", "biz_epicure", "br_flagship", "Black Truffle Fettuccine", "Pasta & Risotto", "SKU-TRF-02", "784930130", 38.00, 14.00, 48, 12, "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=500&q=80", description = "Handmade fettuccine with shaved Norcia black truffles"),
      Product("p3", "biz_epicure", "br_flagship", "Pan-Seared Chilean Sea Bass", "Seafood", "SKU-SBA-03", "784930131", 52.00, 22.00, 24, 8, "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=500&q=80", description = "Miso-glazed sea bass served with baby bok choy"),
      Product("p4", "biz_epicure", "br_flagship", "Smoked Old Fashioned", "Craft Bar", "SKU-CKT-04", "784930132", 22.00, 6.00, 80, 20, "https://images.unsplash.com/photo-1514362545857-3bc16c4c7d1b?w=500&q=80", description = "Woodford Reserve bourbon with aromatic bitters in oak smoke"),
      Product("p5", "biz_epicure", "br_flagship", "Valrhona Molten Soufflé", "Desserts", "SKU-DES-05", "784930133", 18.00, 5.50, 40, 15, "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=500&q=80", description = "Dark French chocolate molten cake with Madagascar vanilla gelato"),
      Product("p6", "biz_volt", "br_volt_austin", "Quantum OLED 65\" Pro Display", "Smart Electronics", "SKU-DISP-01", "883920192", 1499.00, 950.00, 14, 5, "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=500&q=80", description = "4K 144Hz OLED monitor with HDR1000 and zero-lag processor"),
      Product("p7", "biz_volt", "br_volt_austin", "SonicPulse Noise-Cancelling ANC Pro", "Audio", "SKU-AUD-02", "883920193", 349.00, 180.00, 32, 10, "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500&q=80", description = "Adaptive spatial noise cancelling headphones with 45h battery"),
      Product("p8", "biz_volt", "br_volt_austin", "Aero Titanium Smartwatch Ultra", "Wearables", "SKU-WTC-03", "883920194", 499.00, 260.00, 22, 6, "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500&q=80", description = "Aerospace grade titanium body with ECG and dual-frequency GPS")
    )
    _products.value = initialProducts

    // Inventory
    _inventoryItems.value = initialProducts.map { p ->
      InventoryStockItem(
        id = "inv_${p.id}",
        productId = p.id,
        productName = p.name,
        sku = p.sku,
        batchNumber = "BATCH-2026-X",
        currentQuantity = p.stockQuantity,
        minThreshold = p.minStockThreshold,
        unitCost = p.costPrice
      )
    }

    // Dining Tables
    _diningTables.value = listOf(
      DiningTable("t1", "T-01", 2, "Window Terrace", TableStatus.AVAILABLE, waiterName = "Sarah Chen"),
      DiningTable("t2", "T-02", 4, "Main Dining Room", TableStatus.OCCUPIED, currentBillTotal = 248.00, waiterName = "Alex Vance"),
      DiningTable("t3", "T-03", 6, "VIP Solarium", TableStatus.RESERVED, waiterName = "Marcus Brody"),
      DiningTable("t4", "T-04", 4, "Main Dining Room", TableStatus.BILLING, currentBillTotal = 384.50, waiterName = "Sarah Chen"),
      DiningTable("t5", "T-05", 2, "Window Terrace", TableStatus.AVAILABLE, waiterName = "Elena Rostova"),
      DiningTable("t6", "T-06", 8, "Private Dining Room", TableStatus.OCCUPIED, currentBillTotal = 740.00, waiterName = "Marcus Brody"),
      DiningTable("t7", "T-07", 4, "Cocktail Lounge", TableStatus.CLEANING, waiterName = "Elena Rostova"),
      DiningTable("t8", "T-08", 2, "Cocktail Lounge", TableStatus.AVAILABLE, waiterName = "Alex Vance")
    )

    // Kitchen Queue
    _kitchenTickets.value = listOf(
      KitchenTicket("k1", "ORD-1002", "Table T-02", listOf("1x Wagyu Ribeye Steak A5 (Medium)", "1x Chilean Sea Bass"), System.currentTimeMillis() - 8 * 60000, "Cooking", "VIP"),
      KitchenTicket("k2", "ORD-1004", "Table T-06", listOf("2x Black Truffle Fettuccine", "2x Valrhona Soufflé"), System.currentTimeMillis() - 4 * 60000, "Cooking", "Normal"),
      KitchenTicket("k3", "ORD-1005", "Bar Seat 3", listOf("2x Smoked Old Fashioned"), System.currentTimeMillis() - 2 * 60000, "Plated", "Normal")
    )

    // Hotel Rooms
    _hotelRooms.value = listOf(
      HotelRoom("r101", "Suite 101", "Presidential Oceanfront", 1, 1250.00, RoomStatus.OCCUPIED, "Lord Sterling & Lady Harrison", "Aug 24", "Aug 29"),
      HotelRoom("r102", "Suite 102", "Deluxe Ocean Jacuzzi", 1, 680.00, RoomStatus.AVAILABLE),
      HotelRoom("r201", "Villa 201", "Overwater Bungalow", 2, 950.00, RoomStatus.RESERVED, "Dr. Jonathan Hayes", "Aug 26", "Aug 31"),
      HotelRoom("r202", "Room 202", "Executive King Suite", 2, 450.00, RoomStatus.CLEANING),
      HotelRoom("r301", "Room 301", "Panoramic Garden Suite", 3, 520.00, RoomStatus.OCCUPIED, "Evelyn Reed", "Aug 25", "Aug 28"),
      HotelRoom("r302", "Room 302", "Executive King Suite", 3, 450.00, RoomStatus.AVAILABLE)
    )

    // Patients
    _patients.value = listOf(
      PatientRecord("p1", "Victoria Sterling", 42, "Female", "O+ Positive", "+1 (617) 555-0891", "Dr. Hayes, MD (Cardiology)", "Today, 09:30 AM", "Mild Hypertension Stage 1", "Lisinopril 10mg Once Daily, Low Sodium Diet Plan"),
      PatientRecord("p2", "Julian Drake", 58, "Male", "A+ Positive", "+1 (617) 555-0442", "Dr. Aris Thorne (Orthopedics)", "Yesterday", "Post-op Anterior Cruciate Ligament Rehab", "Physical Therapy 3x/week, Celecoxib 200mg PRN"),
      PatientRecord("p3", "Clara Morales", 29, "Female", "B- Negative", "+1 (617) 555-0723", "Dr. Maya Patel (Internal Medicine)", "Aug 22, 2026", "Annual Executive Health Screening", "All metabolic panels within optimal baseline")
    )

    // Salon Bookings
    _salonBookings.value = listOf(
      SalonBooking("s1", "Genevieve DuPont", "Balayage Color & Keratin Glaze", "Master Stylist Jacques", "Chair 01", "10:00 AM", 320.00),
      SalonBooking("s2", "Samantha Vance", "Signature Scalp Spa & Blowout", "Stylist Maya", "Chair 03", "11:30 AM", 145.00),
      SalonBooking("s3", "Charlotte Brooks", "Olaplex Bonding & Precision Cut", "Master Stylist Jacques", "Chair 01", "01:00 PM", 210.00)
    )

    // CRM Deals
    _crmDeals.value = listOf(
      CrmDeal("d1", "Novartis Global Bio", "Dr. Henrik Lind", 185000.0, "Negotiation", 85),
      CrmDeal("d2", "Vertex Cloud Systems", "Elena Rostova, VP Tech", 94000.0, "Proposal", 60),
      CrmDeal("d3", "AeroSpace Dynamics Ltd", "Col. Robert Vance", 320000.0, "Won", 100),
      CrmDeal("d4", "FinTech Nexus UK", "Oliver Wright", 68000.0, "Meeting", 40)
    )

    // Staff
    _staffList.value = listOf(
      StaffMember("st1", "Alex Vance", "alex.vance@worldos.enterprise", UserRole.OWNER, "Executive Leadership", "+1 (212) 555-0101", true, 9500.0, "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&q=80"),
      StaffMember("st2", "Sarah Chen", "sarah.chen@epicure.com", UserRole.MANAGER, "Front of House", "+1 (212) 555-0102", true, 5800.0, "https://images.unsplash.com/photo-1580489944761-15a19d654956?w=200&q=80"),
      StaffMember("st3", "Chef Marco Rossi", "marco.rossi@epicure.com", UserRole.CHEF, "Culinary Operations", "+1 (212) 555-0103", true, 6500.0, "https://images.unsplash.com/photo-1577219491135-ce391730fb2c?w=200&q=80"),
      StaffMember("st4", "Dr. Jonathan Hayes, MD", "j.hayes@aurahealth.com", UserRole.DOCTOR, "Cardiology Dept", "+1 (617) 555-0104", true, 14000.0, "https://images.unsplash.com/photo-1622253692010-333f2da6031d?w=200&q=80")
    )

    // Customers
    _customers.value = listOf(
      Customer("c1", "Lord Sterling", "sterling@ukestate.com", "+1 (212) 555-0911", 14850.0, 18, "Diamond VIP", 3420),
      Customer("c2", "Victoria Vance", "v.vance@vancetech.io", "+1 (212) 555-0812", 8940.0, 12, "Gold Elite", 1950),
      Customer("c3", "Jonathan & Clara Hayes", "hayes.family@post.harvard.edu", "+1 (617) 555-0314", 6200.0, 9, "Gold Elite", 1400)
    )

    // Automations
    _automationRules.value = listOf(
      AutomationRule("a1", "Low Stock Smart Reorder Trigger", "Inventory drops below threshold", "CurrentQty <= MinStockThreshold", "Generate Draft Purchase Order to Supplier", true, 38),
      AutomationRule("a2", "60-Day Inactive Customer VIP Perk", "No transaction in 60 days", "CustomerLTV > $2000", "Send Personalized Concierge Invitation & 15% Perk", true, 92),
      AutomationRule("a3", "KDS Order Delay Escalation", "Kitchen ticket timer > 20 mins", "Status == Cooking", "Alert Floor Manager & Shift Lead on Watch", true, 14)
    )

    // Notifications
    _notifications.value = listOf(
      NotificationItem("n1", "Appwrite Database Connected", "Synchronized 8 collections with sgp.cloud.appwrite.io", "SYSTEM", System.currentTimeMillis() - 10 * 60000),
      NotificationItem("n2", "Cloudinary Preset Active", "Upload preset 'tfhvsnsl' verified on cloud 'lbrsxxdz'", "SECURITY", System.currentTimeMillis() - 25 * 60000),
      NotificationItem("n3", "VIP Table Reservation", "Lord Sterling confirmed for 8:00 PM at Solarium Table T-03", "ORDER", System.currentTimeMillis() - 45 * 60000),
      NotificationItem("n4", "AI Anomaly Detected", "Black Truffle velocity is +38% above 30-day baseline", "AI", System.currentTimeMillis() - 60 * 60000)
    )

    // Audit Logs
    _auditLogs.value = listOf(
      AuditLogEntry("l1", "SYSTEM_BOOT", "CorePlatform", "world_os", "System Kernel", System.currentTimeMillis() - 120 * 60000, "SUCCESS", "Initialized World OS Multi-Tenant Suite"),
      AuditLogEntry("l2", "APPWRITE_SYNC", "Database", "6a81a5590036df2191b7", "Appwrite Client", System.currentTimeMillis() - 90 * 60000, "SUCCESS", "Configured endpoint https://sgp.cloud.appwrite.io/v1"),
      AuditLogEntry("l3", "CLOUDINARY_BIND", "MediaService", "lbrsxxdz", "Cloudinary SDK", System.currentTimeMillis() - 75 * 60000, "SUCCESS", "Bound upload preset tfhvsnsl with API key 583454926449726")
    )

    // Cloudinary Gallery
    _mediaGallery.value = listOf(
      CloudinaryMediaAsset("m1", "Epicure Bistro Dining Room", "Venues", "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800&q=80", "1.2 MB", "1920x1080"),
      CloudinaryMediaAsset("m2", "Lumina Luxury Overwater Suites", "Resorts", "https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800&q=80", "2.1 MB", "2560x1440"),
      CloudinaryMediaAsset("m3", "Aura Health Modern Diagnostics Suite", "Medical", "https://images.unsplash.com/photo-1519494026892-80bbd2d6fd0d?w=800&q=80", "940 KB", "1800x1200"),
      CloudinaryMediaAsset("m4", "Wagyu A5 Plating Presentation", "Culinary", "https://images.unsplash.com/photo-1544025162-d76694265947?w=800&q=80", "780 KB", "1600x1200")
    )

    // Communication Contacts & Seed Timeline
    _contacts.value = listOf(
      ContactProfile("ct_1", "biz_epicure", "Lord Sterling", "+1 (212) 555-0911", "sterling@ukestate.com", "Customer", "RestaurantOS", "Diamond VIP", "2 hours ago", 4, 18, 14850.0),
      ContactProfile("ct_2", "biz_lumina", "Victoria Vance", "+1 (212) 555-0812", "v.vance@vancetech.io", "Guest", "HotelOS", "Presidential Suite", "Yesterday", 2, 12, 8940.0),
      ContactProfile("ct_3", "biz_aura", "Victoria Sterling", "+1 (617) 555-0891", "v.sterling@health.org", "Patient", "HealthcareOS", "Cardiology Clinic", "Today, 09:30 AM", 6, 4, 2350.0),
      ContactProfile("ct_4", "biz_aura", "Genevieve DuPont", "+1 (212) 555-0455", "genevieve@dupont.fr", "Stylist Client", "SalonOS", "Color & Glaze", "3 days ago", 1, 8, 1920.0),
      ContactProfile("ct_5", "biz_epicure", "Dr. Henrik Lind", "+1 (415) 555-0678", "h.lind@novartis.com", "Enterprise Lead", "EnterpriseOS", "Novartis Deal ($185k)", "Aug 24", 5, 2, 185000.0)
    )

    _communicationTimeline.value = listOf(
      CommunicationTimelineEntry(
        id = "comm_seed_1",
        businessId = "biz_epicure",
        entityType = "Customer",
        entityId = "c1",
        recipientName = "Lord Sterling",
        recipientPhone = "+1 (212) 555-0911",
        channel = CommunicationChannel.PHONE_CALL,
        status = CommunicationStatus.INITIATED,
        summary = "Outbound phone dialer opened for VIP table reservation confirmation",
        detailedMessage = "Confirmed Solarium Table T-03 reservation for 8:00 PM with sommelier pairing.",
        initiatedByUserName = "Alex Vance, VP Operations"
      ),
      CommunicationTimelineEntry(
        id = "comm_seed_2",
        businessId = "biz_epicure",
        entityType = "Customer",
        entityId = "c2",
        recipientName = "Victoria Vance",
        recipientPhone = "+1 (212) 555-0812",
        channel = CommunicationChannel.WHATSAPP,
        status = CommunicationStatus.INITIATED,
        summary = "WhatsApp message dispatched via wa.me link",
        detailedMessage = "Hello Victoria, your reservation at Epicure Grand Lounge & Bistro is confirmed for Aug 28.",
        initiatedByUserName = "Sarah Chen"
      ),
      CommunicationTimelineEntry(
        id = "comm_seed_3",
        businessId = "biz_epicure",
        entityType = "Patient",
        entityId = "p1",
        recipientName = "Victoria Sterling",
        recipientPhone = "+1 (617) 555-0891",
        channel = CommunicationChannel.SMS,
        status = CommunicationStatus.INITIATED,
        summary = "Clinical follow-up reminder sent via SMS",
        detailedMessage = "Cardiology follow-up appointment scheduled with Dr. Hayes on Friday.",
        initiatedByUserName = "Dr. Jonathan Hayes, MD"
      )
    )

    _followUpTasks.value = listOf(
      FollowUpTask(
        id = "task_seed_1",
        businessId = "biz_epicure",
        title = "Call Lord Sterling regarding private wine cellar selection",
        entityType = "Customer",
        entityId = "c1",
        contactName = "Lord Sterling",
        contactPhone = "+1 (212) 555-0911",
        scheduledForTimestamp = System.currentTimeMillis() + (24 * 60 * 60 * 1000),
        channel = CommunicationChannel.PHONE_CALL,
        assignedToStaff = "Alex Vance, VP Operations"
      ),
      FollowUpTask(
        id = "task_seed_2",
        businessId = "biz_lumina",
        title = "WhatsApp Guest Victoria regarding yacht transfer booking",
        entityType = "Guest",
        entityId = "c2",
        contactName = "Victoria Vance",
        contactPhone = "+1 (212) 555-0812",
        scheduledForTimestamp = System.currentTimeMillis() + (48 * 60 * 60 * 1000),
        channel = CommunicationChannel.WHATSAPP,
        assignedToStaff = "Front Desk Concierge"
      )
    )

    generateAiInsightsForBusiness(_activeBusiness.value)
  }
}
