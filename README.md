# Duino Simulator — Virtual Arduino Lab — No Hardware Needed

Repo: **Duino-Simulator** (exact name, hyphen, capital D and S). The GitHub repo will be created by Bharath as an empty repo; code is pushed after the build completes — no repo is created by the agent.

**Product goal: the first app every ECE student in India downloads.**

Learn, Experiment, Play — no Arduino board needed, no sensors to buy,
no money needed. Every lesson, every playground component, every
challenge is FREE in the core app. Money must never gate learning.
A student with only a phone can do everything a lab student can:
offline-first, small APK, fast on low-end phones, no account, no
internet, no hardware. That is the whole point — "paisal lev ani
aagipovaddhu" (lack of money must never stop anyone).

Future Play monetisation (the ad slots below, currently disabled) must
NEVER put a core lesson or component behind a paywall.

Built by @desukab (X: @desukab).

A native Android version of https://learn-arduino-red.vercel.app/ — 16 free
beginner Arduino lessons, rebuilt touch-first, offline, and with zero
hardware needed.

**Creator credit, stated exactly:** the app is @desukab's own original
Android implementation — own UI, own simulator, lessons written in our
own words, standard Arduino curriculum — inspired by the Learn Arduino
website. It does NOT claim @desukab created the original website, and
the website's creator name does not appear in the app UI.

## The core idea: a FREE VIRTUAL LAB

No Arduino board needed. No sensors to buy. Every component is free and
virtual here — including the expensive ones people cannot afford:
ultrasonic sensor (HC-SR04), servo, DC motor, LCD, IR remote, RGB LED,
buzzer, light sensor, stepper motor, soil-moisture sensor + OLED, force
sensor, TMP36 temperature sensor.

- **Home** says this plainly, shows a progress ring (X/16, saved on
  device), Continue lesson, search, and component filters.
- **Lessons** — the exact 16 from the website: Meet the board, Blink an
  LED, Push a button, Turn a knob, Mix colours, Sense light, Read a
  sensor, Make a sound, Mini piano, Control a motor, Sense heat, Sweep a
  servo, Spin the wheel, Smart plant, Feel the force, Build a project
  (parking sensor). All content lives in one file,
  `data/Lessons.kt`, so it can be edited without touching UI code.
  Every lesson intro states it works with zero hardware.
- **Lesson detail** — tabs: Learn | Circuit | Code | Serial.
  Circuit is a touch-first 2D board (pinch zoom, drag pan, tap the
  button, drag sliders for knob / distance / temperature / light /
  moisture / force). Code shows the sketch with editable values that
  actually change the simulation. Serial is a live monitor with
  Run/Stop/Clear. Each lesson has a "Try this" challenge and a
  1-question check that marks it complete (progress persists via
  DataStore, survives restart).
- **Code Playground** — pick any component from the free virtual library,
  get a pre-wired circuit, WRITE / EDIT real Arduino code in the editor,
  press Run, and see it work in the simulation + serial monitor.

## Playground code parsing — honest limits

The playground parses the common beginner Arduino subset:
`pinMode`, `digitalWrite` / `digitalRead`, `analogWrite` / `analogRead`,
`delay`, `Serial.begin` / `Serial.println`, `servo.write`, `tone`.
Change a delay, angle, tone, threshold, or message in your code and press
Run — the simulation reads it from the code. Full arbitrary C++ is NOT
parsed (no functions, loops with variables, or libraries beyond the
subset above). The editor says this on screen; nothing is faked by
ignoring your code — if a line is outside the subset, the parsed-values
display shows what was actually read.

## Animations — iOS-fluid, everywhere, cheap

Must feel like a good iOS app: fluid, smooth, 60 fps target, even on
low-end phones.

- **Screen transitions:** slide + fade with spring easing
  (`AnimatedContent` in `MainActivity`), no hard cuts, no flicker.
- **Progress ring, lesson cards, search/filter:** animated values
  (`animateFloatAsState` with spring), cards animate on reorder/filter
  (`animateItem`), never instant jumps.
- **Simulator:** LED fades in/out (300 ms ease-out, not instant),
  servo arm rotates on a spring, motor spins up/down over 800 ms,
  sliders smooth their drawn value, button press gives spring scale
  feedback, serial lines fade + slide in.
- **Cheap by design:** one small spec family in `ui/Animations.kt`
  (spring + iOS ease-out cubic). Animations only smooth what is DRAWN —
  the simulation tick and serial output are never driven by them, so
  animation cannot break timing or serial correctness. No blur or
  shadow animation, no heavy recomposition.

## Gaps fixed vs the website

Mobile touch instead of keyboard (WASD/Q/E, scroll zoom) · offline
lessons · saved progress on device (the website's progress is
local-browser only) · editable code values · per-lesson mistakes +
challenges · search/filter · large touch targets · dark theme ·
no account, no ads, no tracking · no WebView, no internet permission,
no 3D engine — small APK, fast startup, low memory.

## UI/UX polish — people should WANT to use it

