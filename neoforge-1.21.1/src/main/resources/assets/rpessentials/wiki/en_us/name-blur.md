# Blurred names (staff)
Names of players far away are blurred in the player list and above the heads.

## Set it up quickly
1. [Turn the blur on](config:core:Obfuscation Settings.enableBlur) in the Core file.
2. Set the [distance](config:core:Obfuscation Settings.proximityDistance), the style and the sneaking in the same section.
3. Test it with another account, or a role without `rpessentials.*`.

## Exceptions
- `/rpessentials blurtab whitelist add|remove|list <player>`: never blurred for the others.
- `blurtab blacklist ...`: always blurred. `blurtab alwaysvisible ...`: always shown in the list.
> With the admin role (`rpessentials.*`) you see every name: use another role to test the blur.

---
> More details: [Identity & Character Sheets](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/02.-Identity-&-Character-Sheets) on the GitHub wiki.
