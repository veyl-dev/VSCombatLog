# VSCombatLog

A lightweight Paper plugin that converts the supplied combat-tag Skript into a standalone Java plugin.

## Requirements
- Paper or Purpur 1.21.11
- Java 21
- Geyser/Floodgate are supported through the Bukkit player API; no extra dependency is required.

## Features
- PvP combat tagging with a configurable duration.
- Refreshes the timer whenever either tagged player takes part in PvP.
- Action-bar countdown and optional glowing effect.
- Blocks commands during combat, with a configurable root-command allowlist.
- Punishes combat logging on the player's next join.
- `/combat set <player>` and `/combat bypass` administration commands.
- Configurable messages, permissions, timings, and mechanics.

## Commands
- `/combat set <player>` — puts an online player into combat.
- `/combat bypass` — toggles combat bypass for yourself.
- `/combat reload` — reloads the configuration.

## Permissions
- `vscombatlog.admin` — access to `/combat` (default: op).

## Configuration
Edit `config.yml`, then run `/combat reload` after changing settings.

## Build
Run `mvn clean package`. The output is `target/VSCombatLog-1.0.1.jar`.

## Notes
The original Skript's allowed-command option is represented as a YAML list of root command labels. Combat logout punishment and player bypass preferences are persisted to `data.yml` so they survive restarts.
