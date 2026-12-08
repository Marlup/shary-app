package com.shary.app.ui.connector.presentation

import com.shary.app.ui.connector.contract.ConnectorsPolicyRowUi
import com.shary.app.ui.connector.contract.ConnectorsTone

/**
 * The connector security model as read-only rows.
 *
 * Every claim here is already enforced elsewhere in the app and must stay in
 * sync with it:
 *
 * - sensitive fields: `SensitiveFieldMcpPolicy` blocks reads/updates unless the
 *   field's local per-field sharing flag is on;
 * - writes: `ConnectorPolicyEvaluator` applies the connector's policy mode and
 *   confirmation rule, including the pending-operation approval path;
 * - local authentication: approving or renewing a grant goes through
 *   biometric/device verification in the approval dialogs.
 *
 * The projection is pure so the wording is unit-tested and cannot drift into a
 * stronger security promise than the transport keeps.
 */
object ConnectorsPolicyProjection {

    fun rows(): List<ConnectorsPolicyRowUi> = listOf(
        ConnectorsPolicyRowUi(
            key = "Sensitive fields",
            value = "Blocked",
            tone = ConnectorsTone.SUCCESS,
            detail = "Readable only when a field is individually marked shareable."
        ),
        ConnectorsPolicyRowUi(
            key = "Write access",
            value = "Policy-gated",
            tone = ConnectorsTone.WARNING,
            detail = "Write actions follow the connector policy mode and confirmation rule."
        ),
        ConnectorsPolicyRowUi(
            key = "Local authentication",
            value = "Required to approve",
            tone = ConnectorsTone.INFO,
            detail = "Approving or renewing a grant needs device verification."
        )
    )
}
