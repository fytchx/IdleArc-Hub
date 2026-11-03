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

## Arcana Test implementation: 12-language UI phase 1 (2026-11-02)

- Owner explicitly authorized **TEST ONLY** for all 12 supported languages, no provider fees, with user-generated/player guide translation postponed. Imperfect UI translations during preview are acceptable; hold production until the feature alone passes review.
- Work tracked in Arcana draft [PR #86](https://github.com/fytchx/Arcana/pull/86) from feature branch `feature/localization-12-languages-20261102`, based on current production commit `b8455405eae33fdbd96bcd9a8af37270ed78e24e`. PR is **not merged**.
- Native-name header selector, 12 languages, saved local preference and browser detection; 110 curated English UI strings with human-authored localized values for each of 11 non-English locales; exact-match DOM translation of visible text and common input labels, with English fallback; local date display; no translation API, fee or new server dependency.
- Protected rich article/guide and Handbook prose from partial automatic substitution. This is **interface-first coverage**, not a claim that the entire website, all games terms or guides are translated. Legacy /classic, user submissions, Handbook prose, featured guide prose and long descriptive content still require later scoped work.
- Added pure localization tests and a Playwright 390px/360px browser test switching all 12 languages, testing persistence and horizontal overflow. CI workflow extended to execute it.
- On 2026-11-02, Railway `Arcana Preview` / `Arcana-Test` was connected to this feature branch; latest deployment of commit `9501bcc4e374378e030bba323b874e7f581b1f7e` returned **SUCCESS**. Do not confuse this with live: `Arcana Clean Staging` / `Arcana Live` on `main` was untouched, and preview's separate `/data` mount stayed in place.
- GitHub `Arcana Checks / source` passed at latest SHA. Mobile CI was still running when this note was written. Review live CI and exact preview deploy SHA before claiming browser QA passed.

Next: complete browser QA, fix any issues in test, iterate on tool and Handbook UI localization and preserve original game terminology. Do not merge into production without new owner authorization.

### Preview verification completed (2026-11-02)

- Arcana Test Railway deployment `3626c669-c36b-4feb-a75b-da297fc58efc` **SUCCESS** at exact SHA `9501bcc4e374378e030bba323b874e7f581b1f7e` on feature branch.
- GitHub Actions `Arcana Checks` run `41538937985`: **source SUCCESS and mobile SUCCESS**; the new `tests/next_mobile_locales.py` Playwright step completed successfully, switching all 12 choices on mobile width, checking persisted selection and horizontal overflow.
- Live Railway service still **SUCCESS** at original production SHA `b8455405eae33fdbd96bcd9a8af37270ed78e24e` with no release or data-volume change.
- Preview link: `https://arcana-preview-app-preview.up.railway.app/#/home`. This confirms basic UI/localization plumbing, **not** full translation coverage or native-speaker review.

## Arcana Test localization phase 2 (2026-11-02)

Owner: “Okay looks good keep sending it.” This continues **test only**, without authorizing production deployment, paid translators, or translating contributed long-form content.

- Added `next/i18n-extra.js` (46 additional UI phrases for 11 non-English locales) and `next/i18n-handbook.js` (23 Handbook navigation / question / featured guide metadata phrases), building on existing 110 phrases per locale. Total **179** curated phrases per non-English locale, with English fallback.
- Added header-synchronized Profile language select, curated labels for more Pathfinder, Codex, Account, tool categories and chapter cards; locale-sensitive uppercase chapter context; localized featured-guide title; small transparent notice on English-only featured guides, community guides and Handbook article text.
- Does **not** auto-translate arbitrary player submissions, Handbook bodies, full featured guide text or preserve exact locale-specific game naming beyond the reviewed glossary. Source HTML/wiki editor text and original item/skill values are preserved; no network translation.
- Expanded `tests/next_mobile_locales.py` to check Account selector, switching to German, Handbook chapter title and featured-guide heading. CI first caught a legitimate bug: composite chapter title `1 · Getting started` didn't match exact-string translation. Fixed by explicitly translating the structured Handbook label. At commit `eea26742534cad2e98ffbf0ef9eab404a17ca155`, both GitHub `Arcana Checks / source` and `Arcana Checks / mobile` are **SUCCESS** (run `41541249022`).
- Railway Arcana Test had watch patterns excluding `next/**`, causing this Handbook-only commit to be SKIPPED. Updated **Test service only** to include `next/**`, preserving all existing patterns and the isolated `/data` volume, then reattached the same feature branch to trigger an exact-current-commit build. This does not change the live Railway service or production watch patterns.
- GitHub PR [#86](https://github.com/fytchx/Arcana/pull/86) stays draft and unmerged. No production deployment authorized.


### Phase 2 preview release verification

- Railway Arcana Test deployment `b279c97c-d975-4b97-9b7d-b6492f40031a` reached **SUCCESS** on 2026-11-02 at exact commit `eea26742534cad2e98ffbf0ef9eab404a17ca155`.
- GitHub Actions run `41541249022`: both `source` and `mobile` completed successfully, including 12-language selector smoke, Account preference changes, German Handbook chapter and featured guide title checks.
- Live `Arcana Clean Staging` / `Arcana Live` remained on previously verified production `b8455405eae33fdbd96bcd9a8af37270ed78e24e` with SUCCESS. **Only the isolated Test service source/watch patterns were changed.**

## Full no-fee localization release candidate architecture (2026-11-02)

Owner explicitly asked for **all 12 languages**, source-backed terminology add-ons, every part of the published Handbook and the featured Retaliation Warrior guide, a full audit, and **strict English parity**. Main release requires **new explicit owner approval** after Test QA. Community-contributed guides are deferred by owner. Do not merge draft PR #86 before that approval.

Implementation branch: `fytchx/Arcana:feature/localization-12-languages-20261102` (draft [PR #86](https://github.com/fytchx/Arcana/pull/86), based on production main merge `b8455405...`). **No production code, Railway service, or /data change.**

- 12 independent game term packs `next/game-locales/{en,de,es,fr,it,ja,ko,pl,pt,ru,tr,zh}.js`; each contains 264 inventory entries. Names sourced from historical Hub verified snapshots: 90 class skills/branches, 24 runewords, 40 equipment names, 26 affixes, 7 rune families, 14 biomes/special zones and core stat/class labels. Distinguish `source-name` retained English vs `editorial-*` tentative localized terms; **not verified exact 1.3.13 in-game translated key/value equivalents**.
- `next/i18n-game.js` lazy loads only selected locale, keeping English-first performance. All UI locale dictionaries stay static and fee-free.
- For content, `scripts/export-i18n-content.mjs` snapshots public Handbook pages, owner-authorized featured guides and safe UI phrase candidates. `scripts/translate-i18n-content.py` uses the open-source `facebook/m2m100_418M` (MIT license, all 11 targets) **at GitHub Actions build time**, not at page-view time; saves static JSON under `next/generated-locales/<language>.json`. A workflow in `.github/workflows/arcana-translations.yml` runs on the public Arcana repository's standard runner (GitHub Docs state those are free for public repositories) and commits generated files back **only to the feature branch**.
- `next/i18n-content.js` provides language-specific Handbook/featured-guide content when source SHA-256 matches the current exact English text, and offers a machine-translation disclosure and user toggle to the English original. Data, formulas, user submissions, Markdown link targets and numbers are not sent to a paid API, and translations are not written into live account/wiki data.
- `scripts/audit-i18n.mjs --strict` checks every generated article's original source hashes, numeric tokens, wiki link destinations, ordinary URLs and table structure. GitHub CI runs this gate **when generated files are present**. A browser regression test includes language switching and English guide/Handbook round-trip comparisons.
- English is the default until **explicit** language selection (the latest owner requirement takes priority over earlier automatic browser-language switching suggestions). The source blob SHAs of `next/handbook-content.js` and `next/guides-content.js` on the feature branch were individually compared to `main` and were **exact matches**: `1dd7f06af916c87a44cfa0a69fca74f568903f0e` and `4cb328bc5a5561ebaff7356603edb1b627bdb1b3`, respectively.
- Critical safeguards: translation must not alter numbers/links/table columns, original URLs or wiki ids; original English is retrievable. Automatic content is **unreviewed** machine translation; native-speaker review or confidence QA is still needed before a public promise of correctness.
- Remaining release criteria: the offline model run finishes and commits all 11 content packs, strict audit and source/mobile CI pass, Railway Test serves the exact commit, and we audit other Next sections and any legacy/classic routes the owner wants covered. Until those are verified, this is **NOT production ready**. Do not claim it is fully translated or released.

### Classic coverage and regression repair (2026-11-02)

- Added `src/legacy-i18n.js` and `src/legacy-i18n.css` to the Arcana feature branch so the old `/classic` shell shares the same language selection and curated translations as Arcana Next. Original English remains the default. Old long editorial content, player submissions and Journal articles are not claimed fully translated.
- Arcana's existing design requires **one stylesheet entrypoint**. An initial additional stylesheet link failed the source/Railway build and was corrected. The Classic localization stylesheet now lives inside the single ordered `src/css-bundle.mjs` list, before the final `reading-standard.css`, and `tests/css-bundle.test.mjs` was updated to assert the new entry. Do not restore the duplicate CSS link.
- Added `tests/classic_mobile_locales.py` to exercise Classic's actual header language control, German navigation and English restoration, and isolated the unrelated legacy `tests/mobile_smoke.py` mock-loader from loading the real new entrypoint twice.
- GitHub `Arcana Checks` run **41549087675** on commit `f32cf0309754675a168162a5a686ff072612b983` completed **source SUCCESS and mobile SUCCESS**. Railway Arcana-Test on the same commit **SUCCESS**, while Main remains unchanged on `b8455405...`.
- **Editorial model build and strict audit remain pending**; do not call this production-ready or propose merge before all eleven JSON translations, audit and native-language quality review.

### Offline translation build reliability update

- The initial GitHub Actions job (`41547440161`) was observed still running a single serial 11-locale M2M100 translation step with no generated JSON yet. To reduce the sequential runtime and require complete successful output, the TEST feature branch changed `.github/workflows/arcana-translations.yml` in commit `925a10eda40f73e7c1130e7c09bde8fc072f6b94` to 4 parallel language shards (de/es/fr, it/ja/ko, pl/pt/ru, tr/zh), each uploading JSON artifacts. An `assemble` job combines all shards, runs `node scripts/audit-i18n.mjs --strict`, and only then commits JSON to the Test branch. The new workflow is run `41550105156`, initially pending. This is a build process, NOT proof the translations are finished.
- Production remains forbidden until all shard jobs and assemble succeed, GitHub source/mobile checks pass on the resulting commit, Railway Test reports SUCCESS at the exact SHA, and the owner has reviewed/explicitly authorized Main.
