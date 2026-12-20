# Monde
## Bordure
Une [distance maximale](config:core:World Border.worldBorderDistance) autour d'un centre, par dimension si besoin ; un joueur qui la dépasse est prévenu puis ramené.

## Zones nommées
- Des zones avec un message d'entrée et de sortie, et des actions (dans le fichier Core).
- `/rpessentials zone list`, `zone show <nom>` (affiche ses limites), `zone hide`.

## Death RP
La mort RP rend la mort permanente : le joueur peut perdre son pseudo, son rôle, ses métiers, et sa place dans la whitelist.
- `/rpessentials deathrp enable true|false` : pour tout le serveur ; `deathrp player <joueur> enable true|false` ou `reset` pour un joueur.
- `/rpessentials deathrp status`, `deathrp history [joueur]`, `deathrp revive <joueur>`.
