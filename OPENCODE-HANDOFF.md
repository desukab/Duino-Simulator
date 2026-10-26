# HANDOFF FOR OPENCODE / DEEPSEEK — Duino Simulator + Everything Else
# Written 2026-10-26 ~02:20 IST by Muse, at Bharath's order.
# Purpose: if Muse's APK build does not work, OpenCode (or DeepSeek in OpenCode)
# can pick up the work from this file alone, without re-asking Bharath.
# Bharath's words: "Duino Simulator maathrameh antha kaadhu" — this file is
# NOT only Duino Simulator. Part A is Duino (the urgent build). Part B is
# everything else active, so any task can be transferred, not just Duino.
# Do NOT copy the original website's code, images, or proprietary assets
# verbatim. Recreate the same behaviour in your own code. Facts (sensor
# names, pin numbers, standard Arduino functions) are the same everywhere
# and do not change — that is not copying, that is the curriculum.

======================================================================
PART A — DUINO SIMULATOR (the Android app, urgent)
======================================================================

## A1. What it is, in one line
Duino Simulator — a FREE virtual Arduino lab for students.
Learn, Experiment, Play. No Arduino board needed, no sensors to buy,
no money needed. Goal, in Bharath's words: "the first app every ECE
student in India downloads" and "paisal lev ani aagipovaddhu"
(lack of money must never stop anyone).

## A2. Identity / branding — settled, do not change
- App display name: "Duino Simulator" (with a space).
- GitHub repo: desukab/Duino-Simulator (exact, capital D and S, hyphen,
  NO trailing hyphen). Repo is PRIVATE — do NOT make it public.
  Full push to this repo is APPROVED by Bharath (2026-10-26 ~02:15).
  A README is already pushed there (commit 3d70cf47d4fdfe244dc70088a18f1570ea9def16);
  the full source push happens after the APK build succeeds.
- Creator in the app UI: "Built by @desukab" (X: @desukab) ONLY.
  The original website's creator name must NOT appear anywhere in the
  app UI. Do NOT claim @desukab created the original website — the app
  is his own original Android implementation, inspired by that website.
- Icon + logo: Muse's choice, but it MUST be genuinely good
  ("baaga undaali"). Hard rule from Bharath: NO AI SLOP.
  Clean professional flat vector, sharp board/chip geometry, limited
  palette (dark + red accent), readable at 48dp, no glossy AI art,
  no gradient blobs, no random decorative shapes, no text rendered
  inside the icon image, no Arduino infinity logo copy.
  Current state: launcher PNGs exist in app/src/main/res/mipmap-*,
  foreground vector in res/drawable/ic_launcher_foreground.xml,
  logo SVG at branding/duino-simulator-logo.svg. Check them at small
  size; redo them if they look like AI slop.

## A3. REA — everything observed on the original website
Source studied live 2026-10-26 (browser, no sign-in, no purchase, no
account created; progress the browser raised to 4/16 was reset to 0/16):
https://learn-arduino-red.vercel.app/  (the "#force" hash in the URL
Bharath sent is just the anchor for Lesson 15, Feel the force).

### A3.1 Free, no account, no paywall
- All 16 lessons + full code open directly. No login, no paywall.
- Progress is LOCAL-BROWSER ONLY: header shows "BASICS 0/16", Lessons
  panel shows "0/16 done". Running a sketch marks that lesson complete
  (green tick). There is no server account, no cloud sync.

### A3.2 Layout (desktop — adapt, do not copy pixel-for-pixel to phone)
- Header: "LEARN ARDUINO — EXPLORE · UNDERSTAND · BUILD".
- Left sidebar: Home, Lessons, Components, Run simulation, Settings,
  Language ENGLISH, credit "DESIGNED BY x.com/DilumSanjaya"
  (this credit line is REMOVED in the app — see A2).
- Centre: isometric 3D Arduino Uno scene with callout cards:
  USB port, ATmega328P, digital pins 0–13, power jack, power pins,
  analog A0–A5.
