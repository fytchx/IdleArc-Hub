# Arcana Lite — Upgrade Costs planner direction

**Decision confirmed by the owner: 2026-12-04.** This resolves the apparent slot-cost ambiguity in the 2026-12-04 Arcana audit.

## Confirmed tool behavior

- The game uses the **same upgrade cost schedule for every equipment slot**. There are no slot-specific cost multipliers to model.
- The planner exposes the 11 equipment slots independently: Torch, Helmet, Necklace, Main Hand, Chest, Off Hand, Ring 1, Belt, Ring 2, Gloves, and Boots.
- For **each slot**, the user sets an item level and a quantity.
- Quantity is independently configurable per slot, with a maximum of **11 items per slot**.
- The planner calculates that slot's cost from the shared recipe schedule, multiplies by that slot's quantity, and aggregates all selected slots into one total.
- A slot can therefore have a different starting/target level and quantity from every other slot even though the underlying per-item recipe is shared.

## Implementation implications

- Use one canonical recipe schedule, not separate recipe tables or guessed multipliers for each slot.
- Render one independent planner row per equipment slot, each with its own item level and quantity input (1–11).
- Calculate each row independently, then sum gold and every material across all configured rows.
- Validate quantity as an integer from 0/1 through 11 according to whether an empty slot is allowed in the final UI; never permit a value above 11.
- Tests must cover different levels and quantities across slots, the per-slot 11-item ceiling, and correct aggregation when multiple slots use the same materials.
- Do not treat identical slot costs as a data anomaly or investigate it as a discrepancy.

## Evidence and provenance

- **Owner-confirmed mechanic:** same costs for every slot; independent level and quantity per slot; maximum quantity 11 per slot.
- **Code corroboration:** fytchx/Arcana/src/pathfinder-engine.js defines 11 equipment slot IDs and planGearUpgrades() already quotes and aggregates each configured equipment slot independently using the common recipe snapshot.
- **Still pending source verification:** the original October 17 IdleArc_Upgrade_Materials.xlsx workbook has not been independently reopened in this environment. The existing compressed module claims 4,680 source rows, but that claim is not a substitute for reviewing the workbook. Do not substitute the separate August workbook.
- **Estimates remain separate:** failure/refund/pity scenarios are conditional estimates and must retain their existing caveats. They are not part of the confirmed base-cost mechanic.

## Next implementation sequence

1. Obtain and independently inspect the October 17 workbook.
2. Validate the recipe export and the four October 28 direct Forge overrides against their stated scope.
3. Export a versioned static JSON dataset for GitHub Pages.
4. Build the 11-row planner with independent item level and quantity controls.
5. Test per-row calculations, quantity limits, aggregation, missing recipes/material metadata, and mobile layout.

This decision supersedes any audit wording that treats identical costs across slots as an unresolved slot-metadata problem. It does not certify the recipe workbook or the current freshness of its values.
