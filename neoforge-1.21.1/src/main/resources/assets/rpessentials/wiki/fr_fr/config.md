# Configuration
Tous les réglages du mod, en jeu ou dans les fichiers.

## Mise en place rapide
1. Choisis la touche du **Config Manager** dans Options > Commandes > RP Essentials, et ouvre-le.
2. Choisis un fichier à gauche (Modules, Core, Chat, Schedule...), ou tape dans la recherche.
3. Change une valeur, puis **Appliquer**. Survole une option pour lire ce qu'elle fait ; ↺ remet sa valeur par défaut.
4. Une valeur refusée ? La ligne devient rouge : survole-la pour voir les valeurs attendues.

## Dans le chat
- `/rpessentials config set <fichier> <option> <valeur>` : changer une option.
- `/rpessentials config reload` : relire les fichiers après les avoir modifiés à la main.
- `/rpessentials config validate` : chercher les valeurs refusées.
- `/rpessentials config status` et `/rpessentials config backup`.

## Les fichiers
Les réglages sont dans `config/rpessentials/`, un fichier par partie du mod.
> Les options sensibles (commandes, jetons, rôles) ne sont affichées qu'avec la permission `rpessentials.config.sensitive`.

---
> Plus de détails : [Config Manager & Files](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/10.-Config-Manager-&-Files) sur le wiki GitHub (en anglais).
