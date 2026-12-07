# SpawnBots
Per-player VexBot group spawner for Paper 1.21.11 (Java 21).

- Runs a spawn cycle every 60 minutes (configurable).
- Uses vanilla player kill statistics for difficulty selection.
- Creates a separate bot team for each online player.
- Easy: 0–9 kills, 2–3 bots; Medium: 10–24, 2–4; Hard: 25–49, 3–5; Expert: 50+, 4–5.
- Attempts to target only the assigned player and remove the group when that player dies.
- Commands: /spawnbots status, now, reload, clear.

## Build
GitHub Actions builds on every push to main. Download the SpawnBots artifact from Actions → Build SpawnBots. Local build: mvn clean package (Java 21).

## Install
Install the matching VexBot plugin, copy SpawnBots.jar into plugins/, start the server, then review plugins/SpawnBots/config.yml.

## Important
The default VexBot command templates are based on the earlier setup but have not been verified against your installed VexBot release. Check /vexbot help and adjust config.yml before live use. Bukkit accepting a dispatched command does not prove that the VexBot subcommand succeeded. The current cleanup removes a group when its assigned player dies; it does not verify that a bot caused the death.