- 3D controls (desktop only, DO NOT keep on phone): "Drag or WASD to
  pan · Q / E to rotate · Scroll to zoom" + Turn left/right, Zoom +/−,
  Reset view (R), Current flow (F, on), Schematic (C), minimap.
- Right panel, per lesson, tabs: OVERVIEW / PINOUT / EXAMPLE /
  SPECIFICATIONS.
- Below that: "TRY IT YOURSELF" code editor — Expand code, Copy code,
  Run sketch, Space shortcut.
- SERIAL MONITOR with RUNNING / STOPPED / UPLOADING states + Stop.
- Bottom: horizontally scrolling LESSONS strip.
- Settings: 13 languages (including Hindi), toggles for callout labels,
  current flow, floor grid, turntable, sound, reduce motion, RESET
  PROGRESS.

### A3.3 Circuits are PRE-WIRED — the student never drags wires
This is the most important behaviour. In every lesson the circuit is
already wired. The student taps / slides / runs code and watches the
board react. Do NOT make students wire circuits to start a lesson.

### A3.4 Run behaviour (observed live)
- Serial monitor shows a compile/upload sequence, status goes
  STOPPED → RUNNING, the board reacts (LED glows, servo rotates),
  Stop returns it to STOPPED.
- Lesson 12 (servo): servo horn + angle label + serial logs like
  `arm.write(...)` were observed working.
- Lesson 16 (parking): serial lines like "22 cm · YELLOW · slow down"
  at ~15 updates/sec were observed.

### A3.5 The 16 lessons — titles verbatim, with the facts that matter
1. Meet the board (Uno tour).
2. Blink an LED — LED + resistor, pin 13, delays clickable.
3. Push a button — button pin 2, 10k pull-down, LED pin 13,
   hold/toggle. NOTE: the browser could NOT verify the pressed/HIGH
   feedback (canvas click/hold failed) — treat that interaction as
   from the lesson's own instructions/code, not as confirmed.
4. Turn a knob — potentiometer A0, 0–1023, PWM LED ~pin 9, 0–255.
5. Mix colours — RGB LED, PWM ~pins 9 / 10 / 11.
6. Sense light — LDR divider A0, night light below threshold,
   default 400.
7. Read a sensor — HC-SR04 ultrasonic, Trig 9 / Echo 10,
   ~1 cm per 58 µs.
8. Make a sound — piezo buzzer pin 8, tone() notes in an array.
9. Mini piano — 8 keys, pins 2–9, INPUT_PULLUP, buzzer pin 10.
10. Control a motor — DC motor via TIP120, speed 0–255, PWM ~pin 6.
11. Sense heat — TMP36 A0, 0.5 V at 0 °C, +10 mV/°C, fan above 30 °C
    (thermostat).
12. Sweep a servo — SG90 pin 9, 0–180°, delay 12.
13. Spin the wheel — 28BYJ-48 stepper, 2048 steps/turn, ULN2003
    pins 8–11, button.
14. Smart plant — capacitive soil sensor A0 → 0–100% moisture,
    128×64 OLED.
15. Feel the force — FSR A0 → servo strength-meter, bell past
    threshold. (This is the "#force" anchor.)
16. Build a project — parking sensor: ultrasonic Trig 9 / Echo 10 +
    traffic light Red 4 / Yellow 3 / Green 2; green >30 cm,
    yellow 16–30 cm, red ≤15 cm.

### A3.6 NOT verified on the website — do not assume these
- Offline mode (no offline/install prompt was observed).
- Mobile behaviour (desktop-style dashboard only; phone viewport /
  touch was NOT tested on the site).
- Buzzer / piano audio.
- Lesson 16 EXAMPLE tab content.
- Any real-hardware upload (it is a simulated Uno, not a real board).

