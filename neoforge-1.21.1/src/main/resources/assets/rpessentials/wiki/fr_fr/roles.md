# Rôles et permissions
Qui peut faire quoi. Chaque permission du mod est un nœud `rpessentials.<...>` ; les rôles regroupent des permissions.

## Mise en place rapide
1. Donne-toi le rôle admin : `/rpessentials setrole <toi> admin` (il a toutes les permissions).
2. Ouvre l'écran **Rôles** (onglet de l'éditeur de métiers) pour voir les rôles et leurs permissions.
3. Crée les rôles de ton staff (modérateur, builder...) et coche leurs permissions.
4. Donne-les : `/rpessentials setrole <joueur> <rôle>`. C'est appliqué tout de suite, sans se déconnecter.

## Bon à savoir
- Sans rôle, ce sont les niveaux OP qui comptent.
- Avec LuckPerms, un groupe du même nom qu'un rôle donne ce rôle, et les permissions sont lues dans LuckPerms.
> Sur un nouveau serveur, tape `rpessentials setrole <joueur> admin` dans la console pour avoir le premier admin.

---
> Plus de détails : [Roles & Permissions](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/12.-Roles-&-Permissions) sur le wiki GitHub (en anglais).
