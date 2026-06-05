package com.yourapp.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
//import com.kyant.backdrop.effects.alpha as backdropAlpha

data class GlassConfig(
    val blurRadius: Float = 20f,
    val lensEnabled: Boolean = true,
    val refractionHeight: Float = 24f,
    val refractionAmount: Float = 32f,
    val chromaticAberration: Boolean = true,
    val brightness: Float = 0.05f,
    val contrast: Float = 1.1f,
    val saturation: Float = 1.3f,
    val glassAlpha: Float = 1f,
    val cornerRadius: Float = 28f,
)

@Preview(
    name = "Liquid Glass — редактор",
    showBackground = true,
    widthDp = 420,
    heightDp = 900
)
@Composable
fun LiquidGlassEditorPreview() {
    var config by remember { mutableStateOf(GlassConfig()) }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1A1A2E))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "🔮 Liquid Glass Preview",
                color = Color.White,
                fontSize = 20.sp,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            GlassPreviewBox(config)

            GlassControlPanel(
                config = config,
                onConfigChange = { config = it }
            )
        }
    }
}

@Composable
fun GlassPreviewBox(config: GlassConfig) {
    val backdrop = rememberLayerBackdrop()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF6A0572),
                            Color(0xFF0077B6),
                            Color(0xFF00B4D8),
                        )
                    )
                )
                .layerBackdrop(backdrop)
        ) {
            repeat(5) { i ->
                Box(
                    modifier = Modifier
                        .size((40 + i * 20).dp)
                        .offset(
                            x = (i * 55 - 30).dp,
                            y = (i % 2 * 60 + 20).dp
                        )
                        .background(
                            Color.White.copy(alpha = 0.15f + i * 0.04f),
                            shape = RoundedCornerShape(50)
                        )
                )
            }
        }

        Box(
            modifier = Modifier
                .size(200.dp, 100.dp)
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { RoundedCornerShape(config.cornerRadius.dp) },
                    effects = {
                        blur(config.blurRadius)
                        if (config.lensEnabled) {
                            lens(
                                refractionHeight = config.refractionHeight,
                                refractionAmount = config.refractionAmount,
                                chromaticAberration = config.chromaticAberration,
                            )
                        }
                        colorControls(
                            brightness = config.brightness,
                            contrast = config.contrast,
                            saturation = config.saturation,
                        )
                        //backdropAlpha(config.glassAlpha)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Glass UI",
                color = Color.White,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun GlassControlPanel(
    config: GlassConfig,
    onConfigChange: (GlassConfig) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

        SectionLabel("💨 Blur")
        SliderRow("blurRadius", config.blurRadius, 0f..80f) {
            onConfigChange(config.copy(blurRadius = it))
        }

        SectionLabel("🔮 Lens (преломление)")
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Включить lens", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Switch(
                checked = config.lensEnabled,
                onCheckedChange = { onConfigChange(config.copy(lensEnabled = it)) }
            )
        }
        if (config.lensEnabled) {
            SliderRow("refractionHeight", config.refractionHeight, 0f..80f) {
                onConfigChange(config.copy(refractionHeight = it))
            }
            SliderRow("refractionAmount", config.refractionAmount, 0f..100f) {
                onConfigChange(config.copy(refractionAmount = it))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("chromaticAberration", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                Switch(
                    checked = config.chromaticAberration,
                    onCheckedChange = { onConfigChange(config.copy(chromaticAberration = it)) }
                )
            }
        }

        SectionLabel("🎨 Color Controls")
        SliderRow("brightness", config.brightness, -1f..1f) {
            onConfigChange(config.copy(brightness = it))
        }
        SliderRow("contrast", config.contrast, 0f..2f) {
            onConfigChange(config.copy(contrast = it))
        }
        SliderRow("saturation", config.saturation, 0f..2f) {
            onConfigChange(config.copy(saturation = it))
        }

        SectionLabel("👁 Прозрачность и форма")
        SliderRow("glassAlpha", config.glassAlpha, 0f..1f) {
            onConfigChange(config.copy(glassAlpha = it))
        }
        SliderRow("cornerRadius", config.cornerRadius, 0f..64f) {
            onConfigChange(config.copy(cornerRadius = it))
        }

        OutlinedButton(
            onClick = { onConfigChange(GlassConfig()) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("↺ Сбросить к дефолту", color = Color.White)
        }

        ConfigCodeBlock(config)
    }
}

@Composable
fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
            Text("%.2f".format(value), color = Color(0xFF90E0EF), fontSize = 12.sp)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text,
        color = Color.White,
        fontSize = 14.sp,
        modifier = Modifier.padding(top = 8.dp)
    )
    HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
}

