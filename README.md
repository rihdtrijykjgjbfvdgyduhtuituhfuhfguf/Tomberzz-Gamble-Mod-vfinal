# Tomberzz's Gamble Mod

Client-side Fabric mod for DonutSMP.

- **Profit of the day HUD** - tracks payments you receive and send (with tax), `/sell` and purchases; shows a win streak line.
- **Win streak** - `/win` (or a keybind) adds 1, `/lose` resets it to 0. Can be its own HUD.
- **Payment popup** - animated card with the player's real skin face, count-up amount, record tag, timer bar,
  4 styles, 6 positions, many animations, queueing, plus shockwave / lightning / confetti / money rain / fireworks.
- **Chat** - recolours payment lines, hides small payments.
- **Confirm /pay**, **tax HUD**, **auctions** with anti-snipe and an item picker.
- **Settings** (Right Shift) - 17 colour-coded pages in a two-column card layout, paged. Every HUD has opacity, size and colours.
  Click a colour square for presets or the hex text to type a code. TEST buttons close the menu, play the effect, then reopen it.

Config: `config/tomberzzgamble.json`. Keybinds: Options > Controls.

## Build

JDK 25, Minecraft 26.2, Fabric Loader >= 0.19.1, Fabric API. Push to GitHub; the workflow builds the jar.

## License

MIT. See `LICENSE`.
