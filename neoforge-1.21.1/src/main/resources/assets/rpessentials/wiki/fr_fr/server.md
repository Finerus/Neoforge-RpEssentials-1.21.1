# Serveur
Sauvegardes, Discord et la whitelist automatique.

## Mise en place rapide (Discord)
1. Dans Discord : paramètres du salon > Intégrations > Webhooks > Nouveau webhook, copie son URL.
2. Colle-la dans [l'URL du webhook](config:core:Discord Webhook.discordWebhookUrl) (fichier Core).
3. Vérifie : `/rpessentials discord test`.
> L'URL est comme un mot de passe : si elle fuite, supprime le webhook dans Discord et crées-en un nouveau.

## Sauvegardes
- Les données du mod sont sauvegardées régulièrement dans le monde (`data/rpessentials-backups`).
- `/rpessentials config backup` en fait une tout de suite. Les préréglages en font une avant de s'appliquer.

## Whitelist automatique
Chaque nuit, le serveur peut retirer de la whitelist les joueurs qui ne se sont pas connectés depuis un certain nombre de jours. La permission `rpessentials.bypass.autounwhitelist` protège un joueur.

---
> Plus de détails : [Staff Tools](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/09.-Staff-Tools#discord-webhook) sur le wiki GitHub (en anglais).
