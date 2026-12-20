# Opening hours (staff)
Open the server at some hours only, with warnings before closing.

## Set it up quickly
1. Open the Config Manager, **Schedule** file, and [turn the hours on](config:schedule:Schedule System.enableSchedule).
2. Check the [time zone](config:schedule:Schedule System.timezone) (for example `Europe/Paris`).
3. Set each day: on or off, opening and closing time.
4. Add exceptions (holidays) and extra slots if you need them.
5. Check with `/schedule`.

## Forcing and exceptions
- `/schedule forceopen [details]` and `/schedule forceclose [details]`, then `/schedule resetforcestate` to go back to the hours.
- `/schedule whitelist add|remove|list <player>`: players who join even while closed.
- The staff always joins; refused players are reported to the staff when the option is on.

## Death hours, HRP hours, welcome
They are in the same file: [HRP hours](config:schedule:HRP Hours.enableHrpHours), [welcome message](config:schedule:Welcome Message.enableWelcome)...
> Schedule messages are written as they are in the file (no automatic translation).

---
> More details: [Server Schedule](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/05.-Server-Schedule) on the GitHub wiki.
