package com.bulugupilli.learnarduino.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bulugupilli.learnarduino.data.SimType
import com.bulugupilli.learnarduino.sim.SimInputs
import com.bulugupilli.learnarduino.sim.SimOutputs
import kotlin.math.*

// Website-matched board scene, recreated in our own Compose code:
// dark board, white text, red accent — the site's board presentation
// (Uno with USB, ATmega328P, digital 0–13, power, analog A0–A5
// callouts), adapted to phone: board on top, controls as big touch
// buttons below. No site code or assets are copied.
@Composable
fun BoardScene(sim: SimType, inputs: SimInputs, outputs: SimOutputs, onButtonTap: () -> Unit) {
    var iso by remember { mutableStateOf(true) }
    var scale by remember { mutableFloatStateOf(1f) }
    var flowOn by remember { mutableStateOf(false) }
    var schematicOn by remember { mutableStateOf(false) }
    // Phone-native callout: tap a part of the board to learn what it is.
    // (Desktop tiny hover labels do not work on a phone — tap replaces them.)
    var callout by remember { mutableStateOf("Tap any part of the board — USB, chip, pins — to see what it does.") }
    val measurer = rememberTextMeasurer()
    Column(Modifier.background(Color(0xFF0B0F14))) {
        Box(Modifier.background(Color(0xFF121826))) {
            Canvas(Modifier.fillMaxWidth().height(340.dp).pointerInput(Unit) {
                detectTapGestures { pos ->
                    val w = size.width.toFloat(); val h = size.height.toFloat()
                    val fx = pos.x / w; val fy = pos.y / h
                    callout = when {
                        fx < 0.25f && fy in 0.2f..0.5f -> "USB port: powers the board and uploads your code."
                        fx in 0.35f..0.65f && fy in 0.25f..0.6f -> "ATmega328P: the brain chip that runs your sketch."
                        fy < 0.25f -> "Digital pins 0–13: on/off signals for LEDs, buttons, buzzers."
                        fx > 0.75f -> "Analog pins A0–A5: read varying voltages from knobs and sensors."
                        fy > 0.75f -> "Power pins: 5V, 3.3V and GND power your circuits."
                        else -> "Arduino Uno board: every lesson uses this same board."
                    }
                }
            }) {
                if (schematicOn) drawSchematic(this, measurer) else drawUnoBoard(this, measurer, iso, scale, flowOn)
            }
            // Minimap-style overview (top-right): board outline + viewport.
            Canvas(Modifier.size(120.dp, 80.dp).padding(8.dp)) {
                drawRect(Color(0xFF1E293B), Offset(0f, 0f), androidx.compose.ui.geometry.Size(size.width, size.height))
                drawRect(Color(0xFFE5484D), Offset(10f, 10f), androidx.compose.ui.geometry.Size(size.width / scale - 20f, size.height / scale - 20f))
            }
        }
        Text(callout, color = Color(0xFF99F6E4), fontSize = 15.sp, modifier = Modifier.padding(8.dp))
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { iso = !iso }, modifier = Modifier.height(48.dp)) { Text(if (iso) "Rotate: ISO" else "Rotate: Flat") }
            Button(onClick = { scale = (scale + 0.25f).coerceAtMost(2f) }, modifier = Modifier.height(48.dp)) { Text("Zoom +") }
            Button(onClick = { scale = (scale - 0.25f).coerceAtLeast(0.75f) }, modifier = Modifier.height(48.dp)) { Text("Zoom −") }
            Button(onClick = { scale = 1f; iso = true }, modifier = Modifier.height(48.dp)) { Text("Reset view") }
        }
        Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { flowOn = !flowOn }, modifier = Modifier.height(48.dp)) { Text(if (flowOn) "Current flow: ON" else "Current flow: OFF") }
            Button(onClick = { schematicOn = !schematicOn }, modifier = Modifier.height(48.dp)) { Text(if (schematicOn) "Schematic: ON" else "Schematic: OFF") }
        }
        // Animated virtual component below the board (same screen, phone layout).
        CircuitBoard(sim, inputs, outputs, onButtonTap = onButtonTap)
    }
}

private fun drawUnoBoard(scope: DrawScope, measurer: androidx.compose.ui.text.TextMeasurer, iso: Boolean, scale: Float, flowOn: Boolean) {
    val skew = if (iso) 110f else 0f
    val ox = 60f; val oy = 90f; val w = 760f * scale; val h = 300f * scale
    val path = Path().apply {
        moveTo(ox + skew, oy); lineTo(ox + w + skew, oy); lineTo(ox + w, oy + h); lineTo(ox, oy + h); close()
    }
    scope.drawPath(path, Color(0xFF0E7490))
    scope.drawPath(path, Color(0xFFE5484D), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
    // USB port (left)
    scope.drawRect(Color(0xFF94A3B8), Offset(ox + 30f, oy + 40f), androidx.compose.ui.geometry.Size(110f, 70f))
    scope.drawText(measurer, "USB", Offset(ox + 60f, oy + 120f), TextStyle(color = Color.White, fontSize = 18.sp))
    // ATmega328P chip (centre)
    scope.drawRect(Color.Black, Offset(ox + 300f, oy + 90f), androidx.compose.ui.geometry.Size(200f, 120f))
    scope.drawText(measurer, "ATmega328P", Offset(ox + 330f, oy + 140f), TextStyle(color = Color.White, fontSize = 20.sp))
    // Digital pins 0–13 (top edge)
    scope.drawText(measurer, "Digital 0–13", Offset(ox + 300f, oy + 20f), TextStyle(color = Color.White, fontSize = 18.sp))
    // Power pins (bottom-left)
    scope.drawText(measurer, "Power: 5V · 3.3V · GND", Offset(ox + 30f, oy + h - 30f), TextStyle(color = Color.White, fontSize = 18.sp))
    // Analog A0–A5 (right edge)
    scope.drawText(measurer, "Analog A0–A5", Offset(ox + w - 170f, oy + h - 30f), TextStyle(color = Color.White, fontSize = 18.sp))
    // Power jack (bottom-right)
    scope.drawRect(Color(0xFF334155), Offset(ox + w - 140f, oy + 40f), androidx.compose.ui.geometry.Size(100f, 70f))
    scope.drawText(measurer, "Power jack", Offset(ox + w - 140f, oy + 120f), TextStyle(color = Color.White, fontSize = 16.sp))
    if (flowOn) {
        // Current flow: red dots along the power path.
        listOf(150f, 300f, 450f, 600f).forEach { x ->
            scope.drawCircle(Color(0xFFE5484D), 10f, Offset(ox + x, oy + h / 2))
        }
        scope.drawText(measurer, "5V → circuit", Offset(ox + 30f, oy + h / 2 - 20f), TextStyle(color = Color(0xFFE5484D), fontSize = 18.sp))
    }
}

private fun drawSchematic(scope: DrawScope, measurer: androidx.compose.ui.text.TextMeasurer) {
    scope.drawText(measurer, "SCHEMATIC VIEW", Offset(60f, 60f), TextStyle(color = Color.White, fontSize = 22.sp))
    scope.drawText(measurer, "UNO  [USB] — [ATmega328P] — [D0–D13] — [A0–A5] — [5V/GND]", Offset(60f, 120f), TextStyle(color = Color.LightGray, fontSize = 18.sp))
    scope.drawText(measurer, "Component wired per the lesson PINOUT tab.", Offset(60f, 170f), TextStyle(color = Color.LightGray, fontSize = 18.sp))
}
