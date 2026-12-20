# Server
Backups, Discord and the automatic whitelist.

## Set it up quickly (Discord)
1. In Discord: settings of the channel > Integrations > Webhooks > New Webhook, copy its URL.
2. Paste it in [the webhook URL](config:core:Discord Webhook.discordWebhookUrl) (Core file).
3. Check it: `/rpessentials discord test`.
> The URL works like a password: if it leaks, delete the webhook in Discord and make a new one.

## Backups
- The data of the mod is saved regularly in the world (`data/rpessentials-backups`).
- `/rpessentials config backup` makes one now. Presets make one before they apply.

## Automatic whitelist
Every night, the server can remove from the whitelist the players who have not logged in for a number of days. The `rpessentials.bypass.autounwhitelist` permission protects a player.

---
> More details: [Staff Tools](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/09.-Staff-Tools#discord-webhook) on the GitHub wiki.