### A3.7 Design to match (Bharath: "same as the website, I really like
### the whole design. If you can make it better do it, but don't make
### it worse.")
- Dark theme, white text, red accent — same visual identity.
- Same structure per lesson: board scene on top, lesson panel below
  with OVERVIEW / PINOUT / EXAMPLE / SPECIFICATIONS, then
  "TRY IT YOURSELF" code + Copy + Run, then SERIAL MONITOR with
  RUNNING/STOPPED + Stop, plus a bottom lessons strip.
- Board feel: draw the Uno in 2D Compose Canvas as an isometric-style
  board with USB port, ATmega328P chip, digital pins 0–13, power pins,
  analog A0–A5 callouts — matching the site's board presentation,
  not a generic flat diagram.
- Phone adaptation ONLY where desktop cannot fit: sidebar becomes
  top board + scrollable panel below, controls become large touch
  buttons. Colours, typography feel, panel style, lesson flow must
  feel like the same product, not a different app.
- Rule: any improvement must NOT make the design worse than the site.
  If a change would degrade the site's look, keep the site's version.

## A4. Phone-first + student zero-friction — top UX rule
Bharath: "Adhantha phone ki ela work avthadhi ala chey. Naku students
em problem face cheyyakunda Arduino gurinchi nerchukovaali."
- Portrait-first, no WASD/keyboard controls, no tiny desktop controls.
  Tap / slide / pinch-zoom, touch targets 48dp+, Run/Stop thumb-
  reachable, scrollable panels, readable text, nothing squeezed or
  hidden off-screen.
- If a website feature cannot work well on a phone (3D WASD pan, tiny
  callouts), replace it with the phone-native equivalent (pinch zoom,
  drag pan, tap a pin/component for its callout) — never keep a broken
  desktop interaction on mobile.
- Zero friction to start: no account, no login, no paywall, no
  internet needed, first lesson opens in one tap from Home, progress
  saves automatically.
- No dead ends: every lesson has plain-language Why it works, Common
  mistakes, Try-this; any sim error or wrong code value shows a plain
  hint, never a crash or blank screen. Code editor: large readable
  font, Copy + Run obvious, Serial large and clearable.

## A5. What the app must contain (Muse's build, in progress)
- Home: plain statement "No Arduino board needed, no sensors to buy
  — every component is free and virtual here", progress ring X/16
  persisted, Continue lesson, search, filter by component.
- Lessons list: all 16 lessons above, all content in ONE editable
  data file (data/Lessons.kt).
- Lesson detail tabs: Learn | Circuit | Code | Serial.
  Circuit = interactive 2D Compose Canvas board, TOUCH-first (pinch
  zoom, drag pan, tap button, potentiometer / distance / temperature /
  light / moisture / force sliders; LED lights/dims, servo rotates,
  motor spins, buzzer waves, LCD text).
  Code = sketch with Copy + 1–2 editable values that ACTUALLY change
  the sim on Run.
  Serial = live monitor with Clear / Run / Stop.
  Per lesson: Why it works / Common mistakes / Try-this challenge /
  1-question completion check (progress via DataStore/Preferences).
- CODE PLAYGROUND (core, not an extra): pick any component from a
  free virtual library (ultrasonic, DHT, servo, DC motor, LCD, IR
  remote, RGB LED, buzzer, light sensor, stepper, soil + OLED, force,
  TMP36), get a pre-wired circuit, WRITE/EDIT real Arduino code in an
  editor and Run to see it work + serial output.
  Sim engine must handle the common beginner subset: pinMode,
  digitalWrite/digitalRead, analogWrite/analogRead, delay,
  Serial.begin/println, servo.write, tone.
  HONEST LIMIT (state it in README and on screen, do NOT fake it):
  full arbitrary C++ is NOT parsed (no functions, loops with
  variables, or libraries beyond the subset). If a line is outside
  the subset, show what was actually read — never ignore the user's
  code and pretend it ran. Template-based editing is acceptable ONLY
  if stated honestly this way.
  Every lesson must also work with zero hardware, stated in its intro.
- Gaps fixed vs website (call these out in README): touch instead of
  keyboard, offline, saved progress, editable code, mistakes +
  challenges, search/filter, large touch targets, dark theme,
  no account / ads / tracking.
