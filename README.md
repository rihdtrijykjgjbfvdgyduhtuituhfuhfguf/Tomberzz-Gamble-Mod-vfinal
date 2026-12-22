# Tomberzz's Gamble Mod

Client-side Fabric mod for DonutSMP with a themed, animated UI.

- **Profit of the day HUD** - payments received / sent (with tax), `/sell` and purchases, count-up animation, floating +/- amounts.
- **Win streak** - `=` adds a win, `-` starts a losing streak at -1 (wins and losses stack, a loss always goes to -1). Also `/win` and `/lose`.
- **Payment popup** - follows the menu theme (or classic / neon / minimal / gradient), real skin faces, count-up amount, record tag, timer bar,
  shockwave, lightning, confetti, money rain, fireworks, sounds.
- **Giveaways** - Twitch chat (`!word IGN`), live entries, 50 minigames (Beat the Ender Dragon, Tomberzz's Burp, Pig Derby, Hot Potato, ...).
- **Auctions** - floating item display with top bid and all bids, anti-snipe, item picker with icons.
- **Chat colours / filter, tax HUD, confirm /pay.**
- **Menu** (Right Shift) - 19 colour-coded pages, themes (midnight, royal, ocean, sunset, forest, ink), brightness, particles, scrollable page list.
  "Quick actions" has a button for everything. "Move HUDs" lets you drag and resize every HUD.

Config: `config/tomberzzgamble.json`. Keybinds (Options > Controls): Open menu (Right Shift), Win (=), Lose (-).

## Build

JDK 25, Minecraft 26.2, Fabric Loader >= 0.19.1, Fabric API. Push to GitHub; the workflow builds the jar.

## License

MIT. See `LICENSE`.
