package com.example.data.security

import com.example.data.model.UserRole
import com.example.data.model.UserSession

/**
 * Granular permissions for World OS enterprise platform.
 */
enum class AppPermission(val code: String, val description: String) {
  // Core & Dashboard
  VIEW_DASHBOARD("dashboard.view", "View executive dashboard & core metrics"),
  VIEW_AUDIT_LOGS("audit.view", "View security audit logs and system trail"),
  MANAGE_SETTINGS("settings.manage", "Modify business profile, branches, and tax rules"),

  // Products & Inventory
  PRODUCTS_READ("products.read", "View products catalog and inventory levels"),
  PRODUCTS_CREATE("products.create", "Add new products to catalog"),
  PRODUCTS_UPDATE("products.update", "Edit product details, pricing, and description"),
  PRODUCTS_DELETE("products.delete", "Remove products from catalog"),
  INVENTORY_ADJUST("inventory.adjust", "Perform stock adjustments and restocks"),

  // Commerce, Orders & POS
  POS_CHECKOUT("pos.checkout", "Operate POS terminal and complete sales"),
  ORDERS_VIEW("orders.view", "View transaction history and order lists"),
  ORDERS_REFUND("orders.refund", "Issue refunds and credit notes"),
  ORDERS_CANCEL("orders.cancel", "Cancel active or pending orders"),

  // Finance & Invoices
  FINANCE_VIEW("finance.view", "Access financial statements, revenue, and taxes"),
  FINANCE_EXPORT("finance.export", "Export financial statements and CSV ledgers"),
  FINANCE_APPROVE("finance.approve", "Approve large expense payouts and POs"),

  // Staff & HR
  STAFF_VIEW("staff.view", "View employee directory and shifts"),
  STAFF_MANAGE("staff.manage", "Add, edit, or clock in/out staff members"),
  PAYROLL_VIEW("payroll.view", "Access salary and commission information"),

  // Industry-Specific Permissions
  RESTAURANT_TABLES("restaurant.tables", "Manage table occupancy and floor plan"),
  KITCHEN_DISPLAY("restaurant.kds", "View and update Kitchen Display System"),
  HOTEL_ROOMS("hotel.rooms", "Manage room availability, check-in, and folios"),
  HOTEL_HOUSEKEEPING("hotel.housekeeping", "Update housekeeping and cleaning statuses"),
  HEALTHCARE_RECORDS_READ("healthcare.records.read", "View patient diagnoses and vitals"),
  HEALTHCARE_RECORDS_WRITE("healthcare.records.write", "Create patient chart and write e-prescriptions"),
  SALON_BOOKINGS("salon.bookings", "Schedule stylist appointments and chair grid"),
  CRM_DEALS("crm.deals", "Manage enterprise sales pipeline and deal stages"),

  // AI & Automation
  AI_INSIGHTS_READ("ai.insights.read", "View AI diagnostic insights and recommendations"),
  AI_EXECUTE_ACTION("ai.execute.action", "Execute automated AI write actions and reorders"),
  AUTOMATION_MANAGE("automation.manage", "Enable, disable, or create automated workflows"),

  // Media & Sync
  MEDIA_UPLOAD("media.upload", "Upload images and media assets to Cloudinary"),
  MEDIA_DELETE("media.delete", "Delete media assets"),
  SYNC_MANAGE("sync.manage", "Trigger manual cloud sync and resolve conflicts"),

  // Communication OS Permissions
  COMMUNICATION_VIEW("communication.view", "View communication history timeline and contact logs"),
  COMMUNICATION_CREATE("communication.create", "Draft communications, templates, and schedule follow-ups"),
  COMMUNICATION_SEND("communication.send", "Dispatch live calls, WhatsApp deep links, and SMS/Email intents"),
  COMMUNICATION_EXPORT("communication.export", "Export communication logs and customer contact lists")
}

/**
 * Enterprise RBAC Engine enforcing multi-tenant isolation and granular permission checks.
 */
object RbacSecurityEngine {

