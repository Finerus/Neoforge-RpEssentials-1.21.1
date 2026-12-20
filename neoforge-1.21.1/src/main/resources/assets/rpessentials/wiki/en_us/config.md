# Configuration
The settings are in `config/rpessentials/` (one file per part of the mod).
- **Config Manager**: each option with its explanation (hover), its default value (↺ button) and a search in every file. A refused value turns the line red.
- `/rpessentials config set <file> <option> <value>`: change an option in the chat.
- `/rpessentials config reload`: read the files again after editing them by hand.
- `/rpessentials config validate`: look for refused values.
- `/rpessentials config status` and `/rpessentials config backup`.
> Sensitive options (commands, tokens, roles) are only shown with the `rpessentials.config.sensitive` permission.
