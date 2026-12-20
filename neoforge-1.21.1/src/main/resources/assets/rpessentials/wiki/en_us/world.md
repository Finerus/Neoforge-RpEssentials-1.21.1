# World
The border, the named zones and RP death.

## Set it up quickly
1. Border: [turn it on](config:core:World Border.enableWorldBorder) and set its [distance](config:core:World Border.worldBorderDistance).
2. Zones: [turn them on](config:core:World Border.enableNamedZones), then add them in the Core file (center, radius, messages).
3. RP death: `/rpessentials deathrp enable true` for the whole server.

## Border
A maximum distance around a center, per dimension if needed; a player who goes past it is warned, then brought back.

## Named zones
- Zones with an enter and exit message, and actions.
- `/rpessentials zone list`, `zone show <name>` (shows its limits), `zone hide`.

## Death RP
RP death makes death permanent: the player can lose their nickname, role, professions, and their place in the whitelist.
- `deathrp player <player> enable true|false` or `reset` for one player.
- `/rpessentials deathrp status`, `deathrp history [player]`, `deathrp revive <player>`.

---
> More details: [World & Death RP](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/07.-World-&-Death-RP) on the GitHub wiki.
