# Moderation
Warnings, mutes, exclusions, notes and the history of each player.

## Set it up quickly
1. Choose the key of the **player profiles** in Options > Controls > RP Essentials.
2. Open a profile: the tabs Notes, Manage, History and Reports hold everything below.
3. Give warnings with `/rpessentials warn add <player> <reason>`; the server can mute on its own after a number of them.

## Warnings
- `/rpessentials warn add <player> <reason>`; `warn temp <player> <minutes> <reason>` for a temporary one.
- `warn list [player]`, `warn info <player> [id]`, `warn remove <player> <id>`, `warn clear <player>`, `warn purge` (removes expired ones).

## Mutes
- `/rpessentials mute <player> [minutes] [reason]` (0 or nothing: no end), `/rpessentials unmute <player>`.

## Exclude until the next session
- `/rpessentials manage <player> session_ban [reason]`, or **Ban (session)** in the Manage tab: the player is kicked and cannot come back for the rest of the session.
- With the opening hours on, they come back as soon as the server opens again; otherwise, at the next restart.
- **Pardon** (`manage <player> pardon`) ends it at once.

## Notes and history
- `/rpessentials note add|list|remove|clear <player> ...`: staff notes, also in the Notes tab.
- `/rpessentials history <player>`: everything that happened to the player.
- `/rpessentials inspect <player>`: the summary.

---
> More details: [Moderation & Reports](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/04.-Moderation-&-Reports) on the GitHub wiki.
