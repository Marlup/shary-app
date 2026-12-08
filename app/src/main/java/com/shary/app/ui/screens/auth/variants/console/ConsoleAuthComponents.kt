package com.shary.app.ui.screens.auth.variants.console

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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

internal val ConsoleBackground = Color(0xFF0E1116)
internal val ConsolePanel = Color(0xFF151A20)
internal val ConsoleLine = Color(0xFF262F3A)
internal val ConsoleTextPrimary = Color(0xFFE9EEF3)
internal val ConsoleMuted = Color(0xFF94A1AE)
internal val ConsoleFaint = Color(0xFF6D7A87)
internal val ConsoleLime = Color(0xFFC8F24E)
internal val ConsoleLimeInk = Color(0xFF16210A)
internal val ConsoleCyan = Color(0xFF5AD7E8)
internal val ConsoleDanger = Color(0xFFFF7A6B)

internal val ConsoleMono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 9.sp,
    letterSpacing = 0.9.sp
)

@Composable
internal fun ConsoleAuthHeader(
    status: String,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .border(1.dp, ConsoleLime, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "S",
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ConsoleLime
                )
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(text = status.uppercase(), style = ConsoleMono, color = ConsoleCyan)
    }
    Spacer(Modifier.height(14.dp))
    Text(
        text = title,
        style = TextStyle(
            fontFamily = OutfitFamily,
            fontSize = 30.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            color = ConsoleTextPrimary
        )
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = subtitle,
        style = TextStyle(
            fontFamily = OutfitFamily,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = ConsoleMuted
        )
    )
}

@Composable
internal fun ConsoleAuthField(
    label: String,
    status: String,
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
        label = {
            Text(
                text = "$label · $status".uppercase(),
                style = ConsoleMono.copy(fontSize = 8.sp)
            )
        },
        textStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
            letterSpacing = 0.2.sp,
            color = ConsoleTextPrimary
        ),
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        colors = consoleFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
internal fun ConsolePasswordField(
    label: String,
    status: String,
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
        label = {
            Text(
                text = "$label · $status".uppercase(),
                style = ConsoleMono.copy(fontSize = 8.sp)
            )
        },
        textStyle = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
            letterSpacing = 0.2.sp,
            color = ConsoleTextPrimary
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
                    tint = if (visible) ConsoleLime else ConsoleMuted
                )
            }
        },
        colors = consoleFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun consoleFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ConsoleLime,
    unfocusedBorderColor = ConsoleLine,
    disabledBorderColor = ConsoleLine,
    focusedContainerColor = ConsolePanel,
    unfocusedContainerColor = ConsolePanel,
    disabledContainerColor = ConsoleBackground,
    cursorColor = ConsoleLime,
    focusedLabelColor = ConsoleLime,
    unfocusedLabelColor = ConsoleFaint,
    focusedTextColor = ConsoleTextPrimary,
    unfocusedTextColor = ConsoleTextPrimary,
    disabledTextColor = ConsoleFaint
)

@Composable
internal fun ConsolePrimaryAction(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ConsoleLime,
            contentColor = ConsoleLimeInk,
            disabledContainerColor = ConsolePanel,
            disabledContentColor = ConsoleFaint
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = ConsoleMono.copy(fontSize = 9.5.sp, letterSpacing = 1.sp)
        )
    }
}

@Composable
internal fun ConsoleTextLink(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    danger: Boolean = false
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (danger) ConsoleDanger else ConsoleCyan,
            disabledContentColor = ConsoleFaint
        ),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = ConsoleMono.copy(fontSize = 8.5.sp)
        )
    }
}

@Composable
internal fun ConsoleLockedNotice(
    message: String,
    unlockLabel: String,
    enabled: Boolean,
    onRetryUnlock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ConsoleBackground, RoundedCornerShape(9.dp))
            .border(1.dp, ConsoleDanger.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "LOCKED",
                style = ConsoleMono.copy(fontSize = 8.sp),
                color = ConsoleDanger,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "RETRY REQUIRED",
                style = ConsoleMono.copy(fontSize = 7.5.sp),
                color = ConsoleDanger
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = message,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = ConsoleMuted
            )
        )
        ConsoleTextLink(
            label = unlockLabel,
            onClick = onRetryUnlock,
            enabled = enabled,
            danger = true
        )
    }
}
