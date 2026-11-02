# IdleArc Launcher

A personal Android app that runs IdleArc **alt accounts** from the browser version of the game. Each alt stays logged in on its own, and the app notifies you when timers like boss fights are ready.

Your main account stays in the real IdleArc app, which already gets push notifications.

## What it does

- **Up to 3 alts, isolated.** Each alt runs in its own process with its own browser storage (cookies, localStorage, IndexedDB), so every alt stays logged in. Each alt also gets its own entry in Recents, so you can switch between them like separate apps, and you can add a home-screen icon per alt.
- **Timers from the game's own requests.** The page is wrapped with a passive watcher (`app/src/main/assets/hook.js`) that only *observes* fetch/XHR/WebSocket sends. When a request matches a timer you've taught it (for example, "attack boss"), that alt's countdown starts.
- **Notifications that repeat.** When a timer finishes you get a notification. It repeats every N minutes (30 by default, up to 12 times) until you start the fight again, which restarts the timer, or until you tap **Stop reminding**.
- **Background freeze (on by default).** Hidden alts have their JavaScript paused, so two alts don't eat CPU and battery at the same time.

It never clicks, sends or automates anything in the game.

## Setup

1. Install the APK from the latest [Release](../../releases), and allow "install unknown apps" for your browser/files app.
2. Open it, enter the IdleArc web URL, and allow notifications.
3. Tap **Open** on Alt 1 and log in. Do the same for Alt 2.
4. Teach it the boss timer once: in an alt, tap the floating **☰** → **Learn a timer…** → **Start**, attack the boss, then **☰** → **Finish learning**. Pick the request that appeared and check that the countdown says 180 minutes. Then save. The timer applies to all alts.

If the game changes and detection stops working, delete the timer and learn it again. **☰ → Start a timer manually** is always there as a fallback.

## Building

Lives in the IdleArc Hub under `launcher/`. Pushes to `main` that touch `launcher/` run `.github/workflows/launcher.yml`, which builds a signed APK and publishes it as a `launcher-build-N` release.

The build needs the signing key (alias `ial`, password `idlearc-launcher`) in one of two places:
- **Uploaded file:** `launcher/app/release.jks`, added through GitHub's web *Add file → Upload files*. The Hub's `.gitignore` only blocks `*.jks` for local git, not web uploads.
- **Secret:** `LAUNCHER_KEYSTORE_B64`, holding the base64 of the key.

Always use the same key. A build signed with a different key can't update the installed app, and reinstalling wipes the alts' logins.

## Known limits

- Google sign-in sometimes refuses to work inside embedded browsers. If IdleArc's Google login fails, use a different login method for the alts.
- Notifications from IdleArc itself (server push) don't reach the alts. Only this app's timers do.
- The background freeze means a hidden alt's page isn't running. Turn it off in Settings if the web version needs to stay active to progress.

## Select pets

In an alt, long-press one pet to turn on IdleArc's select mode, then **☰ → Select pets by rarity / type / bonus…**. Tap any one pet. You get a list of what differs between pets: text like `"+#% Gold Find" (any amount)`, border/glow colours (rarity), and pictures (type). Tick what you want (all ticked must match) and press **Select them** (or **Reforge (×3)** for the largest multiple of 3). It ticks the matching pets only. **You press the game's confirm yourself.** If tapping a pet doesn't visibly select it, it stops after the first one and changes nothing else.

## Switching alts

Inside any alt, tap **☰ → Switch account…** to jump straight to another alt or the launcher home. Each alt also keeps its own entry in Recents and can have its own home-screen icon.

## Recording traffic (bug hunting)

For finding flaws to report, an alt can record what it sends and receives: **☰ → Record traffic**. Turn it on, do the thing you want to inspect, then **Stop** and **Share log** (also available from the launcher home under *Bug hunting*). The log is a plain-text file of requests and responses.

This is strictly passive. The launcher records traffic; it never forges, edits, replays, or automates requests. The intended use is to spot places where the server trusts the client — a result the client reports rather than the server deciding it, a skipped cooldown check, a value never re-validated — and **report** them. Finding is the paid work; farming an exploit instead of reporting it is not.
