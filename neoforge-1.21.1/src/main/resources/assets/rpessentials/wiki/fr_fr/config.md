# Configuration
Les réglages sont dans `config/rpessentials/` (un fichier par partie du mod).
- **Gestionnaire de Config** : chaque option avec son explication (survol), sa valeur par défaut (bouton ↺) et une recherche dans tous les fichiers. Une valeur refusée met la ligne en rouge.
- `/rpessentials config set <fichier> <option> <valeur>` : changer une option dans le chat.
- `/rpessentials config reload` : relire les fichiers après les avoir modifiés à la main.
- `/rpessentials config validate` : chercher les valeurs refusées.
- `/rpessentials config status` et `/rpessentials config backup`.
> Les options sensibles (commandes, jetons, rôles) ne sont visibles qu'avec le droit `rpessentials.config.sensitive`.
