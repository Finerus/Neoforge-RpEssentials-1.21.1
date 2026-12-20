# Modération
## Avertissements
- `/rpessentials warn add <joueur> <raison>` ; `warn temp <joueur> <minutes> <raison>` pour un avertissement temporaire.
- `warn list [joueur]`, `warn info <joueur> [id]`, `warn remove <joueur> <id>`, `warn clear <joueur>`, `warn purge` (retire les expirés).

## Mutes
- `/rpessentials mute <joueur> [minutes] [raison]` (0 ou rien : sans fin), `/rpessentials unmute <joueur>`.
- Le serveur peut muter tout seul après un nombre d'avertissements.

## Exclure jusqu'à la prochaine session
- `/rpessentials manage <joueur> session_ban [raison]`, ou **Exclure (session)** dans l'onglet Gérer du profil : le joueur est expulsé et ne peut plus revenir de la session.
- Avec les horaires allumés, il peut revenir dès que le serveur rouvre ; sinon, au prochain redémarrage du serveur.
- **Pardonner** (`manage <joueur> pardon`) lève l'exclusion tout de suite.

## Notes et historique
- `/rpessentials note add|list|remove|clear <joueur> ...` : notes du staff, aussi dans l'onglet Notes du profil.
- `/rpessentials history <joueur>` : tout ce qui est arrivé au joueur (avertissements, mutes, pseudos, métiers...).
- `/rpessentials inspect <joueur>` : le résumé.