Consistent spacing (12–16 dp rhythm), readable typography (large
titles, 13–15 sp body minimum), large touch targets (full-width
buttons, big sliders, tap zones), dark theme throughout, iOS-like
animations (above), empty states (no-results search screen with a
"Show all lessons" reset), and a home that makes the next lesson
obvious (Continue button + progress ring at the top). UX quality is
what keeps retention — and retention is what makes ads pay.

## Ad strategy — architecture only, NO ads in this build

`ui/Ads.kt` holds every ad slot, behind a single flag
`AdConfig.adsEnabled = false`. The debug APK has NO ads at all: no
AdMob SDK, no network calls, no ad views. All four slots render
nothing while the flag is false.

1. **Native card in the Home / Lessons list feed** (`AdNativeCard`,
   after the 5th lesson): same card shape as lessons, labelled "Ad",
   never covering content. Native ads earn well because they look
   like the feed and do not interrupt.
2. **Bottom banner on Home / Lessons list ONLY** (`AdBannerSlot`, a
   list item at the bottom, never an overlay): banners earn steadily
   with zero interruption, but ONLY here — never on Lesson detail,
   Circuit simulator, Code editor, or Serial monitor, where an ad
   would cover the Run button or controls.
3. **Rewarded ad (optional, user-chosen)** (`RewardedUnlockButton` in
   the Playground): watch an ad to unlock a bonus playground
   component / challenge pack. Rewarded ads have the highest eCPM
   because the user chooses them and finishes them. Never forced,
   never gating a core lesson — all 16 lessons stay free. In this
   ads-off build the bonus pack unlocks free, so it stays testable.
4. **Interstitial at a natural break ONLY** (`InterstitialGate` in
   `MainActivity`): after a lesson is completed, frequency-capped to
   max once per session, never on the first lesson / first run.
   Completion is the one moment an interruption feels natural.

Hard rules, never broken for revenue (AdMob bans accounts and claws
back revenue for these): never cover Run / simulator controls / code /
serial with an ad; never place an ad next to a tap target where
accidental clicks happen; never hide, delay, shrink, or obscure an
ad's close button; never make an ad unclosable or trick users into
clicking. Those tactics earn less, not more.

**At Play publish time, wire up:** real AdMob unit IDs in `AdConfig`
(native, banner, rewarded, interstitial), add the AdMob SDK + app ID
in the manifest, set up mediation (AdMob + one or two networks) for
the best fill rate, then flip `adsEnabled = true`. No test or live ad
SDK calls exist in the debug APK.

## Build

Debug APK only. See `app/build.gradle.kts` (minSdk 26, targetSdk 34,
applicationId `com.bulugupilli.learnarduino`).

Note: Gradle's daemon IPC is broken in this sandbox
("Could not receive a message from the daemon", even for a minimal
project and a fresh Gradle distribution), so the APK here was built
with the manual route: aapt2 + kotlinc (Compose compiler plugin) + d8
+ zipalign + apksigner, debug keystore only. Never published, uploaded,
or release-signed.

## Icon + logo (original, no AI slop)

- Launcher icon: original flat vector mark — a stylised Uno-style board
  with pins, a white chip, and one red LED dot, in the app palette
  (dark `#0B0F14` + red `#E5484D` + white). No text inside the icon,
  no gradients, no glossy art, no Arduino infinity logo, no website
  assets copied. Adaptive icon (`mipmap-anydpi-v26`, foreground vector
  + dark background) plus legacy PNGs at mdpi–xxxhdpi; designed and
  checked at 48dp for home-screen readability.
- In-app logo: the same board mark drawn in code on the Home header
  next to the "Duino Simulator" wordmark, plus the source wordmark SVG
  in `branding/duino-simulator-logo.svg`.

## Repo + push decisions (Bharath, 2026-10-26)

- Repo: **Duino-Simulator** under desukab. Full source push is APPROVED
  after the build completes — no further approval wait for that push.
- Repo stays PRIVATE. Do not make it public.

## Detailing + quality (best-app bar)

- Every one of the 16 lessons has FULL detail: OVERVIEW (what it is,
  why it matters), PINOUT (every pin used, what it connects to, and
  why that pin), EXAMPLE (the full sketch plus key lines explained in
  plain language), SPECIFICATIONS (real numbers — voltages, ranges,
  thresholds, steps, delays), plus Why it works, Common mistakes with
  what happens if you make them, a Try-this challenge, and a
  1-question check. A student can learn the concept from the app
  alone, without Googling elsewhere. Detail stays readable on a phone:
  clear headings, short paragraphs, lists — not a wall of tiny text.
- Glitches fixed, not shipped: only the controls that actually do
  something for the current lesson/component are shown; switching
  lessons resets lesson state (no stale inputs/serial/quiz); the TRY
  IT code display follows editable values until the student types;
  the piano has a Stop sound button; the playground servo is driven
  by the user's servo.write() code/slider, while the lesson servo
  keeps its sweep.
