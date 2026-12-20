# Messages and translations
The language of the messages sent to the players.

## Set it up quickly
1. Choose the [source of the messages](config:messages:Message Source.messageSource): **CONFIG** (your texts, one language) or **MOD** (English and French, in each player's language).
2. With **MOD**, set the [server language](config:messages:Message Source.serverLanguage), used for the console and the missing languages.
3. Everyone in the same language? [Force it](config:messages:Message Source.forceServerLanguage).
> The same choice is in the setup wizard: `/rpessentials setup wizard`.

## The two sources
- **CONFIG** (default): the texts written in rpessentials-messages.toml (and the Messages section of rpessentials-professions.toml), changed in the Config Manager, Messages file.
- **MOD**: the translations shipped with the mod.
> The screens of the mod (Config Manager, wiki, profiles...) always follow the language of each player's game.

## Always to translate by hand
These texts are written in their file, in one language, whatever the mode:
- Schedule: opening hours, welcome and HRP messages (see [Opening hours](page:schedule-staff)).
- Chat: join and leave messages, chat formats.
- Core: world border, Death RP and zone messages.
- Moderation: warning messages, vanish marks.
- RP: dice names, character sheet fields.

---
> More details: [Config Manager & Files](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/10.-Config-Manager-&-Files#configuration-files) on the GitHub wiki.
