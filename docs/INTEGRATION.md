# Integration contracts (planned; nothing connected yet)

## Arcana, read-only importer

- Input: a reviewed Hub release/immutable commit SHA and validated dataset manifest.
- Verify schema, status and game-version compatibility before loading files.
- Retain existing formulas and datasets until explicit review; don't change production directly from Hub `main`.
- Generate an import report: changed IDs, deleted IDs, affected calculators, old/new values, evidence.
- Open a separate Arcana PR, run tests and Android layout checks, deploy isolated preview, then approve.
- Fail closed when data is malformed, missing, estimated where verified is required, or has incompatible game version.

Arcana already contains verified-data and calculator modules. Their integration points need a separate audit rather than replacing code blindly.

## Fandom, reviewed publisher

- Keep a full fresh export (with attribution and revision data where available) before editing.
- Use the Hub as input to generate a **diff or XML import candidate**, not a direct overwrite.
- Preserve page structure, heading style, tables, templates, page history and attribution.
- Compare changed pages and images against live content and review link targets.
- Publish through authenticated wiki editor workflows only after approval.
- No Fandom write token, bot, or live importer exists as part of this setup.

## Bidirectional data

A wiki editor or Arcana researcher can propose a corrected value upstream to the Hub. **That proposal is not automatically truth.** It passes the same verification and review gate. Avoid infinite loops by tracking source version, origin and the last imported Hub commit.
