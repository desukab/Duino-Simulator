package com.bulugupilli.learnarduino

import android.app.Application
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import com.bulugupilli.learnarduino.ui.IosEaseOut
import com.bulugupilli.learnarduino.ui.IosSpring
import androidx.compose.ui.Modifier
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bulugupilli.learnarduino.data.LESSONS
import com.bulugupilli.learnarduino.data.Lesson
import com.bulugupilli.learnarduino.ui.HomeScreen
import com.bulugupilli.learnarduino.ui.LessonDetailScreen
import com.bulugupilli.learnarduino.ui.PlaygroundScreen
import com.bulugupilli.learnarduino.ui.InterstitialGate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "learn_arduino")
private val COMPLETED_KEY = stringPreferencesKey("completed_ids")

class LearnArduinoApp : Application()

sealed interface Screen {
    data object Home : Screen
    data class LessonDetail(val lesson: Lesson) : Screen
    data object Playground : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = androidx.compose.ui.graphics.Color(0xFFE5484D), background = androidx.compose.ui.graphics.Color(0xFF0B0F14), surface = androidx.compose.ui.graphics.Color(0xFF121826), onBackground = androidx.compose.ui.graphics.Color.White, onSurface = androidx.compose.ui.graphics.Color.White)) {
                Surface(Modifier.fillMaxSize()) {
                    val scope = rememberCoroutineScope()
                    val completed by dataStore.data.map { prefs ->
                        (prefs[COMPLETED_KEY] ?: "").split(",").filter { it.isNotBlank() }.toSet()
                    }.collectAsState(initial = emptySet())
                    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
                    // Ad slot 4: interstitial gate — natural break only
                    // (lesson completed), max once per session, never on
                    // the first lesson / first run. No-op while ads off.
                    val interstitialGate = remember { InterstitialGate() }
                    fun markComplete(id: String) {
                        // completed.size is the count BEFORE this lesson.
                        if (interstitialGate.shouldShow(completed.size)) {
                            interstitialGate.markShown()
                            // TODO at publish time: show the interstitial here.
                        }
                        scope.launch {
                            dataStore.edit { prefs ->
                                val current = (prefs[COMPLETED_KEY] ?: "").split(",").filter { it.isNotBlank() }.toMutableSet()
                                current.add(id)
                                prefs[COMPLETED_KEY] = current.joinToString(",")
                            }
                        }
                    }
                    // iOS-like screen transition: slide + fade, spring easing, no hard cuts.
                    AnimatedContent(targetState = screen, label = "screen",
                        transitionSpec = {
                            (slideInHorizontally(animationSpec = spring(dampingRatio = 0.85f, stiffness = 400f)) { it / 4 } + fadeIn(animationSpec = tween(250, easing = IosEaseOut)))
                                .togetherWith(slideOutHorizontally(animationSpec = tween(250, easing = IosEaseOut)) { -it / 4 } + fadeOut(animationSpec = tween(200)))
                        }) { current ->
                        when (val s = current) {
                            Screen.Home -> HomeScreen(
                                completed = completed,
                                onOpenLesson = { screen = Screen.LessonDetail(it) },
                                onOpenPlayground = { screen = Screen.Playground }
                            )
                            is Screen.LessonDetail -> LessonDetailScreen(
                                lesson = s.lesson,
                                isCompleted = s.lesson.id in completed,
                                onComplete = { markComplete(s.lesson.id) },
                                onBack = { screen = Screen.Home },
                                onSwitchLesson = { screen = Screen.LessonDetail(it) }
                            )
                            Screen.Playground -> PlaygroundScreen(onBack = { screen = Screen.Home })
                        }
                    }
                    @Suppress("UNUSED_VARIABLE") val allLessons = LESSONS
                }
            }
        }
    }
}
