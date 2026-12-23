# Campfire Vigil

A Fabric mod for Minecraft **1.21.1** that lets players rest at campfires or beds to pass the night.

Campfire Vigil is a community continuation of the original [Chronopyre](https://github.com/friedkeenan/chronopyre) idea with a new identity and revised sleeping mechanics.

## Features

- Rest at a lit campfire at night or during a thunderstorm by right-clicking it with an empty hand.
- When enough players are resting, time speeds up and the night passes much faster.
- **Beds work normally by default.** Vanilla sleeping and respawn-point behavior remain available.
- When `allowBedSleeping` is `false`, vanilla instant bed sleep is disabled. The player still lies down in the bed normally, and bed sleeping now participates in the same accelerated night clock as campfires. Getting out of bed cancels the player's contribution immediately.
- `playersSleepingPercentage` controls how many players are needed. Bed sleepers and campfire resters can be combined in accelerated-bed mode.
- The acceleration speed is configurable with `restTimeSpeed` (day ticks advanced per server tick, default `20`).
- Campfire rest range is a configurable **upper hemisphere** centred on the campfire, with radius `campfireRestRadius` (default `7.5` blocks). The player must be above the campfire's vertical centre and within the spherical radius.
- Campfires are unlit when placed by default (`campfireUnlitByDefault: true`). Set it to `false` to place lit campfires.
- Flint and steel can relight an unlit campfire.
- When a night is successfully skipped with at least one player resting at a campfire, every campfire still in use at dawn is automatically extinguished.
- Canceling rest or leaving range does not immediately extinguish a campfire. Campfires only go out after a successful campfire-assisted night skip.
- Multiplayer rest status messages, phantom timer handling, cats relaxing by campfires, tent structures, loot tables, and translations are preserved.

## Configuration

The configuration file is created on first launch at:

```text
config/campfirevigil.json
```

Default contents:

```json
{
  "allowBedSleeping": true,
  "campfireUnlitByDefault": true,
  "restTimeSpeed": 20,
  "campfireRestRadius": 7.5
}
```

Options:

- `allowBedSleeping`
  - `true` — beds behave like vanilla beds (instant night skip through vanilla sleep).
  - `false` — beds can be used normally to lie down, but they accelerate time together with campfires; leaving the bed cancels that player's bed contribution.
- `restTimeSpeed` — day-time ticks added per server tick while resting/accelerated sleeping. Minimum `1`.
- `campfireUnlitByDefault` — `true` places campfires unlit (default); `false` places them lit. Existing campfires are unaffected until relit.
- `campfireRestRadius` — radius in blocks of the upper hemisphere centered on the campfire. Minimum `0.5`.

Legacy configuration files are automatically completed with missing new options and rewritten on startup.

## Commands

All commands are under `/campfirevigil`:

```text
/campfirevigil show
/campfirevigil reload
/campfirevigil set allowBedSleeping <true|false>
/campfirevigil set restTimeSpeed <1..100000>
/campfirevigil set campfireUnlitByDefault <true|false>
/campfirevigil set campfireRestRadius <0.5..64>
```

- `show` works for any player with command access.
- `reload` and `set` require permission level 2 (operator).
- `set` updates the live config and saves `config/campfirevigil.json` immediately.
- `reload` re-reads the config file and applies changes where they are read dynamically (speed, radius, bed mode, placement mode). Changes to `campfireUnlitByDefault` affect newly placed campfires; existing placed blocks retain their current state.

Restarting or reloading is not required for most commands.

## Languages

Campfire Vigil includes localized rest prompts and command feedback for:

- English (`en_us`)
- Simplified Chinese (`zh_cn`)
- Japanese (`ja_jp`)
- Korean (`ko_kr`)
- Spanish (`es_es`, `es_mx`)
- Russian (`ru_ru`)

Existing Turkish (`tr_tr`) and Ukrainian (`uk_ua`) translations are preserved.

## Changes from Chronopyre

- New project name and identifiers: `Campfire Vigil` / `campfirevigil`.
- Beds are enabled by default and controlled by `allowBedSleeping`.
- Disabling `allowBedSleeping` now switches beds to accelerated rest instead of blocking sleep entirely.
- `restTimeSpeed` and the hemispherical `campfireRestRadius` are configurable.
- `campfireUnlitByDefault` is configurable and defaults to unlit placement.
- Configuration can be inspected and changed in-game through `/campfirevigil`.
- Extinguishing campfires is tied to a successful campfire-assisted night skip; canceling rest does not extinguish them immediately.
- Updated for Minecraft 1.21.1, Fabric Loader, Fabric API, MixinExtras, new networking payloads, and 1.21 data pack paths.

## Building

The current Fabric Loom build toolchain requires a JDK 25 Gradle runtime, while the produced mod targets Java 21 for Minecraft 1.21.1.

```bash
./gradlew build
./gradlew test
```

The built mod jar is written to `build/libs/campfirevigil-1.1.0+1.21.1.jar`.

## Credits and License

- Original Chronopyre concept and code: [friedkeenan](https://github.com/friedkeenan/chronopyre)
- Campfire Vigil continuation and modifications: Campfire Vigil contributors

This project is licensed under the ISC License. See `LICENSE` and `NOTICE` for details.

This is a community continuation and is not officially affiliated with or endorsed by the original author.
