# Messages and translations
The messages sent to the players come from one of these two places ([setting](config:messages:Message Source.messageSource)):
- **CONFIG** (default): the texts written in rpessentials-messages.toml (and the Messages section of rpessentials-professions.toml), in one language for everyone. Change them in the Config Manager, Messages file.
- **MOD**: the translations shipped with the mod (English and French for now), in the language of each player's game. The [server language](config:messages:Message Source.serverLanguage) is used when the mod does not have a player's language, and for the console.
- [Force the language](config:messages:Message Source.forceServerLanguage) (MOD): everyone reads the messages in the server language, whatever the language of their game.
> The screens of the mod (Config Manager, wiki, profiles...) always follow the language of each player's game.

## Always to translate by hand
These texts are written in their file, in one language, whatever the mode:
- Schedule: opening hours messages, welcome message, HRP messages (on purpose: see [Opening hours](page:schedule-staff)).
- Chat: join and leave messages, chat formats.
- Core: world border, Death RP and zone messages.
- Moderation: warning messages, vanish marks.
- RP: dice names, character sheet fields.

The choice is also in the setup wizard: `/rpessentials setup wizard`.
