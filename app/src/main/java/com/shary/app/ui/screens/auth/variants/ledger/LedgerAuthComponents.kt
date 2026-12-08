package com.shary.app.ui.screens.auth.variants.ledger

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shary.app.ui.theme.JetBrainsMonoFamily
import com.shary.app.ui.theme.OutfitFamily

internal val LedgerPaper = Color(0xFFF7F6F2)
internal val LedgerInk = Color(0xFF131619)
internal val LedgerMuted = Color(0xFF6E6C64)
internal val LedgerFaint = Color(0xFF98958C)
internal val LedgerLine = Color(0xFFDDD9CF)
internal val LedgerLineStrong = Color(0xFFC8C3B6)
internal val LedgerAccent = Color(0xFF0F5C4A)
internal val LedgerDanger = Color(0xFF9A3C1C)

internal val LedgerMono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 9.5.sp,
    letterSpacing = 0.7.sp
)

@Composable
internal fun LedgerAuthHeader(
    kicker: String,
    title: String,
    subtitle: String
) {
    Text(text = kicker.uppercase(), style = LedgerMono.copy(fontSize = 8.5.sp), color = LedgerMuted)
    Spacer(Modifier.height(10.dp))
    Text(
        text = title,
        style = TextStyle(
            fontFamily = OutfitFamily,
            fontSize = 30.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.SemiBold,
            color = LedgerInk
        )
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = subtitle,
        style = TextStyle(
            fontFamily = OutfitFamily,
            fontSize = 13.5.sp,
            lineHeight = 20.sp,
            color = LedgerMuted
        )
    )
}

@Composable
internal fun LedgerAuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    keyboardType: KeyboardType,
    imeAction: ImeAction
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = true,
        label = { Text(label.uppercase(), style = LedgerMono.copy(fontSize = 8.sp)) },
        textStyle = TextStyle(
            fontFamily = OutfitFamily,
            fontSize = 14.sp,
            color = LedgerInk
        ),
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        colors = ledgerFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
internal fun LedgerPasswordField(
    label: String,
    value: String,
    visible: Boolean,
    onValueChange: (String) -> Unit,
    onToggleVisibility: () -> Unit,
    enabled: Boolean = true,
    imeAction: ImeAction = ImeAction.Done
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = true,
        label = { Text(label.uppercase(), style = LedgerMono.copy(fontSize = 8.sp)) },
        textStyle = TextStyle(
            fontFamily = OutfitFamily,
            fontSize = 14.sp,
            color = LedgerInk
        ),
        shape = RoundedCornerShape(8.dp),
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction
        ),
        trailingIcon = {
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password",
                    tint = if (visible) LedgerAccent else LedgerMuted
                )
            }
        },
        colors = ledgerFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ledgerFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LedgerAccent,
    unfocusedBorderColor = LedgerLine,
    disabledBorderColor = LedgerLine,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    disabledContainerColor = LedgerPaper,
    cursorColor = LedgerAccent,
    focusedLabelColor = LedgerAccent,
    unfocusedLabelColor = LedgerFaint,
    focusedTextColor = LedgerInk,
    unfocusedTextColor = LedgerInk,
    disabledTextColor = LedgerMuted
)

@Composable
internal fun LedgerPrimaryAction(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = LedgerAccent,
            contentColor = Color.White,
            disabledContainerColor = LedgerAccent.copy(alpha = 0.4f),
            disabledContentColor = Color.White.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = LedgerMono.copy(fontSize = 10.sp, letterSpacing = 0.9.sp)
        )
    }
}

@Composable
internal fun LedgerTextLink(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    danger: Boolean = false
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (danger) LedgerDanger else LedgerAccent,
            disabledContentColor = LedgerFaint
        ),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = LedgerMono.copy(fontSize = 9.sp, letterSpacing = 0.8.sp)
        )
    }
}

@Composable
internal fun LedgerLockedNotice(
    message: String,
    unlockLabel: String,
    enabled: Boolean,
    onRetryUnlock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(8.dp))
            .border(1.dp, LedgerDanger, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "CREDENTIALS LOCKED",
                style = LedgerMono.copy(fontSize = 8.5.sp),
                color = LedgerDanger,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "RETRY REQUIRED",
                style = LedgerMono.copy(fontSize = 7.5.sp),
                color = LedgerDanger
            )
        }
        Text(
            text = message,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = LedgerMuted
            )
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LedgerTextLink(
                label = unlockLabel,
                onClick = onRetryUnlock,
                enabled = enabled,
                danger = true
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "OR CREATE A NEW ACCOUNT",
                style = LedgerMono.copy(fontSize = 7.5.sp),
                color = LedgerFaint
            )
        }
    }
}

@Composable
internal fun LedgerRegisterRule() {
    Spacer(Modifier.height(18.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("SHARY", style = LedgerMono.copy(fontSize = 8.sp), color = LedgerFaint)
        Spacer(Modifier.width(8.dp))
        Spacer(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(LedgerLineStrong)
        )
        Spacer(Modifier.width(8.dp))
        Text("ACCOUNT", style = LedgerMono.copy(fontSize = 8.sp), color = LedgerFaint)
    }
}
