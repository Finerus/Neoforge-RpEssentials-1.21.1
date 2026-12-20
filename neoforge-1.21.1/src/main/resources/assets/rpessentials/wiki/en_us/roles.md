# Roles and permissions
Each permission of the mod is a node `rpessentials.<...>`. Roles group permissions; without a role, OP levels apply.
- `/rpessentials setrole <player> <role>`: give a role. The `admin` role has every permission (`rpessentials.*`).
- The **Roles** screen: create and edit the roles and their permissions.
- A role change applies at once, without logging out.
- LuckPerms: groups can be used as roles, and permissions are read from LuckPerms when it is installed.
> On a new server, type `rpessentials setrole <player> admin` in the console to get the first admin.
