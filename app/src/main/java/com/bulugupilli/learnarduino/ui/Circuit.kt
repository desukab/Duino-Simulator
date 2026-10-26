package com.bulugupilli.learnarduino.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bulugupilli.learnarduino.data.SimType
import com.bulugupilli.learnarduino.sim.SimInputs
import com.bulugupilli.learnarduino.sim.SimOutputs
import kotlin.math.cos
import kotlin.math.sin

// Touch-first 2D board: pinch to zoom, drag to pan, tap the button.
// No keyboard, no mouse, no WASD — this is the website's biggest mobile gap.
@Composable
fun CircuitBoard(
    sim: SimType,
    inputs: SimInputs,
    outputs: SimOutputs,
    onButtonTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    val measurer = rememberTextMeasurer()
    Box(modifier.background(Color(0xFF0F172A))) {
        Canvas(
            modifier = Modifier.fillMaxWidth().height(300.dp)
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(0.7f, 2.5f)
                        offset += pan
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        // Button zone in board coordinates (approx, after pan/zoom).
                        val bx = (pos.x - offset.x) / scale
                        val by = (pos.y - offset.y) / scale
                        if (bx in 640f..760f && by in 120f..240f) onButtonTap()
                    }
                }
        ) {
            withTransform({ translate(offset.x, offset.y); scale(scale, scale, Offset.Zero) }) {
                drawBoard(this, sim, inputs, outputs, measurer)
            }
        }
        Text("Pinch to zoom · Drag to pan · Tap the button", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(8.dp))
    }
}

