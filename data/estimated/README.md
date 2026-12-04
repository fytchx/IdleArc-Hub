# Estimated game mechanics and planning models

This directory now contains **3 versioned estimate/model records** (as of 2026-10-30): [ML XP journey](mastery/ml-xp-journey-2026-10-30.json), [conditional pity cost model](upgrades/pity-planning-model-2026-10-17.json), and [manual damage model](combat/manual-damage-model-2026-10-23.json).

They preserve screenshot reports, assumptions and mathematical models separately from confirmed game configuration values. ML 43–183 is particularly sparse, and pity carryover and exact damage rounding remain unverified.

Do not present modeled outputs as recovered server formulas or publish current-patch guarantees without new evidence.

## Separate preview-only ML XP research (not a curated dataset)

Arcana PR [#75](https://github.com/fytchx/Arcana/pull/75) contains a later experimental model with 33 rounded screenshot observations through ML 571 and a separate fighting-ML input. It was merged into an old Arcana Preview branch, not current main. The prior conversation record confirms `MLxp.zip` was uploaded and reviewed on 2026-10-29 (36 images, 3 duplicate pairs, 33 unique); the raw archive is not in the Hub intake/current Library search, so the 2026-12-04 audit reconciled the committed research notes with that prior review rather than re-opening the images. ML 450 is not a direct observation; the nearest direct samples are ML 420 and 482. Keep this as historical experimental evidence, not a verified/current dataset. See [Arcana Next audit](../../arcana/ARCANA-NEXT-AUDIT-2026-12-04.md).
