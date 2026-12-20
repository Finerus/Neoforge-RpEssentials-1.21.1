# Métiers (staff)
Réserver des crafts, blocs, objets, équipements ou conteneurs à certains métiers.

## Mise en place rapide
1. Choisis la touche de l'**éditeur de métiers** dans Options > Commandes > RP Essentials, et ouvre-le (rien ne se passe ? une autre touche l'utilise peut-être).
2. **+ Nouvelle profession** (en bas à gauche) : donne un nom et un ID, par exemple « Mineur » et `mineur`.
3. Choisis une catégorie (Crafts, Blocs, Objets, Équipement), clique sur **Gérer les entrées** et ajoute des objets : tape « diamond sword », l'objet est proposé.
4. Un ⚠ à côté d'une entrée : elle n'est pas encore bloquée pour les autres. Clique dessus pour la bloquer pour tous les autres.
5. Pour bloquer quelque chose pour tout le monde, utilise l'onglet **Global** ; **Conteneurs bloqués** réserve un conteneur à certains métiers.
6. Donne le permis : `/rpessentials license give <joueur> <métier>`, ou l'onglet Profil du joueur.

## Permis
- `license tempgive <joueur> <métier> <jours>`, `license revoke <joueur> <métier>`.
- `license reissue <joueur> <métier>` : un nouvel objet permis (l'ancien ne vaut plus rien).
- `license list [joueur]`, `license audit [joueur] [nombre]` : qui a quoi, et ce qui a changé.

## L'éteindre
`/rpessentials config set enableProfessionSystem false`, ou le module Métiers.
> Éteindre le système de métiers retire toutes les restrictions, sans supprimer les métiers ni les permis.

---
> Plus de détails : [Profession & License System](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/03.-Profession-&-License-System) sur le wiki GitHub (en anglais).
