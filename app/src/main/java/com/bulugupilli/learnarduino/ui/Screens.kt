package com.bulugupilli.learnarduino.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bulugupilli.learnarduino.data.LESSONS
import com.bulugupilli.learnarduino.data.Lesson
import com.bulugupilli.learnarduino.data.PINOUTS
import com.bulugupilli.learnarduino.data.SPECS
import com.bulugupilli.learnarduino.data.EXAMPLE_NOTES
import com.bulugupilli.learnarduino.data.defaultParams
import com.bulugupilli.learnarduino.data.renderedCode
import androidx.compose.foundation.ExperimentalFoundationApi
import com.bulugupilli.learnarduino.sim.SimInputs
import com.bulugupilli.learnarduino.sim.computeOutputs
import com.bulugupilli.learnarduino.sim.serialLine
import kotlinx.coroutines.delay

@Composable
fun ProgressRing(done: Int, total: Int) {
    // Animated, not an instant jump: the ring eases to the new value.
    val target = if (total == 0) 0f else done.toFloat() / total
    val animated by animateFloatAsState(target, animationSpec = IosSpring, label = "progress")
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(110.dp)) {
        CircularProgressIndicator(progress = animated, modifier = Modifier.fillMaxSize(), strokeWidth = 10.dp, color = Color(0xFFE5484D))
        Text("$done/$total", fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    completed: Set<String>,
    onOpenLesson: (Lesson) -> Unit,
    onOpenPlayground: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    val filters = listOf("All") + LESSONS.flatMap { it.tags }.distinct()
    val next = LESSONS.firstOrNull { it.id !in completed } ?: LESSONS.first()
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // In-app logo mark: flat board + chip + pins, drawn in code (no image asset, no AI art).
                Canvas(Modifier.size(44.dp)) {
                    drawRect(Color(0xFF121826), Offset(6f, 8f), androidx.compose.ui.geometry.Size(56f, 40f))
                    drawRect(Color(0xFFE5484D), Offset(6f, 8f), androidx.compose.ui.geometry.Size(56f, 40f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f))
                    drawRect(Color.White, Offset(24f, 18f), androidx.compose.ui.geometry.Size(20f, 20f))
                    drawCircle(Color(0xFFE5484D), 5f, Offset(56f, 14f))
                }
                Text("Duino Simulator", fontSize = 30.sp, fontWeight = FontWeight.Bold)
            }
            Text("Virtual Arduino Lab — No Hardware Needed", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF99F6E4))
            Text("EXPLORE · UNDERSTAND · BUILD", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE5484D))
            Text("Learn, Experiment, Play — no Arduino board needed, no sensors to buy, no money needed.", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF99F6E4))
            Text("Every lesson, every playground component, every challenge is FREE in the core app. Money must never gate learning — a student with only a phone can do everything a lab student can: offline, no account, no internet, no hardware.", fontSize = 15.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                ProgressRing(completed.size, LESSONS.size)
                Column {
                    Text("${completed.size} of ${LESSONS.size} lessons done", fontWeight = FontWeight.Bold)
                    Text("Progress is saved on this device. No account, no ads, no tracking. Works fully offline.")
                    Button(onClick = { onOpenLesson(next) }) { Text("Continue: ${next.title}") }
                }
            }
            Button(onClick = onOpenPlayground, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("🎮  Play — Code Playground (free virtual components)") }
            Button(onClick = { onOpenLesson(next) }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("📚  Learn — 16 lessons, free") }
            Button(onClick = { onOpenLesson(next) }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("🔬  Experiment — edit code & sliders, change the sim") }
            Text("Learn = the 16 lessons · Experiment = editable code + sliders that actually change the sim · Play = the Code Playground + Try-this challenges. All three are on this screen, nothing is buried.", fontSize = 14.sp, color = Color.Gray)
            OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Search lessons…") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                filters.forEach { f ->
                    FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(f) })
                }
            }
        }
        val shown = LESSONS.filter {
            (filter == "All" || it.tags.contains(filter)) &&
            (query.isBlank() || it.title.contains(query, ignoreCase = true) || it.tags.any { t -> t.contains(query, ignoreCase = true) })
        }
        if (shown.isEmpty()) {
            // Empty state: never a blank list.
            item {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No lessons match that search.", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Try a different word, or clear the filter to see all 16 lessons.")
                    Button(onClick = { query = ""; filter = "All" }) { Text("Show all lessons") }
                }
            }
        }
        items(shown.size) { index ->
            val lesson = shown[index]
            Card(modifier = Modifier.fillMaxWidth().animateItemPlacement().clickable { onOpenLesson(lesson) }) {
                Column(Modifier.padding(14.dp)) {
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(lesson.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(if (lesson.id in completed) "✓ Done" else lesson.difficulty)
                    }
                    Text(lesson.tags.joinToString(" · ") + " · ${lesson.minutes} min", color = Color.Gray)
                    Text(lesson.learn.take(140) + "…", fontSize = 14.sp)
                }
            }
            // Ad slot 1: native card in the feed, after the 5th lesson.
            // Renders nothing while ads are disabled (AdConfig.adsEnabled=false).
            if (index == 4) AdNativeCard()
        }
        // Ad slot 2: bottom banner, Home/Lessons list ONLY, as a list item
        // (never an overlay, so it can never cover content or controls).
        item { AdBannerSlot() }
        // Creator credit + About. The app's creator is @desukab.
        // The website's creator name never appears in this app.
        item {
            Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Built by @desukab", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("X: @desukab", color = Color.Gray, fontSize = 14.sp)
                Text("Duino Simulator — Virtual Arduino Lab — No Hardware Needed", fontSize = 13.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun LessonDetailScreen(lesson: Lesson, isCompleted: Boolean, onComplete: () -> Unit, onBack: () -> Unit, onSwitchLesson: (Lesson) -> Unit = {}) {
    // Site structure, phone-first: board scene on top, lesson panel
    // below with tabs OVERVIEW / PINOUT / EXAMPLE / SPECIFICATIONS,
    // then TRY IT YOURSELF (Copy + Run), then SERIAL MONITOR
    // (RUNNING/STOPPED + Stop), then a bottom lessons strip.
    // Circuits stay PRE-WIRED like the site: students never drag
    // wires to start. No WASD, no keyboard, no tiny desktop controls.
    var tab by remember(lesson.id) { mutableIntStateOf(0) }
    var running by remember(lesson.id) { mutableStateOf(false) }
    var tick by remember(lesson.id) { mutableLongStateOf(0L) }
    var inputs by remember(lesson.id) { mutableStateOf(SimInputs()) }
    var params by remember(lesson.id) { mutableStateOf(lesson.defaultParams()) }
    var serial by remember(lesson.id) { mutableStateOf(listOf<String>()) }
    var quizChoice by remember(lesson.id) { mutableIntStateOf(-1) }
    // Code display follows the editable values until the student types
    // in the box themselves — so TRY IT sliders never leave stale code.
    var codeEdited by remember(lesson.id) { mutableStateOf(false) }
    var codeText by remember(lesson.id) { mutableStateOf("") }
    val displayedCode = if (codeEdited) codeText else lesson.renderedCode(params)
    val rawOutputs = computeOutputs(lesson.sim, inputs, tick, params)
    val animatedLed by animateFloatAsState(rawOutputs.ledBrightness, animationSpec = LedFadeSpec, label = "led")
    val animatedServo by animateFloatAsState(rawOutputs.servoAngle, animationSpec = ServoSpringSpec, label = "servo")
    val animatedMotor by animateFloatAsState(rawOutputs.motorSpeedOut.toFloat(), animationSpec = MotorSpinSpec, label = "motor")
    val outputs = rawOutputs.copy(ledBrightness = animatedLed, servoAngle = animatedServo, motorSpeedOut = animatedMotor.toInt(), ledOn = animatedLed > 0.02f)
    val context = LocalContext.current
    LaunchedEffect(running, lesson.id) {
        while (running) {
            delay(100)
            tick++
            if (tick % 5 == 0L) {
                serial = (serial + serialLine(lesson.sim, inputs, rawOutputs)).takeLast(50)
            }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) { Text("← Back") }
            Text(lesson.title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(Modifier.weight(1f))
            if (isCompleted) Text("✓ Done", color = Color.Green)
        }
        Text("No hardware needed — this lesson is fully virtual, pre-wired, free.", color = Color(0xFF99F6E4), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp))
        // Board scene on top (Uno + animated component + touch controls).
        BoardScene(lesson.sim, inputs, outputs, onButtonTap = { inputs = inputs.copy(buttonPressed = !inputs.buttonPressed) })
        // Touch controls — large targets, thumb-reachable, scrollable.
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Touch controls — tap the button, slide the sliders, watch it respond.", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { running = true }, modifier = Modifier.height(48.dp)) { Text("▶ Run sim") }
                Button(onClick = { running = false }, modifier = Modifier.height(48.dp)) { Text("■ Stop sim") }
                Text(if (running) "Running…" else "Stopped", modifier = Modifier.padding(top = 12.dp))
            }
            // Only the controls that actually do something for THIS lesson.
            // (Showing every slider on every lesson was a real glitch:
            // most of them did nothing on most lessons.)
            when (lesson.sim) {
                com.bulugupilli.learnarduino.data.SimType.BOARD -> Text("This is a tour — no controls. Tap the board parts above to learn what each one does.", fontSize = 15.sp)
                com.bulugupilli.learnarduino.data.SimType.BUTTON -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { inputs = inputs.copy(buttonPressed = true) }, modifier = Modifier.height(48.dp)) { Text("Press button") }
                    Button(onClick = { inputs = inputs.copy(buttonPressed = false) }, modifier = Modifier.height(48.dp)) { Text("Release") }
                }
                com.bulugupilli.learnarduino.data.SimType.POT -> SliderRow("Potentiometer / knob", inputs.pot, 0, 1023) { inputs = inputs.copy(pot = it) }
                com.bulugupilli.learnarduino.data.SimType.RGB -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("RGB:"); Slider(value = inputs.rgbR.toFloat(), onValueChange = { inputs = inputs.copy(rgbR = it.toInt()) }, valueRange = 0f..255f, modifier = Modifier.weight(1f))
                }
                com.bulugupilli.learnarduino.data.SimType.LDR -> SliderRow("Light level", inputs.light, 0, 1023) { inputs = inputs.copy(light = it) }
                com.bulugupilli.learnarduino.data.SimType.ULTRASONIC, com.bulugupilli.learnarduino.data.SimType.PARKING -> SliderRow("Distance (cm)", inputs.distanceCm, 2, 200) { inputs = inputs.copy(distanceCm = it) }
                com.bulugupilli.learnarduino.data.SimType.PIANO -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Do", "Re", "Mi", "Fa", "Sol", "La", "Ti", "Do2").forEach { note ->
                            Button(onClick = { inputs = inputs.copy(pianoNote = note) }, modifier = Modifier.height(48.dp)) { Text(note) }
                        }
                    }
                    Button(onClick = { inputs = inputs.copy(pianoNote = "—") }, modifier = Modifier.height(48.dp)) { Text("Stop sound") }
                }
                com.bulugupilli.learnarduino.data.SimType.MOTOR -> SliderRow("Motor speed", inputs.motorSpeed, 0, 255) { inputs = inputs.copy(motorSpeed = it) }
                com.bulugupilli.learnarduino.data.SimType.TMP36 -> SliderRow("Temperature (°C)", inputs.tempC.toInt(), 0, 45) { inputs = inputs.copy(tempC = it.toFloat()) }
                com.bulugupilli.learnarduino.data.SimType.SERVO -> Text("Press Run above and the servo sweeps 0° → 180° → 0° on its own. The exact angle is in the TRY IT section below.", fontSize = 15.sp)
                com.bulugupilli.learnarduino.data.SimType.STEPPER -> Button(onClick = { inputs = inputs.copy(stepperSteps = inputs.stepperSteps + 2048) }, modifier = Modifier.height(48.dp)) { Text("Stepper: one turn (+2048 steps)") }
                com.bulugupilli.learnarduino.data.SimType.PLANT -> SliderRow("Moisture (%)", inputs.moisture, 0, 100) { inputs = inputs.copy(moisture = it) }
                com.bulugupilli.learnarduino.data.SimType.FORCE -> SliderRow("Force", inputs.force, 0, 1023) { inputs = inputs.copy(force = it) }
                else -> Text("Use the TRY IT section below to change this lesson's values, then press Run.", fontSize = 15.sp)
            }
            Text(outputs.status, fontSize = 15.sp)
        }
        // Lesson panel with site tabs.
        TabRow(selectedTabIndex = tab) {
            listOf("OVERVIEW", "PINOUT", "EXAMPLE", "SPECIFICATIONS").forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t, fontSize = 13.sp) })
            }
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (tab) {
                0 -> {
                    Text("What you learn", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(lesson.learn, fontSize = 16.sp)
                    Text("Why it works", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(lesson.why, fontSize = 16.sp)
                    Text("Common mistakes", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    lesson.mistakes.forEach { Text("• $it", fontSize = 16.sp) }
                    Text("Try this", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(lesson.challenge, fontSize = 16.sp)
                    Text("Check yourself", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(lesson.quizQuestion, fontSize = 16.sp)
                    lesson.quizOptions.forEachIndexed { i, opt ->
                        Button(onClick = { quizChoice = i; if (i == lesson.quizAnswer) onComplete() }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                            Text(opt + if (quizChoice == i && i == lesson.quizAnswer) " ✓ Correct — lesson marked complete!" else "")
                        }
                    }
                    if (quizChoice >= 0 && quizChoice != lesson.quizAnswer) Text("Not quite — re-read 'Why it works' and try again. Hint: the answer is in the lesson above, not a trick.", color = Color.Red, fontSize = 15.sp)
                }
                1 -> {
                    Text("Wiring (virtual, pre-wired — you never drag wires)", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    lesson.wiring.forEach { Text("• $it", fontSize = 16.sp) }
                    Text(PINOUTS[lesson.id] ?: "", fontSize = 16.sp, color = Color(0xFF99F6E4))
                }
                2 -> {
                    Text("Example sketch", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(lesson.renderedCode(params), fontSize = 15.sp)
                    Text("Key lines, in plain language", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(EXAMPLE_NOTES[lesson.id] ?: "", fontSize = 16.sp)
                    Button(onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("arduino", lesson.renderedCode(params)))
                    }, modifier = Modifier.height(48.dp)) { Text("Copy example code") }
                }
                3 -> {
                    Text("Specifications", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(SPECS[lesson.id] ?: "", fontSize = 16.sp)
                    Text("Difficulty: ${lesson.difficulty} · Time: ~${lesson.minutes} min · Tags: ${lesson.tags.joinToString(", ")}", fontSize = 16.sp)
                }
            }
        }
        // TRY IT YOURSELF — code editor with Copy + Run.
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("TRY IT YOURSELF", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("Edit a value below, then press Run. If a value looks wrong, the hint tells you plainly — nothing crashes, nothing goes blank.", fontSize = 15.sp, color = Color.Gray)
            lesson.params.forEach { p ->
                SliderRow(p.label + if (p.unit.isNotEmpty()) " (${p.unit})" else "", params[p.key] ?: p.default, p.min, p.max) { v -> params = params + (p.key to v) }
            }
            OutlinedTextField(value = displayedCode, onValueChange = { codeText = it; codeEdited = true }, modifier = Modifier.fillMaxWidth().height(220.dp), textStyle = androidx.compose.ui.text.TextStyle(fontSize = 16.sp))
            if (displayedCode.isBlank()) Text("Hint: the code box is empty — tap Copy below to restore the example sketch, then press Run.", color = Color.Red, fontSize = 15.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("arduino", displayedCode))
                }, modifier = Modifier.height(48.dp)) { Text("Copy code") }
                Button(onClick = { running = true }, modifier = Modifier.height(48.dp)) { Text("▶ Run") }
                Button(onClick = { running = false }, modifier = Modifier.height(48.dp)) { Text("■ Stop") }
            }
            Text("Hint: ${lesson.mistakes.firstOrNull() ?: "Change one value at a time and watch what changes."}", fontSize = 15.sp, color = Color(0xFF99F6E4))
        }
        // SERIAL MONITOR with RUNNING/STOPPED states + Stop.
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SERIAL MONITOR", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(if (running) "● RUNNING" else "○ STOPPED", color = if (running) Color.Green else Color.Red, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Button(onClick = { running = false }, modifier = Modifier.height(48.dp)) { Text("Stop") }
                Button(onClick = { serial = emptyList() }, modifier = Modifier.height(48.dp)) { Text("Clear") }
            }
            Text("9600 baud · live output from your sketch", color = Color.Gray, fontSize = 14.sp)
            Card(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                androidx.compose.foundation.lazy.LazyColumn(Modifier.padding(10.dp)) {
                    if (serial.isEmpty()) item { Text("Press Run to see output…", color = Color.Gray, fontSize = 15.sp) }
                    items(serial.size) { i ->
                        AnimatedVisibility(visible = true, enter = fadeIn(animationSpec = iosTween(250)) + slideInVertically(animationSpec = iosTween(250)) { it / 2 }) {
                            Text(serial[i], fontSize = 15.sp)
                        }
                    }
                }
            }
        }
        // Bottom lessons strip for browsing all 16 lessons.
        Text("All lessons", fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 16.dp))
        LazyRow(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(LESSONS.size) { i ->
                val l = LESSONS[i]
                FilterChip(selected = l.id == lesson.id, onClick = { onSwitchLesson(l) }, label = { Text(l.title) }, modifier = Modifier.height(48.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun SliderRow(label: String, value: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
    Column {
        Text("$label: $value")
        Slider(value = value.toFloat(), onValueChange = { onChange(it.toInt()) }, valueRange = min.toFloat()..max.toFloat(), modifier = Modifier.fillMaxWidth())
    }
}
