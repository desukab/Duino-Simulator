package com.bulugupilli.learnarduino.sim

import com.bulugupilli.learnarduino.data.SimType

data class SimInputs(
    var buttonPressed: Boolean = false,
    var pot: Int = 512,
    var distanceCm: Int = 40,
    var tempC: Float = 24.5f,
    var humidity: Int = 60,
    var light: Int = 700,
    var servoTarget: Int = 90,
    var motorSpeed: Int = 180,
    var rgbR: Int = 255, var rgbG: Int = 128, var rgbB: Int = 0,
    var irCode: String = "—",
    var sevDigit: Int = 0,
    var moisture: Int = 45,
    var force: Int = 300,
    var pianoNote: String = "—",
    var stepperSteps: Int = 0,
    var servoOverride: Float? = null
)

data class SimOutputs(
    val ledOn: Boolean = false,
    val ledBrightness: Float = 0f,
    val redOn: Boolean = false, val yellowOn: Boolean = false, val greenOn: Boolean = false,
    val servoAngle: Float = 90f,
    val motorSpeedOut: Int = 0,
    val buzzerOn: Boolean = false,
    val lcdLine1: String = "", val lcdLine2: String = "",
    val status: String = ""
)

fun computeOutputs(sim: SimType, inputs: SimInputs, tick: Long, params: Map<String, Int>): SimOutputs {
    val delay = (params["delay"] ?: 500).coerceAtLeast(1)
    return when (sim) {
        SimType.BOARD -> SimOutputs(status = "Arduino Uno — USB · ATmega328P · Digital 0–13 · Analog A0–A5 · 5V / GND")
        SimType.BLINK -> {
            val phase = (tick * 100 / delay) % 2 == 0L
            SimOutputs(ledOn = phase, ledBrightness = if (phase) 1f else 0f, status = if (phase) "LED ON" else "LED OFF")
        }
        SimType.BUTTON -> SimOutputs(ledOn = inputs.buttonPressed, ledBrightness = if (inputs.buttonPressed) 1f else 0f, status = if (inputs.buttonPressed) "Button PRESSED" else "Button released")
        SimType.POT -> SimOutputs(ledOn = inputs.pot > 20, ledBrightness = inputs.pot / 1023f, status = "Pot ${inputs.pot} -> brightness ${(inputs.pot * 255 / 1023)}/255")
        SimType.RGB -> SimOutputs(ledOn = true, ledBrightness = 1f, status = "RGB(${inputs.rgbR}, ${inputs.rgbG}, ${inputs.rgbB})")
        SimType.LDR -> {
            val threshold = params["delay"] ?: 400
            val on = inputs.light < threshold
            SimOutputs(ledOn = on, ledBrightness = if (on) 1f else 0f, status = if (on) "Dark — night light ON" else "Bright — night light OFF")
        }
        SimType.ULTRASONIC -> SimOutputs(ledOn = inputs.distanceCm < 15, ledBrightness = if (inputs.distanceCm < 15) 1f else 0f, status = "Distance ${inputs.distanceCm} cm (echo ${inputs.distanceCm * 58} us)")
        SimType.BUZZER -> {
            val phase = (tick * 100 / (params["delay"] ?: 300)) % 2 == 0L
            SimOutputs(buzzerOn = phase, status = if (phase) "Playing note" else "Rest")
        }
        SimType.PIANO -> SimOutputs(buzzerOn = inputs.pianoNote != "—", status = if (inputs.pianoNote == "—") "Tap a key" else "Playing ${inputs.pianoNote}")
        SimType.MOTOR -> SimOutputs(motorSpeedOut = inputs.motorSpeed, status = "Motor ${inputs.motorSpeed}/255 via TIP120")
        SimType.TMP36 -> {
            val fan = inputs.tempC > (params["delay"] ?: 30)
            SimOutputs(motorSpeedOut = if (fan) 200 else 0, lcdLine1 = "Temp: ${inputs.tempC} C", lcdLine2 = if (fan) "Fan ON" else "Fan OFF", status = "TMP36 ${inputs.tempC}°C — fan ${if (fan) "ON" else "OFF"}")
        }
        SimType.SERVO -> {
            // Lesson: sweep by tick (only advances while Run is on).
            // Playground: code/slider override wins, so servo.write() in
            // the user's code actually moves the arm.
            val angle = inputs.servoOverride ?: (tick * 100 / (params["delay"] ?: 30) % 360).let { t -> if (t < 180) t.toFloat() else (360 - t).toFloat() }
            SimOutputs(servoAngle = angle, status = "Servo ${angle.toInt()}°")
        }
        SimType.STEPPER -> SimOutputs(motorSpeedOut = 0, status = "Stepper ${inputs.stepperSteps} / 2048 steps per turn")
        SimType.PLANT -> SimOutputs(lcdLine1 = "Moisture: ${inputs.moisture}%", lcdLine2 = if (inputs.moisture < (params["delay"] ?: 30)) "Water me!" else "Happy plant", status = "Soil moisture ${inputs.moisture}%")
        SimType.FORCE -> {
            val angle = inputs.force * 180f / 1023f
            val bell = inputs.force > (params["delay"] ?: 700)
            SimOutputs(servoAngle = angle, buzzerOn = bell, status = "Force ${inputs.force} — meter ${angle.toInt()}°${if (bell) " — BELL!" else ""}")
        }
        SimType.PARKING -> {
            val (r, y, g) = when {
                inputs.distanceCm > 30 -> Triple(false, false, true)
                inputs.distanceCm > 15 -> Triple(false, true, false)
                else -> Triple(true, false, false)
            }
            SimOutputs(redOn = r, yellowOn = y, greenOn = g, status = if (r) "RED — stop! <=15 cm" else if (y) "YELLOW — 16–30 cm" else "GREEN — >30 cm, clear")
        }
    }
}

