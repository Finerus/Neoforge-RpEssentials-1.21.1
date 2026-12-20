# Modules and presets
The mod is made of 34 modules. A module turned off disappears for everyone (commands, events, screens); its settings and data are kept and come back when it is turned on again.

## Where to change them
- The **Modules** page of the Config Manager: turn on or off, then Apply (turning off asks for a confirmation).
- `/rpessentials setup`: the same in the chat.
- `/rpessentials setup wizard`: the setup wizard, step by step.

## Presets
- **Full RP**: everything. **Light RP**: without professions, dice, Death RP and named zones. **Staff tools**: moderation, opening hours, welcome, backups, Discord, wiki.
- A preset only changes the modules and the display. It asks for a confirmation and makes a backup first.
- `/rpessentials setup undo` puts the modules back as before the last preset; again for the one before (the last 5).
- `/rpessentials setup preset save <name>` keeps the modules and the display as they are now as a preset of the server (a button next to the others, also in the Config Manager); `preset <name>` applies it like the others, `preset delete <name>` removes it.

## Display
- [Display](config:modules:Display.configManagerView) **Simple**: the Config Manager hides the advanced options while they have their default value. **Advanced**: everything is shown.
> An advanced option shown has a purple row and a star; it stays shown when it was changed in a file.

## Wiki
- The **Wiki** module turns it off for everyone; [Who may open the wiki](config:modules:Wiki.wikiAccess) keeps it for the staff.
