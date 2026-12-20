# Messages et traductions
Les messages envoyés aux joueurs viennent d'un de ces deux endroits ([réglage](config:messages:Message Source.messageSource)) :
- **CONFIG** (par défaut) : les textes écrits dans rpessentials-messages.toml (et la section Messages de rpessentials-professions.toml), dans une seule langue pour tout le monde. Ils se modifient dans le Gestionnaire de Config, fichier Messages.
- **MOD** : les traductions fournies avec le mod (anglais et français pour l'instant), dans la langue du jeu de chaque joueur. La [langue du serveur](config:messages:Message Source.serverLanguage) sert quand le mod n'a pas la langue d'un joueur, et pour la console.
- [Forcer la langue](config:messages:Message Source.forceServerLanguage) (MOD) : tout le monde lit les messages dans la langue du serveur, quelle que soit la langue de son jeu.
> Les écrans du mod (Gestionnaire de Config, wiki, profils...) suivent toujours la langue du jeu de chacun.

## Toujours à traduire à la main
Ces textes sont écrits dans leur fichier, dans une seule langue, quel que soit le mode :
- Schedule : messages d'horaires, message de bienvenue, messages HRP (voulu : voir [Horaires](page:schedule-staff)).
- Chat : messages d'arrivée et de départ, formats du chat.
- Core : messages de bordure, de Death RP et des zones.
- Moderation : messages d'avertissement, marques du vanish.
- RP : noms des dés, champs de la fiche personnage.

Le choix se fait aussi dans l'assistant de configuration : `/rpessentials setup wizard`.