fun serialLine(sim: SimType, inputs: SimInputs, outputs: SimOutputs): String = when (sim) {
    SimType.BOARD -> "Uno ready — Digital 0-13, Analog A0-A5"
    SimType.BLINK -> if (outputs.ledOn) "LED ON" else "LED OFF"
    SimType.BUTTON -> "Button: " + if (inputs.buttonPressed) "PRESSED" else "RELEASED"
    SimType.POT -> "Pot value: ${inputs.pot} -> brightness ${(inputs.pot * 255 / 1023)}"
    SimType.RGB -> outputs.status
    SimType.LDR -> "Light: ${inputs.light} -> LED ${if (outputs.ledOn) "ON" else "OFF"}"
    SimType.ULTRASONIC -> "Distance: ${inputs.distanceCm} cm"
    SimType.BUZZER -> "Note: ${if (outputs.buzzerOn) "playing" else "rest"}"
    SimType.PIANO -> "Piano note: ${inputs.pianoNote}"
    SimType.MOTOR -> "Motor speed: ${inputs.motorSpeed}"
    SimType.TMP36 -> "Temp: ${inputs.tempC} C"
    SimType.SERVO -> "Servo angle: ${outputs.servoAngle.toInt()}"
    SimType.STEPPER -> "Stepper steps: ${inputs.stepperSteps}"
    SimType.PLANT -> "Moisture: ${inputs.moisture}%"
    SimType.FORCE -> "Force: ${inputs.force}"
    SimType.PARKING -> outputs.status
}

data class ParsedCode(
    val delays: List<Int> = emptyList(),
    val servoAngle: Int? = null,
    val toneFreq: Int? = null,
    val analogValue: Int? = null,
    val serialMessages: List<String> = emptyList(),
    val hasBlinkPattern: Boolean = false
)

fun parseArduinoCode(code: String): ParsedCode {
    val delays = Regex("""delay\s*\(\s*(\d+)""").findAll(code).map { it.groupValues[1].toInt() }.toList()
    val servo = Regex("""servo\.write\s*\(\s*(\d+)""").find(code)?.groupValues?.get(1)?.toInt()
    val tone = Regex("""tone\s*\(\s*\d+\s*,\s*(\d+)""").find(code)?.groupValues?.get(1)?.toInt()
    val analog = Regex("""analogWrite\s*\(\s*\d+\s*,\s*(\d+)""").find(code)?.groupValues?.get(1)?.toInt()
    val msgs = Regex("""Serial\.println\s*\(\s*"([^"]*)"""").findAll(code).map { it.groupValues[1] }.toList()
    val blink = code.contains("digitalWrite") && code.contains("HIGH") && code.contains("LOW") && delays.isNotEmpty()
    return ParsedCode(delays, servo, tone, analog, msgs, blink)
}
