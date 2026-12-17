# Changelog

All notable changes to this project are documented here. Format follows Keep a Changelog; this
project uses semantic versioning.

## [1.0.0] - 2026-12-16

### Added

- `DingotInventoryTickMixin`: a server-side head injection into Inventory Pets 2.2.9
  `petDingot.inventoryTick` that detects a Dingot carrying `STRUCTURE_CHECK=true` without a
  `STRUCTURE_TO_FIND` component and removes only the dangling `STRUCTURE_CHECK` flag before the
  method reaches `str.indexOf("|")` (petDingot.java:121).
- A `ServerStartedEvent` opt-in runtime self-test (`-Dinventorypetsdingotfix.selftest=true`) that
  ticks a corrupt Dingot 125 times through the player inventory tick path, confirms the dangling
  flag is cleared and no NPE is thrown, confirms the item stays in the player inventory, and
  confirms a valid Dingot keeps its structure-finder data.

### Behaviour

- A player can join with a null-data Dingot still in inventory; the item is kept and its normal
  Dingot mechanics continue ticking.
- Valid `STRUCTURE_TO_FIND` data is preserved; only dangling `STRUCTURE_CHECK` on a null-data
  item is cleared. No config option is disabled and no Inventory Pets feature is turned off.

### Compatibility

- Minecraft `1.21.1`, NeoForge `21.1.x` (built against `21.1.268`), Inventory Pets `2.2.9`
  (pinned exact jar SHA-256 `76015aaba373cd872ab6f33e2e55d87fcb9dcc4108be9ed9ac2f7c1d46691781`).
- Server-side only (`displayTest = "IGNORE_SERVER_VERSION"`); clients never need this jar.
