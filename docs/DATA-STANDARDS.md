# Data and provenance standards

## Canonical identifiers

Use stable lowercase identifiers such as `items.sage-ring.base-stats`. Do not use visible item names as unique keys when the game supplies an internal record ID. Record the internal ID explicitly in dataset content when available.

## Accuracy classes

- **verified:** direct evidence from an identified version, reproducible test, official notes, or independently corroborated reliable records. Cite the evidence; do not infer missing rows.
- **estimated:** measured approximations, projections, fitted formulas, or community-reported figures that haven't been independently confirmed. Include assumptions and uncertainty in the actual dataset.
- **deprecated:** retained historical data that must not be presented as current.

If a source is only a hypothesis, it does not become verified merely because the JSON parses.

## Manifest contract

`data/manifests/datasets.json` is the catalog. Each nonempty entry must include:

```json
{
  "id": "items.example.base-stats",
  "title": "Example item base stats",
  "category": "items",
  "game_version": "1.3.13",
  "status": "verified",
  "path": "data/verified/items/example.json",
  "source": {
    "type": "observation",
    "reference": "Evidence reference, URL or dated local observation"
  },
  "updated_utc": "2026-10-30T00:00:00Z"
}
```

This is a **format illustration, not an actual data entry**. The referenced file must exist, and the path must agree with its status. For reproducible file integrity, optional `sha256` is a lowercase SHA-256 digest of the file bytes.

Recommended categories: `items`, `upgrades`, `materials`, `monsters`, `pets`, `runes`, `combat`, `skills`, `mastery`, `events`, `economy`, and `other`.

For estimates, include method, data points, extrapolation limits and confidence. Store both the observed rows and the derived formula where possible.

## Image licenses and attribution

Asset references must preserve source and permission/license. A filename match or an exported wiki XML image reference does not establish permission to redistribute the binary artwork. Never infer a license from an image URL.

## Versioning

Game version applies to the recorded source, not necessarily to the current game client. Never claim that an older item table covers the newest patch unless checked. Preserve a historical snapshot before replacing data.
