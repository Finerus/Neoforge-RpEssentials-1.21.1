# Écrire des pages
Le serveur peut ajouter ses propres pages (lore, règlement, guides...) ou remplacer celles du mod, sans rien compiler : ce sont des fichiers texte dans le dossier du serveur.

## Mise en place rapide
1. Ouvre le dossier `config/rpessentials/wiki/` du serveur.
2. Crée un fichier `Règlement.md`, écris `# Règlement` sur la première ligne, puis ton texte.
3. Enregistre : la page est dans le wiki en moins de 2 secondes, sous le nom `reglement`.
4. Ou en jeu : **Nouvelle** en bas du wiki (permission `wiki.edit`).

## Où les ranger
- `config/rpessentials/wiki/<page>.md` : une page, pour toutes les langues. Le nom du fichier devient le nom de la page (`Règles du serveur.md` donne `regles-du-serveur`).
- `config/rpessentials/wiki/fr_fr/<page>.md` : la même page, pour une seule langue (elle passe avant la précédente).
- `config/rpessentials/wiki/images/` : les images (PNG, 1 Mo au plus), envoyées aux joueurs quand une page les affiche.
- Un fichier qui porte le nom d'une page du mod (`start.md`...) remplace son texte.
- Un fichier dont le nom commence par _ est ignoré : brouillons, et `_example.md`, l'exemple créé au premier lancement.
- Enregistre le fichier : le wiki se met à jour en jeu tout seul, en 2 secondes. `/rpessentials wiki reload` le fait tout de suite, `/rpessentials wiki list` montre toutes les pages.

