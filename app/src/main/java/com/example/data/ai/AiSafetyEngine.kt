package com.example.data.ai

import com.example.data.model.UserSession
import com.example.data.security.AppPermission
import com.example.data.security.RbacSecurityEngine

enum class AiToolType {
  READ,
  WRITE_SAFE,
  WRITE_CRITICAL
}

enum class AiCertaintyLevel(val label: String, val badgeColorHex: String) {
  VERIFIED_FACT("VERIFIED FACT", "#10B981"),
  ALGORITHMIC_CALCULATION("CALCULATED METRIC", "#3B82F6"),
  PREDICTIVE_RECOMMENDATION("AI RECOMMENDATION", "#8B5CF6"),
  HIGH_UNCERTAINTY("ESTIMATE / UNCERTAIN", "#F59E0B")
}

data class AiToolDefinition(
  val id: String,
  val name: String,
  val description: String,
  val toolType: AiToolType,
  val requiredPermission: AppPermission,
  val requiresConfirmation: Boolean = toolType != AiToolType.READ
)

data class AiExecutionResult(
  val success: Boolean,
  val toolId: String,
  val outputMessage: String,
  val certainty: AiCertaintyLevel,
  val requiresUserApproval: Boolean = false,
  val previewPayload: Map<String, Any> = emptyMap()
)

object AiSafetyEngine {

  val registeredTools = listOf(
    // READ Tools
    AiToolDefinition(
      id = "get_sales_summary",
      name = "Sales & Gross Margin Summary",
      description = "Reads aggregated revenue and product margins",
      toolType = AiToolType.READ,
      requiredPermission = AppPermission.FINANCE_VIEW
    ),
    AiToolDefinition(
      id = "get_inventory_risk",
      name = "Inventory Velocity & Stockout Risk",
      description = "Analyzes stock levels against daily demand velocity",
      toolType = AiToolType.READ,
      requiredPermission = AppPermission.PRODUCTS_READ
    ),
    AiToolDefinition(
      id = "get_customer_cohorts",
      name = "VIP & At-Risk Customer Cohorts",
      description = "Identifies inactive customers and high-LTV patterns",
      toolType = AiToolType.READ,
      requiredPermission = AppPermission.VIEW_DASHBOARD
    ),
    AiToolDefinition(
      id = "get_clinical_wait_time",
      name = "Clinical Triage Queue Analysis",
      description = "Evaluates patient wait time vs doctor consultation pace",
      toolType = AiToolType.READ,
      requiredPermission = AppPermission.HEALTHCARE_RECORDS_READ
    ),

    // WRITE Tools (Safe / Approvals required)
    AiToolDefinition(
      id = "trigger_po_draft",
      name = "Generate Supplier Purchase Order Draft",
      description = "Creates draft PO for low-stock ingredients/SKUs",
      toolType = AiToolType.WRITE_SAFE,
      requiredPermission = AppPermission.INVENTORY_ADJUST
    ),
    AiToolDefinition(
      id = "create_vip_retention_campaign",
      name = "Schedule VIP Customer Concierge Offer",
      description = "Drafts personalized loyalty incentive for at-risk guests",
      toolType = AiToolType.WRITE_SAFE,
      requiredPermission = AppPermission.AI_EXECUTE_ACTION
    ),

    // WRITE Tools (Critical / Multi-step confirmation required)
    AiToolDefinition(
      id = "issue_pos_refund",
      name = "Process Transaction Refund & Reversal",
      description = "Reverses order payment and adjusts financial ledger",
      toolType = AiToolType.WRITE_CRITICAL,
      requiredPermission = AppPermission.ORDERS_REFUND
    ),
    AiToolDefinition(
      id = "override_pricing_tier",
      name = "Dynamic Room/Menu Price Tier Adjustment",
      description = "Modifies active pricing rates across branch POS",
      toolType = AiToolType.WRITE_CRITICAL,
      requiredPermission = AppPermission.MANAGE_SETTINGS
    )
  )

  /**
   * Evaluates if a user can invoke the given tool.
   */
  fun canInvokeTool(user: UserSession, toolId: String): Result<AiToolDefinition> {
    val tool = registeredTools.find { it.id == toolId }
      ?: return Result.failure(IllegalArgumentException("Tool '$toolId' is not registered in AI Safety Layer."))

    val permCheck = RbacSecurityEngine.requirePermission(user, tool.requiredPermission, "invoke AI tool '${tool.name}'")
    if (permCheck.isFailure) {
      return Result.failure(permCheck.exceptionOrNull()!!)
    }

    return Result.success(tool)
  }

  /**
   * Previews a write operation without committing mutations to database.
   */
  fun previewWriteTool(
    user: UserSession,
    toolId: String,
    params: Map<String, Any>
  ): Result<AiExecutionResult> {
    val check = canInvokeTool(user, toolId)
    if (check.isFailure) return Result.failure(check.exceptionOrNull() ?: Exception("Cannot invoke tool"))

    val tool = check.getOrThrow()
    return Result.success(
      AiExecutionResult(
        success = true,
        toolId = toolId,
        outputMessage = "Generated execution preview for ${tool.name}. User approval required before mutation.",
        certainty = AiCertaintyLevel.PREDICTIVE_RECOMMENDATION,
        requiresUserApproval = true,
        previewPayload = params
      )
    )
  }
}
