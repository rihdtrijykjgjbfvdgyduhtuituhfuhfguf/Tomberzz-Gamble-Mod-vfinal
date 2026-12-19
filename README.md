# Tomberzz's Gamble Mod

A client-side Fabric mod for DonutSMP with a polished animated UI.

- **Earnings pill** - reads your sidebar balance and shows "Today +$X" with a count-up animation and glow.
- **Auctions** - bidders `/pay` you; highest bid wins. Add-up bidding, anti-snipe timer extension, live panel, result card with refund list.
- **Streak HUD** - win/loss streak with pop animation and a glow that grows with the streak. Counts wins/losses from editable chat patterns or from keybinds.
- **Nukes** - huge payments trigger tiered screen flash, shockwave rings, confetti and embers. Threshold is adjustable.
- **HUD editor** - pick up any HUD element, move it, scroll to resize.
- **Menu** (Right Shift) - Auction, Display, Effects, Streak and About tabs. Everything saves to `config/tomberzzgamble.json`.

## Keybinds (Options > Controls > Key Binds > Tomberzz's Gamble Mod)

Open menu (Right Shift), Show pill (K), Toggle pill always on, Open HUD editor, Toggle streak HUD,
Reset streak, Add a win, Add a loss, Start auction, Stop auction, Reset today's earnings, Toggle nuke effects.

## Build

JDK 25, Minecraft 26.2, Fabric Loader >= 0.19.1, Fabric API. Push to GitHub and the included workflow builds the jar
(Actions tab > latest run > Artifacts), or run `gradle build` locally.

## Testing away from DonutSMP

The menu and keybinds work anywhere. The pill, streak and chat detection only run on DonutSMP unless you enable
**Run on any server** in the Display tab.

## License

MIT. See `LICENSE`.
