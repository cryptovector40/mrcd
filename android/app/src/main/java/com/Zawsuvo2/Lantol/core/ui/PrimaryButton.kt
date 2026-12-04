package com.Zawsuvo2.Lantol.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Zawsuvo2.Lantol.core.theme.BorderSoft
import com.Zawsuvo2.Lantol.core.theme.SurfaceRaised
import com.Zawsuvo2.Lantol.core.theme.GlintWarm
import com.Zawsuvo2.Lantol.core.theme.Terracotta
import com.Zawsuvo2.Lantol.core.theme.TerracottaDark
import com.Zawsuvo2.Lantol.core.theme.TerracottaLight
import com.Zawsuvo2.Lantol.core.theme.TextOnDark
import com.Zawsuvo2.Lantol.core.theme.TextTertiary

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    iconRes: Int? = null,
    leadingImage: Int? = null,
    leadingDescription: String? = null,
    textStyle: TextStyle? = null,
    corner: Dp = 18.dp,
    highlight: Float = -1f
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "primaryScale"
    )
    val fill = when {
        !enabled -> Brush.horizontalGradient(listOf(SurfaceRaised, BorderSoft))
        highlight >= 0f -> {
            val spot = highlight.coerceIn(0.10f, 0.90f)
            Brush.horizontalGradient(
                0f to Terracotta,
                (spot - 0.08f) to Terracotta,
                spot to GlintWarm,
                (spot + 0.08f) to TerracottaLight,
                1f to TerracottaLight
            )
        }
        else -> Brush.horizontalGradient(listOf(Terracotta, TerracottaLight))
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(corner),
        contentPadding = PaddingValues(0.dp),
        border = BorderStroke(2.dp, if (enabled) TerracottaDark else BorderSoft),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = TextOnDark,
            disabledContentColor = TextTertiary
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 2.dp,
            disabledElevation = 0.dp
        ),
        modifier = modifier.height(height).scale(scale)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(fill),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingImage != null) {
                    Image(
                        painter = painterResource(leadingImage),
                        contentDescription = leadingDescription,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                } else if (iconRes != null) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = if (enabled) TextOnDark else TextTertiary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Text(
                    text = text,
                    style = textStyle ?: MaterialTheme.typography.labelLarge,
                    color = if (enabled) TextOnDark else TextTertiary
                )
            }
        }
    }
}
