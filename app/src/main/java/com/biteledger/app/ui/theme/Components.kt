package com.biteledger.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biteledger.app.ui.amountText
import com.biteledger.app.ui.initials
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun accentColor(): Color = if (LocalDark.current) Lime else Color(0xFF4F6B00)

/** Dark surface with a 1px border and soft top-down light. Optional lime glow in the top-right corner. */
@Composable
fun BiteCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    glow: Boolean = false,
    padding: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val dark = LocalDark.current
    val shape = RoundedCornerShape(20.dp)
    val border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    val body: @Composable () -> Unit = {
        Column(
            Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (dark) {
                        drawRect(
                            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.045f), Color.Transparent))
                        )
                        if (glow) {
                            drawRect(
                                Brush.radialGradient(
                                    colors = listOf(Lime.copy(alpha = 0.06f), Color.Transparent),
                                    center = Offset(size.width, 0f),
                                    radius = size.width * 0.75f
                                )
                            )
                        }
                    }
                }
                .padding(padding),
            content = content
        )
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = border,
            content = body
        )
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = MaterialTheme.colorScheme.surface,
            border = border,
            content = body
        )
    }
}

@Composable
fun BiteTitle() {
    Text(
        text = buildAnnotatedString {
            append("Bite")
            withStyle(SpanStyle(color = accentColor())) { append("Ledger") }
        },
        style = TextStyle(
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.8).sp,
            color = MaterialTheme.colorScheme.onBackground
        )
    )
}

/** 36dp circular settings button with a minimalist gear drawn on a canvas. */
@Composable
fun GearButton(onClick: () -> Unit) {
    val dark = LocalDark.current
    val bg = if (dark) Color(0xFF181A1E) else MaterialTheme.colorScheme.surfaceVariant
    val tint = MaterialTheme.colorScheme.onSurface
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Settings" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(18.dp)) {
            val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            val c = center
            val w = size.minDimension
            drawCircle(tint, radius = w * 0.16f, style = stroke)
            drawCircle(tint, radius = w * 0.33f, style = stroke)
            for (i in 0 until 8) {
                val a = Math.toRadians(i * 45.0)
                val dx = cos(a).toFloat()
                val dy = sin(a).toFloat()
                drawLine(
                    tint,
                    start = Offset(c.x + dx * w * 0.38f, c.y + dy * w * 0.38f),
                    end = Offset(c.x + dx * w * 0.48f, c.y + dy * w * 0.48f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/** Large amount: small muted rupee sign, big tabular figure. */
@Composable
fun BigAmount(amount: Int, modifier: Modifier = Modifier) {
    Text(
        text = buildAnnotatedString {
            withStyle(
                SpanStyle(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) { append("₹") }
            append(amountText(amount))
        },
        style = TextStyle(
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-1).sp,
            fontFeatureSettings = "tnum",
            color = MaterialTheme.colorScheme.onSurface
        ),
        modifier = modifier
    )
}

private val avatarHues = listOf(0xFF9B8CFF, 0xFF5BB8FF, 0xFFFF9F7A, 0xFF5EE0A8, 0xFFF2D45C, 0xFFFF7AA8)
    .map { Color(it) }

@Composable
fun Avatar(name: String, size: Dp = 40.dp) {
    val hue = avatarHues[(name.lowercase().hashCode() and Int.MAX_VALUE) % avatarHues.size]
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(hue.copy(alpha = 0.16f))
            .border(1.dp, hue.copy(alpha = 0.25f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(initials(name), color = hue, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Quiet lime-tinted action: dark tint, 1px lime border, lime text. */
@Composable
fun AccentButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier, height: Dp = 36.dp) {
    val accent = accentColor()
    val shape = RoundedCornerShape(50)
    Box(
        modifier
            .height(height)
            .clip(shape)
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.3f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Compact non-interactive badge, e.g. "Added today". */
@Composable
fun StatusPill(label: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    val borderColor = if (LocalDark.current) Color(0x1FFFFFFF) else MaterialTheme.colorScheme.outline
    Row(
        modifier
            .clip(shape)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("✓", color = accentColor(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(4.dp))
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/** One rounded container holding the text input and the solid lime action on its right. */
@Composable
fun BiteInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    actionLabel: String,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val shape = RoundedCornerShape(16.dp)
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(scheme.surface)
            .border(1.dp, scheme.outline, shape)
            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(placeholder, color = scheme.onSurfaceVariant, fontSize = 16.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = scheme.onSurface, fontSize = 16.sp),
                cursorBrush = SolidColor(accentColor()),
                keyboardOptions = keyboardOptions.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Box(
            Modifier
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(scheme.primary)
                .clickable(role = Role.Button, onClick = onSubmit)
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(actionLabel, color = scheme.onPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
fun biteFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = accentColor(),
    unfocusedBorderColor = if (LocalDark.current) Color(0x29FFFFFF) else MaterialTheme.colorScheme.outline,
    focusedLabelColor = accentColor(),
    cursorColor = accentColor()
)
