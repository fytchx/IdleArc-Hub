# Arcana localization discovery and fee-free direction (2026-11-02)

## Source inspection: verified client locale presence

User-provided original: `IdleArc-1.3.13-split-apks.zip` (119,128,035 bytes), Google Drive ID `1oCMHyXkW5hx1kTLhfLi7x8TfhWx9BNrB`, catalog source `idlearc-client-1.3.13-2026-10-30`.

Inspected non-destructively on 2026-11-02:
- Top-level archive has `base.apk`, `split_config.arm64_v8a.apk`, `split_config.en.apk`, `split_config.es.apk`, `split_config.xxhdpi.apk`. **Do not** infer Flutter language support from the names of Android resource splits.
- In `split_config.arm64_v8a.apk`, `lib/arm64-v8a/libapp.so` (33,293,232 bytes) embeds exact references to `package:idlearc/l10n/app_localizations_<code>.dart` for **12 distinct codes**: `de`, `en`, `es`, `fr`, `it`, `ja`, `ko`, `pl`, `pt`, `ru`, `tr`, `zh`. A generic `package:idlearc/l10n/app_localizations.dart` is also present.
- The same compiled application binary contains readable localized game labels/text, including German examples `Deutsch`, `Monsterstufe`, `Monsterstufenfortschritt`, `Vergeltungsschaden`, and `Passivbaum`.
- The main `base.apk` contains images and Flutter assets, but no separately named `.arb`, `l10n`, `translation`, or `locale` text files were found in the archive listing. Game localizations are compiled into native Flutter code. Their exact complete key/value catalog has **not** been exported or validated.
- This **verifies that German and 11 other locale-specific game localization modules are compiled into client v1.3.13**. It does not independently verify that every string has a translation, every locale is user-selectable in the installed build, or that this covers any server-generated game content. The game’s translated content does not include future Arcana community-written guides.

## User intent and no-fee direction

Owner asks for a subtle discoverable top-right globe and language code, a Settings/Account preference, and language selection affecting the **entire Arcana site**, including player-created guides, without manual author contribution. Owner clarified **do not incur paid translation API fees**. Start with German; design for more locales.

Suggested phased approach, **proposal only, not implemented**:
1. Create first-party `en` / `de` UI translation dictionaries for all Arcana Next pages, calculator labels, errors, and navigation. Preserve stable IDs and stored data. Preserve a glossary of official IdleArc translated terminology based on verified game language examples. Do not indiscriminately copy proprietary compiled strings into a redistributed corpus; check rights/licensing.
2. Translate static editorial material (Handbook, featured guides, Codex descriptions) to versioned locale-specific content files, preserving link tokens, formulas, provenance, and original text. No paid runtime service required.
3. For user-generated guides, **free cross-browser automatic machine translation cannot be guaranteed without running a translation model somewhere**. Native Chrome Translator API currently supports desktop, not Android, so cannot serve as a mobile-wide Arcana translation engine. Firefox Android's own page translate can translate dynamic pages for users but is browser-controlled, not a guaranteed in-app selector.
4. Consider an open-source self-hosted model (e.g. Argos Translate/LibreTranslate) only after measuring Railway RAM, CPU, performance, security and real incremental hosting cost. Open-source = no per-request license fees, **not necessarily no additional hosting fees**. Caching translated revisions helps but does not remove inference cost. Do not ship an unaudited public third-party free translator API, and do not make automatic translation claims without a supported backend.
5. Prefer original-language fallback, "Auto-translated · View original", opt-in or supported detection for browser/device locale, translation quality disclosure, and use a translation-aware content revision cache. Keep translation separate from public source/wiki publishing and protect /data.

No Arcana deployment authorized or performed by this investigation.