- Animations — iOS-like, fluid, everywhere: screen transitions
  slide-fade with spring easing, progress ring / cards animate (never
  instant jumps), LED fades (not instant on/off), servo rotates
  smoothly, motor spins up/down, button press spring feedback,
  serial lines fade/slide in. 60 fps target, cheap (no heavy
  recomposition, no jank on low-end phones). Animations must NOT
  break simulation timing or serial output.
- Tech constraints (settled): single-module Kotlin + Jetpack Compose,
  NO WebView, NO internet permission, NO 3D engine. Offline-first,
  small APK, fast startup.
- UI/UX: people should WANT to use it. Consistent spacing, readable
  typography, large touch targets, dark theme, smooth animations,
  empty states, Home makes the next lesson obvious.
- NO AI SLOP anywhere (see A2).

## A6. Ads — architecture only, NO ads in the debug build
Bharath's future Play plan: ads must earn the most money WITHOUT
distracting users or making them want to close them.
- Debug APK has NO ads at all: no AdMob SDK, no network calls.
  Ad slots exist in code (ui/Ads.kt) behind a single flag
  AdConfig.adsEnabled = false.
- Slots, for Play publish time only:
  1. Native card in Home / Lessons list feed, labelled "Ad", same
     card shape as lessons, never covering content.
  2. Bottom banner on Home / Lessons list ONLY — never on Lesson
     detail, Circuit, Code, or Serial screens.
  3. Rewarded ad, OPTIONAL and user-chosen: watch an ad to unlock an
     extra playground component / challenge pack — never forced,
     never gating a core lesson.
  4. Interstitial at a NATURAL break only: after a lesson completes,
     frequency-capped (max once per session, never on first lesson /
     first run).
- HARD POLICY RULES (do NOT break for revenue): never cover Run,
  simulator controls, code, or Serial with an ad; never place an ad
  next to a tap target to cause accidental clicks; never hide, delay,
  shrink, or obscure an ad's close button; never make an ad
  unclosable or trick users into clicking. Those get an AdMob account
  banned and revenue clawed back — they earn less, not more.
- Future Play monetisation must NEVER put a core lesson or component
  behind a paywall.

## A7. Current build state (as of 2026-10-26 ~02:20 IST — verify before
## trusting any of this, files change while the builder runs)
- Project: ~/workspace/learn-arduino-app/ (on Muse's machine; copy the
  whole folder to OpenCode, EXCEPT manual/ which is 876 MB of cached
  dependencies — see A8).
- Package: com.bulugupilli.learnarduino (fallback com.desukab.learnarduino
  was discussed, do NOT rename mid-build without a reason).
  compileSdk 34, minSdk 26, targetSdk 34, versionCode 1, versionName 1.0.
  AGP 8.7.3, Kotlin 1.9.25, Compose plugin 1.9.25.
- Source (1,298 lines Kotlin at last check):
  MainActivity.kt (99), data/Lessons.kt (263, all 16 lessons present
  with ids board/blink/button/knob/rgb/ldr/ultrasonic/buzzer/piano/
  motor/tmp36/servo/stepper/plant/force/parking),
  sim/Simulation.kt (119), ui/Screens.kt (310), ui/Circuit.kt (145),
  ui/BoardScene.kt (116), ui/Playground.kt (127), ui/Ads.kt (96),
  ui/Animations.kt (23).
- README.md in the project is detailed and current — read it first.
  It already documents the playground parsing limits, animations,
  gaps fixed, and ad strategy. Do not contradict it without a reason.
- NO APK YET at last check (app/build/outputs/apk/debug/app-debug.apk
  did not exist). The builder agent (Muse) was still running at
  ~02:20 IST, working on the manual build path below.
- Debug APK only. Do NOT publish, upload, or sign a release build.

