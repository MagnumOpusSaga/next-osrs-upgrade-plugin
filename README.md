# Next OSRS Upgrade (RuneLite Plugin)

Read-only Old School RuneScape progression and bank analyzer plugin for RuneLite.

## Features
- **Gear milestone library (51 milestones):** Scans your Bank, Equipment and Inventory locally and tracks gear from early game (Dragon defender, Fighter torso, Slayer helmet (i)) through mid game (Abyssal tentacle, Toxic blowpipe, Osmumten's fang) and late game (Zaryte crossbow, Masori, Ancestral, Bow of Faerdhinen) to endgame (Scythe, Torva, Infernal cape, Tumeken's shadow, Twisted bow). Owning a better item counts the lower step as done (a Tentacle means the Whip step is behind you), and the total is computed from the library, not hardcoded.
- **Next upgrades:** Shows your next three milestones with live GE cost and how much more you need, how to get the first one, the free unlocks you can earn by playing, and what you can already afford. If your idle bank loot would cover the gap, it tells you.
- **Cash and bank value:** Cash counts coins and platinum tokens in your bank and inventory. Bank value (GE) and the sellable part of it (loot that is not milestone gear, after the 2% GE tax) are shown separately.
- **Sell / Upgrade Advisor:** Flags expensive armour and boots that add little damage per gp while a weapon-type upgrade is still missing, spare items you already outgrew (for example a Whip next to a Tentacle), and your biggest idle bank items. These are suggestions, not rules.
- **High Alchemy Profit Finder:** Compares tradeable items in your bank with the GE using the live Nature rune price and the 2% GE tax, so the gain shown is what you actually earn. Milestone gear is never suggested.
- **Ironman mode:** An option that hides GE prices, costs and sell advice and shows only what you can unlock and how.
- **1-Click Web Roadmap Sync:** Click **Open Roadmap on Web** to open your personalized Boss DPS and Quest/First-Kill roadmap on [nextosrsupgrade.com](https://nextosrsupgrade.com). Only milestones the website knows are sent.

Open your bank once after logging in so the plugin can see everything you own. Prices come from RuneLite's own item prices.

## Privacy & Compliance
- 100% read-only local RuneLite API (`ItemManager`, `ItemContainerChanged`).
- Makes **zero** automatic background network calls. External browser navigation only occurs when you manually click **Open Roadmap on Web**.
- Independent community project. Not affiliated with or endorsed by Jagex Ltd. Old School RuneScape is a registered trademark of Jagex Ltd.
