# Hub validation without paid GitHub Actions

As of 2026-10-30, the Hub's private-repository GitHub-hosted workflow failed before any test steps began. The automatic workflow was disabled; we have not proven the exact account restriction.

The private GitHub repository still supports normal reading, organizing, version history, and editing through the connected GitHub app. No separate server or paid CI is required for cross-chat reference.

## Manual checks

- Inspect the changed data manifest, intake index and catalog through GitHub before committing.
- Compare declared paths and source/version metadata; keep originals distinct from curated facts.
- Where Node.js 22+ is available, clone the repository and run `npm run check` to execute the existing validator.
- When tests cannot actually run, label the result **not executed**, even if a structural review appears clean.
- This Hub must not trigger Arcana or Fandom publishing.

## Re-enabling automation

The old workflow simply checked out the repository, selected Node 22 and ran `npm run check`. Recreate `.github/workflows/validate.yml` when the account allows private runner jobs or use a separately configured runner. Don't move the Hub public just to clear red checks.

ChatGPT continuity is a separate feature: add [the Project instructions](../context/CHATGPT-PROJECT-INSTRUCTIONS.md) to a ChatGPT Project and read [START-HERE](../START-HERE.md) through GitHub.
