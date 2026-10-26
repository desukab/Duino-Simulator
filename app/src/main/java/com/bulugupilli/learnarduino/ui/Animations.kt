package com.bulugupilli.learnarduino.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

// iOS-like motion, kept cheap: one spec family used everywhere, no
// per-frame recomposition storms, no heavy blur/shadow animation.
// - Spring for anything that should feel physical (button press, servo,
//   screen transitions, progress ring).
// - iOS ease-out cubic for fades and value changes (LED fade, motor
//   spin-up, slider smoothing).
// Simulation logic (tick, serial output) is NEVER driven by these
// animations — they only smooth what is drawn, so timing stays correct.
val IosSpring = spring<Float>(dampingRatio = 0.85f, stiffness = 400f)
val IosSpringInt = spring<Int>(dampingRatio = 0.85f, stiffness = 400f)
val IosEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
fun <T> iosTween(duration: Int = 300) = tween<T>(durationMillis = duration, easing = IosEaseOut)
val LedFadeSpec = tween<Float>(durationMillis = 300, easing = IosEaseOut)
val MotorSpinSpec = tween<Float>(durationMillis = 800, easing = IosEaseOut)
val ServoSpringSpec = spring<Float>(dampingRatio = 0.8f, stiffness = 250f)
val ButtonPressSpec = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
