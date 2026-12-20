# Serveur
## Sauvegardes
Les données du mod sont sauvegardées régulièrement dans le monde (`data/rpessentials-backups`). `/rpessentials config backup` en fait une tout de suite. Les préréglages en font une avant de s'appliquer.

## Discord
Les événements du staff (signalements, avertissements, mutes, Death RP, permis, notes, horaires) peuvent être envoyés sur Discord par un webhook.
- Réglages dans le fichier Core (section Discord Webhook) ; `/rpessentials discord test` pour essayer.

## Whitelist automatique
Le serveur peut retirer de la whitelist, chaque nuit, les joueurs qui ne se sont pas connectés depuis un certain nombre de jours (il faut les dernières connexions). Le droit `rpessentials.bypass.autounwhitelist` protège un joueur.
