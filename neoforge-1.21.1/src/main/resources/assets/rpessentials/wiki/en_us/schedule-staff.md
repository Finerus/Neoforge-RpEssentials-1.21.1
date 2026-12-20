# Opening hours (staff)
The opening hours are set in the Schedule file of the Config Manager ([turn the hours on](config:schedule:Schedule System.enableSchedule)): days, opening and closing time, extra slots, time zone, exceptions (holidays).
- `/schedule forceopen [details]` and `/schedule forceclose [details]`: force the state, then `/schedule resetforcestate` to go back to the hours.
- `/schedule whitelist add|remove|list <player>`: players who join even while closed.
- The staff always joins; refused players are reported to the staff when the option is on.
- Death hours, HRP hours and the welcome message: in the same file.
> Schedule messages are written as they are in the file (no automatic translation).