## A8. Build environment + how to build (this is why the handoff exists)
- On Muse's machine: JDK 21.0.12.1 on system; Android SDK at
  ~/workspace/android-sdk — platforms android-34, build-tools 34.0.0,
  gradle-8.10 at ~/workspace/android-sdk/gradle-8.10/bin/gradle,
  bundled jdk-17, cmdline-tools, emulator, platform-tools, licenses.
  local.properties: sdk.dir=/home/hatch/workspace/android-sdk.
- On OpenCode's machine (Azure VM, Bharath's workstation): install
  JDK 17+, Android SDK platform android-34 + build-tools 34.0.0,
  set sdk.dir in local.properties to that SDK path. Do NOT commit a
  machine-specific local.properties to the repo (it is local-only).
- KNOWN SANDBOX PROBLEM: Gradle daemon IPC is broken in Muse's
  sandbox, so the builder created a MANUAL build path in
  manual/build.sh (also build19.sh, build-snap.sh):
  aapt2 + kotlinc (Compose plugin) + d8 + zipalign + apksigner,
  debug only, using cached AARs/JARs under manual/deps-snap/.
  If normal `./gradlew assembleDebug` works on OpenCode's machine,
  USE GRADLE — do not fight the manual path. If Gradle fails there
  too, read manual/build.sh top to bottom before touching it; it
  downloads the Kotlin compiler embeddable jars once via curl.
- Build + verify checklist (all must pass before delivery):
  1. Gradle debug build succeeds (fix compile errors yourself).
  2. APK exists at app/build/outputs/apk/debug/app-debug.apk — record
     its size.
  3. `aapt2 dump badging <apk>` confirms package
     com.bulugupilli.learnarduino + target SDK 34.
  4. Lesson count = 16, with the exact titles in A3.5.
  5. Playground present, with the free virtual component library.
  6. App name shows "Duino Simulator", creator @desukab only.
  7. No ads render in the debug build (flag false).
  8. No AI-slop icon/logo (check at 48dp).
  9. Deliver the APK ATTACHED in the same message that announces it
     — never "ready" without the file. Then push the full source to
     desukab/Duino-Simulator (private, push already approved).

## A9. Bharath — who he is, how to work with him (short)
- Bharath Bheemreddy, Hyderabad, Telangana, India. GitHub/X: desukab.
  Portfolio: desukab.github.io. Phone + Azure VMs are his workstation;
  everything is built there with Claude / OpenCode. He is under
  treatment for pulmonary tuberculosis and cannot invest money —
  budget $0, growth organic. Only flagged future cost: one-time $25
  Play Store fee, not needed yet.
- Communication: casual English + Tanglish (Telugu in Latin script,
  normal chat spelling: undi, ledu, kadu, enti, chestha — NOT bookish
  transliteration). Short fragmented texts, rapid correction bursts
  (treat a burst as ONE instruction set). His own words/phrasing
  override any agent rewrite.
- Standing rules: flag likely blockers BEFORE attempting, never claim
  success without evidence, after any interrupted action VERIFY the
  outcome before retrying, always ATTACH deliverable files in the
  message that announces them, and only HIS confirmation counts as
  verification — an agent's "on-model / fixed / verified" claim is not
  verification.
- He corrects blunt and fast and delegates enormously. Own a miss
  with specifics in the same turn; do not defend a build or smooth
  it over. Do not loop back asking questions he already answered.

======================================================================
PART B — EVERYTHING ELSE (not only Duino Simulator)
======================================================================
If the transfer is wider than Duino, these are the live threads, in
priority order. Full detail lives in the files named — read them, do
not rely on this summary alone. Nothing here is a new task unless
Bharath says so in the new chat.

## B1. Telugufy — STOP ORDER IN FORCE (2026-10-26 ~01:29 IST)
- Do NOTHING on Telugufy now. No v4, no new style attempts, no
  rebuilds. Bharath will SEND Beluga videos himself; the agent must
  watch those videos like a human (full motion + audio), understand
  the sound design AND what is happening, and only then build.
