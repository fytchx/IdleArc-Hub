# Favourite Pet hatch weights: screenshot-derived model (2026-10-31)

**Status:** Estimated / reverse-engineered from two player screenshots, NOT verified against IdleArc 1.3.13 server source. Do not present coefficient as a confirmed config constant.

## Evidence
User-provided 2026-10-31 Favourite Pets screenshots, each with 271/271 spent:
- A: Diablo 271 points = 53.7% hatch; other displayed unselected species = 1.7%.
- B: Diablo 71 points = 15.3%, Zbakus 70 = 15.1%, Crow 70 = 15.1%, Wasp 60 = 13.2%; other unselected species = 1.7%. Header reads approximately 59% favourite hatch frequency.
- Historically documented species count: 28 (Pets wiki snapshot Aug 23, 2026); current live species count not independently reverified. A different count with adjusted weight coefficient can also fit the rounded screenshots.

## Fitted model (assume 28 species)
For species i with allocated points p_i and total allocated points S:
- weight_i = 1 + c * p_i
- probability_i = weight_i / (N + c*S)
- N = 28 and c ≈ 0.112 weight per point (fitted coefficient, not exact/confirmed).

With S = 271:
- Denominator D = 28 + 0.112*271 = 58.352.
- 0-point species = 1/D = 1.7137% (UI: 1.7%).
- Diablo 271 = (1+0.112*271)/D = 53.729% (UI: 53.7%).
- Diablo 71 = 15.341% (UI: 15.3%).
- Zbakus/Crow 70 = 15.149% (UI: 15.1%).
- Wasp 60 = 13.230% (UI: 13.2%).
- Combined four target species = (4 + 0.112*271)/D = 58.870% (header ~59%, sum of individually rounded UI numbers 58.7%).

**Crucial mathematical insight:** If all 271 points remain inside the same set of four desired species, their *combined* probability is independent of how points are distributed. Under setup A, Diablo + Zbakus + Crow + Wasp = 53.729% + 3 * 1.7137% = 58.870%. Under setup B, those same four = 15.341% + 15.149% + 15.149% + 13.230% = 58.870%. The difference in UI banners is a counting/labeling effect: 1 favourite vs 4 favourites, not an actual efficiency bonus from spreading.

## Decision/use
- Concentrating points in one species maximizes odds of that one species: 53.7% vs Diablo 15.3%, a ~3.5x likelihood per random species roll for the 271-point comparison.
- If four species are equally useful, either allocation yields the same aggregate 58.9% chance under the fitted linear-weight model. Spreading creates a more even distribution; focusing maximizes Diablo while leaving the others at baseline.
- Rarity is separate from species selection per official IdleArc patch 1.2.1. No proof here that Legendary odds or all-class-skills bonus odds change.
- Prior advice that 'one favourite is universally better than spreading' is overly broad. It is better only when targeting that specific species.

## Cross-validation required
Verify current N and c with actual game configuration/server data or further UI screenshots at other totals (e.g. S=0, 50, 100) to distinguish alternative N,c pairs. Compare UI rounding and whether each of two hatch options rolls species independently.
