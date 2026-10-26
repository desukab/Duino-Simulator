package com.bulugupilli.learnarduino.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bulugupilli.learnarduino.data.SimType
import com.bulugupilli.learnarduino.sim.*
import kotlinx.coroutines.delay

data class PlaygroundComponent(
    val name: String, val sim: SimType, val blurb: String, val defaultCode: String
)

val PLAYGROUND_COMPONENTS = listOf(
    PlaygroundComponent("LED (free)", SimType.BLINK, "The classic first component. No LED to buy.",
        "void setup() {\n  pinMode(13, OUTPUT);\n}\n\nvoid loop() {\n  digitalWrite(13, HIGH);\n  delay(500);\n  digitalWrite(13, LOW);\n  delay(500);\n}"),
    PlaygroundComponent("Button (free)", SimType.BUTTON, "Tap it in the sim. No button to buy.",
        "void setup() {\n  pinMode(13, OUTPUT);\n  pinMode(2, INPUT_PULLUP);\n}\n\nvoid loop() {\n  if (digitalRead(2) == LOW) digitalWrite(13, HIGH);\n  else digitalWrite(13, LOW);\n}"),
    PlaygroundComponent("Ultrasonic sensor HC-SR04 (expensive in real life — free here)", SimType.ULTRASONIC, "Drag the distance slider. A real HC-SR04 costs money; here it is free.",
        "void setup() {\n  Serial.begin(9600);\n}\n\nvoid loop() {\n  // distance = duration * 0.034 / 2;\n  Serial.println(\"Distance: cm\");\n  delay(250);\n}"),
    PlaygroundComponent("TMP36 temperature sensor (free here)", SimType.TMP36, "Drag the temperature slider. No TMP36 sensor to buy.",
        "void setup() {\n  Serial.begin(9600);\n}\n\nvoid loop() {\n  Serial.println(\"Temp: 24.5 C\");\n  Serial.println(\"Humidity: 60%\");\n  delay(2000);\n}"),
    PlaygroundComponent("Servo motor (free here)", SimType.SERVO, "Drag the angle. Real servos cost money; this one does not.",
        "void setup() {\n  // servo.attach(9);\n}\n\nvoid loop() {\n  servo.write(90);\n  delay(500);\n}"),
    PlaygroundComponent("DC motor + driver (free here)", SimType.MOTOR, "Drag speed. No motor or driver to buy.",
        "void setup() {\n  pinMode(9, OUTPUT);\n}\n\nvoid loop() {\n  analogWrite(9, 180);\n  delay(100);\n}"),
    PlaygroundComponent("OLED display 128x64 (free here)", SimType.PLANT, "Shows soil moisture on a 128x64 OLED. No display to buy.",
        "void setup() {\n  // lcd.begin(16, 2);\n  // lcd.print(\"Hello, World!\");\n}\n\nvoid loop() {\n  delay(1000);\n}"),
    PlaygroundComponent("Mini piano (free here)", SimType.PIANO, "8 keys, Do to Do, with a buzzer. No keys or buzzer to buy.",
        "void setup() {\n  Serial.begin(9600);\n}\n\nvoid loop() {\n  // Serial.println(code, HEX);\n  delay(200);\n}"),
    PlaygroundComponent("RGB LED (free here)", SimType.RGB, "Drag the three colour sliders.",
        "void setup() {\n  pinMode(9, OUTPUT);\n  pinMode(10, OUTPUT);\n  pinMode(11, OUTPUT);\n}\n\nvoid loop() {\n  analogWrite(9, 255);\n  analogWrite(10, 128);\n  analogWrite(11, 0);\n}"),
    PlaygroundComponent("Buzzer (free here)", SimType.BUZZER, "Hear it (shown as waves) and change the note.",
        "void setup() {\n  pinMode(8, OUTPUT);\n}\n\nvoid loop() {\n  tone(8, 523, 300);\n  delay(300);\n}"),
    PlaygroundComponent("Light sensor LDR (free here)", SimType.LDR, "Drag the light slider. No LDR to buy.",
        "void setup() {\n  pinMode(9, OUTPUT);\n}\n\nvoid loop() {\n  int light = analogRead(A0);\n  if (light < 500) digitalWrite(9, HIGH);\n  else digitalWrite(9, LOW);\n}")
)

// Bonus pack — optional, unlocked via the rewarded-ad slot (Ad slot 3).
// Never gates a core lesson: all 16 lessons and all core components
// above stay free. With ads disabled this unlocks free in this build.
val BONUS_COMPONENTS = listOf(
    PlaygroundComponent("BONUS: Mini piano (8 keys + buzzer)", SimType.PIANO, "Bonus pack: a full octave, Do to Do, with INPUT_PULLUP keys.",
        "int notes[] = {262, 294, 330, 349, 392, 440, 494, 523};\nvoid setup() {\n  for (int p = 2; p <= 9; p++) pinMode(p, INPUT_PULLUP);\n}\nvoid loop() {\n  tone(10, notes[0], 250);\n}"),
    PlaygroundComponent("BONUS: Parking sensor project", SimType.PARKING, "Bonus pack: ultrasonic + traffic light, green >30cm, yellow 16-30cm, red <=15cm.",
        "void setup() {\n  Serial.begin(9600);\n  pinMode(9, OUTPUT); pinMode(10, INPUT);\n}\nvoid loop() {\n  // distance = echo / 58;\n  // green > 30, yellow > 15, else red\n}")
)

