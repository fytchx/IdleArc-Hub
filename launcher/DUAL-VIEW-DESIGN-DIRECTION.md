# IdleArc Launcher: Dual-View Design Direction

**Status:** Confirmed product direction for future design; not implemented or tested yet.  
**Recorded:** 2026-11-02

## Confirmed goals

- Show two IdleArc alt screens at the same time.
- Treat each alt as its own live app session. Changing focus must not navigate away, recreate the WebView, or reload the game.
- Add a focus option. The primary screen gets the higher performance setting; the secondary remains visible at a lower, configurable frame rate and render resolution. The user is comfortable with low FPS on the secondary.
- Allow focus to move between screens, with an option to keep focus locked.
- Prioritize responsive play and stable performance on the user's Samsung A15 (4 GB RAM).

## Existing implementation facts

- The launcher currently provides three alt activities, each in its own Android process and WebView data directory to keep browser storage and logins separate. See `AndroidManifest.xml` and `App.kt`.
- Its current performance hook changes `devicePixelRatio` and coalesces `requestAnimationFrame` callbacks before the Flutter web game loads. See `assets/perf.js`.
- Frame cap and render scale are currently stored as shared launcher settings, not as primary/secondary per-screen settings.
- The launcher README describes the game as Flutter-based and the current performance mode as affecting rendering.

## Design and engineering work still needed

- Prototype two live account activities in Android multi-window / split-screen and verify they remain loaded while focus changes.
- Add per-session frame-rate and resolution controls so the secondary can be throttled independently.
- Verify on the actual game build that throttling the Flutter WebView preserves acceptable controls, game progression, networking and cooldown behavior.
- Test memory use, heat and responsiveness with two active sessions on the Samsung A15. Android may still reclaim a process under memory pressure, so recovery behavior should be considered.

This file records product direction only. It does not modify or deploy the launcher.
