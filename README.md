# Tomberzz's Gamble Mod

Client-side Fabric mod for DonutSMP.

- **Payment popup** - animated card for big payments: avatar tile, count-up amount, record tag, timer bar, 4 styles,
  6 positions, many in/out/idle animations, queueing.
- **Effects** - shockwave, flash, vignette, lightning, twinkle stars, confetti, money rain, fireworks (shapes, trails, crackle).
- **Sounds** - configurable popup sound with repeat and a second sound; confirm sound.
- **Chat** - colours payment lines, optional tax text, hide small payments.
- **Profit / Tax / Streak HUDs** - `/win` and `/lose` commands (or keybinds) and chat patterns for the streak.
- **Confirm /pay** - asks before large payments, shows the tax, optional delay.
- **Earnings pill** (sidebar balance) and **auctions** with anti-snipe.
- **Settings screen** (Right Shift) - 12 themed pages, animated background, particles, glow borders. Right-click colours/cycles to go back.
- **HUD editor** - pick up any element, move it, scroll to resize.

Everything is stored in `config/tomberzzgamble.json`. 14 keybinds under Options > Controls.

## Build

JDK 25, Minecraft 26.2, Fabric Loader >= 0.19.1, Fabric API. Push to GitHub; the workflow builds the jar
(Actions > latest run > Artifacts).

## License

MIT. See `LICENSE`.
