# Campfire Vigil

A Fabric mod for Minecraft **1.21.1** that lets players rest at campfires to pass the night while keeping beds available.

Campfire Vigil is a community continuation of the original [Chronopyre](https://github.com/friedkeenan/chronopyre) idea with a new identity and revised sleeping mechanics.

## Features

- Rest at a lit campfire at night or during a thunderstorm by right-clicking it with an empty hand.
- When enough players are resting, time speeds up and the night passes much faster.
- **Beds work normally by default.** Vanilla sleeping and respawn-point behavior remain available.
- Bed sleeping can be disabled in the configuration file. When disabled, beds can still be used to set the respawn point, but players cannot sleep in them.
- `playersSleepingPercentage` counts **both** bed sleepers and campfire resters toward the night-skip threshold.
- When a night is successfully skipped with at least one player resting at a campfire, every campfire still in use at dawn is automatically extinguished.
- Campfires are placed lit like vanilla. Once extinguished after a campfire-assisted night skip, they can be relit with flint and steel.
- Canceling rest or leaving a campfire does not immediately extinguish it. Campfires only go out after a successful campfire-assisted night skip.
- Multiplayer rest status messages, phantom timer handling, cats relaxing by campfires, tent structures, loot tables, and translations are preserved.

## Configuration

The configuration file is created on first launch at:

```text
config/campfirevigil.json
```

Default contents:

```json
{
  "allowBedSleeping": true
}
```

Options:

- `allowBedSleeping: true` — beds behave like vanilla beds.
- `allowBedSleeping: false` — beds can set the respawn point but cannot be used for sleeping.

Restart the game or re-enter the world after editing the file.

## Changes from Chronopyre

- New project name and identifiers: `Campfire Vigil` / `campfirevigil`.
- Beds are enabled by default and controlled by `allowBedSleeping` in the config.
- Bed sleepers and campfire resters are counted together for `playersSleepingPercentage`.
- Extinguishing campfires is tied to a successful night skip: campfires used to pass the night go out at dawn; canceling rest does not extinguish them immediately.
- Updated for Minecraft 1.21.1, Fabric Loader, Fabric API, MixinExtras, new networking payloads, and 1.21 data pack paths.

## Building

The current Fabric Loom build toolchain requires a JDK 25 Gradle runtime, while the produced mod targets Java 21 for Minecraft 1.21.1.

```bash
./gradlew build
./gradlew test
```

The built mod jar is written to `build/libs/campfirevigil-1.0.0+1.21.1.jar`.

## Credits and License

- Original Chronopyre concept and code: [friedkeenan](https://github.com/friedkeenan/chronopyre)
- Campfire Vigil continuation and modifications: Campfire Vigil contributors

This project is licensed under the ISC License. See `LICENSE` and `NOTICE` for details.

This is a community continuation and is not officially affiliated with or endorsed by the original author.