private fun drawBoard(
    scope: DrawScope, sim: SimType, inputs: SimInputs, outputs: SimOutputs, measurer: androidx.compose.ui.text.TextMeasurer
) {
    val w = scope.size.width
    // Arduino Uno outline (left)
    scope.drawRect(Color(0xFF0E7490), Offset(20f, 40f), androidx.compose.ui.geometry.Size(300f, 420f))
    scope.drawText(measurer, "ARDUINO UNO", Offset(40f, 70f), TextStyle(color = Color.White, fontSize = 22.sp))
    scope.drawText(measurer, "Pin 13 · 9 · 2 · A0", Offset(40f, 110f), TextStyle(color = Color.White, fontSize = 18.sp))
    scope.drawText(measurer, "5V · GND", Offset(40f, 150f), TextStyle(color = Color.White, fontSize = 18.sp))
    // Breadboard (centre)
    scope.drawRect(Color(0xFFE2E8F0), Offset(360f, 40f), androidx.compose.ui.geometry.Size(240f, 420f))
    scope.drawText(measurer, "Breadboard", Offset(380f, 70f), TextStyle(color = Color.Black, fontSize = 20.sp))
    // Wires (schematic, labelled)
    scope.drawLine(Color.Yellow, Offset(320f, 200f), Offset(360f, 200f), strokeWidth = 6f)
    scope.drawLine(Color.Red, Offset(320f, 260f), Offset(360f, 260f), strokeWidth = 6f)
    // Component area (right) — the part that actually animates
    scope.drawRect(Color(0xFF1E293B), Offset(640f, 40f), androidx.compose.ui.geometry.Size(340f, 420f))
    scope.drawText(measurer, "Virtual component (free)", Offset(660f, 70f), TextStyle(color = Color.LightGray, fontSize = 18.sp))
    when (sim) {
        SimType.BOARD -> {
            scope.drawText(measurer, "USB", Offset(660f, 150f), TextStyle(color = Color.White, fontSize = 24.sp))
            scope.drawText(measurer, "ATmega328P", Offset(660f, 200f), TextStyle(color = Color.White, fontSize = 24.sp))
            scope.drawText(measurer, "Digital 0-13  ·  Analog A0-A5", Offset(660f, 250f), TextStyle(color = Color.LightGray, fontSize = 20.sp))
            scope.drawText(measurer, "5V  ·  3.3V  ·  GND", Offset(660f, 300f), TextStyle(color = Color.LightGray, fontSize = 20.sp))
        }
        SimType.BLINK, SimType.BUTTON, SimType.POT, SimType.LDR -> {
            val cx = 810f; val cy = 240f
            val col = if (outputs.ledOn) Color.Yellow else Color(0xFF475569)
            scope.drawCircle(col, 70f, Offset(cx, cy))
            if (outputs.ledBrightness > 0.02f) scope.drawCircle(Color.Yellow.copy(alpha = outputs.ledBrightness * 0.3f), 110f, Offset(cx, cy))
            scope.drawText(measurer, outputs.status, Offset(660f, 380f), TextStyle(color = Color.White, fontSize = 20.sp))
            if (sim == SimType.BUTTON) {
                scope.drawRect(if (inputs.buttonPressed) Color.Green else Color.Red, Offset(640f, 120f), androidx.compose.ui.geometry.Size(120f, 120f))
                scope.drawText(measurer, "BUTTON — TAP", Offset(650f, 270f), TextStyle(color = Color.White, fontSize = 18.sp))
            }
        }
        SimType.PARKING -> {
            listOf(Triple(720f, outputs.redOn, Color.Red), Triple(810f, outputs.yellowOn, Color.Yellow), Triple(900f, outputs.greenOn, Color.Green)).forEach { (x, on, c) ->
                scope.drawCircle(if (on) c else Color(0xFF475569), 45f, Offset(x, 240f))
            }
            scope.drawText(measurer, outputs.status, Offset(660f, 380f), TextStyle(color = Color.White, fontSize = 20.sp))
        }
        SimType.RGB -> {
            scope.drawCircle(Color(inputs.rgbR, inputs.rgbG, inputs.rgbB), 80f, Offset(810f, 240f))
            scope.drawText(measurer, outputs.status, Offset(660f, 380f), TextStyle(color = Color.White, fontSize = 20.sp))
        }
        SimType.BUZZER, SimType.PIANO -> {
            scope.drawCircle(Color(0xFF334155), 70f, Offset(810f, 240f))
            if (outputs.buzzerOn) {
                scope.drawCircle(Color.Cyan, 100f, Offset(810f, 240f))
                scope.drawText(measurer, "♪ ♫", Offset(770f, 240f), TextStyle(color = Color.White, fontSize = 32.sp))
            }
            scope.drawText(measurer, outputs.status, Offset(660f, 380f), TextStyle(color = Color.White, fontSize = 20.sp))
        }
        SimType.SERVO, SimType.FORCE -> {
            val a = Math.toRadians((outputs.servoAngle - 90).toDouble())
            val x2 = 810f + (cos(a) * 130).toFloat(); val y2 = 240f + (sin(a) * 130).toFloat()
            scope.drawLine(Color.White, Offset(810f, 240f), Offset(x2, y2), strokeWidth = 14f)
            scope.drawCircle(Color(0xFFFFA500), 40f, Offset(810f, 240f))
            scope.drawText(measurer, outputs.status, Offset(660f, 380f), TextStyle(color = Color.White, fontSize = 20.sp))
        }
        SimType.MOTOR, SimType.STEPPER -> {
            scope.drawCircle(Color(0xFF334155), 80f, Offset(810f, 240f))
            val a = Math.toRadians((inputs.stepperSteps % 360).toDouble())
            scope.drawLine(Color.White, Offset(810f, 240f), Offset(810f + (cos(a) * 70).toFloat(), 240f + (sin(a) * 70).toFloat()), strokeWidth = 10f)
            scope.drawText(measurer, outputs.status, Offset(660f, 380f), TextStyle(color = Color.White, fontSize = 20.sp))
        }
        SimType.TMP36, SimType.PLANT -> {
            scope.drawRect(Color(0xFF065F46), Offset(660f, 150f), androidx.compose.ui.geometry.Size(300f, 180f))
            scope.drawText(measurer, outputs.lcdLine1, Offset(680f, 210f), TextStyle(color = Color.Green, fontSize = 22.sp))
            scope.drawText(measurer, outputs.lcdLine2, Offset(680f, 260f), TextStyle(color = Color.Green, fontSize = 22.sp))
            scope.drawText(measurer, outputs.status, Offset(660f, 380f), TextStyle(color = Color.White, fontSize = 20.sp))
        }
        else -> {
            scope.drawText(measurer, outputs.status, Offset(660f, 200f), TextStyle(color = Color.White, fontSize = 22.sp))
            scope.drawText(measurer, "Use the sliders / buttons below", Offset(660f, 260f), TextStyle(color = Color.LightGray, fontSize = 18.sp))
        }
    }
    @Suppress("UNUSED_VARIABLE") val unused = w
}
