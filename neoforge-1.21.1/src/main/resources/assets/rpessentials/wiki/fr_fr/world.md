# Monde
La bordure, les zones nommées et la mort RP.

## Mise en place rapide
1. Bordure : [allume-la](config:core:World Border.enableWorldBorder) et règle sa [distance](config:core:World Border.worldBorderDistance).
2. Zones : [allume-les](config:core:World Border.enableNamedZones), puis ajoute-les dans le fichier Core (centre, rayon, messages).
3. Mort RP : `/rpessentials deathrp enable true` pour tout le serveur.

## Bordure
Une distance maximale autour d'un centre, par dimension si besoin ; un joueur qui la dépasse est prévenu, puis ramené.

## Zones nommées
- Des zones avec un message d'entrée et de sortie, et des actions.
- `/rpessentials zone list`, `zone show <nom>` (montre ses limites), `zone hide`.

## Mort RP
La mort RP rend la mort définitive : le joueur peut perdre son pseudo, son rôle, ses métiers et sa place dans la whitelist.
- `deathrp player <joueur> enable true|false` ou `reset` pour un joueur.
- `/rpessentials deathrp status`, `deathrp history [joueur]`, `deathrp revive <joueur>`.

---
> Plus de détails : [World & Death RP](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/07.-World-&-Death-RP) sur le wiki GitHub (en anglais).
