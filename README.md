# Countdown Mod

A Minecraft 1.20.1 Fabric mod that displays a countdown timer on the HUD and triggers title/effects on finish.

## Features
- HUD countdown display at the top-right corner (hours:minutes:seconds)
- Color-changing UI based on remaining time (green → yellow → orange → red)
- Title message on countdown finish
- Configurable status effect applied to all players on finish
- Full command support

## Commands

All commands require permission level 2 (op/cheats enabled).

| Command | Description |
|---------|-------------|
| `/countdown set <hours> <minutes> <seconds>` | Set the countdown time |
| `/countdown start` | Start the countdown |
| `/countdown stop` | Pause the countdown |
| `/countdown reset` | Reset to the initially set time |
| `/countdown message <text>` | Set the title message shown on finish |
| `/countdown message` | Clear the finish message (no title shown) |
| `/countdown effect <effect_id>` | Set a status effect applied on finish |
| `/countdown effect clear` | Remove the finish effect |

### Effect Examples
- `/countdown effect minecraft:speed`
- `/countdown effect minecraft:strength`
- `/countdown effect minecraft:regeneration`
- `/countdown effect clear`

## Building

### Option 1: Using existing Gradle wrapper
If you have a Fabric development environment, copy the `src` folder and `build.gradle` / `gradle.properties` / `settings.gradle` into your project.

### Option 2: Generate wrapper
Run the following in the project root:
```bash
gradle wrapper --gradle-version 8.1.1
```
Then build:
```bash
./gradlew build
```

The built mod JAR will be in `build/libs/`.

## Installation
Place the compiled `.jar` file into your Minecraft `mods` folder alongside Fabric API for 1.20.1.

## HUD Design
- Top-right corner placement
- Semi-transparent dark background with colored accent bar
- First line: "剩余时间" (Remaining Time)
- Second line: HH:MM:SS countdown
- Accent bar pulses red when under 30 seconds remaining

## License
MIT
