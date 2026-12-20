# World
## Border
A [maximum distance](config:core:World Border.worldBorderDistance) around a center, per dimension if needed; a player who goes past it is warned, then brought back.

## Named zones
- Zones with an enter and exit message, and actions (in the Core file).
- `/rpessentials zone list`, `zone show <name>` (shows its limits), `zone hide`.

## Death RP
RP death makes death permanent: the player can lose their nickname, role, professions, and their place in the whitelist.
- `/rpessentials deathrp enable true|false`: for the whole server; `deathrp player <player> enable true|false` or `reset` for one player.
- `/rpessentials deathrp status`, `deathrp history [player]`, `deathrp revive <player>`.
