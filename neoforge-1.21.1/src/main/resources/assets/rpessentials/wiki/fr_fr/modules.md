# Modules et préréglages
Chaque partie du mod est un module : éteins ce que ton serveur n'utilise pas.

## Mise en place rapide
1. Tape `/rpessentials setup wizard` : il te demande ce que tu veux, étape par étape.
2. Ou choisis un préréglage dans `/rpessentials setup` : **RP complet**, **RP léger** ou **Outils staff**.
3. Clique sur un module pour l'allumer ou l'éteindre (éteindre demande une confirmation).
4. Changé d'avis ? `/rpessentials setup undo` remet les modules comme avant le dernier préréglage.

## Ce que fait un module
- Un module éteint disparaît pour tout le monde : ses commandes, événements, écrans et pages du wiki.
- Ses réglages et ses données sont gardés, et reviennent quand on le rallume.
- Les mêmes interrupteurs sont sur la page **Modules** du Config Manager (puis Appliquer).

## Préréglages
- **RP complet** : tout. **RP léger** : sans métiers, dés, mort RP ni zones nommées. **Outils staff** : modération, horaires, bienvenue, sauvegardes, Discord, wiki.
- Un préréglage ne change que les modules et l'affichage. Il demande une confirmation et fait une sauvegarde avant.
- `/rpessentials setup undo` revient en arrière un préréglage à la fois (les 5 derniers).

## Tes propres préréglages
1. Règle les modules et l'affichage comme tu les veux.
2. `/rpessentials setup preset save <nom>` : un nouveau bouton apparaît à côté des autres.
3. `/rpessentials setup preset <nom>` l'applique, `preset delete <nom>` le supprime.

## Affichage
- [Affichage](config:modules:Display.configManagerView) **Simple** : le Config Manager cache les options avancées tant qu'elles ont leur valeur par défaut. **Avancé** : tout est affiché.
> Une option avancée affichée a une ligne violette et une étoile ; elle reste affichée si elle a été changée dans un fichier.

---
> Plus de détails : [Modules & Presets](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/14.-Modules-&-Presets) sur le wiki GitHub (en anglais).