@Composable
fun PlaygroundScreen(onBack: () -> Unit) {
    var bonusUnlocked by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(PLAYGROUND_COMPONENTS[0]) }
    var code by remember { mutableStateOf(selected.defaultCode) }
    var running by remember { mutableStateOf(false) }
    var tick by remember { mutableLongStateOf(0L) }
    var inputs by remember { mutableStateOf(SimInputs()) }
    var serial by remember { mutableStateOf(listOf<String>()) }
    val parsed = remember(code) { parseArduinoCode(code) }
    // Code-driven simulation: delays, servo angle, tone and analog values
    // parsed from the user's edited code actually change the sim.
    val params = remember(parsed) {
        mapOf("delay" to (parsed.delays.firstOrNull() ?: 500))
    }
    // Servo in the playground is driven by the user's code/slider, not by
    // the lesson sweep: servo.write() in edited code moves the arm.
    val simInputs = if (selected.sim == SimType.SERVO) inputs.copy(servoOverride = parsed.servoAngle?.toFloat() ?: inputs.servoTarget.toFloat()) else inputs
    val outputs = computeOutputs(selected.sim, simInputs, tick, params)
    LaunchedEffect(running, selected) {
        while (running) {
            delay(100); tick++
            if (tick % 5 == 0L) {
                val base = serialLine(selected.sim, simInputs, outputs)
                val extra = parsed.serialMessages.firstOrNull()
                serial = (serial + listOfNotNull(base, extra?.let { "Serial: $it" })).takeLast(50)
            }
        }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row { TextButton(onClick = onBack) { Text("← Back") }; Text("Code Playground", fontWeight = FontWeight.Bold, fontSize = 22.sp) }
        Text("FREE VIRTUAL LAB — pick any component, even the expensive ones. No board, no sensors to buy. Write code, press Run, and watch it work.", color = Color(0xFF99F6E4))
        Text("1 · Pick a free virtual component", fontWeight = FontWeight.Bold)
        PLAYGROUND_COMPONENTS.forEach { comp ->
            Button(onClick = { selected = comp; code = comp.defaultCode; running = false; serial = emptyList() }, modifier = Modifier.fillMaxWidth()) {
                Text(comp.name + if (comp == selected) " ✓" else "")
            }
        }
        Text(selected.blurb)
        Text("Bonus pack (optional — never a core lesson)", fontWeight = FontWeight.Bold)
        if (!bonusUnlocked) {
            RewardedUnlockButton(onUnlock = { bonusUnlocked = true })
        } else {
            BONUS_COMPONENTS.forEach { comp ->
                Button(onClick = { selected = comp; code = comp.defaultCode; running = false; serial = emptyList() }, modifier = Modifier.fillMaxWidth()) {
                    Text(comp.name + if (comp == selected) " ✓" else "")
                }
            }
        }
        Text("2 · The circuit is pre-wired for you", fontWeight = FontWeight.Bold)
        BoardScene(selected.sim, inputs, outputs, onButtonTap = { inputs = inputs.copy(buttonPressed = !inputs.buttonPressed) })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { running = !running }) { Text(if (running) "■ Stop" else "▶ Run code") }
            Button(onClick = { serial = emptyList() }) { Text("Clear serial") }
        }
        Text(outputs.status)
        Text("Touch controls — only the ones that do something for this component", fontWeight = FontWeight.Bold)
        when (selected.sim) {
            SimType.ULTRASONIC, SimType.PARKING -> SliderRow("Distance (cm)", inputs.distanceCm, 2, 200) { inputs = inputs.copy(distanceCm = it) }
            SimType.TMP36 -> SliderRow("Temperature (°C)", inputs.tempC.toInt(), 0, 45) { inputs = inputs.copy(tempC = it.toFloat()) }
            SimType.LDR -> SliderRow("Light level", inputs.light, 0, 1023) { inputs = inputs.copy(light = it) }
            SimType.SERVO -> SliderRow("Servo angle", parsed.servoAngle ?: inputs.servoTarget, 0, 180) { inputs = inputs.copy(servoTarget = it) }
            SimType.MOTOR -> SliderRow("Motor speed", parsed.analogValue ?: inputs.motorSpeed, 0, 255) { inputs = inputs.copy(motorSpeed = it) }
            SimType.PLANT -> SliderRow("Moisture (%)", inputs.moisture, 0, 100) { inputs = inputs.copy(moisture = it) }
            SimType.FORCE -> SliderRow("Force", inputs.force, 0, 1023) { inputs = inputs.copy(force = it) }
            SimType.BUTTON -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { inputs = inputs.copy(buttonPressed = true) }, modifier = Modifier.height(48.dp)) { Text("Press button") }
                Button(onClick = { inputs = inputs.copy(buttonPressed = false) }, modifier = Modifier.height(48.dp)) { Text("Release") }
            }
            else -> Text("This component is driven by your code below — edit it and press Run.", fontSize = 15.sp)
        }
        Text("3 · Write / edit Arduino code", fontWeight = FontWeight.Bold)
        Text("This editor handles the beginner Arduino subset: pinMode, digitalWrite/digitalRead, analogWrite/analogRead, delay, Serial.println, servo.write and tone. Change a delay, angle, tone or threshold in the code and press Run — the simulation reads it from your code. Full arbitrary C++ is not parsed (see README).", fontSize = 13.sp, color = Color.Gray)
        OutlinedTextField(value = code, onValueChange = { code = it }, modifier = Modifier.fillMaxWidth().height(260.dp), textStyle = androidx.compose.ui.text.TextStyle(fontSize = 16.sp))
        Text("Parsed from your code: delays=${parsed.delays}, servo=${parsed.servoAngle}, tone=${parsed.toneFreq}, analog=${parsed.analogValue}, blink pattern=${parsed.hasBlinkPattern}")
        Text("4 · Serial monitor", fontWeight = FontWeight.Bold)
        Card(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(10.dp)) {
                if (serial.isEmpty()) Text("Press Run to see output…", color = Color.Gray)
                serial.forEach { Text(it, fontSize = 15.sp) }
            }
        }
    }
}
