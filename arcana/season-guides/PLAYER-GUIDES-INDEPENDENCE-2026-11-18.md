# Player Guides independence — Arcana Test
**Recorded: 2026-11-18.** This is an implementation/status note for the owner-approved Player Guides collection. It does not authorize a Live release.

## Decision
Player Guides are independent community-authored guides. They remain in the Player Guides collection whether or not featured on Home, and they must not depend on the Season 3 Playbook existing. The Playbook can link to the collection without owning its guide content.

## Arcana Test implementation
- Arcana branch: `preview/season-guidebook-2026-11-16`, PR #102.
- Commit: `817219b0eab2c006f9a2edd4d552f1991e924ed7` (`Decouple Player Guides from Playbook`).
- Test deployment: Railway deployment `64806178-d7d5-4660-bc9c-5f3d3d950508`, SUCCESS.
- `#/builds/guides` lists published community guides; the Playbook's Player Guides entry points to that collection.
- Admin > Player Guides can feature multiple community guides on Home or remove their Home feature while leaving them in the collection.
- Admin > Featured Builds remains separate and now has a direct Home management link. The Retaliation build card is managed there.
- Static Retaliation and AD draft sources remain preserved in the repository/editor; their old reader-facing Playbook routes point to the independent collection. They were not silently deleted or migrated.
- No Railway `/data` volume was read or edited. Existing feature selections were left intact for the owner to manage through Arcana Test.

## Verification and boundary
The Arcana suite passed 539 tests before deployment; the deployment status for the exact commit is SUCCESS. PR #102 remains a draft and unmerged. Nothing was merged to main, deployed to Live, or published to Fandom.
