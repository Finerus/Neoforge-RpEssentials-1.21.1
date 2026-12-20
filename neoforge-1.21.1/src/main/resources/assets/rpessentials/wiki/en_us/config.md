# Configuration
All the settings of the mod, in game or in files.

## Set it up quickly
1. Choose the key of the **Config Manager** in Options > Controls > RP Essentials, and open it.
2. Pick a file on the left (Modules, Core, Chat, Schedule...), or type in the search box.
3. Change a value, then **Apply**. Hover an option to read what it does; ↺ gives back its default value.
4. Something refused? The line turns red: hover it to see the expected values.

## In the chat
- `/rpessentials config set <file> <option> <value>`: change an option.
- `/rpessentials config reload`: read the files again after editing them by hand.
- `/rpessentials config validate`: look for refused values.
- `/rpessentials config status` and `/rpessentials config backup`.

## The files
The settings are in `config/rpessentials/`, one file per part of the mod.
> Sensitive options (commands, tokens, roles) are only shown with the `rpessentials.config.sensitive` permission.

---
> More details: [Config Manager & Files](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/10.-Config-Manager-&-Files) on the GitHub wiki.
