# Inventory Pets Dingot Null Guard 1.0.0

Server-side companion fix for Inventory Pets 2.2.9 on Minecraft 1.21.1 / NeoForge 21.1.x.

## Fixed

- Player-tick `NullPointerException` in Inventory Pets 2.2.9 `petDingot.inventoryTick` (`petDingot.java:121`) when a Dingot item has `STRUCTURE_CHECK=true` but no `STRUCTURE_TO_FIND` component. The dangling flag is cleared before the tick reads it; the item stays in the player's inventory and normal Dingot mechanics continue.

## How it works

`DingotInventoryTickMixin` injects at the head of `petDingot.inventoryTick` and removes only the dangling `STRUCTURE_CHECK` component on a null-data Dingot. Valid `STRUCTURE_TO_FIND` data is preserved and no Inventory Pets feature is disabled.

## Requirements

- Minecraft 1.21.1, NeoForge 21.1.x, Java 21
- Inventory Pets 2.2.9 exactly (required host mod, never bundled)
- Server-side only; clients do not install this jar

## Deployed

Live on **Integrated Boogaloo** since 2026-12-16.

## Artifact

`inventorypetsdingotfix-1.21.1-1.0.0.jar`

SHA-256: `cf36fe8c2ff099fc9167a8bcedf17531dfd50a8853df5479353977e82a0cf9d0`
