# Search and intake: keep the library clean without losing anything

## Where to start

1. **[CATALOG.md](../CATALOG.md)** is the human-friendly home page. It groups reviewed game data by topic, then lists unsorted originals near the bottom.
2. **[data/manifests/datasets.json](../data/manifests/datasets.json)** contains the trusted dataset index consumed by tools and future importers.
3. **[intake/source-registry.json](../intake/source-registry.json)** tracks messy/unprocessed files, their original names, locations, version, tags, stage, and notes.
4. **[archives](../archives/README.md)** is for old, explicitly versioned snapshots. Moving a source to archive must not delete its index or original.

## Search from GitHub (including Android)

Open this private repository and use its search bar. Search a **file name** (`IdleArc-1.3.13`), **tag** (`datamine`), **category** (`pets`) or **stable ID**. In GitHub's global code search, constrain to `repo:fytchx/IdleArc-Hub` so you only see Hub results. The intake metadata is plain JSON and searchable even if the original ZIP is stored on Drive. Search indexing can lag after commits.

## Search locally

With Node.js 22+, clone the Hub and run:

```bash
npm run search -- 1.3.13
npm run search -- pet --raw
npm run search -- upgrade --curated
npm run search -- datamine --json
```

No arguments lists the entire current index. The search looks for text in **registered metadata**; it does not unpack ZIPs or search inside binary originals.

## Sorting flow

- **pending:** The original is preserved elsewhere and linked in intake; no claims about its contents.
- **reviewing:** The source is being inspected; changes stay drafts.
- **processed:** Useful data is extracted with provenance into approved datasets; retain the original link.
- **archived:** Historical or superseded, but still traceable and searchable.

Name records with stable lowercase IDs, including patch versions where relevant. Retain the **exact original filename**, source URL, size, tags, and where possible a checksum.

A verified formula belongs in `data/verified`. Estimates belong in `data/estimated` and must remain visibly marked as approximations. Anything uncertain stays in intake until reviewed.

## Add/update an entry

1. Preserve the original externally in appropriately restricted storage; record a link, original name, version, tags and date.
2. Add or update exactly one stable entry in `intake/source-registry.json`. Avoid registering duplicate files under new names.
3. If reviewed records are approved, save them separately, add manifest entries in `data/manifests/datasets.json`, and change intake status.
4. Run `npm run catalog` and `npm run check`. Review the generated `CATALOG.md` diff and provenance.
5. Commit changes. Arcana and the Fandom wiki import only after independent approval and testing.

## Storage and privacy

**Private GitHub is not a backup vault.** Do not store API tokens, personal account exports, player private information, or Railway database dumps here. Large binary sources stay in restricted archival storage, with a manifest entry here. Check Drive sharing and preserve originals before working on copies.

Do not add automatic publishing or overwrites: reviewed game data, raw source retention, and live-site deployments are three different responsibilities.
