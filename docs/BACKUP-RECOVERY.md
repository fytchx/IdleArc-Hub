# Backup and recovery policy

GitHub is a durable versioned copy of committed Hub files, **not a backup of every application that uses them**.

## What must be protected separately

- **Arcana source**: `fytchx/Arcana` git history plus a separate retrievable clone or bundle.
- **Arcana mutable data**: the production Railway `/data` volume including accounts, site/wiki articles and community content. Protect with scheduled volume backups **and** encrypted offsite exports appropriate for personal data. Avoid uploading these to this Hub.
- **Fandom**: regularly saved Special:Export XML with attribution/history as available, a list of image files and licenses, plus separate media backups where allowed. XML alone does not contain the image bytes.
- **Hub**: Git history, version tags, public-safe assets, and independent mirror. Do not assume a GitHub account is a sole offsite backup.

## Recovery drill

1. Inventory all repositories and source versions.
2. Verify a copy of the Hub can be cloned and passes `npm run check`.
3. Confirm you can retrieve the relevant independent wiki XML/media backup.
4. Restore an Arcana data export to an **isolated** test volume, never onto the production mount.
5. Verify restored article/account counts, permissions, artifacts and test logins (using authorized test accounts).
6. Record time, hashes, failure modes and the exact rollback procedure.

Never delete an old Railway service or volume until recovery has been independently proven. No backup job or offsite destination is configured in this initial Hub commit.
