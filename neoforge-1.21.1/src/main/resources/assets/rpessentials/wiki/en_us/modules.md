# Modules and presets
Every part of the mod is a module: turn off what your server does not use.

## Set it up quickly
1. Type `/rpessentials setup wizard`: it asks what you want, step by step.
2. Or choose a preset in `/rpessentials setup`: **Full RP**, **Light RP** or **Staff tools**.
3. Click a module there to turn it on or off (turning off asks for a confirmation).
4. Changed your mind? `/rpessentials setup undo` puts the modules back as before the last preset.

## What a module does
- A module turned off disappears for everyone: its commands, events, screens and wiki pages.
- Its settings and data are kept, and come back when it is turned on again.
- The same switches are on the **Modules** page of the Config Manager (then Apply).

## Presets
- **Full RP**: everything. **Light RP**: without professions, dice, Death RP and named zones. **Staff tools**: moderation, opening hours, welcome, backups, Discord, wiki.
- A preset only changes the modules and the display. It asks for a confirmation and makes a backup first.
- `/rpessentials setup undo` goes back one preset at a time (the last 5).

## Your own presets
1. Set the modules and the display as you want them.
2. `/rpessentials setup preset save <name>`: a new button appears next to the others.
3. `/rpessentials setup preset <name>` applies it, `preset delete <name>` removes it.

## Display
- [Display](config:modules:Display.configManagerView) **Simple**: the Config Manager hides the advanced options while they have their default value. **Advanced**: everything is shown.
> An advanced option shown has a purple row and a star; it stays shown when it was changed in a file.

---
> More details: [Modules & Presets](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/14.-Modules-&-Presets) on the GitHub wiki.
