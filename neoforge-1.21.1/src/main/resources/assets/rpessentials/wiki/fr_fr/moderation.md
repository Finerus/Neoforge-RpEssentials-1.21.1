# Modération
Avertissements, mutes, exclusions, notes et l'historique de chaque joueur.

## Mise en place rapide
1. Choisis la touche des **profils des joueurs** dans Options > Commandes > RP Essentials.
2. Ouvre un profil : les onglets Notes, Gestion, Historique et Signalements contiennent tout ce qui suit.
3. Donne des avertissements avec `/rpessentials warn add <joueur> <raison>` ; le serveur peut muter tout seul après un certain nombre.

## Avertissements
- `/rpessentials warn add <joueur> <raison>` ; `warn temp <joueur> <minutes> <raison>` pour un temporaire.
- `warn list [joueur]`, `warn info <joueur> [id]`, `warn remove <joueur> <id>`, `warn clear <joueur>`, `warn purge` (retire les expirés).

## Mutes
- `/rpessentials mute <joueur> [minutes] [raison]` (0 ou rien : sans fin), `/rpessentials unmute <joueur>`.

## Exclure jusqu'à la prochaine session
- `/rpessentials manage <joueur> session_ban [raison]`, ou **Ban (session)** dans l'onglet Gestion : le joueur est expulsé et ne peut pas revenir de la session.
- Avec les horaires allumés, il revient dès la réouverture ; sinon, au prochain redémarrage.
- **Gracier** (`manage <joueur> pardon`) y met fin tout de suite.

## Notes et historique
- `/rpessentials note add|list|remove|clear <joueur> ...` : notes du staff, aussi dans l'onglet Notes.
- `/rpessentials history <joueur>` : tout ce qui est arrivé au joueur.
- `/rpessentials inspect <joueur>` : le résumé.

---
> Plus de détails : [Moderation & Reports](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/04.-Moderation-&-Reports) sur le wiki GitHub (en anglais).