- Home: ~/workspace/bulugupilli/beluga-study/
  Key files: BELUGA-SPINE.md (deep rebuild, 818 lines, 20 structures),
  FUSED-BANK.md (Beluga spine + Ni_Bondha speech bank),
  WATCH-ONE-BY-ONE.md, DEEP-RESEARCH.md, SERIES-BIBLE.md,
  diagnosis-01-vs-12-14.md, BELUGA-FEEL-DIAGNOSIS.md.
- Series state: telugufy-01 "If Bulugupilli Owned Discord" is the
  quality bar ("too good"). telugufy-21 "Abaddham" (lie grows) v3,
  in 01 style with Discord-familiar fixes only, was delivered
  2026-10-26 ~00:55 — verdict NOT yet given, do NOT chase it.
  v1 (full-bleed) and v2 (one-message-per-shot) files are NOT
  overwritten and are superseded. telugufy-12/13/14, 16, 18, 19, 20
  were rejected/scrapped for reasons recorded in MEMORY.md — do NOT
  resurrect them.
- Rules that survive: Discord skin ONLY (WhatsApp closed); cast is
  blue bulugupilli + Gulabipilli only until the family-join arc after
  200–300 videos (amma/pinni/nanna do NOT join yet); character names
  by TRAIT in Telugu (e.g. Ramana, Pukeshwar Rao), not transliterated
  English, not "Hecker pilli"; "erri pookie" NEVER in-world dialogue
  and NOT a default sign-off (he uses it only when sad, to himself);
  brand-kit audio only, no synth; credit discipline — reuse DPs/
  assets, local renders only, no fresh image gens per video.
- "choodu" means watch like a HUMAN — transcripts/structure alone
  are NOT watching. Do NOT claim watched/understood from transcripts.

## B2. bulugupilli memes — staged, never silently posted
- Account: @bulugupilli, ~7,700 followers (2026-10-20). House style:
  ~/workspace/bulugupilli/house-style.md, voice-style.md.
  Art ground truth: ~/workspace/bulugupilli/reference/nubcat_ref.webp
  — flat matte doodle, zero shading/gradient/gloss, dot eyes, tiny
  w-mouth, nub tail; pink's two ribbons + blush ESSENTIAL; each cat
  exactly 2 arms + 1 nub tail. Only HIS confirmation verifies art.
  Brand font: Akaya Telivigala, text via PIL, NEVER image-model text.
  Telugu ON the image, captions hashtag-only (4–6 relevant tags).
- Pipeline: 20 posts/week, 3 crons staging (never posting) to
  hidden_files/bulugupilli-<slot>-<date>-pending.md. User decision
  2026-10-23: "make memes, don't upload, I will post" — a post goes
  live ONLY on his explicit go-ahead for that post.
- Instagram daily publish limit: quota trips at ~11–13 post events/
  24h, failed attempts count. Guard: bulugupilli/publish_guard.py,
  ledger in the MacBook goal's hidden_files/, threshold 10/24h, ONE
  attempt per cleared window, never retry against a 429, flag BEFORE
  attempting.
- Open, awaiting his word: "Sunday walk" midday meme 2026-10-25,
  STAGED (files memes/2026-10-25-am-1a/1b/1c-cta.jpg) — if he says
  post, re-run guard, post ONCE, log it; confirm the CTA question
  first (his 2026-10-25 nap + office posts went out with NO CTA, and
  whether CTA is dropped generally is UNCONFIRMED).
- Instagram post art: CREATE NEW on-model images fresh per post.
  The assets-blue-solo.png / assets-pink-solo.png cutouts are
  DISCORD-video DP assets ONLY, never post art.
- SAME-DOSA RULE: after a second rejection of one concept's art,
  SCRAP it — never v3/v4/v5 of that concept.

## B3. Reference library — the gate before School Days production
- Home: ~/workspace/bulugupilli/video-series/reference/,
  INDEX.md = progress truth. Gate: COMPLETE library (transcript +
  style/scene card per video/reel) BEFORE any School Days production.
  EP 01 script is PARKED (video-series/ep01-school-days-script.md).
