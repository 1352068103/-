package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CarrotMeadowTint
import com.example.ui.theme.CarrotSkyBottom
import com.example.ui.theme.CarrotSkyMid
import com.example.ui.theme.CarrotSkyTop
import com.example.ui.theme.ChocoInk
import com.example.ui.theme.ChocoMuted
import com.example.ui.theme.ChocoOutline
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamPanel

/**
 * Cheerful sunny Carrot Fantasy 4 pastel sky-to-meadow backdrop with soft static clouds & sunbeams.
 */
@Composable
fun CarrotScreenBackdrop(
    modifier: Modifier = Modifier,
    topColor: Color = CarrotSkyTop,
    midColor: Color = CarrotSkyBottom,
    bottomColor: Color = CarrotMeadowTint,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to topColor,
                    0.55f to midColor,
                    1f to bottomColor
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Soft warm sun glow at top-right
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x55FFF9C4), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.08f),
                    radius = h * 0.55f
                ),
                radius = h * 0.55f,
                center = Offset(w * 0.88f, h * 0.08f)
            )
            // Soft fluffy background clouds
            val cloudCol = Color(0x66FFFFFF)
            drawCloudCluster(w * 0.10f, h * 0.22f, h * 0.075f, cloudCol)
            drawCloudCluster(w * 0.52f, h * 0.18f, h * 0.06f, cloudCol)
            drawCloudCluster(w * 0.82f, h * 0.30f, h * 0.07f, cloudCol)
            // Gentle rolling pastel hill silhouettes at bottom edge
            drawCircle(
                color = Color(0x337ED957),
                radius = w * 0.42f,
                center = Offset(w * 0.18f, h * 1.48f)
            )
            drawCircle(
                color = Color(0x386FD14E),
                radius = w * 0.46f,
                center = Offset(w * 0.82f, h * 1.52f)
            )
        }
        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCloudCluster(
    cx: Float,
    cy: Float,
    r: Float,
    color: Color
) {
    drawCircle(color, radius = r, center = Offset(cx, cy))
    drawCircle(color, radius = r * 0.78f, center = Offset(cx - r * 0.85f, cy + r * 0.18f))
    drawCircle(color, radius = r * 0.72f, center = Offset(cx + r * 0.88f, cy + r * 0.20f))
    drawRoundRect(
        color = color,
        topLeft = Offset(cx - r * 1.45f, cy + r * 0.1f),
        size = Size(r * 2.9f, r * 0.8f),
        cornerRadius = CornerRadius(r * 0.4f, r * 0.4f)
    )
}

/**
 * Glossy 3D candy jelly button modeled after Carrot Fantasy 4 buttons:
 * thick chocolate outline, darker bottom bevel lip, vivid gradient fill, top specular white shine.
 */
@Composable
fun CarrotJellyButton(
    onClick: () -> Unit,
    topColor: Color,
    bottomColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = 18.dp,
    borderWidth: Dp = 1.6.dp,
    borderColor: Color = ChocoOutline.copy(alpha = 0.9f),
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val effTop = if (enabled) topColor else lerp(topColor, CreamCard, 0.72f)
    val effBottom = if (enabled) bottomColor else lerp(bottomColor, CreamBorder, 0.68f)
    val effBorder = if (enabled) borderColor else Color(0xFFA0907B)
    val bevelColor = if (enabled) bottomColor.copy(alpha = 0.95f) else lerp(bottomColor, Color(0xFFB5A792), 0.75f)

    Box(
        modifier = modifier
            .shadow(3.dp, shape)
            .clip(shape)
            .background(bevelColor)
            .border(borderWidth, effBorder, shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Raised glossy inner body leaving a crisp 3.5dp bottom bevel without collapsing wrap-content width!
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = 3.5.dp)
                .clip(RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(6.dp)))
                .background(Brush.verticalGradient(listOf(effTop, effBottom)))
        ) {
            // Top candy specular highlight strip
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.38f)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x66FFFFFF), Color(0x0DFFFFFF))
                        )
                    )
            )
        }
        Row(
            modifier = Modifier
                .padding(contentPadding)
                .padding(bottom = 3.5.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

/**
 * Playful glossy candy tile used on the Lobby right-hand menu grid.
 */
@Composable
fun CarrotLobbyCandyTile(
    title: String,
    subtitle: String,
    topColor: Color,
    bottomColor: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeDot: Boolean = false,
    compact: Boolean = false
) {
    val shape = RoundedCornerShape(if (compact) 18.dp else 22.dp)
    Box(
        modifier = modifier
            .shadow(3.dp, shape)
            .clip(shape)
            .background(bottomColor)
            .border(1.6.dp, ChocoOutline.copy(alpha = 0.88f), shape)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 4.dp)
                .clip(RoundedCornerShape(if (compact) 14.dp else 18.dp))
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
        ) {
            // Glossy top highlight band
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.38f)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.verticalGradient(listOf(Color(0x70FFFFFF), Color(0x08FFFFFF))))
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (compact) 8.dp else 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compact) 5.dp else 7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 30.dp else 36.dp)
                        .clip(CircleShape)
                        .background(Color(0xEEFFFFFF))
                        .border(1.5.dp, ChocoOutline.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = title,
                        tint = bottomColor,
                        modifier = Modifier.size(if (compact) 18.dp else 21.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        title,
                        color = Color.White,
                        style = (if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleSmall)
                            .copy(fontWeight = FontWeight.Black),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        subtitle,
                        color = Color(0xF0FFFDF5),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 9.sp else 10.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (badgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF3B4E))
                    .border(2.dp, Color.White, CircleShape)
            )
        }
    }
}

/**
 * Warm cream storybook card with honey-wood or custom rounded border and soft bottom lip.
 */
@Composable
fun CarrotCreamCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CreamCard,
    borderColor: Color = CreamBorder,
    borderWidth: Dp = 1.25.dp,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape: Shape = RoundedCornerShape(cornerRadius)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            color = containerColor,
            shape = shape,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = 3.dp,
            modifier = modifier
        ) {
            Box(content = content)
        }
    } else {
        Surface(
            color = containerColor,
            shape = shape,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = 2.dp,
            modifier = modifier
        ) {
            Box(content = content)
        }
    }
}

/**
 * Bright bubbly cream resource capsule for Lobby, Battle HUD, and Hub headers.
 */
@Composable
fun CarrotResourcePill(
    icon: ImageVector,
    value: String,
    label: String,
    iconTint: Color,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        color = Color(0xF8FFFDF5),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.25.dp, ChocoOutline.copy(alpha = 0.88f)),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 7.dp else 9.dp,
                vertical = if (compact) 3.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 16.dp else 20.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(if (compact) 12.dp else 14.dp)
                )
            }
            Text(
                value,
                color = ChocoInk,
                style = (if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge)
                    .copy(fontWeight = FontWeight.Black),
                maxLines = 1
            )
        }
    }
}
