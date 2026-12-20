# Horaires (staff)
N'ouvrir le serveur qu'à certaines heures, avec des avertissements avant la fermeture.

## Mise en place rapide
1. Ouvre le Config Manager, fichier **Schedule**, et [allume les horaires](config:schedule:Schedule System.enableSchedule).
2. Vérifie le [fuseau horaire](config:schedule:Schedule System.timezone) (par exemple `Europe/Paris`).
3. Règle chaque jour : ouvert ou non, heure d'ouverture et de fermeture.
4. Ajoute des exceptions (vacances) et des créneaux en plus si besoin.
5. Vérifie avec `/schedule`.

## Forcer et exceptions
- `/schedule forceopen [détails]` et `/schedule forceclose [détails]`, puis `/schedule resetforcestate` pour revenir aux horaires.
- `/schedule whitelist add|remove|list <joueur>` : les joueurs qui entrent même fermé.
- Le staff entre toujours ; les joueurs refusés sont signalés au staff si l'option est allumée.

## Heures de mort, HRP, bienvenue
Elles sont dans le même fichier : [heures HRP](config:schedule:HRP Hours.enableHrpHours), [message de bienvenue](config:schedule:Welcome Message.enableWelcome)...
> Les messages des horaires sont écrits tels quels dans le fichier (pas de traduction automatique).

---
> Plus de détails : [Server Schedule](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/05.-Server-Schedule) sur le wiki GitHub (en anglais).
