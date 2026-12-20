# Professions (staff)
Keep crafts, blocks, items, equipment or containers for some professions.

## Set it up quickly
1. Choose the key of the **profession editor** in Options > Controls > RP Essentials, and open it (nothing happens? another key may use it).
2. **+ New profession** (bottom left): give a name and an ID, for example "Miner" and `miner`.
3. Pick a category (Crafts, Blocks, Items, Equipment), click **Manage entries** and add items: type "diamond sword", the item is suggested.
4. A ⚠ next to an entry: it is not blocked for the others yet. Click it to block it for everyone else.
5. To block something for everyone, use the **Global** tab; **Blocked containers** keeps a container for some professions.
6. Give the license: `/rpessentials license give <player> <profession>`, or the Profile tab of the player.

## Licenses
- `license tempgive <player> <profession> <days>`, `license revoke <player> <profession>`.
- `license reissue <player> <profession>`: a new license item (the old one is worth nothing).
- `license list [player]`, `license audit [player] [count]`: who has what, and what changed.

## Turn it off
`/rpessentials config set enableProfessionSystem false`, or the Professions module.
> Turning the profession system off removes every restriction, without deleting the professions or the licenses.

---
> More details: [Profession & License System](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/03.-Profession-&-License-System) on the GitHub wiki.