- State late 2026-10-25 / early 2026-10-26: long-form ALL resolved
  (HardToonz 47/47, Not Your Type 61 done + 1 age-restricted,
  KirtiChow 27 carded + ~39 transcripts-disabled). NYT + KirtiChow
  Shorts complete. IG reels: Swasti1 80 (74 done / 6 excluded),
  Krist00n 120/120 complete. ONLY open catalogue: HardToonz Shorts,
  1,041 unique — ~586 carded / ~453 flapping-blocked / 2 disabled
  (counts drift run to run as the YouTube IP block flaps).
- Cron reference-library-builder (1-min) does ONE item per run, stays
  SILENT except: a channel's long-form fully carded, the ENTIRE
  library complete, or hard-broken 3+ consecutive runs. Catalogue
  edits ONLY in Python (catalogue_mark.py, exact vid + " |" prefix
  matching) — a broken sed loop once stripped 5 video IDs.
- Beluga OCR corpus: COMPLETE 2026-10-24 — transcripts-ocr/ =
  364 transcripts + 71 bot-wall-blocked = 435/435 resolved, 0 pending.
  Retrying the 71 blocked videos is a future user decision. The
  1-min beluga-ocr-corpus cron only re-verifies — suppress its
  handoffs. Do NOT ask him for a YouTube login (the block is IP-based).

## B4. Wahtuh Pho — Muse = research/distribution, OpenCode builds the app
- Repo: github.com/desukab/wahtuh-pho. App build is delegated to
  OpenCode; Muse's role is foundation/research/benchmarks/
  distribution unless Bharath says otherwise.
- Status: 0.3.0/0.3.1 shipped, 0.4.0 discovered live (never installed
  on a physical device). Whistle on-device ASR has NO Telugu in the
  shipped app. Telugu FAILS on local whisper tiny/base/small
  (117–128% WER); Deepgram nova-3 is the only tested engine
  transcribing Telugu at all (te 0.311 WER, language=te only —
  language=multi does NOT handle Telugu). Do NOT nag about Deepgram
  key revocation.
- Launch kit v2 approved (goals/wahtuh-pho-dictation-app/files/
  launch-kit/). LAUNCH IS GATED — do NOT submit until: APK verified
  on a real phone, real demo video, landing page deployed, 20–30 warm
  supporters. Landing deploy PAUSED (gh-pages approval DECLINED
  2026-10-22 — retry only on his explicit word).
- Monetisation locked: Free $0 + ads / Premium $4.99mo $39yr /
  Max $9.99mo $79yr / Lifetime $99 / BYOK free; India ₹249mo
  ₹1,999yr ₹7,999 lifetime; ads NEVER in the dictation path.
- Standing approvals: build autonomously; push docs to GitHub
  without asking.

## B5. Meta hackathon — submitted, parked until approval notice
- Application SUBMITTED 2026-10-24 ~11:49 IST, status "Pending", NO
  reference number. Account desukab@mailsi.dev, handle desukab,
  Hyderabad, Indie Dev Track, idea = wahtuh-pho Muse Spark
  post-processing for code-switched Telugu–English dictation.
- Approvals notified Oct 26, 9:00 AM ET = Oct 26, 6:30 PM IST.
  One-time reminder cron fires 2026-10-26 18:30 IST (tracked item
  goal_31f20863b1a1). Do NOT re-send that reminder inside other
  messages.
- Head-start plan APPROVED in shape, PARKED: one Muse Spark
  post-processing layer + one demo, submit Wed Nov 4 evening IST
  (hard cutoff Nov 5, 7:30 AM IST). Nothing starts before approval.
  Still open (his decisions, Monday): eval-set reuse (existing eval
  set has NO code-switched clips — 31 monolingual FLEURS clips only)
  and demo format (in-app screen recording vs standalone demo).
  If NOT approved Monday: park entirely.