@Composable
fun ConfigCodeBlock(config: GlassConfig) {
    val code = buildString {
        appendLine("// Твои настройки стекла:")
        appendLine("drawBackdrop(")
        appendLine("  backdrop = backdrop,")
        appendLine("  shape = { RoundedCornerShape(${config.cornerRadius.toInt()}.dp) },")
        appendLine("  effects = {")
        appendLine("    blur(${config.blurRadius}f)")
        if (config.lensEnabled) {
            appendLine("    lens(")
            appendLine("      refractionHeight = ${config.refractionHeight}f,")
            appendLine("      refractionAmount = ${config.refractionAmount}f,")
            appendLine("      chromaticAberration = ${config.chromaticAberration},")
            appendLine("    )")
        }
        appendLine("    colorControls(")
        appendLine("      brightness = ${config.brightness}f,")
        appendLine("      contrast = ${config.contrast}f,")
        appendLine("      saturation = ${config.saturation}f,")
        appendLine("    )")
        appendLine("    alpha(${config.glassAlpha}f)")
        appendLine("  }")
        append(")")
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0D1117),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            code,
            color = Color(0xFF8B949E),
            fontSize = 11.sp,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Preview(name = "Пресет: Frosted", showBackground = true, widthDp = 360, heightDp = 200)
@Composable
fun LiquidGlassFrostedPreview() {
    GlassPreviewScene(
        config = GlassConfig(
            blurRadius = 40f,
            lensEnabled = false,
            saturation = 1.5f,
            glassAlpha = 0.9f,
            cornerRadius = 20f,
        ),
        label = "Frosted"
    )
}

@Preview(name = "Пресет: Crystal", showBackground = true, widthDp = 360, heightDp = 200)
@Composable
fun LiquidGlassCrystalPreview() {
    GlassPreviewScene(
        config = GlassConfig(
            blurRadius = 8f,
            lensEnabled = true,
            refractionHeight = 40f,
            refractionAmount = 60f,
            chromaticAberration = true,
            saturation = 1.1f,
            glassAlpha = 1f,
            cornerRadius = 32f,
        ),
        label = "Crystal"
    )
}

@Preview(name = "Пресет: Minimal", showBackground = true, widthDp = 360, heightDp = 200)
@Composable
fun LiquidGlassMinimalPreview() {
    GlassPreviewScene(
        config = GlassConfig(
            blurRadius = 12f,
            lensEnabled = true,
            refractionHeight = 10f,
            refractionAmount = 14f,
            chromaticAberration = false,
            brightness = 0.1f,
            contrast = 1.0f,
            saturation = 1.0f,
            glassAlpha = 0.8f,
            cornerRadius = 16f,
        ),
        label = "Minimal"
    )
}

@Composable
fun GlassPreviewScene(config: GlassConfig, label: String) {
    MaterialTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(listOf(Color(0xFF6A0572), Color(0xFF0077B6)))
                ),
            contentAlignment = Alignment.Center
        ) {
            val backdrop = rememberLayerBackdrop()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    //.layerBackdrop(backdrop)
            )
            Box(
                modifier = Modifier
                    .size(160.dp, 70.dp)
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { RoundedCornerShape(config.cornerRadius.dp) },
                        effects = {
                            blur(config.blurRadius)
                            if (config.lensEnabled) {
                                lens(
                                    refractionHeight = config.refractionHeight,
                                    refractionAmount = config.refractionAmount,
                                    chromaticAberration = config.chromaticAberration,
                                )
                            }
                            colorControls(
                                brightness = config.brightness,
                                contrast = config.contrast,
                                saturation = config.saturation,
                            )
                            //backdropAlpha(config.glassAlpha)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = Color.White, fontSize = 16.sp)
            }
        }
    }
}
