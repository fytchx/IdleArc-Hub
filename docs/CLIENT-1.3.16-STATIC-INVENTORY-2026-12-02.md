# IdleArc 1.3.16 static client inventory · December 2, 2026

**Source:** `IdleArc-1.3.16-split-apks.zip`  
**Game client:** 1.3.16 (versionCode 177)  
**Package:** `com.mikhaelstudio.idlearc`  
**Exported:** 2026-11-20T21:54:37.796127Z  
**Archive SHA-256:** `d7088a3918d82557401f8f8b785cd6058f093d088484c86b560a880acb6961f1`  
**Review status:** static inventory reviewed; runtime/server behavior not inferred from client strings alone.

## 1. Integrity and package inventory

The ZIP passed CRC validation. All five nested APK byte lengths and SHA-256 values match the supplied `manifest.json`.

| Split | Entries |
|---|---:|
| `base.apk` | 1,244 |
| `split_config.arm64_v8a.apk` | 11 |
| `split_config.en.apk` | 6 |
| `split_config.es.apk` | 6 |
| `split_config.xxhdpi.apk` | 21 |
| **Total** | **1,288** |

The base APK contains 1,001 Android asset entries. The Flutter asset tree contains 981 files: 930 image assets, 50 audio assets and one JSON data file. Across the Flutter asset tree, file types are 911 WebP, 19 PNG, 50 WAV and one JSON. The ARM64 split contains six native shared libraries, including `libapp.so`, `libflutter.so`, `libdartjni.so`, and Sentry libraries.

## 2. Flutter asset map

Largest visible asset groups by directory:

| Directory | Files |
|---|---:|
| `images/items/skins` | 128 |
| `images/classes/skills` | 90 |
| `images/tower/backgrounds` | 78 |
| `audio/sfx/attacks` | 50 |
| `images/items/materials` | 50 |
| `images/items/gems` | 41 |
| `images/tower/monsters` | 20 |
| `images/monsters/tower` | 15 |
| `images/tower/bosses` | 10 |

Other visible asset families include biome artwork, Convergence stage art, class/skill artwork, item and monster imagery, season-pass promotional images, fonts and sprite-bound metadata. These are client-present assets; their presence does not establish that every asset is currently used or enabled in a live realm.

## 3. Embedded localization modules

The compiled ARM64 Flutter library contains app localization modules for 12 languages:

`de, en, es, fr, it, ja, ko, pl, pt, ru, tr, zh`.

This establishes that localization code is embedded in the client. It does not by itself establish that every language is selectable in the current UI, that every string is translated, or that server-delivered text is localized.

## 4. Client-visible gameplay and service surface

Static string inspection of `libapp.so` exposes a broad client feature surface. The following are route/path families and model/UI names found in the binary, not a guarantee that each route succeeds or is currently enabled.

- **Combat and progression:** combat tick/start/status, monster selection and lock, session-stat reset, biome selection/exit, mastery, progression pause, monster lists and zone selection.
- **Characters and skills:** class selection/change preview and undo, combat stance, class-skill allocation/application/level-up, passive skill tree allocation/reset and saved presets.
- **Equipment and forge:** equip/unequip, item lock/sell, gear presets, crafting options, affix rerolls/locks/unlocks, reforge, tier/level upgrades, awakening and awakening randomization, transmutation, drop-bonus enhancement and retyping.
- **Runes and gems:** rune upgrade/bulk-upgrade, rune salvage, gem socket/unlock/upgrade/unsocket, gem fusion and socket overview.
- **Pets:** hatch/choose hatch, batch hatch (`pet/hatch-batch`), pet reroll, auto-sell, compound, bulk reforge (`pets/reforge/bulk`), bulk bonus swap, pet storage, favourites and pet activation.
- **Endgame and seasonal systems:** Convergence entry/hold/seats/lattice/loadouts, tower attempts, dungeon and boss-fight automation, guild boss, raid-related UI, season-pass tracks and season transitions.
- **Economy and account:** materials exchange/transmutation, currency balance/packs, Premium automation settings, mail, achievements, chat, guilds, friends, profile and account/authentication routes.

The binary includes client-side models and labels for several automation and safety systems (pet keep/protection rules, saved presets, bulk operations, pause/decision states and upgrade summaries). These strings can guide targeted tests, but do not substitute for server configuration or observed request/response evidence.

## 5. Noteworthy embedded mechanic descriptions

These are literal client descriptions worth preserving for later config/traffic checks. They are not independently verified formulas or universal live rules.

- **Astral Catalyst wording conflict:** one client description says the +5%-of-base-roll drop-bonus enhancement is bound to the item and follows it through transmutation, retyping, upgrades and Awakening; another says the enhancement belongs to the equipment slot and remains when the item is swapped. The two descriptions conflict on binding behavior. Do not turn either into guide advice until the applicable rule is verified against the current server config or controlled gameplay.
- **Drop guarantee wording:** a client string references a guaranteed drop after 16,000 kills. The exact target, scope, counter behavior and realm applicability are not established by this string alone.
- **Extra-kill wording:** a skill description says an extra kill grants full gold, experience, item drops and materials; cannot chain; does not advance monster progression; and stacks with the pet Extra Kill affix and Warrior Bloodthirst. Treat this as client-described behavior pending server/config confirmation.
- **Damage multiplier wording:** a client explanation describes every full 100% as a guaranteed multiplier step, with the remainder rolled for another step; its example says 150% means double damage with a 50% chance of triple. It states that this applies to player, pet and elemental damage. Preserve as a client description, not a newly verified server formula.

## 6. Version context and cross-source links

The Hub already records the 1.3.16 release comparison against the 1.3.15 client and the two November 20 traffic captures in [CLIENT-1.3.16-AND-CONFIG-2026-11-20.md](CLIENT-1.3.16-AND-CONFIG-2026-11-20.md). That report records 1,260 identical files, 25 modified, three added and two removed when comparing build 177 with build 176; packaged game art/audio was byte-identical. It also records the separately retrieved server config `2026-11-13-009` and its field-level changes. Consult that report for the exact config deltas; this inventory does not duplicate or replace the config evidence.

The 1.3.15 pet-management report remains the detailed client comparison for the batch-hatch and expanded Bulk Reforge workflows: [PET-MANAGEMENT-UPDATE-1.3.15.md](PET-MANAGEMENT-UPDATE-1.3.15.md).

## 7. Evidence boundaries and next research

**Verified directly from this archive**
- Package identity, build number, export timestamp, ZIP integrity, split entry counts and all five APK hashes.
- Flutter asset counts and directory group counts.
- Presence of the listed localization modules, route strings, models and UI labels in the compiled ARM64 client.

**Not established by this static inspection**
- Whether a client route is accepted by the server, its exact payload schema, permissions, cost or success conditions.
- Whether strings describe current live behavior or legacy/disabled UI.
- Exact formulas, drop rates, odds, thresholds, or server-side rule precedence.
- Whether every localization is complete or exposed to players.

**Recommended follow-up**
1. Correlate candidate routes with de-identified PCAP request/response pairs and the matching server config.
2. Compare the 25 modified client files against build 176 at the file and symbol level before attributing behavior changes.
3. Inspect selected assets visually and map their filenames to item/monster/skill records.
4. Keep any account-specific traffic, identifiers, character values and chat content in the original private captures; publish only de-identified schema and aggregate evidence.

Raw source remains in the user's Library. This document is a reviewed index, not a replacement for the APK archive.
