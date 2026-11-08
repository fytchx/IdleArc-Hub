# Arcana homepage after Hallowed Harvest — November 7, 2026

## Confirmed direction
The owner wants Arcana's homepage restored to its regular, evergreen presentation now that the Halloween event is nearly over. Keep a useful historical record of Hallowed Harvest rather than deleting the event guide.

## Implementation in review
- **Review PR:** [Arcana #96](https://github.com/fytchx/Arcana/pull/96), branch `fix/hallowed-harvest-phases`. It is not merged or released at the time of this note.
- **Next homepage:** Pathfinder, Build Studio, Handbook, current non-event news and featured builds take priority. Remove the Halloween event promotion once the Pumpkin Shop has closed. A low-key final Arcstone shop reminder lasts only until the November 14 cutoff.
- **News and Directory:** Keep `hallowed-harvest-2026-guide` as historical coverage. Demote the archived article from featured ordering even if the production `/data` article is still marked `featured=true`.
- **Classic homepage:** Make Halloween promotion hidden by default until hydration; retire it after the Pumpkin Shop deadline; prefer non-event Journal stories.
- **Historical sources:** The Handbook source seed and Journal seed identify the event as archival. No published content in the mutable production `/data` volume was edited.

## Date evidence and boundaries
Source: October 28 in-game event help screenshots captured in Arcana's `docs/IDLEARC-1.3.9-HALLOWED-HARVEST.md`.
- Pumpkin earning stopped November 4 at 16:00 Pacific (November 5 00:00 UTC).
- Pumpkin Shop and Hallowed Track closed November 7 at 16:00 Pacific (November 8 00:00 UTC).
- Final Arcstone Halloween Shop is scheduled to close November 14 at 16:00 Pacific (November 15 00:00 UTC).

## Follow-up after code review
- Review GitHub source/mobile CI and a phone-sized screenshot.
- After explicit `Merge #96`, verify Railway deploy and release SHA. **Do not merge or deploy automatically.**
- Review and update the actual published Journal article and Handbook page using Arcana's authorized admin editor. Source seeds alone do not overwrite existing articles.
- Keep any Fandom wiki home/archive changes separate and based on a fresh full XML export. No Fandom publishing from this decision.

## Risk and legacy
Preserve the Arcana Classic and Next routes and their data. If any event returns in a later season, reuse the event scheduling pattern rather than the old permanent Halloween feature. The event's rules are from dated evidence, not guaranteed for future seasons.

## Release tracking — November 7 PT (November 8 UTC)

- Owner explicitly authorized **Merge #96**.
- GitHub PR #96 merged successfully into `fytchx/Arcana/main` with merge SHA `1ccb76626d4d6ea71557b514109d4f0d375bad2b`.
- The final PR head SHA `fa3b89a2c6152aa7f829bc2496afab5900c303dd` passed both **Arcana Checks / source** and **Arcana Checks / mobile** in GitHub Actions run #1273.
- Railway auto-created deployment `d3bbf6dc-d8e7-45f7-85f4-cc2a6c747173` for the matching merge SHA; its initial status was **WAITING**, not yet confirmed live. Follow up with Railway to confirm final SUCCESS before calling deployment complete.
- No Railway `/data` volume changes or manual deployments were performed.

## Production deployment verification — November 8 UTC

- Railway deployment `d3bbf6dc-d8e7-45f7-85f4-cc2a6c747173` reached **SUCCESS** for the exact merge SHA `1ccb76626d4d6ea71557b514109d4f0d375bad2b`.
- Railway environment health: **online**, 1/1 replicas running, 0 active warnings, 0 criticals, 0 recent failed deployments.
- Original `arcana-wiki-articles` 500 MB Railway volume remains mounted at `/data` (id `1805cf76-59b4-4d3e-9249-eb53fe5af438`). No manual service/config/volume operations were performed.
- Railway HTTP metrics observed two successful (2xx) GETs to `/` in the last-hour window. No `/health` requests were observed in that window. External public-route and exact-health-response verification could not be completed with the available GitHub action interface; record this as an outstanding verification step, not a failed deploy.
- The unrelated preexisting staged Railway config-file patch (`/railway.toml`) was **not** applied.
