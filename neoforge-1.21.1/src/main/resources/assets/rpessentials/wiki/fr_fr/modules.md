# Modules et préréglages
Le mod est fait de 34 modules. Un module éteint disparaît pour tout le monde (commandes, événements, écrans) ; ses réglages et ses données sont gardés et reviennent quand on le rallume.

## Où les changer
- La page **Modules** du Gestionnaire de Config : allumer ou éteindre, puis Appliquer (éteindre demande une confirmation).
- `/rpessentials setup` : la même chose dans le chat.
- `/rpessentials setup wizard` : l'assistant de configuration, pas à pas.

## Préréglages
- **RP complet** : tout. **RP léger** : sans métiers, dés, Death RP ni zones nommées. **Outils staff** : modération, horaires, bienvenue, sauvegardes, Discord, wiki.
- Un préréglage ne change que les modules et l'affichage. Il demande une confirmation et fait une sauvegarde avant.
- `/rpessentials setup undo` remet les modules comme avant le dernier préréglage ; encore une fois pour celui d'avant (les 5 derniers).
- `/rpessentials setup preset save <nom>` garde les modules et l'affichage actuels comme préréglage du serveur (un bouton à côté des autres, aussi dans le Config Manager) ; `preset <nom>` l'applique comme les autres, `preset delete <nom>` le supprime.

## Affichage
- [Affichage](config:modules:Display.configManagerView) **Simple** : le Gestionnaire de Config masque les options avancées tant qu'elles ont leur valeur par défaut. **Avancé** : tout est affiché.
> Une option avancée affichée a une ligne violette et une étoile ; elle reste affichée si elle a été modifiée dans un fichier.

## Wiki
- Le module **Wiki** l'éteint pour tout le monde ; [Qui peut ouvrir le wiki](config:modules:Wiki.wikiAccess) le réserve au staff.
