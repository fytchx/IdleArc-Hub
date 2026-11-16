# Pet Management Traffic Observations · 2026-11-03

**Reviewed:** 2026-11-05 UTC  
**Purpose:** Check what pet-related behavior appears in the two user-provided traffic captures and whether they exercise the 1.3.15 batch-hatching path.

## Source handling

The ZIPs contain account-specific request and response records. Only endpoint names, response field names, status/error codes, and aggregate operation counts are recorded here. Character names, pet names, IDs, inventory values, authentication data, and raw bodies are intentionally omitted.

- `idlearc-traffic-20261103-220915.zip` — SHA-256 `7d896e86d503d6bf7df35e0f1165f56c2c30b0a65d4fec630d91d199d5251c55`, Library file `libfile_7c3065b4b5688191bb2ec74eb7c15b7b`.
- `idlearc-traffic-20261103-221449.zip` — SHA-256 `5b9983fd8bfcce0107ee72085f6b070f1fca9be4d10b5e911735691b962532ca`, Library file `libfile_47be64824e9881919b1eb7e2614e3698`.

The later archive is overlapping data, not an independent sample: it contains every record from the earlier archive for both capture streams, plus 688 additional records in one stream. Counts below therefore use the later archive only.

## Pet-related observations

### Bulk Reforge responses

Successful `POST /api/pets/reforge/bulk` calls report consumed pets, new pets, and a reforge count. In the observed successful calls, counts were consistent with three pets consumed per new pet:

| Selected pets | New pets reported |
| ---: | ---: |
| 3 | 1 |
| 6 | 2 |
| 12 | 4 |
| 27 | 9 |
| 51 | 17 |

This corroborates the 3-to-1 output in these captures. It does not establish which pets are eligible together, the rarity/grouping rules, or all server-side limits.

### Hatching and storage

- All six observed `POST /api/pet/sell-hatch` requests sent `use_rules: true`. The server responses included shard balance and shards earned.
- One egg crack was rejected with `error.pet_storage_full`. Having room in pet storage is therefore a practical prerequisite for hatching in this session.
- One `choose-hatch` request returned `error.pending_hatch_not_found`; this is a single stale/pending-state error and is not enough to infer a wider issue.
- The captures do not contain a `pet/hatch-batch` request. They show ordinary egg cracking/choice/sale and do not exercise the new batch-hatch flow. That absence does not prove the feature was unavailable.

### Pet page data shape

The `/api/pets` response includes fields for the pet list and equipped team, favourites, pet presets, available storage, egg count, pity counters, and server-provided compound/reforge eligibility. This suggests those are useful state checks before a pet operation. It does not reveal their current values or the eligibility algorithms.

## Config limitation

The captures include `GET /api/config/game` requests answered with HTTP 304 Not Modified, not a fresh config payload. They add no current numerical config values and do not replace the Hub's dated server-config snapshot.

## Guide use

The practical guidance supported by these traces is: leave pet storage space before hatching, inspect the Bulk Reforge result summary, and verify keep/sell rules before using automated hatch sales. Explain the observed 3-to-1 Bulk Reforge result as a sampled operation outcome; keep eligibility and rarity details pending stronger evidence.