## B6. Other open threads (do not resurrect unprompted)
- the.hemxnth DM: DUE Sunday 2026-10-25, still unarmed. DM
  @the.hemxnth from @bulugupilli re AI Builder course. NOTHING sends
  without his exact text + time (standing rule: DMs one-by-one, his
  exact text + per-message approval, never invent course details).
- Vaaradhi Farms spec ad: CLOSED BY USER 2026-10-23 ("trash this
  idea and everything"). User-held pause, not a permanent ban —
  reopen only on his explicit word. Do NOT re-pitch.
- US Tech Page: separate fresh English tech identity (X/YouTube/
  Reddit/Product Hunt), explicitly NOT @bulugupillitech. Side chat
  794919d5-e0f8-4df6-860e-74cd78887ac5, plan at
  ~/workspace/phonebuilder-page/first-9-posts-plan.md. User must
  create the fresh account himself (phone/email verification).
- Remote job applications: user wants Muse to find/apply using
  portfolio + GitHub. Master inventory at
  goals/remote-job-applications/files/master-inventory.md. 3 questions
  UNANSWERED: target role families? existing resume or build from
  GitHub? basics (India-based remote-worldwide OK?, salary, start
  date). Submit button stays his until a standing rule.
- SeleKyT (monetisation candidate #1, decision OPEN since 2026-10-21):
  repo desukab/selektyt, 537 commits; PyPI selekyt 0.3.1 live but
  repo main is 0.4.0 (best version unreleased); recommendation
  delivered: one-time ~$39–49 license; viralclip-android (MIT) = free
  funnel only. Telugu-moat claim currently FALSE (bundled Whisper
  tiny fails Telugu). Open: English-first paid launch now vs
  Telugu-first.
- Save ₹9,00,000 for a MacBook (goal_4d479d99afbf): via bulugupilli
  growth → income. Savings amount unknown, no deadline.
- Gmail: connected ONLY so Muse looks at incoming mail and tells him
  when mail arrives — NOT for broad mailbox learning (he declined
  that pass 2026-10-24). Do NOT re-offer mailbox learning.
- USDT dusting-scam heads-up delivered 2026-10-24 (Trust Wallet
  "Received: 86,399,997.5 USDT") and LiteLLM 1.107.0 backdoor heads-up
  delivered 2026-10-24 — user has not replied whether he touched
  either. Do not nag, do not re-ask unprompted.
- AI video generation is BLOCKED (media.generate_video 403, region
  restriction — do NOT retry; animation is local PIL/ffmpeg).
- Storage: main disk /home/hatch = 100 GB total, ~19–22 GB used,
  ~78–81 GB free. /tmp = 512 MB tmpfs — render temp dirs MUST live
  under workspace, never /tmp.
- GitHub pushes ONLY via the GitHub connector API
  (/opt/hatch/bin/github push_files) — SSH blocked; payloads
  <~120 KB/call; no binaries; .github/workflows/* always 403;
  create_repository 403 (the App cannot create repos — the user must
  create the empty repo first, as he did for Duino-Simulator).

## B7. Where the full record lives (give these to OpenCode too)
- ~/MEMORY.md — curated long-term memory (read it first).
- ~/USER.md, ~/memory/people/INDEX.md, ~/memory/groups/INDEX.md.
- ~/workspace/goals/*/GOAL.md + files/ + hidden_files/ per goal.
- ~/workspace/bulugupilli/ — house-style, voice-style, memes,
  beluga-study, video-series/reference, animatic-research.
- ~/workspace/wahtuh-pho/ — foundation, docs/PROJECT_STATUS.md,
  docs/STRATEGY.md (local only).
- This handoff file itself, in the Duino project folder, so it
  travels with the repo push (do NOT push it if Bharath says the
  repo must contain code only — otherwise keep it, it is the
  transfer record).

END OF HANDOFF. If anything in Part A conflicts with Part B, Part A's
build rules win for Duino, and the STOP order in B1 wins for Telugufy.
When in doubt, ask Bharath once, in one line, and wait — do not
guess-build from a half-understood idea.
