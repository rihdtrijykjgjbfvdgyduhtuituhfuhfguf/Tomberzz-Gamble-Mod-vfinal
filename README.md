# Tomberzz's Gamble Mod

A client-side Fabric mod for DonutSMP with a polished animated UI.

- **Earnings pill** – reads your sidebar balance and shows "Today +$X" with a count-up animation and glow.
- **Auctions** – bidders `/pay` you; highest bid wins. Add-up bidding, anti-snipe timer extension, animated live panel, result card with refund list.
- **Nukes** – huge payments (1B / 5B / 10B / 25B / 50B / 100B+) trigger tiered screen flash, shockwave rings, confetti and embers.
- **Menu** (Right Shift) – animated tabs, item search, toggles, steppers, colour swatches. Everything saves to `config/tomberzzgamble.json`.

## Build

Requirements: JDK 25, Minecraft 26.2 with Fabric Loader >= 0.19.1 and Fabric API.

1. Open `gradle.properties` and set `fabric_api_version` (and check `loom_version`) using the values from
   <https://fabricmc.net/develop/template/> for Minecraft 26.2.
2. Generate the wrapper once (or copy `gradlew`, `gradlew.bat`, `gradle/` from the Fabric template): `gradle wrapper`
3. `./gradlew build`
4. The jar is in `build/libs/` (use the one without `-sources`). Drop it in your `mods` folder next to Fabric API.

## If it does not compile

Minecraft 26.x renamed a lot of rendering/GUI methods. The places most likely to need a tweak:

| File | What to check |
|------|---------------|
| `Ui.java` | `g.pose().pushMatrix()/translate/scale/popMatrix` (the GUI matrix stack API) |
| `MenuScreen.java` | `extractBackground`, `extractRenderState`, `mouseClicked(MouseButtonEvent, boolean)`, `mouseScrolled` signatures |
| `TomberzzGamble.java` | `setScreenAndShow`, `KeyMapping.Category.register`, HUD element lambda |
| `Tracker.java` | scoreboard calls (`listPlayerScores`, `PlayerScoreEntry.owner()/display()`) |

Each is a one-line fix; your IDE will show the correct name.

## Testing without DonutSMP

Enable **Run on any server** in the Display tab, then use **TEST NUKE** / **TEST PILL**.

## License

MIT. See `LICENSE`.
