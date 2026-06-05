@file:Suppress("FunctionName")

package com.app.crm.ui.theme


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
private fun GlassDemoCard(
    alpha: Float,
    blur: Float,
    refraction: Float,
    cornerRadius: Float,
    noise: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(cornerRadius.dp))
            .background(
                Color.White.copy(alpha = alpha.coerceIn(0f, 1f))
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "alpha=%.2f | blur=%.0f | refr=%.2f | noise=%.2f"
                .format(alpha, blur, refraction, noise)
        )
    }
}

@Composable
private fun SliderControl(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("$label: ${"%.2f".format(value)}")
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range
        )
    }
}

@Composable
fun LiquidGlassLiveTunerPreviewScreen() {
    var alpha by remember { mutableFloatStateOf(0.22f) }
    var blur by remember { mutableFloatStateOf(28f) }
    var refraction by remember { mutableFloatStateOf(1.15f) }
    var radius by remember { mutableFloatStateOf(28f) }
    var noise by remember { mutableFloatStateOf(0.08f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101114))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassDemoCard(
            alpha = alpha,
            blur = blur,
            refraction = refraction,
            cornerRadius = radius,
            noise = noise
        )

        Card {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SliderControl("Transparency", alpha, 0f..1f) { alpha = it }
                SliderControl("Blur", blur, 0f..80f) { blur = it }
                SliderControl("Refraction", refraction, 0.8f..2f) { refraction = it }
                SliderControl("Radius", radius, 0f..48f) { radius = it }
                SliderControl("Noise", noise, 0f..0.3f) { noise = it }
            }
        }
    }
}

@Preview(
    name = "Liquid Glass Live Tuner",
    showBackground = true,
    backgroundColor = 0xFF101114,
    widthDp = 420,
    heightDp = 900,
    showSystemUi = true
)
@Composable
fun Preview_LiquidGlassLiveTuner() {
    MaterialTheme {
        LiquidGlassLiveTunerPreviewScreen()
    }
}

@Preview(name = "Soft Glass")
@Composable
fun Preview_SoftGlassPreset() {
    MaterialTheme {
        GlassDemoCard(
            alpha = 0.18f,
            blur = 20f,
            refraction = 1.05f,
            cornerRadius = 24f,
            noise = 0.04f,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Strong Refraction")
@Composable
fun Preview_StrongRefractionPreset() {
    MaterialTheme {
        GlassDemoCard(
            alpha = 0.28f,
            blur = 42f,
            refraction = 1.6f,
            cornerRadius = 32f,
            noise = 0.12f,
            modifier = Modifier.padding(16.dp)
        )
    }
}
