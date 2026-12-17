# Inventory Pets Dingot Null Guard

A server-side companion patch for **Inventory Pets 2.2.9** on NeoForge 1.21.1 that fixes the
player-tick crash caused by a Dingot item saved with `STRUCTURE_CHECK=true` but no
`STRUCTURE_TO_FIND` component.

| | |
| --- | --- |
| **Mod id** | `inventorypetsdingotfix` |
| **Version** | 1.0.0 |
| **Artifact** | `inventorypetsdingotfix-1.21.1-1.0.0.jar` |
| **Minecraft** | 1.21.1 |
| **Loader** | NeoForge 21.1.x |
| **Host mod** | Inventory Pets 2.2.9 (required dependency, never bundled) |
| **Side** | Server-side — clients never need this jar |
| **License** | LGPL-3.0-or-later |

## The crash

`com.inventorypets.pets.petDingot.inventoryTick` checks the `STRUCTURE_CHECK` data component,
then reads `STRUCTURE_TO_FIND` and calls `str.indexOf("|")` at source line 121 without a null
check. A Dingot whose saved component data has `STRUCTURE_CHECK=true` and a missing/null
`STRUCTURE_TO_FIND` throws:

```
NullPointerException: Cannot invoke "String.indexOf(String)" because "str" is null
  at inventorypets@2.2.9/com.inventorypets.pets.petDingot.inventoryTick(petDingot.java:121)
```

The exception happens in the player tick (`ReportedException: Ticking player`), so a player
holding that Dingot is kicked on join roughly 40 ticks (~2 s) later, on every retry.

## What the fix does

`DingotInventoryTickMixin` injects at the head of `petDingot.inventoryTick`. When the stack's
`STRUCTURE_CHECK` is `true` and `STRUCTURE_TO_FIND` is null, it removes only that dangling
`STRUCTURE_CHECK` component, then lets the rest of the original tick run. Consequences:

- The null-data Dingot no longer reaches the null `String.indexOf`, and the owner can join with
  the item still in inventory.
- Normal Dingot mechanics (hunger/eating/damage ticking) continue to run.
- A Dingot with valid `STRUCTURE_TO_FIND` data is untouched.
- No Inventory Pets config option is disabled and no feature is removed.

## Download

- **GitHub release:** https://github.com/Vonix-Network/inventorypetsdingotfix/releases/tag/v1.0.0
- **Artifact:** `inventorypetsdingotfix-1.21.1-1.0.0.jar`
- **SHA-256:** `cf36fe8c2ff099fc9167a8bcedf17531dfd50a8853df5479353977e82a0cf9d0`

Source code, full details and checksums are on the GitHub release page.

## Deployed

Already running on the **Integrated Boogaloo** server (server-side only).

## Install

1. Copy `inventorypetsdingotfix-1.21.1-1.0.0.jar` into the server's `mods/` directory.
2. Keep Inventory Pets 2.2.9 installed; do not edit or replace its jar.
3. Start the server and verify the log contains:

   ```
   active for Inventory Pets 2.2.9: null Dingot structure data is guarded
   ```

## Verification

Built with Java 21 against the pinned `inventorypets-2.2.9.jar` (SHA-256 verified). The opt-in
runtime self-test boots a disposable NeoForge 21.1.268 server with the real Inventory Pets 2.2.9
jar and our patch, creates a real `inventorypets:pet_dingot` with `STRUCTURE_CHECK=true` and no
`STRUCTURE_TO_FIND`, ticks it 125 times through the player inventory tick path, and confirms no
NPE, the dangling flag is removed, the item stays in the player inventory, and valid structure
data is preserved.

## Build

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 \
PATH=/usr/lib/jvm/java-21-openjdk-amd64/bin:$PATH \
./gradlew clean build --no-daemon
```

Override `-Pinventorypets_jar=/path/to/inventorypets-2.2.9.jar` if the server pack is elsewhere;
the build refuses any jar whose SHA-256 does not match the pinned 2.2.9 jar.

## License

LGPL-3.0-or-later. Inventory Pets is never bundled, shaded, modified, or redistributed here.
