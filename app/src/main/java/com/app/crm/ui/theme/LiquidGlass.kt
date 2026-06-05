package com.app.crm.ui.theme

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.drawPlainBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.opacity
import com.kyant.backdrop.effects.vibrancy

@Composable
fun rememberScreenBackdrop(): LayerBackdrop {
    return rememberLayerBackdrop()
}

@Composable
fun LiquidGlassCard(
    backdrop: LayerBackdrop,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color = Color.White,
    tintAlpha: Float = 0.4f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    blur(radius = 20f, edgeTreatment = TileMode.Clamp)
                    vibrancy()
                    lens(
                        refractionHeight = 10f.dp.toPx(),
                        refractionAmount = 22f.dp.toPx(),
                        chromaticAberration = true
                    )
                    opacity(alpha = 0.85f)
                },
                onDrawSurface = {
                    drawRect(Color.White.copy(alpha = 0.52f))
                    drawRect(tintColor.copy(alpha = tintAlpha * 0.45f))
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            center = Offset(
                                x = size.width * 0.35f,
                                y = size.height * 0.2f
                            ),
                            radius = size.width * 0.65f
                        )
                    )
                }
            ),
        content = content
    )
}

@Composable
fun LiquidGlassPanel(
    backdrop: LayerBackdrop,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .drawPlainBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    blur(radius = 28f, edgeTreatment = TileMode.Clamp)
                    vibrancy()
                    lens(
                        refractionHeight = 12f.dp.toPx(),
                        refractionAmount = 24f.dp.toPx(),
                        chromaticAberration = true
                    )
                    opacity(alpha = 0.82f)
                },
                onDrawSurface = {
                    drawRect(Color.White.copy(alpha = 0.68f))
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.25f),
                                Color.Transparent
                            ),
                            endY = size.height * 0.35f
                        )
                    )
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.12f),
                                Color.Transparent,
                                Color.White.copy(alpha = 0.08f)
                            )
                        )
                    )
                }
            ),
        content = content
    )
}

@Composable
fun GlassTopBar(
    backdrop: LayerBackdrop,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    title: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(top = 8.dp, bottom = 8.dp)
    ) {
        LiquidGlassPanel(
            backdrop = backdrop,
            shape = RoundedCornerShape(36.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                navigationIcon()
                Box(
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    title()
                }
                actions()
            }
        }
    }
}

@Composable
fun LiquidGlassDropdownPanel(
    backdrop: LayerBackdrop,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .drawPlainBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    blur(radius = 80f, edgeTreatment = TileMode.Clamp)
                    vibrancy()
                    opacity(alpha = 0.99f)
                },
                onDrawSurface = {
                    drawRect(Color(0xFF1A1A26).copy(alpha = 0.92f))

                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.05f),
                                Color.Transparent
                            ),
                            endY = 100f
                        )
                    )
                }
            )
            .border(1.dp, Color.White.copy(alpha = 0.1f), shape)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp),
            content = content
        )
    }
}
