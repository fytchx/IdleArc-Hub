# Architecture and ownership

The Hub stores **shareable evidence and canonical structured datasets**, not the Arcana application or the Fandom wiki deployment.

```text
Game versions / official notes / authorized observations
                         |
                 Review + validation
                         |
          Hub (verified + estimated + provenance)
                     /          \
             pinned Arcana     reviewed wiki
               data import     XML / edits
                     |              |
                Arcana repo    Fandom editors
                     |              |
                 Railway        MediaWiki
```

## Boundaries

- `fytchx/IdleArc-Hub`: shared, redistributable data, editorial sources, and metadata.
- `fytchx/Arcana`: live application source, UI, calculators, accounts, and its existing deployment path.
- IdleArc Fandom: published wiki pages and images, governed by MediaWiki permissions and the wiki's license.
- Railway `/data`: live mutable account/wiki content and settings; **not** stored in the Hub.

No submodules, webhook secrets, deployment triggers, Fandom bots, or Railway writes are configured by this bootstrap.

## Recommended change flow

1. Collect evidence for a specific version.
2. Mark data `verified` or `estimated` and cite the actual source.
3. Update its data file and `data/manifests/datasets.json` in one pull request.
4. Run `npm run check` and review affected calculators/wiki pages.
5. Tag a Hub release or record an immutable commit SHA.
6. Arcana opens a separate import PR referencing that exact SHA; tests and preview must pass before its production release.
7. Wiki edits are generated and reviewed separately against a fresh wiki export. The user/editor publishes manually until a safe, authorized automation exists.

Rollback Arcana and wiki independently; never treat a git revert as a restoration of external live content.