  private val rolePermissionsMap: Map<UserRole, Set<AppPermission>> = mapOf(
    UserRole.SUPER_ADMIN to AppPermission.values().toSet(),
    UserRole.OWNER to AppPermission.values().toSet(),
    UserRole.MANAGER to setOf(
      AppPermission.VIEW_DASHBOARD,
      AppPermission.VIEW_AUDIT_LOGS,
      AppPermission.MANAGE_SETTINGS,
      AppPermission.PRODUCTS_READ,
      AppPermission.PRODUCTS_CREATE,
      AppPermission.PRODUCTS_UPDATE,
      AppPermission.INVENTORY_ADJUST,
      AppPermission.POS_CHECKOUT,
      AppPermission.ORDERS_VIEW,
      AppPermission.ORDERS_CANCEL,
      AppPermission.FINANCE_VIEW,
      AppPermission.FINANCE_EXPORT,
      AppPermission.STAFF_VIEW,
      AppPermission.STAFF_MANAGE,
      AppPermission.RESTAURANT_TABLES,
      AppPermission.KITCHEN_DISPLAY,
      AppPermission.HOTEL_ROOMS,
      AppPermission.HOTEL_HOUSEKEEPING,
      AppPermission.SALON_BOOKINGS,
      AppPermission.CRM_DEALS,
      AppPermission.AI_INSIGHTS_READ,
      AppPermission.AI_EXECUTE_ACTION,
      AppPermission.AUTOMATION_MANAGE,
      AppPermission.MEDIA_UPLOAD,
      AppPermission.SYNC_MANAGE,
      AppPermission.COMMUNICATION_VIEW,
      AppPermission.COMMUNICATION_CREATE,
      AppPermission.COMMUNICATION_SEND,
      AppPermission.COMMUNICATION_EXPORT
    ),
    UserRole.ACCOUNTANT to setOf(
      AppPermission.VIEW_DASHBOARD,
      AppPermission.ORDERS_VIEW,
      AppPermission.FINANCE_VIEW,
      AppPermission.FINANCE_EXPORT,
      AppPermission.FINANCE_APPROVE,
      AppPermission.PAYROLL_VIEW,
      AppPermission.PRODUCTS_READ,
      AppPermission.VIEW_AUDIT_LOGS,
      AppPermission.AI_INSIGHTS_READ,
      AppPermission.COMMUNICATION_VIEW,
      AppPermission.COMMUNICATION_SEND
    ),
    UserRole.DOCTOR to setOf(
      AppPermission.VIEW_DASHBOARD,
      AppPermission.HEALTHCARE_RECORDS_READ,
      AppPermission.HEALTHCARE_RECORDS_WRITE,
      AppPermission.AI_INSIGHTS_READ,
      AppPermission.STAFF_VIEW,
      AppPermission.COMMUNICATION_VIEW,
      AppPermission.COMMUNICATION_CREATE,
      AppPermission.COMMUNICATION_SEND
    ),
    UserRole.STYLIST to setOf(
      AppPermission.SALON_BOOKINGS,
      AppPermission.PRODUCTS_READ,
      AppPermission.STAFF_VIEW,
      AppPermission.COMMUNICATION_VIEW,
      AppPermission.COMMUNICATION_SEND
    ),
    UserRole.CHEF to setOf(
      AppPermission.KITCHEN_DISPLAY,
      AppPermission.PRODUCTS_READ,
      AppPermission.INVENTORY_ADJUST
    ),
    UserRole.CASHIER to setOf(
      AppPermission.POS_CHECKOUT,
      AppPermission.ORDERS_VIEW,
      AppPermission.PRODUCTS_READ,
      AppPermission.RESTAURANT_TABLES,
      AppPermission.COMMUNICATION_VIEW,
      AppPermission.COMMUNICATION_SEND
    ),
    UserRole.STAFF to setOf(
      AppPermission.PRODUCTS_READ,
      AppPermission.HOTEL_HOUSEKEEPING,
      AppPermission.STAFF_VIEW,
      AppPermission.COMMUNICATION_VIEW
    )
  )

  /**
   * Evaluates if a given user session holds the required permission.
   */
  fun hasPermission(user: UserSession, permission: AppPermission): Boolean {
    if (!user.isAuthenticated) return false
    val granted = rolePermissionsMap[user.role] ?: emptySet()
    return granted.contains(permission)
  }

  /**
   * Asserts permission and returns a typed Result.
   */
  fun requirePermission(
    user: UserSession,
    permission: AppPermission,
    actionDescription: String = "perform this operation"
  ): Result<Unit> {
    return if (hasPermission(user, permission)) {
      Result.success(Unit)
    } else {
      Result.failure(
        SecurityException(
          "Access Denied: Role '${user.role.title}' does not have permission '${permission.code}' to $actionDescription."
        )
      )
    }
  }

  /**
   * Validates multi-tenant boundary to prevent cross-tenant access.
   */
  fun validateTenantAccess(
    user: UserSession,
    targetBusinessId: String,
    targetBranchId: String? = null
  ): Result<Unit> {
    if (!user.isAuthenticated) {
      return Result.failure(SecurityException("Unauthenticated user context"))
    }
    // Super admin can operate across organizations/businesses in the system
    if (user.role == UserRole.SUPER_ADMIN) {
      return Result.success(Unit)
    }
    if (user.activeBusinessId != targetBusinessId) {
      return Result.failure(
        SecurityException("Tenant Isolation Violation: Active business '${user.activeBusinessId}' cannot access data of '$targetBusinessId'")
      )
    }
    if (targetBranchId != null && targetBranchId.isNotBlank() && user.role != UserRole.OWNER && user.role != UserRole.MANAGER) {
      if (user.activeBranchId != targetBranchId) {
        return Result.failure(
          SecurityException("Branch Isolation: User '${user.userId}' is assigned to branch '${user.activeBranchId}', cannot mutate branch '$targetBranchId'")
        )
      }
    }
    return Result.success(Unit)
  }
}
