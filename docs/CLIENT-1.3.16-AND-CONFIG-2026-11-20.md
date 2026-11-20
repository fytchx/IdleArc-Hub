# IdleArc 1.3.16 release evidence · November 20, 2026

Android build 177 is the latest client indexed in the Hub. The two captures each returned the same 643,879-byte game config, version 2026-11-13-009, SHA-256 b67a7160fd68d33b93b71a6208c46daeb575d602af7ff577c986f1bd35286e5c. Use the config for current server values it covers. The client and server use independent version numbers. The comparison dates establish when the differences were observed, not when each change went live.

## Verified server changes since 2026-10-30-007

| Area | Earlier snapshot | November snapshot |
|---|---|---|
| Archer · Archery | 5% attack damage per rank | 8% per rank |
| Mage · Unstable Energy | +5% Magic Blast trigger chance per rank | Also +2% Magic Blast damage per rank |
| Rogue · First Strike | Description gave a 50% boss cap | 30% boss cap, 75% elsewhere. The whole-fight boss condition remains |
| Druid · One Soul | 5% pet damage per rank | 6% per rank |
| Alpha Strike | 60% chance cap | 75% chance cap |
| Greatsword · Infernal STR implicit | 24–30 | 48–60. All six tiers changed |
| Passive tree · row 199, counted from 1 | 4 Life on Hit and 12 Life on Kill per point | 40 Life on Hit and 840 Life on Kill per point |
| Awakening | Bloodthirst flat-cap growth field 1 | Field now 2. New per-level fields distinguish Life on Hit and Life on Kill on affixes and implicits |
| Seasonal Convergence | No HP ramp object under seasonal tier HP | Ramp starts at tier 30, extends to 100, then specifies 7% growth per tier |
| Pet batch hatch | No dedicated section | Enabled, maximum 100, auto-run minimum 10 eggs |
| Pet bulk reforge | No dedicated pet_bulk_reforge section | Enabled, maximum 198 inputs, Premium rules enabled |

Draining and Vampiric have wider upper ranges. For example, at config key 9, Draining moves from 134–200 to 1,050–2,100 and Vampiric from 22–30 to 70–110. The mail section now advertises claim all, read all and delete read. The field diff covers all sections, including all changed passive-tree nodes.

## Client evidence worth following

The Android client contains two Astral Catalyst descriptions. Both say +5% of the base drop-bonus roll per enhancement level, with a cost increase every five levels and no cap. One binds the enhancement to the item through transmutations, retypes, upgrades and Awakening. The other binds it to the gear slot through equipment swaps. Another client description mentions a guaranteed drop after 16,000 kills. These captures do not establish which binding rule applies to a particular realm or independently verify the drop guarantee. Keep those details out of confirmed build advice.

## What was extracted

- **Android** · All 1,288 file entries across five APKs. SHA-256 and size were checked against the export manifest for each split. The per-file comparison against build 176 found 1,260 identical, 25 modified, three added and two removed. The packaged game art and audio under assets/flutter_assets/assets are byte-identical. The readable native strings include compiler identifiers and translations, so a string delta alone cannot establish that a mechanic changed.
- **Captures** · The 13:48:42 file contains 9,294 packets and the 13:53:15 file contains 147. Each yielded a successful game-config response. The longer capture also contains 174 HTTP/2 combat tick responses and observations of egg hatching, compounding, raid chests, socket upgrades and rune upgrades. These are observations of one session. Among matched TLS connections, 48 encrypted records in the first capture and 24 in the second remained unread. Account-specific responses, chats and TLS secrets remain in the original private captures.
- **Files** · apks/ holds the unpacked files by split. web/ holds the 198 distinct successful game web-asset paths. config/ contains the exact response bytes, readable digest, 98 per-section JSON files and full before/after field diff. index/ contains the build manifest, file hashes, asset changes, searchable client strings, string differences and de-identified traffic counts. The original APK and captures are indexed separately in the Hub.

## Downloads and Hub references

[Download the organized extraction](https://chatgpt.com/library?file_id=libfile_185f5cbbc7d4819182d9e72c3e6b567e&account_id=personal) · [Exact config JSON](../data/verified/config/game-config-2026-11-13-009.json) · [Full config comparison](../data/verified/config/changes-2026-10-30-to-2026-11-13.json) · [APK and traffic indexes](../intake/2026-11-20/) · [Original sources](../intake/source-registry.json)
