# Horaires (staff)
Les horaires se règlent dans le fichier Schedule du Gestionnaire de Config ([activer les horaires](config:schedule:Schedule System.enableSchedule)) : jours, heure d'ouverture et de fermeture, créneaux en plus, fuseau horaire, exceptions (jours fériés).
- `/schedule forceopen [détails]` et `/schedule forceclose [détails]` : forcer l'état, puis `/schedule resetforcestate` pour revenir aux horaires.
- `/schedule whitelist add|remove|list <joueur>` : joueurs qui entrent même fermé.
- Le staff entre toujours ; les joueurs refusés sont signalés au staff si l'option est activée.
- Heures de mort, heures HRP et message de bienvenue : dans le même fichier.
> Les messages d'horaires sont écrits tels quels dans le fichier (pas de traduction automatique).
