package com.bulugupilli.learnarduino.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// AD PLACEMENT ARCHITECTURE — no live ads in this build.
//
// adsEnabled = false in the debug APK, so the delivered APK contains
// NO ads at all: no AdMob SDK, no network calls, no ad views. Every
// slot below renders NOTHING while this flag is false. At Google Play
// publish time, flip this flag and wire the real AdMob unit IDs +
// mediation inside the marked slots only — never anywhere else.
//
// WHY these placements (documented in README.md):
// - Native card in the feed + rewarded opt-in have the highest eCPM
//   without hurting retention. Retention is what makes ads pay.
// - Banner only on Home/Lessons list, never on a working screen.
// - Interstitial only at a natural break (lesson completed), capped
//   to once per session, never on the first lesson / first run.
//
// HARD RULES (AdMob / Google Play policy — breaking these gets an
// account banned and revenue clawed back, so they earn LESS, not more):
// - NEVER cover the Run button, simulator controls, code, or serial
//   monitor with an ad.
// - NEVER place an ad next to a tap target where accidental clicks happen.
// - NEVER hide, delay, shrink, or obscure an ad's close button.
// - NEVER make an ad unclosable or trick users into clicking.
// That is why there are NO ad slots on Lesson detail, Circuit, Code,
// Serial, or the Playground editor — only the slots listed below.
object AdConfig {
    const val adsEnabled: Boolean = false
    // TODO at publish time: real AdMob unit IDs + mediation setup here.
    const val nativeAdUnitId: String = ""
    const val bannerAdUnitId: String = ""
    const val rewardedAdUnitId: String = ""
    const val interstitialAdUnitId: String = ""
}

/** 1. Native-style card slot in the Home / Lessons list feed.
 *  Same card shape as a lesson card, labelled "Ad", never covering
 *  content. Renders nothing while ads are disabled. */
@Composable
fun AdNativeCard() {
    if (!AdConfig.adsEnabled) return
    // TODO at publish time: load a NativeAd into this card shape.
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Ad", style = MaterialTheme.typography.labelSmall)
            Text("Sponsored", style = MaterialTheme.typography.titleMedium)
        }
    }
}

/** 2. Bottom banner slot — Home / Lessons list ONLY, as a list item
 *  at the bottom (never an overlay, so it can never cover content).
 *  Never used on Lesson detail, Circuit, Code, or Serial screens. */
@Composable
fun AdBannerSlot() {
    if (!AdConfig.adsEnabled) return
    // TODO at publish time: load a BannerAd (AdView) here.
    Card(modifier = Modifier.fillMaxWidth()) {
        Text("Ad", modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.labelSmall)
    }
}

/** 3. Rewarded-ad slot (optional, user-chosen only): watch an ad to
 *  unlock an extra playground component / challenge pack. Never
 *  forced, never gates a core lesson. Returns true when the caller
 *  should unlock the bonus (in this ads-off build: free unlock, so
 *  the bonus is testable without any ad). */
@Composable
fun RewardedUnlockButton(onUnlock: () -> Unit) {
    Button(onClick = onUnlock, modifier = Modifier.fillMaxWidth()) {
        Text(if (AdConfig.adsEnabled) "▶ Watch an ad to unlock the bonus pack (optional)"
             else "Unlock bonus pack — rewarded ads are off in this build, so it unlocks free here")
    }
    if (AdConfig.adsEnabled) {
        // TODO at publish time: show a RewardedAd here; call onUnlock()
        // only after the user actually watches it to completion.
        Text("Bonus pack is optional — all 16 lessons stay free.", style = MaterialTheme.typography.bodySmall)
    }
}

/** 4. Interstitial gate: call after a lesson completes. Shows an
 *  interstitial ONLY at that natural break, max once per session,
 *  never on the first lesson / first run. With ads disabled this is
 *  a no-op. The caller owns the session cap. */
class InterstitialGate {
    var shownThisSession: Boolean = false
    fun shouldShow(completedBefore: Int): Boolean =
        AdConfig.adsEnabled && !shownThisSession && completedBefore >= 1
    fun markShown() { shownThisSession = true }
}
