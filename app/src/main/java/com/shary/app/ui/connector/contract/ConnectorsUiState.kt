package com.shary.app.ui.connector.contract

/**
 * Variant-facing state for the Connectors screen.
 *
 * The Connectors surface is small but security-relevant: one capability switch,
 * active vault grants, the fixed policy rows, and the audit trail. Four layouts
 * must render exactly the same rows and the same policy claims, so the presenter
 * projects the repository/coordinator flows into this one immutable snapshot.
 *
 * This contract is pure Kotlin: no Android, Compose, Hilt, ViewModel, or domain
 * types. Grant rows carry display-ready strings and tones only; the `clientId`
 * is the sole key a layout may dispatch back.
 */
data class ConnectorsUiState(
    val mcpEnabled: Boolean = false,
    val endpoint: String = "",
    val grants: List<ConnectorsGrantUi> = emptyList(),
    val activity: List<ConnectorsActivityUi> = emptyList(),
    val policy: List<ConnectorsPolicyRowUi> = emptyList(),
    val pendingApprovalCount: Int = 0,
    val renewalRequiredCount: Int = 0,
    val message: String? = null
) {
    val grantCount: Int get() = grants.size
    val activityCount: Int get() = activity.size
    val hasGrants: Boolean get() = grants.isNotEmpty()

    /** Top-bar subtitle: one short status, never a second explanation. */
    val statusLine: String
        get() {
            if (!mcpEnabled) return "MCP capability off"
            val noun = if (grantCount == 1) "grant" else "grants"
            return "$grantCount active $noun"
        }

    /** Only rendered when a non-zero count needs attention. */
    val hasApprovals: Boolean get() = pendingApprovalCount > 0 || renewalRequiredCount > 0
    val approvalSummary: String
        get() = buildString {
            if (pendingApprovalCount > 0) {
                append(pendingApprovalCount)
                append(if (pendingApprovalCount == 1) " pending approval" else " pending approvals")
            }
            if (renewalRequiredCount > 0) {
                if (isNotEmpty()) append(" · ")
                append(renewalRequiredCount)
                append(if (renewalRequiredCount == 1) " renewal due" else " renewals due")
            }
        }

    val grantsHeadline: String get() = "Vault grants: $grantCount"
    val activityHeadline: String get() = "Recent activity: $activityCount"
}

/**
 * Semantic tone for grant, policy, and audit states. Layouts must pair a tone
 * with its label and glyph so status is never communicated by colour alone.
 */
enum class ConnectorsTone {
    NEUTRAL,
    INFO,
    SUCCESS,
    WARNING,
    DANGER
}

/**
 * One active vault grant. [summary] is the legacy one-line description used by
 * the baseline layout; [statusLabel], [grantSuffix], and [lastActivityLabel]
 * let the other layouts separate those facts without re-deriving them.
 */
data class ConnectorsGrantUi(
    val clientId: String,
    val displayName: String,
    val summary: String,
    val statusLabel: String,
    val statusTone: ConnectorsTone,
    val grantSuffix: String = "",
    val lastActivityLabel: String? = null
)

/**
 * One audit event, newest first.
 *
 * [label] is the legacy `operation • decision` string the baseline renders.
 */
data class ConnectorsActivityUi(
    val operation: String,
    val decisionLabel: String,
    val decisionTone: ConnectorsTone,
    val timeLabel: String,
    val label: String
)

/**
 * A read-only policy statement. These rows describe the security model that is
 * already enforced by the connector policy evaluator and the approval dialogs;
 * they are never interactive and never claim a guarantee the transport does not
 * provide.
 */
data class ConnectorsPolicyRowUi(
    val key: String,
    val value: String,
    val tone: ConnectorsTone,
    val detail: String
)

/** Fixed Connectors copy, kept in one place so variants cannot drift. */
object ConnectorsCopy {
    const val CAPABILITY_TITLE = "MCP capability"
    const val CAPABILITY_DESCRIPTION =
        "Approved agents can read only the fields you share."
    const val ENDPOINT_LABEL = "Endpoint"
    const val EMPTY_GRANTS = "No active grants."
    const val EMPTY_ACTIVITY = "No activity yet."
    const val REVOKE = "Revoke"
    const val REVOKE_ALL = "Revoke all"
    const val CAPABILITY_SWITCH_DESCRIPTION = "MCP capability switch"
    const val FOOTNOTE = "Writes stay approval-gated on this device."
    const val POLICY_SECTION = "Policy"
    const val AUDIT_SECTION = "Activity"
}
