# IdleArc 1.3.15 Pet Management Client Comparison

**Reviewed:** 2026-11-05 UTC  
**Scope:** Static comparison of the 1.3.15 Android client against the Hub-indexed 1.3.13 split APK. This records features and safeguards visible in the shipped client. It does not establish server-side costs, eligibility, exact decision order, or whether every path is enabled in every realm.

## Sources and method

- Current source: user-provided `IdleArc-1.3.15-split-apks.zip`, package `com.mikhaelstudio.idlearc`, version 1.3.15, versionCode 176, exported 2026-11-05T05:36:33Z. ZIP SHA-256: `40334c63422aa2c31ecee84eed1826fe12554b9e21c77822759464b7c103435e`.
- Baseline: Hub-indexed `IdleArc-1.3.13-split-apks.zip`, versionCode 174. ZIP SHA-256 at review: `acef6c542903889dcd85109c4b55c54f0d213c699d6528306046dd595aa9d0bc`.
- Compared readable strings from each arm64 `libapp.so` after extraction. The 1.3.15 arm64 split SHA-256 is `dddb08aad9bf15a1f932a1e4f5e980f1ffd443ad76455a0c46099cb316b7de70`; 1.3.13 is `ffcca2cc3d90fb53257d892eeae30fa5824af79569195d5cacab7f4855a6e526`.
- Result: the new batch-hatching code family and expanded Bulk Reforge rules/protection UI are present in 1.3.15 strings and absent in the 1.3.13 comparison. This is client evidence, not a decoded server config.

## New in the 1.3.15 client comparison

### Batch hatching

The 1.3.15 client adds a batch-hatch flow with its own model, config, API service, page mixin, progress/summary UI, and a `pet/hatch-batch` request path. The 1.3.13 client has no matching batch-hatch code family.

Client-facing behavior indicates:

- Choose one egg, 10, 100, or all available eggs. Larger batches are handled by the server in rounds; the client has progress, pause/continue, and summary states.
- Batch hatching requires Premium. One-at-a-time hatching remains a separate option.
- The batch can use pet decision rules to keep, sell, compound, or leave a choice undecided. A fallback path is present when rules do not decide.
- If rules do not select between the two hatch options, the rarer option is chosen. Equal-rarity options are randomized, except two Legendary options are left for the player to choose.
- The batch has explicit pause/decision states for a guaranteed Legendary, Raeik, a tie/undecided choice, pity, pending hatch, and storage capacity. The summary tracks new, kept, sold, compounded pets and shard results.

The app also warns that hands-free hatching can sell Legendary pets that do not match a keep rule. That warning and the underlying auto-sell/auto-reroll systems already appear in 1.3.13; batch hatching is the new layer that can apply the existing rules across many eggs.

### Bulk Reforge rules and protection

The 1.3.13 client already contains a basic bulk-reforge path. In 1.3.15, the client adds a much larger Bulk Reforge settings, selection, protection, confirmation, and results flow, including saved rules and safe-mode controls.

The new UI text exposes protection/keep criteria for pets with affixes, compound levels, favourite species, costumes, names, and saved pet presets. It also exposes bonus/species rules and per-species keep counts. The client states that the equipped team, locked pets, and Raeik are not touched by the operation. Result/undo and leftover handling are represented in the client.

The exact grouping algorithm, eligibility limits, caps, Premium entitlements, and server-side transaction semantics were not independently confirmed from this APK.

## Existing pet systems, not new in this comparison

Pet auto-reroll, existing advanced auto-sell settings, pet favourites, pet presets, storage expansion, and pet mastery from combat all have corresponding strings in the 1.3.13 client. Do not describe those systems as newly introduced by 1.3.15 based on this comparison alone.

## Guide implications

The clearest 1.3.15 guide focus is how to prepare a collection before using Bulk Reforge, then configure batch-hatch decisions so valuable pets are kept and ambiguous/high-value eggs reach the player. Explain the Premium gate and the batch's pause states. Avoid giving exact odds, costs, keep-rule precedence beyond the client text above, or realm-specific behavior until verified against current server config or live gameplay.

## Still unverified

- Current server config values and exact Premium gates for each Bulk Reforge control.
- Exact auto-rule precedence, fallback defaults, rarity thresholds, costs, and per-run limits.
- Whether all described pause states and protections behave identically on live Seasonal and Permanent characters.
