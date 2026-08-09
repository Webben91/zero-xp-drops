# Zero XP Drops

Zero XP Drops shows a movable combat overlay when a melee, ranged or magic attack misses. Powered staves are supported. The display can read `MISS` or `0`, and its colour, scale, visible duration, movement direction and travel distance are configurable.

The plugin watches the local player's attack animation and checks whether the normal combat XP event follows. If no XP arrives, it displays the miss immediately instead of waiting for the zero hitsplat. RuneLite's fake XP-drop event remains as a compatibility fallback. The plugin does not send inputs, alter combat or replace XP-drop widgets, so it can run alongside Customizable XP Drops.

Enable **Preview and move**, then hold `Alt` and drag the overlay to reposition it. Turn the preview off when it is in place.

## Development

Open this folder as a Gradle project using JDK 11 or newer. Run `ZeroXpDropsPluginTest`, or use `gradlew.bat run`, to launch RuneLite with the plugin loaded. Use `gradlew.bat test` to run the tests.
