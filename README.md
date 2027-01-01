# Mob Rebirth Hotkey Controller

A standalone Forge 1.7.10 addon for [Mob Rebirth](https://www.curseforge.com/minecraft/mc-mods/mob-rebirth) 7.0.2 that lets you toggle Mob Rebirth's global rebirth chances with hotkeys.

> This mod was generated with GPT and DeepSeek AI.

## Features

- Adds two customizable keybindings in the **Mob Rebirth Hotkey Controller** category:
  - **Toggle Rebirth Chance** (default: `J`) — alternates `rebirthchance` between `0.0` (0%) and `1.0` (100%) on each press.
  - **Toggle Multi Mob Rebirth Chance** (default: `K`) — alternates `multimobchance` between `0.0` (0%) and `1.0` (100%) on each press.
- Each hotkey tracks its own toggle state independently; the first press of each starts at `0.0`.
- Uses only the public Mob Rebirth API (`MobRebirth.chancecontrols`, `MobRebirth.REBIRTHCHANCE_PROPERTY`, `MobRebirth.MULTIMOBCHANCE_PROPERTY`, `MobRebirth.syncConfig()`, `ConfigValues`).
- Changes are applied on the server main thread and saved to `chancecontrols.cfg`, and the runtime `ConfigValues` are updated immediately.
- Sends chat feedback with the actual value on every press:
  - `[Mob Rebirth] Rebirth Chance: 0%` / `100%`
  - `[Mob Rebirth] Multi Mob Rebirth Chance: 0%` / `100%`
- Permission rules:
  - Singleplayer / LAN host: always allowed.
  - Dedicated server / LAN guests: requires operator permission level 2 or higher.
- Works on dedicated servers (client-only key handling is isolated via `@SidedProxy`).

## Requirements

- Minecraft 1.7.10
- Forge 10.13.4.1614 or compatible 1.7.10 Forge
- Mob Rebirth 7.0.2 on both client and server

## Installation

1. Install Forge 1.7.10 and Mob Rebirth 7.0.2.
2. Copy `mobrebirthhotkeycontroller-1.0.0-mc1.7.10.jar` into the `mods` folder of both client and server.
3. Launch the game and find the keybindings under **Controls → Mob Rebirth Hotkey Controller**.

## Building from source

The project is a plain Gradle project targeting Java 8. Place the following jars before building:

- `libs/MobRebirth-Forge-1.7.10-7.0.2.jar` (Mob Rebirth mod jar)
- `libs/dev/*.jar` (SRG-remapped Minecraft 1.7.10 and Forge 10.13.4.1614, plus their required libraries)

Then run:

```
./gradlew build
```

The output jar is written to `build/libs/`.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

Author: dongdong250
