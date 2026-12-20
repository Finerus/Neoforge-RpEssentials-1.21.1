# Messages et traductions
La langue des messages envoyés aux joueurs.

## Mise en place rapide
1. Choisis la [source des messages](config:messages:Message Source.messageSource) : **CONFIG** (tes textes, une langue) ou **MOD** (anglais et français, dans la langue de chaque joueur).
2. Avec **MOD**, règle la [langue du serveur](config:messages:Message Source.serverLanguage), utilisée pour la console et les langues manquantes.
3. Tout le monde dans la même langue ? [Force-la](config:messages:Message Source.forceServerLanguage).
> Le même choix est dans l'assistant : `/rpessentials setup wizard`.

## Les deux sources
- **CONFIG** (par défaut) : les textes écrits dans rpessentials-messages.toml (et la section Messages de rpessentials-professions.toml), modifiés dans le Config Manager, fichier Messages.
- **MOD** : les traductions livrées avec le mod.
> Les écrans du mod (Config Manager, wiki, profils...) suivent toujours la langue du jeu de chaque joueur.

## Toujours à traduire à la main
Ces textes sont écrits dans leur fichier, dans une langue, quel que soit le mode :
- Schedule : messages des horaires, de bienvenue et HRP (voir [Horaires](page:schedule-staff)).
- Chat : messages d'arrivée et de départ, formats du chat.
- Core : messages de la bordure, de la mort RP et des zones.
- Moderation : messages d'avertissement, marques du vanish.
- RP : noms des dés, champs de la fiche personnage.

---
> Plus de détails : [Config Manager & Files](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/10.-Config-Manager-&-Files#configuration-files) sur le wiki GitHub (en anglais).
