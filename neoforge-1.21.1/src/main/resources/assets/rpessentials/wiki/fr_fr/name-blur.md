# Noms floutés (staff)
Les noms des joueurs éloignés sont floutés dans la liste des joueurs et au-dessus des têtes.

## Mise en place rapide
1. [Allume le flou](config:core:Obfuscation Settings.enableBlur) dans le fichier Core.
2. Règle la [distance](config:core:Obfuscation Settings.proximityDistance), le style et l'accroupissement dans la même section.
3. Teste avec un autre compte, ou un rôle sans `rpessentials.*`.

## Exceptions
- `/rpessentials blurtab whitelist add|remove|list <joueur>` : jamais flouté pour les autres.
- `blurtab blacklist ...` : toujours flouté. `blurtab alwaysvisible ...` : toujours affiché dans la liste.
> Avec le rôle admin (`rpessentials.*`) tu vois tous les noms : utilise un autre rôle pour tester le flou.

---
> Plus de détails : [Identity & Character Sheets](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/02.-Identity-&-Character-Sheets) sur le wiki GitHub (en anglais).
