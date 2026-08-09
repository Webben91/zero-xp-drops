# Zero XP Drops

Zero XP Drops shows a movable combat overlay when a melee or ranged attack misses. The display can read `MISS` or `0`, and its colour, scale and visible duration are configurable.

The plugin listens to RuneLite's normal fake XP-drop event. It does not send inputs, alter combat or replace XP-drop widgets, so it can run alongside Customizable XP Drops.

Enable **Preview and move**, then hold `Alt` and drag the overlay to reposition it. Turn the preview off when it is in place.

## Development

Open this folder as a Gradle project using JDK 11 or newer. Run `ZeroXpDropsPluginTest`, or use `gradlew.bat run`, to launch RuneLite with the plugin loaded. Use `gradlew.bat test` to run the tests.
