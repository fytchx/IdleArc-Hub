# Arcana Next production release — 2026-11-01

## Confirmed release
- Arcana source: `fytchx/Arcana`, PR [#82](https://github.com/fytchx/Arcana/pull/82) merged by GitHub PR, not direct push.
- New `main` merge commit: `a886c75abead6504aaeceeb61d38e1801331e42b`.
- Before merge, GitHub Actions source + mobile jobs passed; exact `node --test tests/*.test.mjs` yielded **490 passed, 0 failed** at `next/app-shell` head `4b44c716690fafdb3345614254a0e3a05ef05994`. The same test suite ran in Railway production build.
- Arcana Test deployment `904b13a9-2019-4d4f-855e-f3de3db6215e` was **SUCCESS**, matching PR head.
- Live Railway project **Arcana Clean Staging**, service **Arcana Live**, deployment `cdf439c7-89ed-47d2-9c5b-062718808e80`: **SUCCESS**, one online replica, zero active service issues, new merge SHA verified by `/health`.
- Live `https://arcanacompanion.xyz/next` returned HTTP 200; JS/CSS resources returned 200. Original `/` remained available. **Next does not replace classic home.**
- `/api/account/me` returned HTTP 200 and reported Discord and Google enabled. Both public OAuth-start routes returned HTTP 303 to their providers. A full authenticated sign-in/callback was **not** tested without an end-user session.

## Backup and rollback
- Pre-merge **source-code backup**: [`backup/pre-arcana-next-pr82-2026-11-01`](https://github.com/fytchx/Arcana/tree/backup/pre-arcana-next-pr82-2026-11-01), pinned at `3aea7263e6e0fe6ca041ded3a70dde83d0026c60`.
- Previous successful production deployment: `ff732edc-3c91-4251-9214-8c74219d0f26` (original SHA above). This is historical reference; current live release is the new deployment.
- Live `/data` volume `arcana-wiki-articles` (ID `1805cf76-59b4-4d3e-9249-eb53fe5af438`) remained mounted. **No new snapshot of volume contents was created** because the available Railway connector does not expose volume backup controls.
- No Railway services, volume mounts, variables, or staged configuration were changed. One pre-existing staged change setting `configFile` to `/railway.toml` was left untouched, not applied.
- `recipes.json`, Pathfinder upgrade data, and other game values were not committed or modified during the release.

## Review note
The merged PR intentionally shipped **as-is** after the owner asked for the backup then merge. Its `server.mjs` diff removes the old `/codex-art/*` proxy route; this was noticed before release and accepted without an unrequested code change. Monitor any old consumers of that route; don't silently reintroduce or change values.

Source note: [Arcana Next handoff](ARCANA-NEXT-HANDOFF-2026-11-01.md).
