# Moderation
## Warnings
- `/rpessentials warn add <player> <reason>`; `warn temp <player> <minutes> <reason>` for a temporary warning.
- `warn list [player]`, `warn info <player> [id]`, `warn remove <player> <id>`, `warn clear <player>`, `warn purge` (removes expired ones).

## Mutes
- `/rpessentials mute <player> [minutes] [reason]` (0 or nothing: no end), `/rpessentials unmute <player>`.
- The server can mute on its own after a number of warnings.

## Exclude until the next session
- `/rpessentials manage <player> session_ban [reason]`, or **Ban (session)** in the Manage tab of the profile: the player is kicked and cannot come back for the rest of the session.
- With the opening hours on, they may come back as soon as the server opens again; otherwise, at the next restart of the server.
- **Pardon** (`manage <player> pardon`) ends it at once.

## Notes and history
- `/rpessentials note add|list|remove|clear <player> ...`: staff notes, also in the Notes tab of the profile.
- `/rpessentials history <player>`: everything that happened to the player (warnings, mutes, nicknames, professions...).
- `/rpessentials inspect <player>`: the summary.