## L'en-tête (facultatif)
Entre deux lignes `---`, tout en haut du fichier, une option par ligne :
- `section: Lore` : la section de la page ; `players` (Joueurs), `staff` (visible du staff seulement quand la page n'a pas de `perms`), ou un nom à toi (avec des couleurs) : les sections du serveur sont listées en premier.
- `icon: minecraft:map` : un item devant son nom dans la liste (aussi un tag `#minecraft:logs`).
- `perms: moderation.warn` : seulement pour ceux qui ont un de ces droits RpEssentials ; `modules: dice` : seulement si un de ces modules est allumé.
- `hidden: true` : pas dans la liste ; s'ouvre par un lien, `/rp wiki <page>` ou l'API.
- `order: 10` : plus petit en premier dans sa section (sans rien, après les pages du mod).

## Le texte
- Première ligne : un titre précédé de « # ». Ensuite : « # », « ## », « ### » et « #### » pour les titres, du plus grand au plus petit, « - » pour une liste (deux espaces devant : un niveau de plus), « 1. » pour des étapes, « > » pour une astuce, « --- » pour une ligne.
- **Gras** entre deux paires d'étoiles, *italique* entre deux étoiles, __souligné__, ~~barré~~.
- Couleurs : `&a`, `&#FF8800`, `<#FF8800>` et les dégradés `<grad:#FF5555:#5555FF>texte</grad>` ; `&r` revient à la couleur de la ligne.
- Du code entre deux accents graves ; un code qui commence par / est une commande, qui va dans le chat au clic : `/rp wiki`.
- Des variables du joueur qui lit : `%rpessentials:display%`, `%rpessentials:role%`, `%rpessentials:playtime%`... (celles de RpEssentials et des autres mods). Voir [la liste](#les-variables).
- Un lien : le texte entre crochets, suivi de sa cible entre parenthèses. Cibles : `page:dice` (une page), `page:dice#lancer` (un titre d'une page), `#le-texte` (un titre de cette page), `config:chat:Chat System.proximityChatDistance` (une option du Gestionnaire de Config, mise en surbrillance), `/rp afk` (une commande), une adresse https.
Exemple : [la distance du chat de proximité](config:chat:Chat System.proximityChatDistance).

## Sommaire et liens vers un titre
- Les titres de la page ouverte sont listés sous elle, à gauche, comme sur GitHub : un clic y amène, celui où tu lis est en jaune.
- Chaque titre a une ancre : son texte en minuscules, sans accents ni couleurs, les espaces remplacés par des tirets (« Règles du chat » donne `regles-du-chat`). Deux titres pareils : `-1`, `-2` à la suite.
- `/rp wiki <page> [titre]` ouvre une page à un titre ; les titres sont proposés pendant la frappe.

## Les variables
- Joueur : `nick`, `name`, `display` (pseudo, sinon nom), `role`, `role_group`, `professions`, `professions_ids`, `profession_count`, `warns`, `muted`, `playtime`, `vanished`, `vanish_level`.
- Serveur : `online` (joueurs en ligne visibles).
- Horaires : `server_open` (true/false), `schedule` (état court : ouvert, fermeture dans...), `next_opening` et `next_closing` (« 18:00 » aujourd'hui, sinon « Lundi 18:00 »), `until_opening` et `until_closing` (« 2h 15min »), `death_hour` (true/false), `hrp` (allowed, tolerated ou no).
- À écrire `%rpessentials:<nom>%`. Elles marchent aussi dans les autres textes du mod qui en acceptent, et les autres mods peuvent en ajouter (`RpPlaceholders.register`).
- Elles sont remises à jour à chaque ouverture du wiki.

## Éditeur en jeu
- Avec le droit `wiki.edit` (opérateurs de niveau 2 par défaut), deux boutons en bas du wiki : **Modifier** (la page ouverte) et **Nouvelle**.
- À gauche le texte du fichier, en-tête compris ; à droite l'aperçu, tel que les joueurs le verront, refait pendant la frappe.
- Les boutons du haut écrivent au curseur : couleurs, gras, titres, listes, liens, l'item que tu tiens en main, une image, une variable, et l'en-tête complet (lignes en commentaire, enlève le « # » pour en utiliser une).
- **Pour :** choisit le fichier : toutes les langues, ou une seule (son dossier). Le point vert : ce fichier existe déjà. Une page du mod est écrite par défaut pour ta langue seulement, ses autres traductions restent.
- **Supprimer** efface le fichier de cette langue (une page du mod retrouve son texte). Enregistrer réécrit le même fichier, même si son nom a des accents ou des espaces.
- Si quelqu'un a enregistré la page après que tu l'as ouverte, ton enregistrement est refusé et l'éditeur reste ouvert avec ton texte : **Écraser** l'écrit quand même.

## Items et images
- `[item:minecraft:diamond]` en début de ligne : l'icône de l'item, avec sa bulle au survol (plusieurs à la suite : une rangée ; un tag : ses items à tour de rôle). Dans une phrase : son nom.
- Une image, seule sur sa ligne : un point d'exclamation, une légende entre crochets (peut être vide), puis la cible entre parenthèses.
- Cible : `carte.png` (dossier images du serveur) ou `rpessentials:textures/item/license_card.png` (un pack de ressources).
- Taille, après la cible : rien (sa vraie taille), `120` (largeur, la hauteur suit), `x60` (hauteur) ou `120x60` (les deux). Trop large, elle est réduite sans être déformée. Puis `left`, `center` (par défaut) ou `right`.
![](rpessentials:textures/item/license_card.png 32)

## API (autres mods)
- `RpWiki.getLines(joueur, page, section)` : une page ou une de ses sections (un titre de n'importe quel niveau, par son texte ou son ancre) en textes, prêts pour la description d'un item, un livre ou le chat ; `getText`, `getSection` pour le texte brut.
- `RpWiki.setPage`, `setText` (le temps que le serveur tourne), `save` (écrit dans le dossier), `open` (ouvre le wiki à un joueur).
- `RpEssentialsAPI.registerWikiPage(...)` : une page dont le texte est dans les assets d'un mod, des deux côtés.
- `RpText` : des messages mis en page comme ceux du mod (titre et ligne, sections, `nom : valeur`, pages avec flèches cliquables).

## Accès
- Le module **Wiki** l'éteint pour tout le monde ; [qui peut l'ouvrir](config:modules:Wiki.wikiAccess) : tout le monde ou le staff.
- `/rpessentials wiki show <joueurs> [page] [titre]` ouvre une page chez des joueurs (le règlement, par exemple).
- Les textes du serveur d'une page réservée (perms) ne sont envoyés qu'à ceux qui peuvent la lire ; quand le wiki est éteint, ou réservé au staff, rien du serveur n'est envoyé aux autres.

---
> Plus de détails : [In-game Wiki](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/15.-In-game-Wiki) sur le wiki GitHub (en anglais).
