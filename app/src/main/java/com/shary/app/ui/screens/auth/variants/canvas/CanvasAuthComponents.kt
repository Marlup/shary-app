package com.shary.app.ui.screens.auth.variants.canvas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shary.app.ui.theme.JetBrainsMonoFamily
import com.shary.app.ui.theme.OutfitFamily

internal val CanvasIvory = Color(0xFFFBF7F0)
internal val CanvasCard = Color(0xFFFFFDF9)
internal val CanvasInk = Color(0xFF26201B)
internal val CanvasMuted = Color(0xFF7A6F63)
internal val CanvasFaint = Color(0xFFA79C8E)
internal val CanvasLine = Color(0xFFE7DED2)
internal val CanvasTerracotta = Color(0xFFB4522F)
internal val CanvasTerracottaSoft = Color(0xFFF7E9E1)
internal val CanvasDanger = Color(0xFFA33126)

internal val CanvasSerif: FontFamily = FontFamily.Serif
internal val CanvasMono = TextStyle(
    fontFamily = JetBrainsMonoFamily,
    fontSize = 9.5.sp,
    letterSpacing = 0.5.sp
)

@Composable
internal fun CanvasAuthHeader(
    kicker: String,
    title: String,
    subtitle: String
) {
    Text(
        text = kicker.uppercase(),
        style = TextStyle(
            fontFamily = OutfitFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.4.sp,
            color = CanvasTerracotta
        )
    )
    Spacer(Modifier.height(5.dp))
    Text(
        text = title,
        style = TextStyle(
            fontFamily = CanvasSerif,
            fontSize = 32.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.SemiBold,
            color = CanvasInk
        )
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = subtitle,
        style = TextStyle(
            fontFamily = OutfitFamily,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = CanvasMuted
        )
    )
}

@Composable
internal fun CanvasAuthCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CanvasCard, RoundedCornerShape(18.dp))
            .border(1.dp, CanvasLine, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 16.dp),
        content = content
    )
}

@Composable
internal fun CanvasAuthField(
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
        label = {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp,
                    color = CanvasMuted
                )
            )
        },
        textStyle = TextStyle(
            fontFamily = OutfitFamily,
            fontSize = 14.sp,
            color = CanvasInk
        ),
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        colors = canvasFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
internal fun CanvasPasswordField(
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
        label = {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp,
                    color = CanvasMuted
                )
            )
        },
        textStyle = TextStyle(
            fontFamily = OutfitFamily,
            fontSize = 14.sp,
            color = CanvasInk
        ),
        shape = RoundedCornerShape(12.dp),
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
                    tint = if (visible) CanvasTerracotta else CanvasMuted
                )
            }
        },
        colors = canvasFieldColors(),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun canvasFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CanvasTerracotta,
    unfocusedBorderColor = CanvasLine,
    disabledBorderColor = CanvasLine,
    focusedContainerColor = CanvasCard,
    unfocusedContainerColor = CanvasCard,
    disabledContainerColor = CanvasIvory,
    cursorColor = CanvasTerracotta,
    focusedLabelColor = CanvasTerracotta,
    unfocusedLabelColor = CanvasMuted,
    focusedTextColor = CanvasInk,
    unfocusedTextColor = CanvasInk,
    disabledTextColor = CanvasFaint
)

@Composable
internal fun CanvasPrimaryAction(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CanvasTerracotta,
            contentColor = Color.White,
            disabledContainerColor = CanvasTerracotta.copy(alpha = 0.4f),
            disabledContentColor = Color.White.copy(alpha = 0.75f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
internal fun CanvasTextLink(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    danger: Boolean = false
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = if (danger) CanvasDanger else CanvasTerracotta,
            disabledContentColor = CanvasFaint
        ),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
internal fun CanvasLockedNotice(
    message: String,
    unlockLabel: String,
    enabled: Boolean,
    onRetryUnlock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CanvasTerracottaSoft, RoundedCornerShape(14.dp))
            .border(1.dp, CanvasDanger.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Locked credentials",
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.8.sp,
                color = CanvasDanger
            )
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = message,
            style = TextStyle(
                fontFamily = OutfitFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = CanvasMuted
            )
        )
        CanvasTextLink(
            label = unlockLabel,
            onClick = onRetryUnlock,
            enabled = enabled,
            danger = true
        )
    }
}
