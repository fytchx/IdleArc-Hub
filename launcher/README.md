# IdleArc Launcher

A personal Android app for running IdleArc **alt accounts** from the browser version of the game, with timers that send heads-up notifications. Your main account stays in the real IdleArc app.

## What it does

- **Up to 3 alts, isolated.** Each alt runs in its own process with its own browser storage (cookies, localStorage, IndexedDB), so every alt stays logged in. Each gets its own Recents entry and can have its own home-screen icon.
- **Fast switching.** Inside any alt, tap the floating **⇆** → **Switch account…** to jump to another alt or the launcher home.
- **Two at once.** Inside an alt, **⇆ → Side by side with…** opens another alt in split-screen. Go full-screen on one and the other keeps running in the background (turn off the background freeze in Settings if you want it fully active while hidden).
- **Timers from the game's own messages.** A passive watcher sees the requests and live-connection messages the game sends and receives. When one matches a timer you've taught it (attack a boss, start a dungeon, receive loot), that alt's countdown starts. It only observes — it never sends, changes, or automates anything.
- **Heads-up notifications.** When a timer finishes you get a high-priority pop-up with sound, like a chat message. It repeats every N minutes until you act or tap **Stop reminding**.
- **Dungeon cooldown picker.** A timer can have several cooldowns (e.g. 30 / 120 / 480); when it fires you pick which one, defaulting to your last choice.
- **Background freeze (on by default).** Hidden alts have their JavaScript paused so two alts don't eat CPU and battery at once.

## Setup

1. Install the APK from the latest Hub release, and allow "install unknown apps" for your browser/files app.
2. Open it, confirm the IdleArc URL, and **allow notifications**. Use **Send test** to confirm the pop-up works.
3. Tap **Open** on an alt and log in. Repeat for the others. Rename them and add home-screen icons if you like.
4. Teach a timer once: in an alt tap **⇆ → Learn a timer → Start**, do the action, then **⇆ → Finish** and pick the message that matches. Set the countdown (or several, for dungeons) and save. It then applies to every alt.

## Building

Lives in the IdleArc Hub under `launcher/`. Pushes to `main` that touch `launcher/` run `.github/workflows/launcher.yml`, which builds the APK and publishes it as a `launcher-build-N` release. The signing key is stored in the repo (`launcher/app/release.jks`, generated and committed on the first keyless build), so every build installs over the last and keeps your data. Keep the Hub private.

## Performance mode

IdleArc is a Flutter app — it repaints the whole screen on a canvas at your phone's full refresh rate, which is why it's heavy. Performance mode (on by default) makes the launcher cap how often the game redraws and how many pixels it renders. It touches only drawing, never input or game logic, so responsiveness is the same or better. Tune the frame cap and render resolution in the launcher; lower is lighter and choppier. Changes apply when an alt reloads.

## Home-screen icons

Each alt can have its own colour (launcher home → an account → Colour) and its own home-screen icon (→ Home icon), so you can tell them apart at a glance. The app icon is the Arcana triangle.

## Quick actions (keybinds)

In an alt, **⇆ → Quick actions**. Each quick action is one press = one action, bound to a key (volume up/down, or a Bluetooth keyboard/controller key) and/or a small button on screen. Long-press an on-screen button to edit it.

- **Tap a button on screen**: you tap the spot once to record it; the action taps it for you. Works for any button, but only on the screen where that button is (the rune reforge button, for example).
- **Learn an action**: works like learning a timer; it re-sends that exact request from any screen, using the game's own login. Best for fixed actions like starting a boss fight or a dungeon. Requests that name specific items (which runes to reforge) go stale, so use a tap for those.

IdleArc allows macros but not bots, so quick actions never repeat, loop, chain or run on a schedule. Holding a key doesn't repeat it, and a press within 0.7s of the last is ignored.

## Recording traffic (bug hunting)

In an alt, **⇆ → Record traffic**. Turn it on, do the thing you want to inspect, then **Stop** and **Share log** (also on the launcher home under *Bug hunting*). Share log packs a zip with `raw/<alt>.jsonl` (every entry, full untruncated bodies, one JSON object per line) and `readable.txt` (the same, laid out by time). Server responses are kept whole up to 512 KB each; images and other binary assets are skipped. Each alt keeps roughly the last 80 MB on the phone, rotating old entries out.

Passive only: it records, it never forges, edits, replays or automates. Use it to spot where the server trusts the client (a result the client reports, a value echoed back unchecked, an action with no cooldown check) and report what you find.

## Gear compare

When you browse gear (the choose list, a single item, the forge), a card pops over the game showing each item's stat changes vs what you have equipped in that slot, green up and red down. It reads the item data the game already sends and compares it to your equipped item; it shows per-stat deltas only and makes no single damage verdict, because the real damage formula is multiplicative. Toggle in Settings.

## Known limits

- Google sign-in sometimes refuses to work inside embedded browsers. If it fails, use another login method for the alts.
- Notifications from IdleArc's own servers don't reach the alts — only this app's timers do.
- The background freeze means a hidden alt isn't running; turn it off in Settings if the web version must keep progressing while hidden.

