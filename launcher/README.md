# IdleArc Launcher

A personal Android app for running IdleArc **alt accounts** from the browser version of the game, with timers that send heads-up notifications. Your main account stays in the real IdleArc app.

## What it does

- **Up to 3 alts, isolated.** Each alt runs in its own process with its own browser storage (cookies, localStorage, IndexedDB), so every alt stays logged in. Each gets its own Recents entry and can have its own home-screen icon.
- **Fast switching.** Inside any alt, tap the floating **⇆** → **Switch account…** to jump to another alt or the launcher home.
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

Lives in the IdleArc Hub under `launcher/`. Pushes to `main` that touch `launcher/` run `.github/workflows/launcher.yml`, which builds the APK and publishes it as a `launcher-build-N` release. Each build is signed with a fresh key, so installing a new build means uninstalling the old app first (which logs the alts out).

## Known limits

- Google sign-in sometimes refuses to work inside embedded browsers. If it fails, use another login method for the alts.
- Notifications from IdleArc's own servers don't reach the alts — only this app's timers do.
- The background freeze means a hidden alt isn't running; turn it off in Settings if the web version must keep progressing while hidden.

## Watch an upgrade

For min-maxing material farming: in an alt, open **The Forge** for the item you're building toward, tap **⌁ Watch an upgrade**, and tap the material row you're short on (the one showing have / need, e.g. 249 / 285). The launcher reads that number, counts that material's drops from the live messages as you farm, and sends a heads-up the moment you have enough — so you can stop and swap back to higher-XP monsters without overshooting. Live progress shows on the launcher home. Passive only: it counts messages, it never plays for you.

Note: counting assumes each drop of that material arrives as its own live message (the same channel boss/loot timers use). Watch the count on the home screen; if it climbs wrong, tell me what a drop message looks like and the matcher can be tuned.
