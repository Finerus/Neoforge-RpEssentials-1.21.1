# Changelog - Rp Essentials
All notable changes to this project will be documented in this file.

## [6.3.1]

### Fixed

* **Proximity chat with mods that write the chat message themselves** (titles, ranks, disguises...): the message went to the whole server, only for the players who had such a title or name. The proximity distance is now respected. These messages keep the formatting of the other mod (its title, name and style), not the chat format of RpEssentials. This works with any mod (I hope so lol) that does so; it was reported and tested with Tensura Nightmares and Tensura No Index. The global prefix (`!`), the proximity spy and mutes work with these mods too.
* **Muted players** could still write to their team with `/teammsg` and `/tm`.

### Personal Notes

Hiiii everyone, I forgot to add my personal note to 6.3.0, so here I am, back again!
Hope y'all are doing well! So 6.3.0 fixes a problem that I believe was the most important one, which is:
Helping new admins understand this mod. Because OMG I tried to show this mod to my friends and I felt like a genius talking to a 3-year-old...
And that's when I understood that maybeeeeee this mod needed to be simplified for new people. \
You can now easily choose how to set up your server, and the wiki is now in-game too! And I think that it's really amazing, because as a player I'm always soooo annoyed when I have to open my browser and search for a wiki for 30 minutes.
And also, if you're a developer/admin, you can add your own wiki in-game or via code! \
Anyway, if you have any feedback to give me about 6.3.0 (& 6.3.1), the CurseForge and GitHub comments are here! Bye everyone, have a great day!!

## [6.3.0]

### Breaking Changes

* **Network:** new packets (modules, wiki, wiki editor). Server and clients must run the same version.
* **New file** `rpessentials-modules.toml`: every module is on by default, so an existing server keeps everything as it was. The staff who may change the modules get the first setup wizard once (nothing changes before they confirm).

### Added

* **Modules:** every part of the mod can be turned off on its own (33 modules, in 8 groups: identity, professions, chat, roleplay, schedule, world, moderation, server), in the new file `rpessentials-modules.toml` or with `/rpessentials setup`. A module turned off disappears at once for everyone: its commands are removed (not even suggested), its events do nothing, its tabs and buttons are hidden. Its settings and its data are kept and come back when it is turned on again. Everything is on by default: nothing changes on an existing server. The actions of `/rpessentials manage` that belong to a module turned off (absences, platforms, AFK, vanish, nicknames, professions) are no longer suggested and are refused, and the command is gone for who may only use those. In the screens, the tabs and buttons of a module turned off are greyed out with a tooltip that names it (profile tabs, Manage actions, Professions and Global tabs); the nickname field and the lines of the stats of a module turned off are hidden, and the Config Manager hides the options of a module turned off (a file left empty, like Professions, disappears from the list).
* **Presets:** `/rpessentials setup preset full|light|staff` (Full RP, Light RP without professions, dice, Death RP and named zones, Staff tools). A preset only changes the module switches and the display mode, lists what it changes, must be confirmed, makes a backup first, and `/rpessentials setup undo` puts everything back (the last 5 presets, one after the other). The staff online are told, and it is written in the log.
* **Presets of the server:** `/rpessentials setup preset save <name>` keeps the modules and the display mode of the moment (`customPresets` in `rpessentials-modules.toml`); `preset <name>` applies it with the same confirmation, backup and undo, `preset delete <name>` removes it. Shown next to the others in `/rpessentials setup` and in the Modules page of the Config Manager.
* **`/rpessentials setup`:** list of the modules by group, click one to turn it on or off (turning off asks for a confirmation), and the presets. New node `rpessentials.config.modules` (OP 3).
* **`/rp help`:** lists `/rp wiki` to who may open the wiki and `/rpessentials setup` to who may change the modules (also on servers that changed their help text), and no longer lists the commands of a module turned off.
* **Modules page in the Config Manager:** the modules by group with their translated name and description, the presets and the undo as red buttons (a second click applies them, with the same backup, notice and log as the command), and the display mode. Turning modules off with Apply asks once more.
* **First setup wizard:** on each server, the staff who may change the modules (`rpessentials.config.modules`) get an invite in the chat at login (after the welcome message) and the wizard at the first opening of the Config Manager. Four steps: welcome, preset (or keep the current modules), display, summary with the list of changes; then a short tutorial of where everything is. Nothing changes before the red Apply button is clicked twice (backup first, staff told, written in the log). **Later** asks again at the next login, **Cancel** stops asking (after a confirmation). Also `/rpessentials setup wizard`, `later` and `dismiss`.
* **Messages step in the wizard:** CONFIG (texts of the config, one language) or MOD (translations of the mod), the language, and whether it is forced; the texts that are always translated by hand are listed.
* **`forceServerLanguage`** (Messages): in MOD mode, every player gets the messages in `serverLanguage` instead of the language of their game.
* **Servers that already used the mod** are told that nothing changes without a confirmation: the wizard selects "Keep my modules" and shows a warning.
* **In-game wiki:** `/rp wiki [page]` or a key to choose (Options > Controls > RP Essentials). 24 pages in English and French (9 for players, 15 for the staff): what each part of the mod does and its commands. A player only sees the pages of what they may use, and the pages of a module turned off are hidden. Search in every page. Commands can be clicked (they go into the chat), links open another page, the Config Manager on an option (highlighted, for who may open it) or a site, and pages can show images. A `?` button in the Config Manager opens the page of the file shown. New **Wiki** module, and `wikiAccess` (everyone or staff only). Other mods add pages with `RpEssentialsAPI.registerWikiPage`; texts in `assets/<namespace>/wiki/<language>/`, so a resource pack can change or translate them.
* **Wiki of the server:** pages written in `config/rpessentials/wiki/` (`<page>.md` for every language, `<language>/<page>.md` for one), no build and no resource pack needed. Saved files are shown in game within 2 seconds (`/rpessentials wiki reload` at once, `/rpessentials wiki list`). A file with the name of a page of the mod replaces its text. An optional header gives the section (the server's own sections, with colors, come first in the list), an item icon, permissions, modules, `hidden` (opened only by a link or a command) and the order. Images go in `config/rpessentials/wiki/images/` and are sent to the players when a page shows them. The texts of a page kept for some permissions are only sent to who can read it, and none at all while the wiki is off or kept for the staff. A page in the `staff` section without `perms` is for the staff only. `_example.md` is created at the first start.
* **Wiki format:** colors (`&a`, `§a`, `&#RRGGBB`, `<#RRGGBB>`, gradients), `*italic*`, `__underlined__`, `~~struck~~`, `### small headings`, nested lists, `---` lines, variables of the reader (`%rpessentials:display%`...), items (`[item:minecraft:diamond]`: an icon with its tooltip at the start of a line, its name in a sentence; tags shown in turn), and images that keep their own proportions (`120`, `x60` or `120x60`, `left`/`center`/`right`, a caption).
* **Wiki contents:** the headings of the open page (`#` to `####`) are listed under it in the list, as on GitHub; a click scrolls to one, the one being read is in yellow. Each heading has an anchor (`Chat rules` → `chat-rules`): links `page:<id>#<anchor>` and `#<anchor>` (same page), `/rp wiki <page> [heading]` and `/rpessentials wiki show <players> [page] [heading]` (headings suggested). `#` lines after the title are big headings; `####` is new.
* **In-game wiki editor:** with the new node `rpessentials.wiki.edit` (OP 2), **Edit** and **New** buttons at the bottom of the wiki. The text of the file on the left (header included) with buttons that write the format at the cursor (colors, bold, headings, lists, links, the item in hand, images, variables, the whole header), the page as players see it on the right, made again while typing. Saved for every language or for one, in the same file it was read from (even a name with accents or spaces), shown to the players at once; **Delete** removes the file of a language. A save is refused when someone else saved the page since it was opened: the editor stays open with the text and **Overwrite** writes it anyway. A page of the mod is written for the language of the editor by default, so its other translations stay.
* **`/rpessentials wiki show <players> [page]`:** opens a page for some players (the rules, for example).
* **Variables:** `online` (visible players online) and the schedule: `server_open`, `schedule` (short status), `next_opening`, `next_closing` ("18:00" today, else "Monday 18:00"), `until_opening`, `until_closing` ("2h 15min"), `death_hour`, `hrp` (allowed, tolerated or no). They work in the wiki and everywhere `%rpessentials:<name>%` is read.
* **Wiki API (`RpWiki`):** read a page or one of its sections (any heading level, by its text or its anchor) as text or as lines ready for an item, a book or the chat (`getLines`, with the language and the variables of the player), give pages while the server runs (`setPage`, `setText`) or write them in the folder (`save`, `delete`), open the wiki for a player. `RpEssentialsAPI.registerWikiPage` also takes a section, an icon and `hidden`.
* **Chat layout API (`RpText`):** the messages of another mod can look like those of RpEssentials: title with its line, sections, `label: value`, rows, ON / OFF in the reader's language, and pages (`pageCount`, `page`, clickable `[<<] Page 2/5 [>>]` arrows). `RpText.message()` builds a whole message and sends it with colors to a player, as plain text to the console; `build` gives the lines for a book or a screen.
* **`<#RRGGBB>` colors** everywhere the mod reads colors (nicknames, professions, messages...), like `&#RRGGBB`.
* **Exclude until the next session:** new manage action `session_ban` (`/rpessentials manage <player> session_ban [reason]`, **Ban (session)** in the Manage tab of the profile, node `rpessentials.manage.sessionban`). The player is kicked and refused at login until the server opens again (with opening hours or a forced state: a restart changes nothing, but a closing while the server was off counts) or until the next restart (server always open). `pardon` ends it at once. Shown in `/rpessentials inspect` (who and why) and in the profile (badge **[EX]** in the list, a line in the stats). API: `RpEssentialsAPI.sessionBan`, `isSessionBanned`, `liftSessionBan`.
* **Display mode** (`configManagerView`, `SIMPLE` or `ADVANCED`, also chosen by the presets): in `SIMPLE`, the Config Manager hides the advanced options (formats, sounds, cooldowns, limits, character sheet fields, every message...) while they have their default value. An advanced option shown has a purple row and a star; one changed in a file is shown anyway. A button at the bottom of each file shows them until the screen is closed, and the search always finds every option. Only what is shown changes: nobody loses access to an option.

### Fixed

* **Config Manager:** an option of another file (an add-on) at the same path, such as `Display.displayMode`, gave its allowed words to the option of RpEssentials, and a right value was refused. The word rules now belong to their own option.
* **Config Manager:** the ↺ button of the roles stayed lit after a reset (the default `player;player` is written back as `player;player;`).
* **Config Manager:** texts on several lines (warn messages, lists of notes...) were seen as changed on Windows servers (line ends of the file), so their ↺ button was lit without reason.

## [6.2.0]

### Breaking Changes

* **Network:** new `PlayerNotesPacket`. Server and clients must run the same version.
* **Options only for staff with `rpessentials.config.sensitive`:** `afkCommands`, `spawnCommands` and `zoneActions` join `autoUnwhitelistExtraCommands`, since their commands run with OP level 4.
* **Config Manager and `/rpessentials config set` follow the nodes of the commands:** the options that do the same thing as a command now need its node, and are hidden without it: `whitelist`, `blacklist`, `alwaysVisibleList` (`config.blurtab`), `forceState` (`schedule.force`), `scheduleWhitelist` (`schedule.whitelist`), `platforms` (`staff.setplatform`), Death RP `globalEnabled` (`deathrp.manage`), `enableProximitySpy` (`staff.proximityspy`), the whole professions file (`professions.edit`). Most are OP 2 by default, so a staff member without OP no longer sees them.
* **`/tag` on the tag of a role:** refused without `rpessentials.roles.set` (see Security). Command blocks and quests that give such a role must use `/rpessentials setrole` from the console or a function run by the server, or set `protectRoleTags` to `false`.
* **`rpessentials.*` no longer gives `rpessentials.tab.alwaysvisible`:** a role (or LuckPerms group) that must always be shown clearly needs this node on its own. The config files are not changed: a role where the node was granted or refused on its own keeps that choice.

### Added

* **World border switch:** `enableWorldBorder` (core config) turns the whole distance limit off (warning, pre-warning, teleport). `enableNamedZones` does the same for the named zones (messages and actions), which no longer depend on the world border. They replace `enableWorldBorderWarning`, which turned both off.
* **Forge 1.20.1:** the mod is now also available for Minecraft 1.20.1 on Forge 47.1 and newer, and on NeoForge 1.20.1 (47.1.x), with the same features as the NeoForge 1.21.1 version. API difference: on Forge, `DiceRollEvent.getResult()` / `setResult()` are named `getRollResult()` / `setRollResult()`.
* **Discord, channel chosen by its ID:** `discordBotToken` and `discordChannelId` (core config) send the staff events with a Discord bot in the channel or thread of your choice. Discord ties a webhook to its own channel, so a bot is needed for this. When one of the two is empty, the webhook is used as before. `/rpessentials discord test` explains what is wrong (token, channel ID, missing permissions).
* **Report actions in the history:** handling, closing, reopening, deleting a report and teleporting to its place are written in the history of the reported player (who reported, why) and in the one of the staff member (which player, who reported, why). New history type `REPORT_STAFF` for the staff side (usable in `historyRetention`).
* **First staff member:** on a new server, as long as nobody is staff, players are told what to type in the server console to get the admin role (it is written in the console at startup too). An OP who can give roles but has no role gets the command to click, at login or as soon as they are made OP (once per player).
* **Schedule, refused before entering:** while the server is closed, a player who may not come is refused like by the whitelist, instead of entering the world and being kicked. Nothing about their roles is copied: the tags are read in their save file, and roles given or cleared while they are away, LuckPerms groups, OP level and the schedule whitelist are looked at live. When something cannot be known at this point (another permission mod...), the check made in the world decides, as before.
* **`/rpessentials setrole` on a player who is not connected** (also in the Player Profile): given at their next login, and already counted by the schedule, so it lets them in while the server is closed.
* **`/schedule forceopen [duration] [reason]` and `/schedule forceclose [duration] [reason]`**, for example `/schedule forceclose 2h maintenance`: the forced state ends by itself. The reason and the time left are shown to refused players, in `/schedule`, to the staff when they log in (also for a forced opening) and on Discord. API: same options in `forceOpenServer` and `forceCloseServer`.
* **Several openings per day:** `extraSlots` of each day, and `date=14:00-18:00,20:00-23:00` in `scheduleExceptions`. `24:00` can be used as an end.
* **Multiplayer list:** tells if the server is open or closed and until when, without changing the MOTD: above the player names when hovering the player count (everyone), and with a badge next to the server name, in the language and time zone of the player (players with the mod). `showInServerList` (schedule config) turns it off for everyone; each player can hide the badge alone with `showServerBadge` in `rpessentials-client.toml`.
* **Closed message:** `{in}` is the time left before the opening (added to the default message), and `msgServerClosedNoOpening` is shown when no opening is planned.
* **OP 4 can always use `/rpessentials setrole`**, even with a role or a LuckPerms group that refuses it. Other OP levels are unchanged (OP 3 by default).
* **Backup:** `/rpessentials config backup` says when the backup is done, with its size and its full path (click to copy), or why it failed.

### Changed

* **Schedule announcements:** the opening message goes to everyone online. While the state is forced, the warnings say what was supposed to happen ("supposed to close in 30 min, but it is forcibly open"). After a restart, Discord gets "Server restarted, still open / closed to players" instead of a new opening or closing.
* **Schedule and blur lists by UUID:** `scheduleWhitelist`, `whitelist`, `blacklist` and `alwaysVisibleList` keep the UUID of the players (`UUID (Name)`). Names already written are converted when these players join.
* **Core config:** the section `World Border Warning` is now `World Border` (it also holds the named zones). Its values and comments are moved at startup.
* **Config migration:** `enableWorldBorderWarning` is converted at startup, with the same result: `false` keeps both the world border and the named zones off. The old name still works in `/rpessentials config set`. The migration now also covers the `serverconfig` folder of the worlds (where Forge 1.20.1 keeps the server configs).
* **Access updated at once:** the commands, GUIs, name blur and profession restrictions of a player follow a change of role, OP level or LuckPerms immediately, however it was made (`/tag`, functions, other mods, `/op`, groups, temporary permissions...), instead of up to 30 seconds later. A staff screen still open is closed when its permission is lost.
* **Multiplayer list:** with `messageSource = MOD`, the lines above the player names follow the language of the game, like the badge (players with the mod; the others get `serverLanguage`).
* **`/op` on yourself:** lowering your own OP level must be confirmed (click, or type the command again within 30 seconds).
* **Staff broadcast:** `/rpessentials staff broadcast` messages are now also received by players with `rpessentials.staff.broadcast` who are not staff (they could write but not read them).
* **Update note:** staff members are told what `rpessentials.*` means for the name blur (it includes `rpessentials.see.all`).
* **`/rpessentials config set`:** the message options are only suggested after `config set messages`. Without a file name, an option now wins over a message with the same name.
* **Discord secrets:** the webhook URL and the bot token are hidden (`********`) in the messages sent to the staff and in the log when they are changed.
* **Refresh of the Player Profile and of the Profession / Role editor:** the tab, the selected entry and the scroll position are kept.

### Fixed

* **LuckPerms sync:** a role changed twice within 5 seconds kept the first change, or got it back.
* **LuckPerms groups without `luckPermsSync`:** a group change only gave or took the role after up to 30 seconds.
* **Welcome message (since 6.1.0):** it was never shown on a new server, which was always seen as a server where the mod already ran.
* **Name blur with the admin role (since 6.1.0):** `rpessentials.*`, the default of the admin role, also made its players always visible, so nobody saw them blurred and `debugSelfBlur` did nothing for them. They are blurred for other players again, as in 6.0.0. They still see everyone clearly (`rpessentials.see.all`).
* **Player Profile notes:** a note added or edited shows at once with its number, date and buttons, instead of waiting for a refresh. The note field keeps the focus, to write several notes in a row.
* **Gradients:** nicknames and profession names with a gradient were shown with their `<grad:...>` tags in `/whois`, the Player Profile feedback, the history and most chat messages of the mod.
* **Config Manager:** saving or refreshing no longer goes back to the top of the list.
* **Backups:** data changed in the last second was missing from the zip (a backup could even be empty).

### Security

* **Config files readable by every player:** Minecraft mod loaders send the server config files in full to each client that joins, so a player could read the Discord webhook URL, the roles, the commands, the staff platforms... The clients now only get the few options they need (dice, license tooltip), and default values for everything else; a new option is private unless it is marked. **If you use a Discord webhook, create a new one and delete the old one:** anyone who joined before may have it.
* **Config Manager:** a staff member with `rpessentials.config.gui` (every staff member by default) could write a command run with OP level 4 in `spawnCommands`, `afkCommands` or `zoneActions`, and become OP. They could also change options whose command they are not allowed to use. The values of restricted options are no longer shown to the rest of the staff when they change.
* **Role tags:** `/tag` (OP 2, command blocks, signs, functions called by a player) could give the tag of a role, so its permissions. It is refused for roles that have permissions (`protectRoleTags`, on by default). Other tags, roles without permissions and the console are not concerned.
* **Signs, command blocks and `/execute as`:** a command run through a sign clicked by an admin, a command block or `/execute as <admin>` used the permissions of that admin (`setrole`, `manage op`, `config set`). The permissions of the one who really runs it are now used, and a sign or command block also needs the OP level of the command.
* **Player Profile:** it ignored the refused nodes `-rpessentials.license.give`, `license.temp`, `license.revoke` and `identity.nick`. Notes and report counts are only sent to staff with `moderation.note` / `moderation.reports`. What staff could do without a refused node is unchanged.
* **`manage op`:** an OP cannot lower the level of a higher OP anymore.
* **Profession and role editors:** a modified client could create a profession with the id of a role (or the opposite).
* **Packets:** a player who floods the server with packets of the mod has the extra ones ignored. Rolling dice by packet follows `rpessentials.player.roll`, the length of a roll is limited, and the texts sent by the editors have a maximum length.
* **`/rp report`:** an unknown name asked the Mojang servers on the server thread, so any player could freeze the server. Only players known by the server can be reported.
* **`/rp selfnick`:** refuses invisible characters, the Minecraft name of another player (with `nickUnique`), and gradients when colors are not allowed.
* **Player names in commands:** roles, licenses and the automatic unwhitelist no longer build commands with the player name (offline-mode servers accept names such as `@a`).

### Performance

* **Without LuckPerms**, each permission check failed a class lookup: about 25 times faster now. The tab blur also checks the `tab.alwaysvisible` node once per player instead of once per pair of players.
* **Config Manager and `/rpessentials config set`:** the options are read by reflection once instead of at each opening and each key typed, and a change only refreshes what depends on its file.
* **Login:** what is sent for the config files of the mod is prepared once and reused.
* **`lastconnection.json` and `history.json`** are no longer written or copied on the server thread (at each logout, every minute, and at each history line).

### Fixed (data)

* **`/rpessentials config reload`** could lose the changes of the last second.
* **Automatic unwhitelist:** when LuckPerms could not answer, players with the bypass could be removed.

### Fixed (schedule)

* A session past midnight opened the server again the next evening when that day was closed (Friday 22:00-02:00 and Saturday closed: open on Saturday from 22:00).
* `OPEN` and full days (00:00-23:59) closed the server and kicked everyone for one minute at 23:59.
* "Server closed" was sent again to Discord each midnight, and opening or closing again after each restart.
* The opening was announced while the server was forcibly closed, and closing warnings were sent while it was forcibly open.
* `/schedule forceopen` announced an English day and "now" as the opening time.
* Clearing the role of a prepared player who already came did not clear the role they had.

### Personal notes

Hey, it's me, it's Bobbity ask me anything. Hummm...
So as asked by a curseforge user, I (mostly claude, but I worked on it a bit too (I hate forge)) backported the mod to Forge 1.20.1.
I still haven't touched the GUIs textures (I was lazy), so nothing changed on that since 6.1.0 ^^'
Oh and, the readme is finally (after 8 month lol) updated to show Server AND client side mod! Took my time to ring that bell in my head...

## [6.1.0]

> **Textured look (work in progress):** only the 5 tabs of the Player Profile (Stats, Notes, Manage, History, Reports) have their final textures so far; the character sheet, profile tab and the other screens keep the generic textures and will be drawn in later versions. The tabs already drawn may still change. The legacy look is unchanged.

### Breaking Changes

* **Vanish option renamed:** `hideNametags` of the vanish `Hidden Aspects` (moderation config) is now `hideVanishedNametag`, so `/rpessentials config set hideNametags <value>` reaches the global option of the core config without typing `core`. A value changed in an old file goes back to its default (`true`).
* **Permission nodes:** every RpEssentials command and feature now has its own node (`rpessentials.moderation.warn`, `rpessentials.manage.kick`, `rpessentials.bypass.schedule`...), registered in the NeoForge permission API. Role permissions are now nodes, with wildcards (`rpessentials.moderation.*`) and refusals (`-rpessentials.manage.ban`); the old names (`isStaff`, `seeAll`...) are converted in `rpessentials-core.toml` and in the LuckPerms groups at startup. Without any node set, each node keeps the old behavior (staff, OP level, or every player): the full list with defaults is in the comment of the `roles` option. Nodes only cover RpEssentials commands: the vanilla `/kick`, `/ban`, `/op`... keep their vanilla OP checks.
* **Giving a role from the Player Profile** now needs `rpessentials.roles.set` (OP 3 by default, like `/rpessentials setrole`) instead of the opLevelBypass level. Editing roles needs `rpessentials.roles.manage` (opLevelBypass level by default).
* **Network:** new `SyncPermissionsPacket` and `SyncFeaturesPacket`. Server and clients must run the same version.
* **Immersive Messages on NeoForge 21.1.262+: install Forgified Fabric API 0.116.15 or newer.** TxniLib (needed by Immersive Messages) ships Forgified Fabric API 0.115.6, which disconnects every player joining a world from NeoForge 21.1.262 on (`fabric:accepted_attachments_v1` could not be encoded). On those NeoForge versions the NeoForge loading screen now shows a warning saying what to install (the game can still go on); on older ones nothing is asked. Immersive Messages stays optional, and nothing is shipped inside the mod jar anymore (the jar went from 7 MB back to 1.5 MB).

### Added

* **Profession system can be turned off:** new `enableProfessionSystem` option (professions config). When off, nothing is restricted, the `/rpessentials license` commands and `/myprofession` disappear, `/give` and `/item` refuse the license item with a dedicated message, the license item no longer opens and the text of the card and of its tooltip is scrambled, the Professions and Global tabs of the editor are locked (the editor opens on Roles), the Player Profile and `/rpessentials inspect` / `stats` hide licenses, and the Config GUI only shows the switch in the greyed-out Professions file. Professions, licenses and restrictions are kept. Applied at once, without restart; the Config GUI (Apply clicked twice) and `/rpessentials config set enableProfessionSystem` (typed twice within 30 s) ask for a confirmation. Thanks to **HeinzMelloiTheIII** for suggesting it on CurseForge!
* **Welcome and update notice:** on the first launch of the mod on a server, every player gets a welcome message at login (until a staff member with `config.gui` has logged in); after an update, staff members get a short list of what changed. Shown once per player, translated by the client language. The last version the server ran with is saved in the mod state (`data/rpessentials_modstate.dat`).
* **One texture per element:** in the textured look, every button, tab, panel, list and text field of the RpEssentials screens has its own texture (`player_profile/button_apply.png`, `panel_players.png`, `list_row_players.png`, `text_field_note.png`...), falling back to the generic one when the file is missing. Textures are sorted by category: what every tab shares (player list, tab buttons, Close...) in `player_profile/`, what only exists in one tab in `player_profile/<tab>/` (`player_profile/profile/button_apply.png`). F8 exports exactly the files the game uses, in the right folder. The legacy look is unchanged.
* **Fixed canvas (every RpEssentials screen):** in the textured look, the screens are laid out on a fixed 480x270 canvas (16:9), enlarged by a whole number of pixels (x4 in 1080p, x8 in 4K) and centered, so textures are drawn pixel for pixel without nine-slice, whatever the window size. Small windows fill the screen with a non-whole enlargement. The legacy look still uses the whole window.
* **GUI template export (texture makers only, not in the published mod):** start the game with `-Drpessentials.guiExport=true`, then press F8 (key "Export the texture templates of the open GUI") in an RpEssentials screen to write a PNG of every element at its exact size, prefilled with the current texture and with its `.mcmeta`, into `rpessentials/gui_templates/`, plus a screenshot with every element outlined.
* **Icons:** the Player Profile filter button shows a Steve head for each filter (online, offline, prepared, all, reported), and every refresh button uses a refresh icon instead of the `↻` character, in both looks.
* **Color picker:** the "My colors" screen has a shade square and a hue bar with a live preview, and can save gradients between two colors. Gradients appear in every palette (nickname, profession name, character sheet).
* **Roles editor:** the Roles tab lists every node by group, with a Default / Granted / Refused button, the default of each node and what the role really gives (wildcards and staff included), a search field and per group "grant all" / "back to default" buttons. Entries written by hand that the list does not show are kept.
* **Manage actions:** one node per action (`rpessentials.manage.<action>`). The Manage tab greys out and `/rpessentials manage` stops suggesting the actions a staff member is not allowed to do.
* **License in third person (work in progress):** other players (and yourself in F5) now see the real license card instead of the item icon, held like in first person: with both arms forward in front of the chest when the other hand is empty, in the raised hand otherwise. The card faces its holder (the others see its back) and has a thickness, in first person too. Position, size and look may still change.
* **API:** `RpEssentialsAPI.isServerOpen()`, `getForceState()`, `getScheduleStatus()`, `forceOpenServer()`, `forceCloseServer()` and `resetServerForceState()`, and the `ServerScheduleEvent` events: `ForceStateChanging` (cancellable), `Opened` and `Closed`, for scheduled and forced openings and closings.

### Changed

* **Panel frame:** in every RpEssentials screen, the content of the panels (titles, lists and their scroll bars, bottom buttons and fields) now stays 7 px inside the panel edges, so it never covers the frame of a texture.
* **Player Profile:** the "+" button that prepares a profile is greyed out while no name is typed.
* **Player Profile, Manage tab:** the action buttons use one fixed-size texture per row width (`button_manage_action_1` to `_4`) instead of a stretched one.
* **Screen background:** the textured look now uses the vanilla darkening behind the RpEssentials screens instead of a `background.png` texture.
* **Text shadow:** in the textured look, every text of the RpEssentials screens now has a shadow, so it stays readable on textures. The legacy look is unchanged.
* **NeoForge versions:** the mod now accepts NeoForge 21.1.219 and newer (max 21.1.266).
* **License in hand:** the card is now drawn like a vanilla map. It goes down and up when it is taken or put away, follows the arm swing, and is held in one hand when the other hand holds something. The `ItemInHandRenderer` mixin is gone.
* **Gradients:** a `<grad:#RRGGBB:#RRGGBB>` tag without `</grad>` now colors the text up to its end.
* **Profession names** can be up to 96 characters, to fit a gradient picked in the palette.

### Fixed

* **Nickname history:** a nickname set or removed by a staff member (command, Player Profile, Manage) now records that staff member as the author, instead of no author.
* **Player Profile notes:** the note header ("edited by ...") wraps instead of going out of the note.
* **Player Profile:** "No player matches this filter" no longer goes out of the player list, it wraps.
* **Config Manager stuck on "Loading…":** the server dropped any file request sent less than a second after the previous one (clicking files quickly, or the search fetching every file), so the page never loaded. The server now allows bursts, the client asks again until the file arrives (and shows a Refresh button if the server never answers), and files already fetched by the search open at once.
* **Whitelist in the player profile:** when the server whitelist is off, the profile showed every player as whitelisted. It now says the whitelist is disabled, and whether the player is in the list.
* **Auto-unwhitelist** no longer treats every player as whitelisted when the server whitelist is off.
* **Offline players missing after a restart:** `lastconnection.json` (offline players of the Player Profile, playtime, last connections) was only written by `/rpessentials reload`, so every login since the last reload was lost when the server stopped. It is now written at each logout, every minute and when the server stops.
* **Color picker:** the name hint no longer goes out of its field, and the preview text is translated.

### Personnal notes

Hiiii, so first things first as promised the profession system can now be disabled! Type `/rpessentials config set enableProfessionSystem` twice (one to start the process, and a second time to confirm).
Also, I've started to draw the GUI, those are not permanent texture and may change in the future!
And most important one, if you want to update your NeoForge version to higher than 21.1.262 you HAVE to install Forgified Fabric API 0.116.15.+2.3.6+1.21.1 or the mod will crash...
That's pretty much it! Have a great day (it's almost midnight for me but yeaaah, I'm a night owl)

## [6.0.0]

### Breaking Changes

* **Roles and permissions merged:** the `Roles` section of `rpessentials-core.toml` moved into `Permissions System`, and `staffTags` / `luckPermsStaffGroups` are gone: being staff now only comes from a role with `isStaff` (or `opLevelBypass`). Old files are updated automatically at startup (see Migration Notes).
* **World border shape:** the new `worldBorderShape` option defaults to `SQUARE`. Existing servers switch from a circular limit to a square one, where `worldBorderDistance` is half of the side. Set it to `CIRCLE` to keep the previous behavior.
* **Network:** `ConfigGuiFilesPacket`, `SyncTooltipPacket`, `ManagePlayerPacket` (new tempban action), the nametag packets and the history packets changed or were added. Server and clients must run the same version.

### Added

* **Item tags and wildcards:** `#namespace:tag` and `*` are accepted in every restriction list, with suggestions in the GUI and rotating item icons.
* **Restriction scopes:** `item|dim=<dimension>` and `item|zone=<zone>` on blocked lists.
* **Tooltips in multiplayer:** restrictions show `✔` (allowed), `✘` (blocked), `✔ (exempt)` for exempted staff, and `~` when a scoped restriction does not apply at your position.
* **Hex colors and gradients:** `&#RRGGBB` and `<grad:#RRGGBB:#RRGGBB>text</grad>` in chat, nicknames, messages, lore and licenses.
* **Blur options:** `blurStyle` (`OBFUSCATED`, `DASHES`, `HASHES`, `STARS`), `blurCodes`, and `nametagBlurMode` (`OFF`, `BLUR`, `HIDE`).
* **Vanish:** advancement messages are marked `[hidden]` for players who can see the vanished player, and optional fake join and leave messages (`fakeJoinLeaveMessages`, `fakeMessageMark`).
* **Named zones:** `circle`, `square`, `rect` and `ellipse` shapes, `zoneActions` commands on enter and exit, and `/rpessentials zone show|hide|list` with particles.
* **Death RP:** character archive in the history, optional reset of nickname, role and professions, and `/rpessentials deathrp revive`.
* **Private message spy:** opt-in with a login notice.
* **Chat:** `playerChatCodes` restricts which formatting codes non-staff players can use.
* **Nicknames:** `nicknamesUnique`, `nicknameBlacklist`, and `hideRealNames` for `/list` and command suggestions.
* **Validation and backups:** `/rpessentials config validate` (also run at startup), `/rpessentials config backup` with rotating zip backups.
* **Time zone:** the `timezone` option applies to every date in the mod.
* **`/rp afk`:** cooldown and refusal after a fight, and the AFK platform is placed again when the coordinates change.
* **Public API:** `LicenseGrantedEvent`, `LicenseRevokedEvent`, `ProfessionCheckEvent`, `DeathRpEvent` and `RpEssentialsAPI`.
* **Config Manager:** groups per mod, per-file themes, and an extended registration API.
* **Messages:** `messageSource` (`CONFIG` -> use message from the config or `MOD` -> use message pre-translated by the mod), `serverLanguage`, translation files in `data/rpessentials/messages/`, and `/rpessentials config exportlang`.
* **Empty restriction lists** now display a description of what they do.
* **Container editor:** suggestions are limited to blocks that open a menu.
* **Staff messages:** almost every staff and command message (`manage`, `zone`, `vanish`, `blurtab`, `staff`, licenses, warn, mute, note, deathrp, absence, inspect, schedule, nicknames, `config`, `stats`, help, and the server replies of the GUI) is declared in `rpessentials-messages.toml` and translated in `data/rpessentials/messages/` in `MOD` mode. In `MOD` mode a missing translation falls back to `serverLanguage`, then `en_us`, then the toml value.
* **Licenses:** `licenseIdDisplay` option in `rpessentials-professions.toml` (`NAME_ONLY`, `NAME_AND_ID`, `ID_ONLY`) for the profession shown on the license card.
* **Vanish:** `{level}` placeholder in the tab `marker` (for example `&7[V{level}] `).
* **Commands without prefix:** `unprefixedStaffCommands` and `unprefixedRpCommands` in `rpessentials-core.toml` (off by default) let you type every `/rpessentials` and `/rp` subcommand directly (`/warn`, `/nick`, `/license`, `/afk`, `/spawn`...). The prefixed commands keep working. A name already used by Minecraft or another mod (`/help`...) is skipped and listed in the log and in `/rpessentials config validate`. Takes effect on config reload. New `/manage` shortcut.
* **`/rp spawn`:** teleports to the world spawn or to configured coordinates, with cooldown and fight lock (`Spawn` section of `rpessentials-rp.toml`, off by default).
* **Bonus commands:** `afkCommands` and `spawnCommands` run as the player after `/rp afk` and `/rp spawn` (`@s`, `~ ~ ~` and `{player}` supported).
* **Translations everywhere:** no more hardcoded text. Every message is sent in the language of the player who receives it in `MOD` mode, including broadcasts (announcements, `/rp commerce`, `/rp action`, dice, staff broadcast, spy messages), durations ("2h 30min remaining", "Permanent"), playtimes, day names, `/colors`, `/schedule` status, `config validate`, login notices and the license item. GUI screens, restriction tooltips and the license card use the game language (`assets/rpessentials/lang`).
* **Stats tab:** the Player Profile Stats tab also shows the first join, last login and logout (with "x days ago"), all warns received and mutes received, the current absence, temporary licenses with their end date, RP death state and number of RP deaths, whitelist, OP level, role and LuckPerms group, and vanish level, the number of logins (total, last 7 and 30 days), the playtime of the last 7 and 30 days, and the latest RP nicknames. These lines are built on the server in the staff member's language, and the tab scrolls.
* **Player history:** one timeline per player in `history.json` (warns, warn removals, mutes, unmutes, notes, manage actions, licenses given/revoked/expired, RP deaths, nickname changes). `/rpessentials history <player> [page]` (works for offline players), `/rpessentials history purge`, and a new History tab in the Player Profile GUI. `Player History` section of `rpessentials-moderation.toml`: `historyEnabled`, `historyRetention` (days per type, `-1` = forever, default `*=365`, `NOTE=-1`, `DEATH_RP=-1`) and `historyMaxPerPlayer`. Old lines are removed at startup and every hour. Vanish is respected: an action done by a vanished staff member, and a vanish / unvanish action, are only shown (command, GUI, stats) to staff whose OP level can see that vanish level.
* **Drawn interface:** the RpEssentials screens can use drawn textures (`assets/rpessentials/textures/gui/sprites/`: background, panel, buttons, list lines, tabs, text fields, note lines, section titles, separators, with nine-slice scaling). You can switch between the drawn and the classic interface with the button at the top right of every screen, or with `guiStyle` in the new client file `rpessentials-client.toml` (classic `LEGACY` by default). A missing texture keeps the classic look, and resource packs can replace the textures (main intent, I did not draw anything yet, but the files are there if needed).
* **Dice:** `/roll` accepts expressions (`d20`, `2d6+3`, `d100-10`, `<dice>+2`), advantage and disadvantage (`adv d20`, `dis d20`) and secret rolls (`/roll secret d20`, shown only to the roller and the staff). The details are shown next to the total (`4 + 6 + 3`). New `Dice Rolls` section in `rpessentials-rp.toml`: `allowExpressions`, `allowSecretRolls`, `maxDiceCount`, `maxDiceSides`.
* **Dice API:** `DiceRollEvent.Pre` (cancellable, result can be replaced) and `DiceRollEvent.Post` (result and audience), with `getRoll()` (each value, modifier, advantage, secret, expression), plus `RpEssentialsAPI.getDiceTypes`, `getDice`, `rollDice`, `rollDiceSilently`, `rollDiceDetailed` and `parseDice`.
* **Temp ban:** `manage <player> tempban <duration> [reason]` (`3d`, `12h`, `30m`, `1d12h`, `2w`), with confirmation, quick action after an unwhitelist, and a Temp ban button in the profile GUI (in days). The player sees the end date on the login screen and the ban is lifted automatically.
* **Teleport delay:** `spawnWarmupSeconds` and `afkWarmupSeconds` (`Teleport Warmup` section of `rpessentials-rp.toml`, 0 by default) make the player wait without moving, with a countdown in the action bar. `cancelOnMove` and `cancelOnDamage` cancel it. The cooldown only starts once the teleport happened.
* **Teleport API:** `RpTeleportEvent` (`Warmup` cancellable with a changeable delay, `Tick` every tick for animations, `Cancelled`, `Pre` cancellable, `Post`), plus `RpEssentialsAPI.teleport(...)` so other mods can use the same delayed teleport.
* **Schedule exceptions:** `scheduleExceptions` in `rpessentials-schedule.toml` (`2026-12-25=CLOSED`, `2026-12-31=20:00-03:00`) replace the weekly schedule on given dates, overnight sessions included. Upcoming ones are listed in `/schedule`.
* **Variables API:** `%rpessentials:<name>%` variables (`nick`, `name`, `display`, `role`, `role_group`, `vanished`, `vanish_level`, `professions`, `professions_ids`, `profession_count`, `warns`, `muted`, `playtime`) through `RpEssentialsAPI.resolvePlaceholders`, `getPlaceholder` and `registerPlaceholder`, plus `getDisplayName`, `getRole`, `getVanishLevel` and `getProfessionNames`.
* **`config validate`:** also reports dimensions that do not exist (AFK, spawn, platforms), unknown sounds, and licenses held for professions that were removed. Results are in the viewer's language.
* **Reports:** players report another player with `/rp report <player> <reason>` (also `/report` when `unprefixedRpCommands` is on); the place where they stood is saved. Online staff get a clickable notice, and staff joining are told how many reports are waiting. Staff handle them with `/rpessentials reports list|info|claim|close [note]|reopen|delete|tp`, or in the new Reports tab of the Player Profile GUI (handle, close with an optional note, reopen, teleport, delete). The reporter is told when their report is closed. The player list shows `[nR]` next to reported players and has a new "Reported" filter. Reports appear in the player history (`REPORT` type). `Reports` section of `rpessentials-moderation.toml`: `enableReports`, `reportCooldownSeconds`, `reportMaxOpenPerPlayer`, `reportReasonMaxLength`, `reportNotifyStaffOnJoin`, `reportClosedRetentionDays`. Stored in `reports.json`.
* **Color palettes:** the nickname, profession and character sheet palettes are small color squares; the tooltip shows the color name in its own color with its code. A "+" square opens "My colors" to add your own colors with a name and a hex code (live preview) and remove them; they are saved in `customColors` of `rpessentials-client.toml` and shown in every palette. A hex color already used by a nickname or a profession appears in the palette even when it is not in your colors, so saving keeps it. Professions accept a hex color.
* **Character sheets:** a "Character sheet" button in the Profile tab of the player profile GUI opens the sheet of the selected player (prepared profiles included, so a sheet can be ready before the first login). Players never see it. Fields: RP name, age, race, languages (free text), appearance, description and lore, each one can be turned off, plus custom fields (`customFields`, `id;Label;LINE` or `id;Label;TEXT`). Several-lines fields open a text editor with automatic line wrap, a color palette, bold / italic / underline / strikethrough buttons and a live preview; `&` codes, hex colors, gradients and markdown (`**bold**`, `*italic*`, `__underline__`, `~~strike~~`) are all supported. A ⇄ button next to the RP name sets it as the player's nickname (same checks as `/nick`, greyed out when it already is). Changes go to the player history (`SHEET` type). `Character Sheet` section of `rpessentials-rp.toml`: `enableCharacterSheets`, `fieldName`, `fieldAge`, `fieldRace`, `fieldLanguages`, `fieldAppearance`, `fieldDescription`, `fieldLore`, `customFields`, `maxTextLength`. Stored in `character-sheets.json`. API: `RpEssentialsAPI.getCharacterSheet`, `setCharacterSheetField`, `registerCharacterSheetField` and `CharacterSheetChangedEvent`.
* **Restriction warnings in the profession editor:** a ⚠ button appears next to an entry that has no effect or blocks everyone. In a profession list (crafts, blocks, items, equipment), an allowed entry that is not blocked globally changes nothing, since everyone can already do it: the tooltip says so (and lists the matching items for `*` patterns and `#tags`), and clicking adds the entry to the global list and saves it. In the global lists, an entry that no profession allows is blocked for everyone except exempted staff: the tooltip lists what no profession allows, and clicking opens a list of professions to allow it for one of them (saved right away). Scoped entries (`|dim=`, `|zone=`) count as covering. Containers are not checked.
* **`/rpessentials config set` for every option:** `set <option> <value>` or `set <file> <option> <value>` (`core`, `chat`, `schedule`, `moderation`, `professions`, `messages`, `rp` and the files of other mods) now reaches any option of any file, with suggestions for option names and values (true / false, allowed words, current value). It goes through the same path as the Config Manager: validation, save, and refresh of what the file affects. An option whose name exists twice in a file is written with its sections (`DeathRP.globalToggle.enableMessage`), and the command lists the choices. List options are typed on one line, separated by `;`. The old names (`blur`, `proximity`, `deathRpDeathSound`...) keep working. Sensitive options still need the sensitive permission level.
* **Config Manager search:** a search field looks at option names, comments and values in every file; the file list shows the number of matches per file and the open file only shows the matching options.
* **Profession editor:** the entries of the active tab (crafts, blocks, items, equipment) are listed under the tabs like in the global restrictions, with icons, ⚠ warnings, pattern contents and removal (saved with the profession); the Manage button sits right above Save.
* **Pattern contents:** clicking a `*` pattern or `#tag` entry in the restriction editor lists everything it contains.
* **Discord webhook:** staff events are posted in a Discord channel. Paste the webhook URL (channel settings > Integrations > Webhooks) in `discordWebhookUrl` (`Discord Webhook` section of `rpessentials-core.toml`) and check it with `/rpessentials discord test`. One option per kind of event: `discordReports`, `discordWarns`, `discordMutes`, `discordManage` (kick, ban, tempban, pardon...), `discordDeathRp`, `discordSchedule` (opening and closing, scheduled or forced) on by default, `discordLicenses` and `discordNotes` off. Messages are sent in order on a background thread, Discord's rate limit is respected, nobody is pinged, actions of vanished staff and vanish actions are never sent, and the URL is never written to the log. It is a sensitive option: only staff who can edit sensitive options see it in the Config Manager. Texts in the `Discord` section of `rpessentials-messages.toml` (`serverLanguage` in `MOD` mode).

### Improved

* **Config Manager:** values not accepted (wrong word, not a number, out of range, not `true` / `false`) turn red while typing; Apply sends nothing while one is wrong (red rows, message in the chat). The ↺ reset button and Discard ask for a second click. Hovering the ℹ icon shows the option comment, like hovering its name.
* **Save with an empty required field** (profession ID or name, role ID) frames the field in red and says so in the chat, instead of doing nothing.
* **Player Profile:** the player list shows `Nickname (RealName)` with the nickname in its colors and the real name in grey; the selected player is in bold. The Stats tab shows the "Nicknames history" with `(current)` after the nickname the player has now. The Reports tab is no longer further from the others (tabs share the leftover pixels).
* **`/rp annonce`:** the title, subtitle and chat formats accept the staff member who announces (`{nick}`, `{real}`, `{nick_real}`, `{player}`); the default formats now show `{nick}` (remove it to hide the name).
* **Player activity:** `lastconnection.json` now records the first login (for players who joined before, the date of their save file is used at their next login), the number of logins, and logins and playtime per day for the last 35 days.
* **Grouped saves:** data files are written at most once per second with the latest data, instead of once per change (a full reset used to rewrite `licenses.json` about ten times). Pending saves are written at server stop.
* **Expired warns:** at login only the joining player's expired warns are purged; the global purge runs at startup and at server stop.
* **Dice:** the dice list is parsed once and again only when the config changes, instead of at every roll.
* **Player names:** Minecraft names are kept in memory, so saving licenses, nicknames and Death RP overrides no longer looks every player up.
* **Tab list blur:** rewritten with a per-pair state, a packet is only sent when a name actually changes.
* **Profession restrictions:** compiled once per reload and cached per player.
* **LuckPerms:** prefixes and suffixes are cached, with no exception when LuckPerms is absent.
* **Config refresh:** only what the edited file affects is reloaded.
* **Nametags:** one batched packet at login, duplicate mixin removed, own nametag registered but displayed only when vanilla allows it (freecam).
* **Persistence:** `lastconnection.json` is written periodically, on logout and on shutdown, and dates are stored in milliseconds.
* **Chat format:** `chatMessageFormat` is now a real fallback and the config comments were clarified.
* **Config Manager:** "Discard" and the apply button are disabled when there is nothing to apply.

### Fixed

* **GUI layout:** content now keeps the same inner margin on the right as on the left; tabs, rows of manage actions, the license buttons, the note field, the platform choices and the Config Manager footer adapt to the window width and to the number of buttons instead of overflowing (the Pardon button and the History tab went past the panel, the Config Manager footer went past the bottom and could overlap Close). Buttons are spaced 4 px apart. The left lists show as many rows as the window height allows; the profession editor puts the ID and name fields side by side when there is room, uses more color columns, and lays the role permissions out in columns so nothing goes under the bottom buttons; on short windows the nickname colors of the profile become small color squares (name in the tooltip); the Config Manager file list scrolls (wheel or arrows). The Config Manager rows stop before the scroll column, which now shows a scroll indicator, and the "No changes / Apply" text is the label of its button. The nickname and profession name palettes are the same in both screens, and the profession name shows the same colored preview as the nickname (hex and gradients included). Every list of the GUIs uses the Minecraft list widget: History, Stats, Notes and Manage tabs, player list, profession and role lists, Global restriction list, the restriction and container sub screens, the Config Manager file list, its entries (hover an option name to read its comment; ↺ turns yellow when the value differs from the default) and its list editor (smooth scrolling, mouse wheel, vanilla scroll bar; long lines wrapped and indented, every other history line slightly highlighted); the old ▲▼ arrows of these lists are gone. The left lists of the Player Profile and the Profession Editor fill the height, and their bottom field / New button are aligned with the save buttons; their rows are spread so the ▼ arrow sits right above that button.
* **Config comments:** every display mode option lists all its values (CHAT, ACTION_BAR, TITLE, IMMERSIVE, IMMERSIVE:<preset>), `forceState` names the real commands, `licenseIdDisplay` shows the right default, and `scheduleExceptions` explains every accepted value (new `OPEN` value: open all day).
* **Profile GUI:** the nickname set from the GUI now goes through the same checks as `/nick` (a nickname already used is refused, with a message to the staff).
* **Restricted items:** right clicking an item you cannot use no longer plays the item animation on your side.
* **Force closed notice:** the staff login warning pointed to commands that do not exist (`/calendar opennow`); it now shows `/schedule forceopen` and `/schedule resetforcestate`.
* **Schedule:** players were not kicked at closing time when the server had started (or passed midnight) before the opening time. The closing now always fires after an opening.
* **Schedule:** an overnight session (for example 22:00 to 02:00) was considered open between midnight and its closing time even on days where the previous day was closed.
* **Network:** a malformed config save packet from any client could make the server run out of memory.
* **Startup:** a misspelled AFK dimension (for example with capital letters) crashed the server at startup; `/rp afk` and staff platforms with a bad dimension or coordinate no longer throw an error.
* **Cooldowns:** disconnecting and reconnecting no longer resets a running cooldown (`/rp commerce`, `/rp incognito`, dice, selfnick, afk, spawn).
* **Temporary licenses:** the vanilla profession tag is now removed when a temporary license expires.
* **License revoke:** the command no longer sends a "Removed tag" message to every operator.
* **Saving:** licenses and prepared profiles are copied before being written on the save thread, which avoids rare save errors; `mutes.json` keeps the player names again.
* **GUI:** a prepared profile can no longer receive a license for a profession that does not exist.
* **Schedule summary** is logged only when it changes.
* **Silent commands** still log to the console when `logToStaff` is disabled.
* **Tab list blur:** `/blurtab whitelist|blacklist|alwaysvisible add|remove` now applies right away instead of after a config reload.
* **Restriction patterns:** in a `*` pattern every other character is matched as written, so ids containing `$`, `+`, `(`... no longer break the pattern.
* **Mute:** muted players could talk again when `enableChatFormat` was off; the mute is now checked first, whatever the chat options, and a muted message is dropped before other mods (Discord bridges...) relay it.
* **Nicknames:** the nickname is the player's display name through the official `PlayerEvent.NameFormat`, so it keeps the hover card and the click-to-/tell of a player name and the scoreboard team formatting, in death messages, advancements and every mod that shows player names.
* **Container restrictions:** only opening the container is refused; placing a block against a restricted chest works again.
* **Death RP history purge:** it ran only when the once-a-minute check fell exactly on 3:00 and could miss a day when the server lagged; it now runs once a day as soon as it is 3 AM or later.
* **Periodic tasks:** an error in one of them (tab blur, world border, schedule...) is logged and no longer stops the others or reaches the server tick.
* **Data safety:** staff notes, temporary licenses, the license audit log, the Death RP history and the auto-unwhitelist history started empty when their file could not be read, and the next save overwrote it, losing its content. Like the other data files, an unreadable file is now moved aside (`.corrupt-<time>`) and kept.
* **Options that accept only some words** (display modes such as `zoneMessageMode`, `hrpMessageMode`, the Death RP message modes and `scheduleDeathHoursNotifyMode`, plus `forceState`, `nametagBlurMode`, `blurStyle`, `worldBorderShape`, `playerChatCodes`, `messageSource`, `licenseIdDisplay` and the vanish tab list `mode`): a typo written in the file (`HIDDE`) is kept in the file instead of being replaced, the default value is used meanwhile, the line is red in the Config Manager (hover: expected values), staff are told in the chat when they join and after a config reload, and the server log and `/rpessentials config validate` list it. The Config Manager and `config set` refuse a wrong value (`zoneMessageMode` now accepts `TITLE` and `IMMERSIVE:<preset>`).
* **Hex colors (`§#RRGGBB`) shown as text:** a profession or nickname with a hex color showed `FF8800Forgeron` in buttons, screens and chat. The client now draws these colors everywhere; profession colors written with `&` in the file work too.
* **Config values:** `true` / `false` options refused anything else (a typo used to become `false`), and values are checked against the rules of each option (allowed words, list checks), in the Config Manager too.
* **`config set zoneMessageMode`** refused `TITLE` and `IMMERSIVE:<preset>`, which the option accepts.
* **Unsaved changes:** save buttons (profession, role, global restrictions and their lists, Config Manager, profile Apply, character sheet, text editor) are greyed out when there is nothing to save and bold when there is. Closing the profession editor, the Config Manager, the player profile, a character sheet or the text editor with unsaved changes asks for a second click ("Discard?"). The same goes for picking another profession, role or "New" in the profession editor, another file in the Config Manager, or another player in the profile while changes are not saved: the clicked entry turns into "Discard changes?" and a second click opens it. Before, the form was replaced without warning.
* **Side lists:** the selected profession, role and config file are in bold.
* **Scroll bars:** a small gap separates the rows from the scroll bar.
* **Text editor:** the character count was shown twice.
* **Manage and History tabs:** their list stops above a separator instead of running behind the Close button.
* **Notes tab:** the "New note" text no longer shows behind the note field (twice); the field and its buttons are aligned with Close and have the same height. Same layout for the closing note of reports.
* **Allowing a globally blocked entry:** the profession choice is a check list with a confirm button.
* **Config not loaded yet:** saving a config value (commands, schedule, profession editor) before the server config was loaded threw an error that the old checks did not catch.

### Technical

* **New classes:** `CommandToggles`, `ClientRestrictionHandler`, `NameCache`, `HistoryManager`, `RequestPlayerHistoryPacket`, `PlayerHistoryPacket`, `TeleportWarmupManager`, `RpTeleportEvent`, `RpPlaceholders`. `MessagesConfig.formatExpiry`, viewer-aware `formatDuration`, `PlaytimeManager.format`, `getDayName` and `getTimeUntilNextEvent`. Unused tooltip and restriction-line builders removed.
* **Classes:** `TabBlur`, `TimeHelper`, `ServerLang`, `BackupManager`, `ConfigValidator`, `RpZoneCommands`, `RpEssentialsAPI`, `ClientTooltipRestrictions`, `SyncTooltipPacket`, `SyncNametagBatchPacket`.
* **Removed mixins:** `MixinEntityRenderer` and `MixinPlayerListAdvancement` (merged into existing code).
* **Packages:** the classes of the root package moved to `core`, `util`, `lang`, `permission`, `gameplay`, `commands`, `network`, `client` and `items`. The `api` package did not move, but `RpEssentialsAPI` returns `DiceManager` types, now in `gameplay`.
* **Config access:** `Cfg.ready(spec...)` and `Cfg.get(value, fallback)` replace the `try/catch (IllegalStateException)` blocks around config reads.
* **Tab list blur:** names are parsed once per player and shared by every viewer; viewers who see everyone only check new players.
* **Official events instead of mixins:** `MixinServerPlayer` (nickname) -> `PlayerEvent.NameFormat`, `MixinServerGamePacketListenerImpl` (chat) -> `ServerChatEvent` (mute at HIGHEST, format and proximity at LOWEST, in `RpChatEvents`), `MixinServerPlayerGameMode` (containers) -> `RightClickBlock` with `setUseBlock(FALSE)`. Date formatters are created once per pattern instead of for each message.
* **Data files:** `JsonStore` (location in the world, UTF-8 read, moving aside unreadable files, grouped saves); `AutoUnwhitelistHistory` uses it, and `JsonStore.read` protects the reads that were not protected.
* **Build:** ModDevGradle 2.0.148 replaces NeoGradle 7.1.9 (same dependencies, same `runs/client`, `runs/server` and `runs/gameTestServer` folders, Parchment mappings in `parchment_minecraft_version` / `parchment_mappings_version`); the unused mixin annotation processor was removed. Reload the Gradle project in IntelliJ after updating.
* **Server tick:** the periodic tasks are declared in `TickScheduler` (one line each: period, offset, name); the schedule logic moved to `RpEssentialsScheduleManager.tick`.
* **Commands:** the ~60 hand-written `config set` subcommands were replaced by `ConfigSetCommand` (one generic command).
* **New classes:** `JsonStore`, `ConfigRules`, `RpChatEvents`, `TickScheduler`, `SaveUi`, `CustomColorsScreen`, `CharacterSheetManager`, `CharacterSheetScreen`, `SheetTextEditorScreen`, `RpText`, `CharacterSheetChangedEvent`, `RequestCharacterSheetPacket`, `CharacterSheetPacket`, `SaveCharacterSheetPacket`, `ConfigSetCommand`, `RestrictionCoverage`, `DiscordWebhook`, `RpDiscordCommands`, `ReportManager`, `ReportService`, `RpReportCommands`, `RequestPlayerReportsPacket`, `PlayerReportsPacket`, `ReportActionPacket`. `OpenPlayerProfileGuiPacket` carries the number of open reports per player.

### Migration Notes

* **Automatic config migration** (at startup, before the files are read, in `config/rpessentials` and `defaultconfigs/rpessentials`; each changed file is first copied to `<name>.bak-migration`, and every change is written in the server log with `[Migration]`):
  * `roles`, `luckPermsSync` and `luckPermsImportAllGroups` move from `Roles` to `Permissions System`.
  * Each name of `staffTags` (and of `luckPermsStaffGroups` when `useLuckPermsGroups` was true) gets `isStaff` through the role of the same name: added to the role when it exists, otherwise a role `name;name;isStaff` is created. The same players stay staff. With LuckPerms and `luckPermsSync`, a created role also creates its LuckPerms group.
  * Pre 4.2.0 files: `diceRollFormat` and `diceRollSpyFormat` move from the RP file to the messages file.
  * Per world overrides in `<world>/serverconfig/rpessentials` are not migrated: update them by hand if you use them.
* New options are added to the existing config files automatically. Review `worldBorderShape` before updating a server in production.
* `messageSource` defaults to `CONFIG`: existing message customizations keep working.
* Entries written as `item|dim=...` or `item|zone=...` are only enforced by the server.

### Personal notes

Heyyyyy, so, you know, I was like "this mod is good, but does not feel polished", so I decided that I would go through any details of it and correct anything that looked bad,
And here we are with a new versions that is fixing and adding a lot of needed utilities and things!
Anyway, this took me long enough time and I have to listen to *TAF (The Aura Farmer)* - Horror Skunx because I'm a gen Z boy... have a great day!

## [5.0.1] 

### Added

* **Config Manager**: external mods can now register their own config files with `ConfigInspector.register(id, displayName, color, class, spec, onApplied)`. Registered files show up in the file panel next to the built-in ones, with the same editing, range validation and list editor.
* **Config Manager:** each file can have its own accent color (RGB). It colors the file button and the accent line of the entries panel. Files registered without a color keep the default gold.
* **Config Manager:** an optional server-side callback runs after changes are applied, so a companion mod can reload its cached data.

### Changed

* `ConfigGuiFilesPacket` now carries a color for each file. Client and server must both run 5.0.1.

### Notes

* The 7 built-in config files are unchanged.
* RpImmersion 1.1.0 is the first mod using this API.

## [5.0.0] - RELEASE

### Added

* **"Manage" tab in the Player Profile GUI:** whitelist, unwhitelist, kick, ban, pardon, OP (with level choice), deop, clear inventory, clear ender chest, clear nickname, clear role, clear professions and absences. Every action asks for a confirmation, and kick and ban accept an optional reason.

* **Full reset:** a red button that resets inventory, ender chest, professions, role, nickname, absence, OP and whitelist in one action. It requires typing the player name to confirm. Warns, notes, bans and mutes are never touched.

* **`/rpessentials manage <player> <action> [value]`:** command version of the Manage tab, with a clickable confirmation. `reset_all` requires the player name as an extra confirmation.

* **Clickable management suggestions in chat:** when a player is unwhitelisted (command, GUI or auto-unwhitelist), deopped or banned, staff receive a list of clickable follow-up actions.

* **Player absences:** `/rpessentials absence add|remove|list`. The auto-unwhitelist countdown starts from the end of the absence, and the absence is cleared when the player reconnects.

* **`/op <targets> [level]`:** the vanilla `/op` now accepts an OP level from 1 to 4, and can raise or lower the level of an existing operator. Without a level, the vanilla behavior is kept.

* **Temporary licenses in the Player Profile GUI:** a days field and a "Temp" button, behaving like `/rpessentials license tempgive`.

* **Deletion confirmations:** deleting a staff note, an entry in the Config Manager list editor, or a restriction entry now needs a second click.

* **`/rpessentials vanish [player] [level]` (alias `/vanish`):** hides a player from everyone up to a chosen OP level. The level is capped to the OP level of the executor, and without a level the configured default level is used. The level can be written before or after the player: `/vanish 4`, `/vanish 4 <player>` and `/vanish <player> 4` all work. `/vanish list` shows the vanished players. The state is saved and survives restarts.

* **Vanish coverage:** a vanished player is removed from the world, the tab list, `/list`, the server list ping (count and sample), the Player Profile GUI, nametags, join, leave, death and advancement messages, and from every command: selectors (`@a`, `@p`, `@r`, `@e`, names and UUIDs) and name suggestions are filtered, so `/tp`, `/msg`, `/gamemode`, `/execute` and every other command taking a player no longer find them. Sounds and block break particles caused by the player are hidden for viewers who cannot see them. Staff who are allowed to see a vanished player are told when they join or leave silently.

* **Vanish configuration (new `Vanish` section in the moderation config):** `enableVanish`, `defaultLevel`, `persist`, `notifyStaffOnSilentJoinLeave`, `loginReminder`, `invulnerable`, and a `Tab List` sub section with `mode` (`REMOVE`, `OBFUSCATE`, `KEEP`), `markerEnabled` and `marker`. A `Hidden Aspects` sub section lets you enable or disable each aspect independently: `hideFromWorld`, `hideFromListCommand`, `hideFromSelectors`, `hideVanillaJoinLeave`, `hideCustomJoinLeave`, `hideDeathMessages`, `hideAdvancements`, `hideSounds`, `hideVibrations`, `silentContainers`, `hideNametags`, `hideFromProfileGui`, `hideFromServerList`, `mobsIgnore`, `blockItemPickup` and `ignorePhysicalTriggers`. Changes are applied live on config reload.

* **Vanish tab marker:** viewers who can see a vanished player, and the player themselves, get a configurable marker before the name in the tab list.

* **Vanish actions in the Manage tab:** "Vanish" with a level choice and "Unvanish". Levels above your own OP level are disabled. These actions never alert other staff members. Also available through `/rpessentials manage`.

* **Two way LuckPerms sync:** each role permission is mirrored as a `rpessentials.<permission>` node (for example `rpessentials.seeall`) on the LuckPerms group of the role. Roles created in the GUI appear in LuckPerms, and groups holding `rpessentials.*` nodes appear as roles with the matching boxes ticked. Nodes given directly to a player are applied too. Two new config options: `luckPermsSync` and `luckPermsImportAllGroups`.

* **Teleport actions in the Manage tab:** go to the player, bring the player to you, send the player to a platform or to the AFK zone. Also available through `/rpessentials manage`.

* **Queued actions for offline players:** clearing the inventory, the ender chest or the role of an offline player is queued and applied at the next login, before the prepared profile.

* **Item icons in restriction lists:** the item texture is displayed next to each entry, in the global restrictions screen and in the entries sub screen.

* **Full list tooltip on "(+X more)":** hovering a truncated chat report shows every entry.

### Improved

* **Global restrictions screen:** the list is now displayed in the center of the screen and can be scrolled with the mouse wheel. The "Manage entries" button sits right below the list.

* **Profession editor:** restrictions are only reachable through the "Manage entries" sub screen. The inline text box was removed.

* **Sub screens:** a Save button is now available inside the restriction sub screens.

* **Save logic:** added restriction entries are only saved when the Save button is pressed. Removing an entry from the global restrictions is still applied immediately and never saves pending additions.

* **Scroll arrows:** they only appear when a list overflows, and no longer overlap on empty lists.

* **Player Profile buttons:** "Add", "Revoke" and "Temp" are now disabled instead of showing greyed text.

* **Manage tab layout:** wider spacing between sections and buttons, with scrolling on small screens.

* **License text:** text that is too long is now scaled down to fit the card, in hand and in the license GUI.

* **Suggestion picker:** it now opens above the buttons, highlights the hovered line, underlines the matching part of the text, shows item icons, and can be scrolled with the mouse wheel without scrolling the list behind it. Enter adds what is typed, even without a suggestion.

* **Manage tab:** actions that cannot be used on yourself (kick, ban, deop, full reset, teleports to yourself) are now disabled, as are actions that need the player to be online.

* **OP level selection in the Manage tab:** levels higher than your own OP level are disabled, and you can no longer lower your own OP level. The server enforces the same rules.

* **Online status commands:** `/rpessentials lastconnection`, `/rpessentials inspect`, `/rpessentials stats` and `/r` no longer reveal vanished players to staff who are not allowed to see them.

### Fixed

* **License GUI close button invisible:** the screen never rendered its widgets.

* **License GUI footer bar:** the bottom bar no longer covers the texture on permanent licenses, its position no longer depends on the number of lines.

* **Staff "Server closed" message spam:** the notice is now sent once per closing instead of on every config save, role change or command.

* **LuckPerms sync preventing the server from starting:** the event subscription used a wrong plugin object. It now uses the mod container, and any sync error is logged instead of stopping the server.

* **Profession editor compile errors:** the screen was rebuilt in full to remove inconsistent leftovers from the previous layout.

* **Keyboard selection in the suggestion picker:** navigating with the arrows no longer resets the selection.

### Security

* **Server side checks on management actions:** staff status is always verified. BAN, PARDON, OP, DEOP, CLEAR ROLE and FULL RESET require the OP level defined by `opLevelBypass`. Staff cannot kick, ban, deop or reset themselves, grant a level above their own, or deop a higher level operator.

### Technical

* **New classes:** `AbsenceManager`, `ManageService`, `ManageSuggestions`, `RpManageCommands` and `ManagePlayerPacket`.

* **`SetPlayerProfilePacket`:** new `tempDays` field.

* **`RpEssentialsScheduleManager`:** new lock preventing duplicate closing notices.

* **New classes:** `VanishManager`, `VanishEvents`, `RpVanishCommands`, `VanishTrackable`, `PendingActionManager`, `LuckPermsSync`.

* **New mixins:** `MixinTrackedEntity`, `ChunkMapAccessor`, `MixinEntitySelector`, `MixinCommandSourceStack`, `MixinPlayerListSound`, `MixinPlayerListJoin`, `MixinPlayerListAdvancement`, `MixinListenerLeave`, `MixinPlayerAdvancements`, `MixinContainerOpenersCounter` and `MixinMinecraftServerStatus`. The less critical ones are not required: if their target changes, they are skipped with a log instead of preventing the game from starting.

* **Tab list filtering:** `MixinServerCommonPacketListenerImpl` now filters vanished players and applies the vanish marker even when the name blur is disabled.

* **`ManageService`:** new `VANISH` and `UNVANISH` actions appended at the end of the enum, so the packet order is unchanged.

### Migration Notes

* New network packets were added: the server and the clients must run the same version.

* A new data file `absences.json` is created in the `rpessentials` data folder. No manual action is needed.

* `OpenPlayerProfileGuiPacket` changed (platform list) and `ManageService.Action` gained two values: the server and the clients must run the same version.

* New data files are created in the `rpessentials` data folder: `vanish.json` and `pending-actions.json`. No manual action is needed.

* New config options: `luckPermsSync` and `luckPermsImportAllGroups` (Permissions System, treated as sensitive keys), and the whole `Vanish` section of the moderation config.

* Join and leave messages of vanished players are controlled by `hideVanillaJoinLeave` and `hideCustomJoinLeave`, independently of `enableCustomJoinLeave`.

* Mods other than RpEssentials are not aware of the vanish: map mods, Jade and similar can still reveal a vanished player.

### Personnal Notes

I'm really happy to finally release this version! I've spent a lot of time on it and added tons of useful features to the mod, including lots of little quality-of-life tweaks and plenty of other stuff! You're, of course, welcome to check out the beta changelogs to see the changes added since 4.2.0! And as always: have a great day!
(Oh, and check out the new track by TheManBeHisLa, it’s absolutely incredible, byyyeee.)

## [5.0.0] - Beta 4

### Breaking Changes

* **`/rpessentials license giverp` replaced by `tempgive`:** temporary licenses now use `/rpessentials license tempgive <player> <profession> <days>`. They behave like permanent licenses with an expiration date.

* **Role management and sensitive config keys restricted:** role management and sensitive config keys (`staffTags`, `opLevelBypass`, `roles`, `autoUnwhitelistExtraCommands`, LuckPerms groups) now require the OP level defined by `opLevelBypass` (OP 4 if disabled). Restricted entries are hidden or greyed out in the GUIs.

* **Reserved profession and role IDs:** profession IDs can no longer match a role ID or a staff tag, and role IDs can no longer match a profession ID.

* **Death hours no longer rewrite `globalEnabled`:** both systems now work independently.

### Added

* **`/rpessentials license tempgive`:** professions already owned are no longer suggested nor accepted.

* **Holder UUID and expiration date on license items:** licenses now store both directly on the item.

* **`notifyRefusedJoin` config option (Schedule System):** notifies staff when a player tries to join while the server is closed.

* **`diceCooldownSeconds` config option (RP Cooldowns):** adds a cooldown to `/roll` and the dice GUI.

* **Automatic kick of players who are no longer allowed:** online players are kicked when the schedule changed, their role changed or the server was force closed.

* **Live config reload:** hand edited config files are now applied live, without `/rpessentials config reload`.

* **Invalid schedule time warning:** staff are warned in chat when a schedule time is invalid.

* **Staff notes edit history:** notes keep the original author and list every later editor.

* **Armor restriction enforcement:** armor that a player is not allowed to wear is removed on equip, on license revoke or expiration, and on config change.

* **Reset nickname:** You now have to confirm the reset of the nickname.

* **New button:** a new button to refresh the GUIs is now her! (Be careful, refreshing a GUI will reset all the unsaved changes)

### Improved

* **`/rpessentials license reissue`:** now keeps the expiration date of temporary licenses.

* **`/schedule` layout:** new layout with header, sections and special hours.

* **`/rpessentials deathrp status`:** now shows the death hours status and the effective Death RP state.

* **Staff commands:** they now work from the console and for staff defined by tag or group without OP.

* **Auto unwhitelist:** it runs only during the midnight hour and no longer blocks the server thread on LuckPerms.

* **Config Manager refresh:** applied changes now refresh schedule, tab list, roles, presets and nametag settings.

* **Default `staffTags`:** `builder` was removed from the defaults.

* **README requirements:** ImmersiveMessages and TxniLib are now listed as required on both sides.

* **GUIs Feedback:** all the feedback sent by the GUI are now much more detailed.

### Fixed

* **Config Manager lists corrupted:** lists with commas (`professionAllowedCrafts` and others) were split and corrupted.

* **Config Manager "Add entry" button hidden:** the button was not visible until scrolling.

* **Config Manager pending edit cancelled:** saving a list without changes could cancel a pending edit.

* **Config Manager disconnecting the admin:** values over the packet limit no longer disconnect the admin.

* **Profession wiped on restart:** a profession name containing `;` no longer wipes the profession on restart.

* **Chat messages hidden:** messages containing "joined the game" or "left the game" are no longer hidden.

* **Refused join side effects:** a player refused by the schedule no longer triggers a leave message nor updates last connection and playtime.

* **Next opening on `/schedule`:** the next opening on `/schedule` and in the kick message now takes the current day into account.

* **Temporary license removing a permanent one:** a temporary license can no longer remove a permanent one.

* **License items flagged as revoked for another player:** items given to another player are no longer flagged as revoked for them, and the revoked flag is removed when the license is back.

* **Inverted wildcard matching on client sync:** the client side restriction sync used inverted wildcard matching, and was sent twice.

* **Block placement and interaction:** block placement now checks the placed block, and using a forbidden item on a door or chest no longer prevents opening it.

* **Tab list blur:** it now takes dimensions into account, converts `&` prefixes and respects `obfuscatePrefix`.

* **Dice:** `/roll` and the dice GUI ignore mute but have a cooldown, invalid dice are ignored and custom faces are trimmed.

* **World border in the Nether:** players are no longer placed above the Nether roof (players already on the roof stay on the roof).

* **Nickname and nametag refresh:** both are refreshed after `/setrole`, `/rp selfnick` and GUI changes.

* **Client state on disconnect:** client nametag and restriction states are reset on disconnect.

* **Nickname leaking into player data:** nicknames no longer leak into the player `CustomName` data.

* **Hardcoded French (oui oui baguette) texts:** the Undo button and the config change summary are now in English.

### Security

* **GUI packet validation:** GUI packets are size limited and validated (names, item lists, container rules, permissions).

* **Profile GUI role check:** the role sent by the profile GUI is now checked against the configured roles.

* **Sensitive config keys:** they are hidden and rejected server side for staff below the required OP level.

### Technical

* **Atomic JSON saves:** saves are atomic and sequential, and unreadable files are moved aside instead of being overwritten.

* **Shutdown save order:** the last logout and playtime are now saved on shutdown.

* **World switch reload:** notes, death history, pending profiles and unwhitelist history are reloaded when switching world.

* **Daily tasks:** the license sweep and auto unwhitelist no longer depend on an exact minute.

* **Death RP trigger:** it no longer depends on the vanilla death message (`showDeathMessages false` is supported).

### Migration Notes

* `giverp` no longer exists, use `tempgive` in scripts, command blocks and documentation.

* The default `staffTags` no longer contains `builder`, but existing configs must be edited by hand.

* Staff relying on role management or sensitive config keys need the OP level defined by `opLevelBypass` (and when you first install the mod, the `opLevelBypass` will be set to 3).

### Known issues

* The license item shown in hand and the GUI have some unaligned lignes.

* The line `[STAFF] Server closed: you may remain connected` is sent everytime you type a rpessentials command in the chat. (This is driving me crazy)

### Personal notes

So hummm, yeah, Beta 3 was supposed to be the last Beta, but you know I had that amazing idea
"And WHAT IF I decided to sent my code to Claude to check all the bugs?"
Terrible idea... so there is still some little things to be modified or added, but for people on the beta, I think that this Beta 4 was much needed!
Oh, and the release will be released very soon! I just need to polish 2 or 3 things.

## [5.0.0] (Beta 3)

### Breaking Changes

* **`opsSeeAll` no longer tied to `isStaff`:** the `isStaff` role permission now only grants access to staff commands, it no longer grants tab list visibility on its own. Visibility previously inherited from `isStaff` + `opsSeeAll` now requires either the vanilla OP level (2+) with `opsSeeAll` enabled, or the `seeAll` role permission explicitly. Staff roles that relied on this combination must be given the `seeAll` permission manually after updating.

### Added

* **`RpChatUi.header` / `RpChatUi.section` / `RpChatUi.MINI_LINE`:** new helpers to structure lightweight command output. `header` marks a command's title, `section` introduces a sub block inside a command, `MINI_LINE` separates sections without the weight of a full `LINE`.

* **"In creation" indicator in the Profession/Role editor:** while creating a new profession or role, the left side list now shows a live, italic yellow entry with the typed ID and "(in creation)", so staff can see its position in the list before saving. (QoL)

### Improved

* **All remaining commands converted to the lightweight display:** `/mywarn`, `/rpessentials warn list`, `/rpessentials warn info`, `/rpessentials note list`, `/rpessentials deathrp history`, `/rpessentials deathrp status`, `/rpessentials inspect` and `/colors` no longer use the old box style (`╔ ║ ╚ ╠`), matching the rest of the mod (please note that some of those characters might still be here because they are tied to the config).

* **`/colors` now actually shows the color codes again:** the command displays each color swatch next to its name and its `&x` code, along with formatting codes and variable references, instead of only showing colored text with nothing to reference.

* **`tabWhitelist` role permission relabeled "Always Visible":** the config key is unchanged, only the display name in the Role Editor GUI and the config comment were updated to avoid confusion with command access permissions.

* **Profession and Role editor opens on the first entry:** the editor now automatically selects and loads the first profession and the first role when opened, instead of starting on an empty "new entry" form.

* **Scroll arrows extended to the Profession/Role editor and Config Manager:** up/down arrows are now always visible and greyed out when inactive across `ProfessionEditorScreen` (profession list, role list, restriction list sub-screen, global restrictions) and `ConfigManagerScreen` (entries panel, list editor sub-screen), matching the Player Profile GUI.

* **Delete button of the Profession/Role editor:** they are now always shown and a double check before the deletion is shown.

* **Role field in the Player Profile GUI is now buttons only:** only the clickable role shortcut buttons remain, no more text box.

* **Tab labels and left-panel headers now use a per-tab accent color:** in the Player Profile GUI (Profile/Stats/Notes) and the Profession Editor GUI (Professions/Roles/Global Restrictions), the top decorative line, the selected tab label, and the left list header ("Players (X)", "Professions (X)", "Roles (X)", "Categories") now share a color tied to the active sub-tab instead of a single static gold. The Config Manager GUI is unchanged.

### Fixed

* **Prepared player profiles silently failing:** applying a prepared profile (nickname, role, licenses) on first join is now wrapped per step. A single failing step (e.g. an unknown profession in a prepared license) no longer aborts the nickname, role, join message, mute check and nametag sync that follow it. The "profile prepared by staff" message is now only sent if something was actually applied.

* **Multi-line command output unreadable in logs:** commands using the lightweight display were sent as a single multi-line chat `Component`, which logged as one line full of literal `\n` and section codes on both server console and client log. Output is now split into one chat message per line for players, and condensed into a single plain line for the server console.

* **`/rp selfnick` hidden entirely when disabled:** instead of showing the command and replying with a refusal message, the command no longer appears or executes at all when `enableSelfNick` is false in config.

* **Garbled "CR" character at the end of some warn messages:** a stray carriage return character embedded in multi-line config values (via `WARN_RECEIVED_PERM` / `WARN_RECEIVED_TEMP`) rendered as an unsupported glyph box in chat. All messages read through `MessagesConfig.get()` are now stripped of carriage returns.

* **Selected tab label not actually bold in the Player Profile GUI:** the bold formatting code was placed before the color code, which silently canceled it in Minecraft's text formatting. The color code now comes first.

* **Profession Editor top tabs shifting on click:** the selected and unselected tab labels had a different character length (extra leading spaces), causing the centered text to visibly shift position when switching tabs.

### Technical

* **`RpChatUi.sendFormatted`:** new helper that dispatches a formatted multi-line string correctly depending on the command source, one `sendSystemMessage` per line for a player, one compact color-stripped line for the console. Used by every command converted to the lightweight display.

### Migration Notes

* Any staff role that depended on `opsSeeAll` + `isStaff` for tab list visibility needs the `seeAll` role permission added explicitly, or the viewing player needs vanilla OP level 2+.

### Personnal note

Dude the new song of JT Music and Fabvl is absolute fire! 
On a more serious note, this should be the last beta version!

## [5.0.0] (Beta 2)

### Breaking Changes

* **`/rpessentials license check` removed:** merged into `/rpessentials license list`, which now displays formatted profession names and expiry dates. Update any documentation or staff guides that reference `license check`.

* **`/rpessentials lastconnection list [count]` → `list [page]`:** the argument is now a page number, not a total count. 8 entries are shown per page.

### Added

* **(WIP) Prepared player profiles:** staff can now prepare (pre-register) a nickname, a role and licenses for a player who has never connected, via the Player Profile GUI. The profile is applied automatically on the player's first join, with a summary logged to console (it is working but not everytime so I prefer to flag it as "WIP").

* **Offline player browsing in the Player Profile GUI:** the screen now lists every player who has already connected to the server at least once, not just those currently online.

* **Sort toggle in the Player Profile GUI:** a new button cycles between Online (default), Offline, Prepared and All, so staff can quickly narrow down the player list.

* **`/rpessentials nick list` shows offline players:** the list now pulls from `nicknames.json` directly and displays all known nicknames, online and offline, with an online/offline indicator and pagination.

* **Mute extended to RP commands:** `/msg`, `/r`, `/me`, `/rp action`, `/rp commerce` and `/rp incognito` are now blocked for muted players. The cooldown is not consumed when the message is blocked.

* **`isScheduleExempt` helper:** centralizes schedule exemption logic. Players with the `scheduleWhitelist` role permission or in the `scheduleWhitelist` config list are now consistently exempted at connection, on auto-close and on `/schedule forceclose`.

### Improved

* **Player Profile GUI scroll arrows:** the up/down arrows are now always visible and greyed out when there is nothing left to scroll, instead of disappearing entirely.

* **`/rpessentials inspect` autocomplete:** suggestions are now filtered as the player types, instead of listing every known name regardless of input.

* **GUI:** rearranged some buttons to have a better placement and feel more polished (and I'm still rearranging some buttons).

* **`/rpessentials lastconnection`:** display is now lighter, paginated (8 entries per page with clickable arrows), and player names in `/lastconnection <player>` show the UUID on hover and copy it to clipboard on click.

* **`/rpessentials license list`:** now displays formatted profession names (color + display name) and expiry dates, matching the previous `license check` output. Also resolves offline player names.

* **`/rpessentials license reissue`:** command feedback now explicitly states this replaces the physical item only and does not modify the player's actual license data.

* **`/rpessentials stats`:** fully reworked display, now grouped by theme and showing total playtime, top 3 players by playtime, Death RP and schedule state, active warn count and warned player count, active mutes and licence count.

* **`/rpessentials config status`:** fully reworked display, now grouped by theme with colored ON/OFF indicators, list sizes and relevant values for each system.

* **`blurtab whitelist`:** players added via `/rpessentials blurtab whitelist` now correctly see through obfuscation again, as originally documented.

* **`seeNicknames` role permission:** now works independently, without requiring `seeAll`. Targets in the always-visible list also benefit from it.

* **Role cache invalidated immediately:** after `/setrole` or a role change via the Player Profile GUI, the role and staff permission caches are cleared right away instead of waiting up to 30 seconds.

* **Profession restriction sync on role change:** players whose role changes gain or lose the `professionWhitelist` permission now receive an updated client-side restriction packet immediately.

* **Schedule exemption coherence:** players in the `scheduleWhitelist` list or holding the `scheduleWhitelist` role are no longer kicked at server auto-close or `/schedule forceclose`, matching the behaviour at connection.

* **`opLevelBypass` comment clarified:** the config comment now states explicitly that this option does not bypass profession restrictions, and points to the `professionWhitelist` role permission instead. The README is updated accordingly.

* **Tag uniformity:** all in-chat feedback tags standardized from `[RPE]` (or sometime `[RPEssentials]`) to `[RpEssentials]`.

### Fixed

* **Death RP cause of death:** the damage source is now captured at the exact moment of death and passed directly to the history logger, instead of being re-read later from a field that could already be stale or cleared.

* **`/rp commerce` message not sent:** the formatted message was only written to the server log and never broadcast to players in range.

* **Auto-unwhitelist bypass never worked for offline players:** `LuckPerms.getUser(uuid)` only returns loaded (online) users. Offline players always fell through to removal regardless of their role. Now uses `loadUser(uuid)` to fetch from the LuckPerms database. The lookup is performed only after the inactivity threshold is confirmed, to limit database calls.

* **Auto-unwhitelist UUID lookup:** the UUID was previously re-derived from the player name via the profile cache, which could fail or return a wrong result in offline mode. The UUID from the loop is now used directly.

### Security

* **Auto-unwhitelist bypass reliability:** the switch from `getUser` to `loadUser` ensures that administrators and moderators who are offline for an extended period are reliably protected from automatic whitelist removal.

### Technical

* **New `RpChatUi` utility class:** provides a shared separator line, clickable pagination component, `kv`, `row`, `flag` and `value` helpers used by the reworked `stats`, `config status`, `nick list`, `lastconnection list` and `license list` outputs.

* **`getAllSortedByLogin` date sort fixed:** connections were previously sorted by lexicographic string comparison, which gave incorrect results with `dd/MM/yyyy` format (e.g. September ranked before October). Dates are now parsed with the configured `dateFormat` before sorting.

* **`resolveName` added to `LastConnectionManager`:** resolves a UUID to a display name by checking the online player list, then the connection entry, then the profile cache, with a short UUID fallback.

* **`isExemptFromProfessionRestrictions` is now `public`:** required by `ProfessionSyncHelper` to send empty restriction packets to exempted players.

* **Tab list rendering:** the blacklist and always-visible list are now cached as `Set` instead of being looked up as `List` on every tab list entry, avoiding a costly linear search per player per update resulting in performance optimization.

### Personal note

Hi, so this version is supposed to be stable, not everything is perfect and some added/modified features are still being tested! Anyway, if you find any bugs or have any suggestions, let me know!

## [5.0.0] (BETA)

### Breaking Changes

- The `roles` config format has changed from `id;lpGroup` to `id;lpGroup;perm1,perm2,...`.
  Existing configs must be migrated manually.

- Old two-field role entries (`id;lpGroup`) remain valid and automatically grant `isStaff`
  for backward compatibility. (May change in future versions.)

### Added

- **Role-based permission system**, replacing the binary staff/non-staff model. Each role
  can hold any combination of the following permissions:
  - `isStaff` : access to staff commands
  - `tabWhitelist` : always shown clearly in the tab list regardless of range
  - `scheduleWhitelist` : can connect outside server opening hours
  - `professionWhitelist` : bypasses all profession restrictions
  - `seeNicknames` : sees "Nickname (RealName)" in the tab list
  - `seeAll` : sees all players clearly in the tab list regardless of range
  - `bypassWorldBorder` : not teleported by the world border
  - `spyMessages` : receives spy messages (proximity chat, /rp action, /rp incognito)
  - `bypassAutoUnwhitelist` : never removed by the auto-unwhitelist system
  - `bypassDeathRpWhitelist` : RP death does not remove them from the whitelist
- `RpEssentialsRoleManager`: central role resolution with a 30-second cache, detecting roles
  via vanilla scoreboard tags and LuckPerms groups.

- **Second tab "Roles"** in the Profession Editor screen: create, edit, and delete roles with
  a checkbox for each permission.

- **Third tab "Global"** in the Profession Editor screen: edit global blocked crafts,
  unbreakable blocks, blocked items, blocked equipment, and container-open restrictions
  directly from the GUI.

- **New delete buttons** (with two-step confirmation) for both professions and roles.

- Dedicated sub-screen for managing profession and global restriction entries.

- **Profile GUI**: Reset button next to the nickname field in the Player Profile screen.

- **GUI**: Unsaved changes are now visually flagged in yellow italics until the corresponding Save
  button is pressed.

### Improved

- Spy messages, world border bypass, and whitelist-removal bypasses (auto-unwhitelist and
  Death RP) are now controlled per-role instead of by a single generic staff check.

- **Config GUI**: list values are now stored with newline separators instead of commas, so entries
  containing internal commas (such as role permissions) are edited correctly.

### Fixed

- License navigation buttons (previous/next/add/revoke) in the Player Profile screen now
  keep a fixed position regardless of which profession is currently displayed.

### Technical

- `IllegalStateException` is no longer caught alongside the broader `Exception` type in the
  same multi-catch block when resolving auto-unwhitelist bypass permissions.

### Migration Notes

- After updating, review your `roles` list in `rpessentials-core.toml`: old entries still
  work but grant no permission beyond `isStaff`. Add the permission list explicitly to take
  advantage of the new system.

### Other

- Some QoL things and modification with Immersive Message integration that should not affect you in any way.

(Hi, just a personal note, this version is very likely to have some bugs, if you find any pls feel free to post a comment on the curseforge page!)

## [4.2.0]

### Changed

* **`/rpessentials help` reworked:** The command now shows a compact list of
  commands with a one-line description each. The staff section is conditionally
  shown based on the caller's permissions. All dependency on `MessagesConfig`
  keys has been removed.

* **`/rpessentials license check <player>`:** The profession argument has been
  removed. The command now lists all licenses held by the target player,
  formatted with colors and RP expiry dates, making a separate `/license list`
  call unnecessary.

* **Color palette in Profession Editor and Player Profile GUIs:** Both screens
  now expose all 16 Minecraft colors plus a neutral (default) option (no color prefix).
  Previously only 10 colors were available and a color was always forced.

* **`/platform` behavior**: the command is now `/platform <platformid> <player>` and no longer `/platform <player> <platformid>`. 

* In addition to the platform improvement, the first time the platform is created, a 4x4 square will now spawn at the position of the platform.

* **Curios compatibility**: The license item is now compatible with Curios API! You can equip it in the curios assigned slot, there will be 2 license base slots, and if the license is equipped in one of those slot, it will stay in it even when you die.

* You can now **spy the proximity** chat as an admin.

* The worldborder can now entirely be disabled with the `enableWorldBorderWarning` if set to `false`.

* The worldborder can now TP at the opposite when reached and have a new prewarn message.

* The days of the week can now be translated in the `rpessentials-messages.toml`.

### Added

* **`/whois` autocomplete:** The command now suggests existing nicknames
  (color codes stripped) as the player types.

* **`/setplatform` autocomplete:** The command now suggests existing dimensions and the coordinates you are standing at when writing the command.

* **The list editor subscreen is now scrollable**, this modification was asked because traveling through this GUI was a nightmare...

* **Auto unwhitelist history**: you can find it in the ./world/data/rpessentials/auto-unwhitelist-history.json

* New aliases for the `/schedule` and the `/horaires` command called `/calendar`

* The `/opennow` and `/closenow` is not in WIP anymore: the commands are now registered as sub-command of the `/schedule` ; `/calendar` ; `/horaires` commands and are now called `/calendar forceclose` ; `/calendar forceopen` ; `/calendar resetforcestate`.

* A whitelist is now available for the server schedule to bypass it: `/calendar whitelist add/remove/list <player>`.

### Removed

* **REI, JEI and EMI integrations removed.** The three compatibility plugins
  (`JeiIntegrationPlugin`, `ReiIntegrationPlugin`, `EmiIntegrationPlugin`) and
  their associated build dependencies and Maven repositories have been deleted.
  The `JEI_INTEGRATION_MODE` config key in `rpessentials-rp.toml` is also gone.

### Improved

* **Config Screen**: Editing a text value will now trigger the "Apply change" button.

* **Translation was extended to all GUIs and the License item**.

### Fixed (hotfix)

* The join and leave messages are now correctly sent.

## [4.1.10] - _HOTFIX_

- `HideNametag` config was not persisted for all the players. It is now persisted!
- Updated the in-game description.

## [4.1.10]

**Performance overhaul, a lot of bug fix on nametag rendering and production crashes, complete config reload, new schedule commands.**

---

### Added

* **Commands `/opennow` and `/closenow` (WIP):** Force the server open or closed outside of its configured schedule without editing any config file. `/opennow` broadcasts the opening message and resets daily flags so the schedule resumes normally afterward. `/closenow` kicks all non-staff players immediately with the configured kick message. Both require OP level 2.

* **Note limit per player:** A new config option `noteMaxPerPlayer` (default: 20) in `rpessentials-moderation.toml` caps the number of staff notes that can be attached to any single player. Set to 0 for unlimited. When the limit is reached, the command and the GUI both return an explicit error instead of silently writing past the cap.

* **Named zones: dimension support:** Zones in `namedZones` now accept an optional dimension field. A player in `minecraft:nether` will never trigger a zone defined for `minecraft:overworld`, and leaving a dimension counts as exiting the zone and fires the exit message. Old format without dimension still works unchanged.
  - Old format: `name;centerX;centerZ;radius;enterMsg;exitMsg`
  - New format: `name;centerX;centerZ;radius;dimension;enterMsg;exitMsg`

* **Command `/rpessentials license audit [player] [count]`:** Consult the license audit log directly in-game without opening `license-audit.json`. Shows the most recent entries (default: 20), filterable by player name. Each line displays the action type (`GIVE`, `REVOKE`, `EXPIRE_RP`...), the target, the staff member, the profession, and the timestamp.

* **Playtime persisted every minute:** The current session playtime is now flushed to disk every 60 seconds. Previously, a server crash lost the entire session. A clean shutdown or a crash after 59 seconds now loses at most 1 minute of playtime instead of the full session.

* **AFK dimension validation on startup:** If the dimension configured in `afkDimension` does not exist on the server, a `WARN` log line is emitted immediately at server start, instead of silently failing at the first `/rp afk` use.

* **Confirmation step in the Profession Editor GUI:** Clicking "Save changes" now shows a confirmation prompt with a "Confirm" and a "Cancel" button before sending the packet to the server. This prevents accidental overwrites on a live server.

* **Automatic Death RP history purge:** `deathrp-history.json` now has a configurable maximum age for entries. Entries older than `deathHistoryMaxDays` days (default: 90) are automatically removed at 3 AM server time and on each server start. Set to 0 to disable. Without this, a server running Death RP continuously would accumulate thousands of entries over months with no way to clean them.

---

### Fixed

* **Double nametag rendering:** `NicknameNametagHandler` and `ClientNametagRenderer` were both subscribed to `RenderNameTagEvent` and doing the exact same thing. Every nickname was applied twice, causing visible flickering on some clients. `NicknameNametagHandler` has been removed, `ClientNametagRenderer` is now the sole handler.

* **Server config read on the client causing silent crashes:** `ClientNametagRenderer` was calling `RpEssentialsConfig.HIDE_NAMETAGS.get()`, a server-side config value, from a client-only event. This threw an `IllegalStateException` on every nametag render frame, caught silently, making the hide-nametags feature non-functional on clients. The renderer now reads `ClientNametagConfig` (the packet-synced value) as it should.

* **`MixinPlayerList` missing `@Implements`:** The mixin implemented `IRpPlayerList` without the required `@Implements` annotation. This is technically incorrect and can cause compatibility issues with certain analysis tools or future loader versions. The annotation is now present.

* **`DeathRPManager` reading server state from an async thread:** `saveToFile()` was calling `ServerLifecycleHooks.getCurrentServer()` inside an async task, meaning server state was accessed from a non-server thread. During shutdown or world unload this could produce inconsistent data or a crash. Player name resolution now happens synchronously on the server thread before the file write is handed off.

* **`LicenseManager.addLicense` allowing duplicates:** Calling `give` through certain code paths (notably `SetPlayerProfilePacket`) could add the same profession twice to a player's license list, corrupting `licenses.json` with duplicate entries. A guard now exits early if the license is already present.

* **Profession malformed entries now logged:** A badly formatted line in `rpessentials-professions.toml` (e.g. missing a field in `id;name;color`) was silently skipped with no feedback. The server now logs a `WARN` line with the exact offending entry so admins can spot the typo immediately.

* **`WarnManager` had no `reload()` method:** `/rpessentials config reload` called `WarnManager.reload()` which did not exist. The method is now implemented and reloads warn data from disk.

* **Config reload was incomplete:** `/rpessentials config reload` previously only reloaded the schedule and permission cache. It now also reloads `LicenseManager`, `MuteManager`, `LastConnectionManager`, `WarnManager`, clears the pattern cache, re-syncs profession restrictions to all currently connected players, and re-broadcasts the `hideNametags` state to all clients.

* **Schedule setters not taking effect without restart:** Commands like `/rpessentials config set enableSchedule true` saved the value to disk but did not call `RpEssentialsScheduleManager.reload()`, so the change was invisible until the next server restart. All schedule-related setters now trigger a reload immediately.

* **`ClientNametagCache.evictDisconnected()` never called:** The method was documented as something to call periodically but `RpClientTickHandler` never actually called it, meaning disconnected players accumulated in the cache indefinitely. It is now called every 200 ticks (~10 seconds).

* **Verbose `SyncNametagDataPacket` logs flooding the console:** Two `INFO` log lines were emitted on every nametag sync, one client-side and one server-side. On a 30-player server, a single login event produced 60 log lines. Both are now `DEBUG` level and only appear when debug logging is explicitly enabled.

* **Config Manager GUI: out-of-range values were silently accepted or discarded.** When a staff member entered a value outside the configured bounds (e.g. `proximityDistance = 999` with a max of 128), NeoForge would silently discard the change, leaving the admin unsure whether the save worked. The server now validates each value against its declared range before applying it, and logs an explicit warning with the expected bounds if the value is rejected.

* **Config Manager GUI: any config path could be set by a modified client.** `SaveConfigEntriesPacket` applied changes to any config key sent by the client without checking whether those keys actually exist in the declared config files. A malicious or buggy client could write arbitrary paths. The server now validates every incoming path against the known entry list for the requested file and rejects unknown or oversized values before processing.

* **Double `NicknameManager.getNickname` call per proximity chat message.** In the proximity chat path, `formatChatMessage` fetched the sender's nickname from the HashMap, then `resolveRpPlaceholders` fetched it again for the staff spy format. The spy format now reuses the value computed for the main message.


---

### Optimization

* **Tab list blur broadcast: from 2 500 packets/min to near zero at rest.** The blur update packet was sent to every player every 2 seconds unconditionally. On a server with 50 players, that is 2 500 packets per minute regardless of whether anything changed. The packet is now only sent when at least one player has moved more than 2 blocks since the last check. During calm periods (AFK zones, idle sessions) the broadcast rate drops to zero.

* **Single I/O thread for all disk writes.** Each manager (`NicknameManager`, `LicenseManager`, `WarnManager`, `MuteManager`, `LastConnectionManager`, `NoteManager`, `DeathRPManager`) was spawning a new thread for every save operation. A save-heavy sequence such as revoking a license (which triggers a nickname sync, a license write, an audit write, and a temp-license write) could spawn 4 threads simultaneously. All disk writes now go through a single shared `RpEssentialsIO` executor backed by one persistent daemon thread, eliminating thread churn entirely.

* **Config reflection cached per class.** `ConfigInspector.buildValueMap()` used Java reflection to scan all fields of a config class on every call, including every time the Config Manager GUI applied a change. This scan is now cached per class: the first call pays the reflection cost and every subsequent call returns a pre-built map instantly.

* **`MixinServerCommonPacketListenerImpl`: `instanceof` check moved first.** The mixin intercepts every outgoing packet to check whether it is a `ClientboundPlayerInfoUpdatePacket`. Previously, the blur config value was read (acquiring a lock) before the type check. Since the vast majority of packets are not player-info updates, the `instanceof` check is now done first, short-circuiting the rest of the method for 99%+ of all packets with zero overhead.

* **Removed `NametagOcclusionCache`.** The class was initialized and reset on disconnect but never populated or consulted by any code. Its removal eliminates a `ConcurrentHashMap` allocation with no functional impact.

* **Removed unused `playerProfessionsCache` in `ProfessionRestrictionManager`.** The map was declared, allocated, and cleared on reload but never written to or read from. Removing it saves a `ConcurrentHashMap` per server lifecycle.

* **Profession action checks: result cached per player and item.** Methods `canCraft`, `canBreakBlock`, `canUseItem`, and `canEquip` previously re-evaluated the full restriction list on every call: iterating all blocked patterns, compiling wildcards, and fetching the player's license list. On a server with 20 restrictions and active crafting, this ran hundreds of times per minute. Results are now cached per `(UUID, action, item)` and returned instantly on subsequent calls. The cache is invalidated automatically when a player's licenses change (grant, revoke, reload).

* **Config GUI reflection cached per class.** `ConfigInspector.buildValueMap()` now also benefits from the class-level cache introduced in 4.2.0 when called from the new range-validation path, ensuring reflection is never repeated for the same config class.

* **RequestConfigFilePacket rate-limited to 1 request/second per player.** A player (or modified client) could flood the server with config file requests, each triggering a full reflection scan and serialization of a config class. Requests arriving faster than 1 per second per player are now silently dropped.

* **Startup log noise reduced.** Each manager (`NicknameManager`, `LicenseManager`, `WarnManager`, `MuteManager`, `LastConnectionManager`, `NoteManager`, `DeathRPManager`) previously emitted two INFO lines on initialization ("Initialized" and "Loaded X entries"), producing 10+ lines on every player login. These are now DEBUG-level. A single INFO summary line is emitted once when the server finishes starting: `[RpEssentials] Data layer ready: X nickname(s), X license(s), X warn(s), X mute(s).`

* **All data managers initialized eagerly at server start.** Managers were lazily initialized on first use, causing a visible lag spike at the first player login. They are now all initialized in a `ServerStartedEvent` handler before any player can connect, distributing the I/O cost to server startup instead.

---

### Technical

* New class `RpEssentialsIO`: single-threaded daemon executor for all asynchronous file writes across the mod. Shuts down gracefully (5s timeout) on `ServerStoppingEvent`.
* `NicknameNametagHandler` removed entirely.
* `NametagOcclusionCache` removed entirely.
* Duplicate `DICE_ROLL_FORMAT` and `DICE_ROLL_SPY_FORMAT` fields removed from `RpConfig`, `MessagesConfig` is the sole source for these strings.
* `RpEssentialsScheduleManager.resetDailyFlags()` added as a public helper used by `/opennow`.
* `SyncNametagDataPacket.CODEC` rewritten as an explicit `StreamCodec` instead of `StreamCodec.composite`, removing the 6-field limit constraint and improving future extensibility.
* `PlaytimeManager.flush()` added: periodically checkpoints session playtime to disk without closing the session.
* `LastConnectionManager.addPlaytimeSilent()` and `flushToDisk()` added as internal helpers for the flush mechanism.
* `ConfigInspector.applyAndSave`: range validation added using pre-built `EntryData` map, no additional reflection cost.
* `SaveConfigEntriesPacket.handleOnServer`: path whitelist and length guard added before forwarding to `ConfigInspector`.
* `ProfessionRestrictionManager`: new field `actionCache` (`Map<UUID, Map<String, Boolean>>`), invalidated by `invalidatePlayerCache`, `clearCache`, and `reloadCache`.
* `RpEssentialsChatFormatter`: new overload `resolveRpPlaceholders(format, player, precomputedNick)` accepting a pre-computed nickname string.
* `DeathRPManager`: new public method `purgeOldHistory()`, called at load and nightly at 3 AM.
* `ModerationConfig`: new `[Death RP History]` section with `deathHistoryMaxDays`.
* `RequestConfigFilePacket`: static cooldown map `lastRequestTime` with 1s per-player rate limit.
* `RpEssentialsEventHandler`: new `onServerStarted` handler consolidating eager init, AFK dimension validation (from 4.2.0), and the startup summary log.

---

### Removed

* Typing `/whois 'nickname'` would also show notes of the player, this feature has been removed. You can still check notes using the GUI (or via command).

---

### Migration Notes

* No breaking changes.
* `rpessentials-moderation.toml` gains a new `noteMaxPerPlayer` key under `[Staff Notes]` on first launch.
* `rpessentials-core.toml`: `namedZones` entries can optionally include a dimension between the radius and the entry message. Existing entries without a dimension continue to work in all dimensions as before.
* Servers upgrading from 4.1.x should run `/rpessentials config reload` once after the update to ensure all in-memory caches reflect the current files.

---

## [4.1.9]

**Self-assigned nickname system via `/rp selfnick` with configurable restrictions and cooldown management. License card visual overhaul with physical in-hand rendering and a dedicated inspection screen.**

---

### Added

* **Command `/rp selfnick [nickname]`:** New command allowing players to manage their own display name.
  - Executing without arguments resets the nickname to the original player name.
  - Integration with `NicknameManager` for persistent storage and display across the server.
  - Command logging: Every nickname change is logged to the console via `RpEssentials.LOGGER` with the format `[SELFNICK] {player} set nickname to '{nick}'`.

* **Configuration Section [Self Nick]:** Added a dedicated category in `RpConfig.java` for fine-grained control:
  - `enableSelfNick`: Boolean to toggle the feature globally.
  - `selfNickCooldownSeconds`: Integer to define the delay between two nickname changes (default: 300s).
  - `selfNickAllowColors`: Boolean to allow or forbid the use of `&` or `§` formatting codes.
  - `selfNickMaxLength`: Integer to limit the length of the chosen nickname (default: 24).

* **New Message Keys:** Added 5 configurable entries in `MessagesConfig.java`:
  - `selfNickSet`: Success message (placeholder: `{nick}`).
  - `selfNickReset`: Confirmation message when clearing the nickname.
  - `selfNickDisabled`: Error message when the feature is toggled off.
  - `selfNickColorsDisabled`: Error message when a player tries to use color codes illegally.
  - `selfNickTooLong`: Error message for exceeding the character limit (placeholder: `{max}`).

* **License Card — Physical in-hand rendering:** The license item now renders as a physical card held in first-person, replacing the default 3D item model.
  - `LicenseCardRenderer`: new class that renders the card background texture (`textures/item/license_card.png`) and overlays all text fields in world space: profession, holder name, issue date, optional expiry date, and a valid/revoked status line at the bottom.
  - `MixinItemInHandRenderer`: injects into `renderHandsWithItems` to fully replace the vanilla first-person render when a `LicenseItem` is held. Preserves vanilla head-bob and pitch tilt, renders both player arms using the existing `PlayerRenderer`, then delegates card drawing to `LicenseCardRenderer`.
  - `LicenseItem.initializeClient`: registers a `IClientItemExtensions` that hooks `applyForgeHandTransform`, delegating to `LicenseCardRenderer.applyCardTransform` for a map-like hand positioning (slight tilt, centered in front of the player).

* **License Card — Inspection screen:** Right-clicking a license item in the main hand opens a dedicated full-screen GUI.
  - `LicenseScreen`: draws the same `license_card.png` texture as a large background (280x200 px), then overlays all metadata fields with the same layout as the in-hand renderer. Shows the revoked/valid banner at the bottom. A single Close button dismisses the screen.
  - `LicenseClientHandler`: listens to `PlayerInteractEvent.RightClickItem` client-side and opens `LicenseScreen` when a `LicenseItem` is detected in the main hand.

---

### Fixed

* **Server crash on player logout:** `RpEssentialsMessagingManager.clearCache(player.getUUID())` was called in `onPlayerLogout` but the method did not exist under that signature. Renamed/aligned the call to match the actual method, preventing a `NoSuchMethodError` on every player disconnect.

---

### Technical

* **`RpCooldownManager` integration:** Added `selfnick` case to the `getCooldownMs()` switch block, mapped to the new `RpConfig.SELF_NICK_COOLDOWN_SECONDS` value. Command execution is blocked if `isOnCooldown` returns true, displaying the standard remaining-time message.

* **Nickname validation logic:**
  - **Color stripping:** Length validation uses `finalNick.replaceAll("§[0-9a-fk-orA-FK-OR]", "")` to prevent bypassing `selfNickMaxLength` with hidden formatting characters.
  - **Color conversion:** `&` codes are converted to `§` only when `selfNickAllowColors` is enabled.
  - **Empty check:** Setting a nickname that consists solely of color codes or whitespace is rejected.

* **Robustness:** Config getters are wrapped in `try-catch (IllegalStateException)` to prevent crashes during early startup or config reload phases. The `/rp selfnick` command requires `src.getEntity() instanceof ServerPlayer` to block console execution.

* **New classes:**
  - `LicenseCardRenderer` — world-space card rendering, reused by both the in-hand mixin and the GUI screen.
  - `LicenseClientHandler` — client-side event subscriber that opens `LicenseScreen` on right-click.
  - `LicenseScreen` — full-screen license inspection GUI.
  - `MixinItemInHandRenderer` — first-person render override for `LicenseItem`.

* **Modified classes:**
  - `LicenseItem` — added `initializeClient` override to register `IClientItemExtensions` for the hand transform hook.
  - `RpConfig` — new `[Self Nick]` section with four config values.
  - `MessagesConfig` — five new `[Self Nick]` message keys.
  - `RpCooldownManager` — `selfnick` case added to `getCooldownMs()`.
  - `RpEssentialsRpCommands` — `/rp selfnick` subcommand registered.

* **New mixin:** `MixinItemInHandRenderer` registered in `rpessentials.mixin.json` under `client`.

---

### Migration Notes

* No breaking changes.
* `rpessentials-rp.toml` gains a new `[Self Nick]` section on first launch — existing files are unchanged.
* `rpessentials-messages.toml` gains five new keys in a new `[Self Nick]` section — existing keys are unaffected.
* `textures/item/license_card.png` must be present in the mod JAR for the card renderer to display correctly. If absent, a missing-texture magenta checkerboard is shown instead.
* Clients connecting to a 4.1.9 server must also run 4.1.9 — `MixinItemInHandRenderer` is a client-only mixin that alters render behavior.
* The license rendering is still in a test phase, but this should not affect anything!

## [4.1.8]

**Notes panel in the Player Profile GUI, note system improvements.**

---

### Added

* **Notes tab in the Player Profile GUI:** A third "Notes" tab has been added to the staff player profile manager, alongside "Profile" and "Stats".
  - Lists all staff notes for the selected player with author, timestamp, and full text.
  - Delete button (§c✗) on each note for immediate removal.
  - Input field pinned at the bottom of the panel to add a new note without scrolling.
  - Scrollable note list via scroll wheel or ▲/▼ buttons; the add area is always visible regardless of note count.
  - Note text wraps to multiple lines — row height is calculated dynamically per note, no truncation.
  - Newly added notes appear immediately in the list with a "§8new" indicator in place of the ID; the real ID is shown on the next GUI open.
  - Edit button (§7✎) on each note loads its content into the input field; confirming the edit replaces the note server-side while preserving its position in the list.
  - Cancel button appears while an edit is in progress.

* **`PlayerNoteActionPacket` (Client → Server):** New packet handling add, delete, and edit note actions from the GUI. Validates staff permission server-side before any write.

* **Notes sent with player data:** `OpenPlayerProfileGuiPacket.PlayerData` now carries the full note list (`List<NoteEntry>`) instead of just a count, so the GUI can display note content without a separate request.

---

### Changed

* **Note JSON filenames:** Files are now named `PlayerName - UUID.json` instead of bare `UUID.json`. Existing files are migrated automatically on the next write.
* **Note sorting:** Notes are sorted by ID in ascending order both in memory and in JSON files.

---

### Fixed

* **Note text overflow:** Note rows now expand to fit their content. Text is word-wrapped using `Font.split()` and the row height is computed from the wrapped line count; nothing is ever truncated.
* **Newly added notes not appearing:** Notes added via the GUI now appear immediately with a temporary "new" label. Previously the GUI had to be closed and reopened to see the addition.
* **ID gap after deletion:** Note IDs are now reassigned to fill gaps after a deletion, so the next note takes the smallest available ID instead of always incrementing from the previous maximum.

---

### Technical

* `OpenPlayerProfileGuiPacket.PlayerData` — `noteCount: Int` complemented by `notes: List<NoteEntry>` (new inner record: `id`, `text`, `authorName`, `timestamp`). StreamCodec updated accordingly.
* `RequestOpenGuiPacket.buildPlayerData()` — loads full note list from `NoteManager` and maps it to `NoteEntry` records.
* `NetworkHandler` — registers `PlayerNoteActionPacket`.
* `PlayerProfileScreen` — third tab, dynamic row heights, scroll by note index with pixel-accurate rendering, add/edit/delete flows, local optimistic updates.

---

### Migration Notes

* No config changes required.
* Existing `UUID.json` note files in `world/data/rpessentials/notes/` are renamed automatically on the next write for each player.

---

## [4.1.7]

**Hotfix nametag visibility**

### Fixed

* **Nametags always transparent in multiplayer:** The `rpessentials$forceDepthTest` injection in `MixinEntityRenderer` was forcing `Font.DisplayMode.NORMAL` on all nametag draw calls. This caused nametags to render as semi-transparent grey boxes regardless of config (including with blur disabled). The injection has been removed.

### Removed

* **Nametag block occlusion:** The feature that hid nametags behind opaque blocks (introduced in 4.1.1) has been removed. It was implemented by switching `Font.DisplayMode` from `SEE_THROUGH` to `NORMAL`, which broke the second "bright" draw pass that vanilla uses to render nametags at full opacity. The result was visually broken nametags for all users on any server running this mod with other players nearby. The vanilla nametag rendering behaviour is now fully restored.

### Migration Notes

* No config changes required.
* Nametags will now behave exactly as in vanilla when not obfuscated. If you want the functionality back, you can always go back to 4.1.6 or install Realistic Nametag! 

## [4.1.6]

**Enriched name variables in chat, unified profile GUI with licenses, ImmersiveMessages presets, config change history, extended profession restrictions, and a playtime system.**

---

### Added

* **$nick, $real, $nick_real variables in chat formats:** Three new variables available in `playerNameFormat`, `chatMessageFormat`, `proximityChatFormat`, `globalChatFormat` and all RP command formats. Backwards-compatible: existing configs work without modification.
  - `$nick_real` / `{nick_real}`: displays "Nickname (RealName)" when they differ, otherwise just the effective name.
  - `$real` / `{real}`: always the raw MC username.
  - `$nick` / `{nick}`: alias for `$name` / `{player}`, nickname if defined, otherwise MC username.
  - Additional variables for private messages: `{target_nick}`, `{target_real}`, `{target_nick_real}`, `{sender_nick}`, `{sender_real}`, `{sender_nick_real}`.
  - `showRealNameInChat` toggle (default `false` in `rpessentials-chat.toml`): automatically appends "(RealName)" everywhere without modifying existing formats.
  - Applies to chat, /msg, /rp action/commerce/incognito, join/leave messages, and proximity spy.

* **Player Playtime and Uptime:** New `PlaytimeManager` that tracks play time with zero tick overhead.
  - Session duration is calculated via `System.currentTimeMillis()` on login and logout.
  - Total cumulative time is persisted in `lastconnection.json` (field `totalPlaytimeMs`, zero by default on old files: backwards-compatible).
  - `/rpessentials inspect <player>`: displays total playtime and current session duration if the player is online.
  - Human-readable format: "3h 42min", "12min 30s", etc.

* **ImmersiveMessages Presets:** All display mode fields (DeathRP, WorldBorder, HRP, etc.) now accept the format `"IMMERSIVE:presetName"` in addition to existing modes `ACTION_BAR`, `TITLE`, `CHAT`.
  - 6 configurable default presets in `rpessentials-rp.toml`: `default`, `death`, `zone`, `alert`, `hrp`, `title`.
  - Config format: `"name;duration;fadeIn;fadeOut"` (e.g. `"death;5.0;0.5;0.5"`).
  - Automatic fallback to `ACTION_BAR` if ImmersiveMessages is absent on the client side.
  - New config entry `RpConfig.IMMERSIVE_PRESETS` in the `[Immersive]` section.

* **Playtime and Stats in the Player Profile GUI:** The second "Stats" tab of the GUI displays the number of active warns, mute status with expiry, total playtime, current session duration, number of staff notes, and the list of held licenses.

### Changed

* **Player Profile GUI - reworked tabs:** Tabs are now "Profile" and "Stats" (the separate "Licences" tab has been removed). Everything related to the player is now grouped under the "Profile" tab: nickname, color palette, role, and license management.

* **License management in the GUI:** Two buttons "Add" and "Revoke" appear side by side in the Profile tab. "Add" is greyed out if the player already holds the selected license, "Revoke" is greyed out if the player does not hold it. Switching tabs to manage licenses is no longer necessary.

* **Player list with quick indicators:** The left-hand player list now displays `[nW]` in red for players with active warns and `[M]` in orange for muted players.

* **Config and setrole change history:** Every time a staff member applies changes via the config GUI, all online staff receive a message listing the before and after values (max 5 lines). Each `/setrole` execution is also broadcast to staff and logged to the console.

### Fixed

* **$nick/$real variables not resolved in chatMessageFormat:** The new variables were only resolved in `playerNameFormat` but not directly in `chatMessageFormat`, `proximityChatFormat`, or `globalChatFormat`. They would display the raw text `$nick`, `$real`, `$nick_real` when used in those fields. Fixed: all variables are now resolved in every format.

* **Extended profession restrictions:** Two missing categories are now checked by `ProfessionRestrictionEventHandler`: block placement (`BlockEvent.EntityPlaceEvent`) and entity interactions (`PlayerInteractEvent.EntityInteract`, e.g. saddling a horse, attaching a lead).

* **Incorrect restriction tooltips for certain blocks:** Blocks whose item ID differs from their block ID (e.g. `minecraft:grass` as item vs `minecraft:grass_block` as block) were not displaying the correct restriction in the tooltip. Fixed via `Block.byItem()`. Container-opening restrictions also now appear in the tooltip.

### Technical

* **New classes:**
  - `PlaytimeManager` - playtime tracker, zero overhead, zero tick.
  - `ImmersivePresetHelper` - ImmersiveMessages preset resolution with fallback.
  - `IRpPlayerList` - interface injected by `MixinPlayerList` to allow sending join/leave messages from `RpEssentialsEventHandler` without a direct cast to the mixin class.

* **Modified classes:**
  - `RpEssentialsChatFormatter` - `formatChatMessage()` now resolves all variables directly in the message format (no longer only in `playerNameFormat`). Refactored into `buildFormattedNameFromParts()` to avoid a double call to NicknameManager and LuckPerms.
  - `OpenPlayerProfileGuiPacket.PlayerData` - enriched with `activeWarnCount`, `isMuted`, `muteExpiry`, `playtimeMs`, `sessionMs`, `noteCount`, `isOnline`.
  - `LastConnectionManager.ConnectionEntry` - added `totalPlaytimeMs` (default 0, backwards-compatible JSON).
  - `MixinPlayerList` - implements `IRpPlayerList`, exposes `rpe$sendCustomJoinLeaveMessage()` and `rpe$broadcastCustomMessage()`.
  - `RpEssentialsEventHandler` - cast via `IRpPlayerList` for join/leave messages. Calls `PlaytimeManager.onLogin()` and `onLogout()`.
  - `SaveConfigEntriesPacket` - before/after value snapshot, staff broadcast.
  - `RpConfig` - new sections `[Immersive]` and `[JEI Integration]` (WIP).

### Migration Notes

* No breaking changes. Existing configs work without modification.
* `lastconnection.json`: the `totalPlaytimeMs` field is absent from existing entries and will be treated as 0. Accumulation will begin from the first login/logout after the update.
* `rpessentials-rp.toml`: a new `[Immersive]` section is generated with the 6 default presets. No existing config is modified.
* Modified all the base config files for **new** installation so it is more simple to use the mod without modification.

## [4.1.5]

**Login fixes, command reorganization, Config Manager GUI, new inspect command.**

---

### Fixed

* **Missing login triggers:** Several systems were never triggered on player login:
  - `TempLicenseExpirationManager.checkOnLogin()` was never called — RP licenses would only expire at midnight sweep, never on login.
  - `TempLicenseExpirationManager.markRevokedLicenseItems()` was never called on login — revoked items were not visually marked.
  - `WARN_AUTO_PURGE_EXPIRED` was not respected on login despite being configurable.
  - `WARN_NOTIFY_ON_JOIN` was not respected on login — players were never notified of their active warns on connection.
* **Duplicate `NicknameNametagHandler`:** The class was still present and subscribed to the same `RenderNameTagEvent` as `ClientNametagRenderer`, causing a non-deterministic race condition on nametag display. `NicknameNametagHandler` has been removed — `ClientNametagRenderer` is now the sole handler.
* **Hardcoded RP license expiration message:** The message sent to the player on automatic RP license expiration was hardcoded in French inside `TempLicenseExpirationManager`. It now uses `MessagesConfig.LICENSE_EXPIRED_RP_PLAYER`. Available placeholder: `{profession}`.
* **Config Manager comment tooltip hidden behind widgets:** The ℹ comment tooltip in the Config Manager GUI was rendered before `super.render()`, causing EditBox and Button widgets to draw on top of it. Tooltip rendering is now deferred to after `super.render()` using a stored pending-tooltip state, so it always appears above all other widgets.

---

### Changed

* **`/rpessentials` — restricted access:** The root command `/rpessentials` now requires OP level 2. It no longer appears in tab-completion for players without permission.
* **BlurTab command reorganization:** `/rpessentials whitelist`, `/rpessentials blacklist` and `/rpessentials alwaysvisible` have been grouped under `/rpessentials blurtab`:
  - `/rpessentials blurtab whitelist add/remove/list`
  - `/rpessentials blurtab blacklist add/remove/list`
  - `/rpessentials blurtab alwaysvisible add/remove/list`
* **Schedule and help commands moved:** `/rpessentials schedule` has been removed — `/schedule` and `/horaires` standalone aliases remain unchanged. `/rpessentials help` has been moved to `/rp help`, accessible to all players (staff section only visible to staff). `/rpessentials help` optionally remains as a staff-only alias.
* **`ConfigMigrator` removed:** The automatic migration utility has been removed entirely as all servers are expected to already be on the `rpessentials/` config and data structure.

---

### Added

* **Config Manager GUI:** New in-game interface that exposes all six config files in a single dynamic screen, with no code changes required when adding new config entries.
  - File panel on the left (Core, Chat, Schedule, Moderation, Professions, Messages) — click to load a file.
  - Entries are loaded on demand (file by file) via network packets to avoid oversized payloads.
  - Widgets auto-adapt to the value type: toggle button for BOOLEAN, numeric EditBox with range hint `[min – max]` for INT/DOUBLE/LONG, wide EditBox for STRING, comma-separated EditBox + **Edit** button (opens a sub-screen with add/remove/reorder per line) for LIST_STRING.
  - `§8ℹ` indicator on each entry — hover to display the full comment from the config spec, word-wrapped and rendered above all widgets.
  - `§8↺` reset-to-default button on each entry.
  - Pending changes highlighted in yellow; unsaved count shown in the header.
  - **Apply** sends only modified entries to the server; server validates, saves, and responds with updated values.
  - Opened via a configurable keybinding: Options → Controls → RP Essentials → *Open Config Manager [Admin]*.
  - Fully dynamic: adding a `ConfigValue` field to any config class automatically makes it appear in the GUI.

* **`/rpessentials inspect <player>` (Staff):** New all-in-one command displaying a complete overview of a player in a single output — online status, nickname, role, UUID, active licenses (with RP expiry dates), active warns with reasons, mute status, last connection, and staff notes. Works on both online and offline players known to the last connection system.

---

### Technical

* **New classes:**
  - `ConfigInspector` — server-side dynamic introspection of all `ModConfigSpec` instances via Java reflection. Enumerates fields, extracts comments and defaults via Night Config `UnmodifiableConfig.get(path)`, detects value types, serializes/deserializes values. Adding new config fields requires no changes here.
  - `ConfigGuiFilesPacket` (S→C) — sends the lightweight list of available config files.
  - `RequestConfigFilePacket` (C→S) — client requests entries for one specific file.
  - `ConfigFileEntriesPacket` (S→C) — response containing all entries for the requested file.
  - `SaveConfigEntriesPacket` (C→S) — client sends `{fullPath → newValue}` map for all pending changes.
  - `ConfigManagerScreen` — client-only `Screen` with file panel, scrollable entry list, deferred tooltip rendering, list editor sub-screen.
* `NetworkHandler` — registered four new Config Manager packets.
* `RequestOpenGuiPacket.GuiType` — added `CONFIG_MANAGER` variant.
* `RpKeyBindings` — added `OPEN_CONFIG_MANAGER_GUI` keybinding.
* `RpClientTickHandler` — handles `OPEN_CONFIG_MANAGER_GUI` key press.
* `ClientGuiOpener` — added `openConfigManagerGui()`.
* `RpEssentialsEventHandler.onPlayerLogin` — added calls to `TempLicenseExpirationManager.checkOnLogin()`, `markRevokedLicenseItems()`, warn auto-purge and warn join notification.
* `NicknameNametagHandler` — class deleted.
* `MessagesConfig` — new key `LICENSE_EXPIRED_RP_PLAYER` in the `[Licenses]` section.
* `RpEssentialsCommands` — root node now requires OP 2. BlurTab reorganization. `inspectPlayer()` handler added.
* `RpEssentialsRpCommands` — `/rp help` added.
* `en_us.json` / `fr_fr.json` — new key `key.rpessentials.open_config_manager_gui`.

---

## [4.1.4]

**Bug blitz & RP features — proximity chat, mute system, staff notes, dice rolls, and more.**

---

### Fixed

* **Wrong `SPEC.save()` calls in command setters:** Every config setter in `RpEssentialsCommands` that modified a value belonging to `ChatConfig`, `ScheduleConfig`, or `ModerationConfig` was incorrectly calling `RpEssentialsConfig.SPEC.save()` instead of the owning spec. This silently discarded every in-game config change (`joinMessage`, `leaveMessage`, `chatMessageColor`, `enableTimestamp`, all schedule and moderation setters) on server restart. Each setter now calls `configValue.save()` directly, which resolves to the correct spec.

* **`MixinServerCommonPacketListenerImpl` — crash on early packet:** The blur guard `RpEssentialsConfig.ENABLE_BLUR.get()` was called at the top of `modifyPacket` with no try/catch. Any packet arriving before the config spec was built (e.g. during server startup) would throw an `IllegalStateException` and crash the server. Wrapped in `try/catch (IllegalStateException)`.

* **`opsSeeAll` ignoring `OP_LEVEL_BYPASS` config:** The admin-exemption check was hardcoded to `receiver.hasPermissions(2)` regardless of the configured `opLevelBypass` value (0–4). A server with `opLevelBypass = 3` would grant full name visibility to any OP2+ player. The check now reads `RpEssentialsConfig.OP_LEVEL_BYPASS.get()`.

* **Double nametag handler — `NicknameNametagHandler` + `ClientNametagRenderer`:** Both classes subscribed to `RenderNameTagEvent` on the same player entities and both called `event.setContent()`. The result was a race between the two handlers on every nametag render frame. `NicknameNametagHandler` has been removed; `ClientNametagRenderer` is now the sole handler.

* **Hardcoded world data path in all managers:** `NicknameManager`, `LicenseManager`, `WarnManager`, `LastConnectionManager`, and `DeathRPManager` all used `new File("world")` as the world root — a path that is only valid in vanilla dedicated server layouts. All managers now delegate to the new `RpEssentialsDataPaths.getDataFolder()` utility which correctly calls `server.getWorldPath(LevelResource.ROOT)`.

* **`Thread.sleep()` blocking the ForkJoinPool common pool:** The 500ms nametag sync delay in `RpEssentialsEventHandler.onPlayerLogin` used `CompletableFuture.runAsync(() -> { Thread.sleep(500); ... })`, which blocks one of the shared pool's threads for 500ms per player login. Replaced with `CompletableFuture.delayedExecutor(500, TimeUnit.MILLISECONDS)` — zero threads blocked.

* **Async `saveToFile()` accessing non-thread-safe server state:** `LicenseManager`, `NicknameManager`, and `DeathRPManager` called `ServerLifecycleHooks.getCurrentServer()` and `server.getProfileCache()` from async `CompletableFuture` threads. `ProfileCache` is not thread-safe. The player name snapshot is now taken synchronously on the server thread before the async write begins.

* **`WorldBorderManager` non-concurrent maps:** `hasBeenWarned` and `playerZoneState` were plain `HashMap` instances written from the server tick thread. Converted to `ConcurrentHashMap`.

* **Fallback AFK coordinates hardcoded to a specific server:** The `/rp afk` command had compile-time fallback coordinates (`x = -2408.5, y = 127.0, z = 588.5, yaw = 138.29f`) that would teleport players to an arbitrary location on any other server where `RpConfig` wasn't loaded. The fallback now uses `(0, 255, 0)` with neutral yaw/pitch.

* **`extractPlayerName` fragile string parsing in `MixinPlayerList` (Bugs 10 & 13):** The join/leave message system relied on `message.replace(" joined the game", "").trim()` to extract the player name from the vanilla broadcast, and then called `findPlayerByName()` to look up the player — who might not yet be in `getPlayers()` at that point. The mixin now only cancels the vanilla broadcast; the custom message is sent from `RpEssentialsEventHandler.onPlayerLogin`/`onPlayerLogout` where the `ServerPlayer` object is guaranteed valid. A new `IRpPlayerList` interface exposed as a mixin on `PlayerList` carries the two helper methods that `RpEssentialsEventHandler` now calls via a cast.

* **Static maps surviving server reloads:** `WorldBorderManager.hasBeenWarned`, `playerZoneState`, and `systemInitialized` are static fields that persist in the JVM across server restarts in the same process. A new `@SubscribeEvent` handler on `ServerStoppingEvent` calls `WorldBorderManager.clearAllCache()` to ensure a clean state on the next start.

* **`RpEssentialsPermissions.staffCache` unbounded growth:** The staff permission cache never evicted entries for players who disconnected abnormally (without `invalidateCache` being called). A new `clearExpiredCache()` method removes all entries whose TTL has expired; it is called every 400 ticks from `onServerTick`.

* **Tick-0 load spike:** At server start, `tickCounter = 0` caused all three tick buckets (every 40, every 400, every 1200 ticks) to fire simultaneously on the very first tick. The world border check is now offset by `+13` and the schedule/cleanup block by `+37` to spread the initial load.

* **Registered missing config:** The config `rpessentials-rp.toml` wasn't registered in the RpEssentials.java causing it to not generate in the files. It is now correctly registered.

---

### Added

* **Proximity Chat:** Chat messages are now optionally limited to a configurable radius.
  - New config option `enableProximityChat` (default: `false`) in `rpessentials-chat.toml`.
  - `proximityChatDistance` — radius in blocks (default: 32, range 1–256).
  - `proximityChatBypassPrefix` — prefix to send a global message despite proximity mode (default: `!`). The prefix is stripped before broadcasting.
  - Two separate format strings: `proximityChatFormat` (proximity) and `globalChatFormat` (global / bypass).
  - Staff members outside radius see a spy-log line (configurable via `MessagesConfig.PROXIMITY_CHAT_SPY_FORMAT`).

* **Mute System:** New staff moderation tool for silencing players in chat.
  - `/rpessentials mute <player> [minutes] [reason]` — mute permanently or temporarily.
  - `/rpessentials unmute <player>` — remove mute.
  - `/rpessentials mute list` — list all active mutes.
  - Muted players cannot send chat messages, use `/rp action`, `/rp commerce`, or `/rp incognito`. Staff members are always exempt.
  - Mutes are persisted in `world/data/rpessentials/mutes.json` and survive server restarts.
  - Auto-expiration on player login and via midnight sweep.
  - **Auto-mute from warns:** Optional automatic mute when a player accumulates a configurable number of active warns (`muteAutoFromWarns`, `muteAutoWarnCount`, `muteAutoDurationMinutes` in `rpessentials-moderation.toml`).
  - Players are notified on login if they are still muted (configurable message `MUTE_NOTIFY_ON_JOIN`).

* **Staff Notes:** Permanent per-player notes visible only to staff.
  - `/rpessentials note add <player> <text>` — add a note to a player's file.
  - `/rpessentials note list <player>` — show all notes for a player (also displayed in `/whois` output).
  - `/rpessentials note remove <player> <noteId>` — delete a specific note.
  - Notes stored in `world/data/rpessentials/notes.json`.
  - Requires OP level 2.

* **Death RP History:** Every RP death is now permanently logged.
  - Stores timestamp, player name, UUID, and the broadcast message in `world/data/rpessentials/deathrp-history.json`.
  - `/rpessentials deathrp history [player]` — view all RP deaths (optionally filtered to one player). Requires staff.

* **Silent Staff Broadcast:** New command to send a message visible only to online staff.
  - `/rpessentials staff broadcast <message>` — full color code and `§`/`&` support.
  - Logged to console with a `[STAFF-BROADCAST]` prefix.

* **Staff Statistics Dashboard:** One-command overview of server moderation state.
  - `/rpessentials stats` — displays: online player count with professions, total active warns, mutes, licenses expiring within 7 days, and the 5 most recent player connections.

* **Dice Roll System:** In-game random number generator for RP scenarios.
  - `/rp dice [diceType]` — roll the specified die and broadcast the result to nearby players.
  - Configurable dice types in `rpessentials-rp.toml`: format `name;maxValue` (e.g. `d6;6`) or custom faces `name;face1,face2,face3` (e.g. `coin;Heads,Tails`). Default set: d4, d6, d8, d10, d12, d20, d100.
  - `diceRollDistance` — broadcast radius in blocks (-1 = global, default: 32).
  - Staff outside radius see a spy-log line.
  - Result format and spy format fully configurable via `MessagesConfig` (`DICE_ROLL_FORMAT`, `DICE_ROLL_SPY_FORMAT`).

* **RP Command Cooldowns:** Prevent spam on `/rp action`, `/rp commerce`, and `/rp incognito`.
  - Three independent cooldowns in `rpessentials-rp.toml`: `actionCooldownSeconds`, `commerceCooldownSeconds`, `incognitoCooldownSeconds` (default: 0 = disabled).
  - Cooldown is per-player, stored in-memory, cleared on disconnect.
  - Blocked uses show an action-bar message with remaining time.

---

### Changed

* **`SyncNametagDataPacket` → `SyncFullPlayerStatePacket`:** The two existing nametag packets (`SyncNametagDataPacket` and `HideNametagsPacket`) have been merged into a single `SyncFullPlayerStatePacket`. The new packet carries: UUID, display name, prefix, suffix, profession, isStaff, and the `hideNametags` flag in one payload. This eliminates the race condition where `HideNametagsPacket` and `SyncNametagDataPacket` could arrive in any order and cause a nametag flicker. All senders and `NetworkHandler` registrations updated accordingly. `ClientNametagCache` updated to store the new record type.

* **`RpEssentials.onServerTick` — spread tick offsets:** The three periodic buckets now use `(tickCounter + offset) % period` with offsets of `0`, `+13`, and `+37` respectively to prevent the tick-0 multi-burst.

---

### Technical

**New classes:**
- `RpEssentialsDataPaths` — shared utility for world data path resolution.
- `MuteManager` — mute lifecycle management (add, remove, check, persist, expire).
- `StaffNoteManager` — staff notes lifecycle management.
- `IRpPlayerList` — mixin interface exposing `rpSendCustomJoinMessage(ServerPlayer)` and `rpSendCustomLeaveMessage(ServerPlayer)` from `MixinPlayerList` to `RpEssentialsEventHandler`.
- `SyncFullPlayerStatePacket` — replaces `SyncNametagDataPacket` + `HideNametagsPacket`.

**Modified configs:**
- `rpessentials-chat.toml` — new `[Proximity Chat]` section.
- `rpessentials-moderation.toml` — new `[Mute System]` section.
- `rpessentials-rp.toml` — new `[Dice System]` and `[RP Cooldowns]` sections.
- `rpessentials-messages.toml` — new keys: `PROXIMITY_CHAT_SPY_FORMAT`, `MUTE_RECEIVED`, `MUTE_EXPIRED`, `MUTE_NOTIFY_ON_JOIN`, `DICE_ROLL_FORMAT`, `DICE_ROLL_SPY_FORMAT`, `ACTION_COOLDOWN_REMAINING`, `NOTE_*` family, `DEATHRP_HISTORY_*` family.

**`rpessentials.mixin.json`** — `MixinPlayerList` no longer uses `@Invoker`; `MixinPlayerListAccessor` removed. `IRpPlayerList` used instead.

---

### Migration Notes

* No breaking changes for existing servers.
* All new systems are disabled by default — no behavior change unless explicitly configured.
* `SyncNametagDataPacket` and `HideNametagsPacket` are gone — clients connecting to a 4.1.4 server **must** also run 4.1.4.
* `mutes.json`, `notes.json`, and `deathrp-history.json` are created automatically on first use.
* The wrong-SPEC-save fix means some config values that appeared to save but didn't will now actually persist. Review your `rpessentials-chat.toml`, `rpessentials-schedule.toml`, and `rpessentials-moderation.toml` after the first start to confirm values are as expected.

## [4.1.3]

**GUI overhaul, cross-midnight schedule, tooltip fixes, license system improvements.**

---

### Added

* **`/rpessentials license reissue <player> <profession>`:** New staff command to give a replacement license item to a player who already has the profession but lost the physical item. The profession data and restrictions are unchanged — only the item is re-created and given. The action is logged to the audit log as `REISSUE`. Requires OP level 2.

* **`LicenseHelper` (new class):** Shared utility that creates and gives a physical license item to a player. Used by both `giveLicense()` in `RpEssentialsCommands` and `SetPlayerProfilePacket`, ensuring both paths produce an identical item and perform the same side-effects (tag add, cache invalidation, client restriction sync).

* **Cross-midnight schedule support (`RpEssentialsScheduleManager`):** The schedule system now handles sessions that span midnight (e.g. 22:00 → 02:00). Before this fix, players were incorrectly kicked at 00:00 even if the configured closing time was 02:00.
  - `DaySchedule.isOpen()` now handles both same-day (`open < close`) and cross-midnight (`close < open`) sessions.
  - New `getActiveSchedule()` method: checks today's session first, then yesterday's if it crosses midnight and is still active.
  - `minutesUntilClose()` calculates remaining time correctly across midnight.
  - `tickMidnightSweep()` no longer resets `hasOpenedToday`/`hasClosedToday` if a cross-midnight session is still ongoing at 00:00.
  - `checkWarnings()` is now based on `minutesUntilClose()` with a 2-minute tolerance window instead of exact clock comparison, preventing missed warnings due to tick granularity.
  - `isInSlot()` (Death Hours, HRP Hours) reuses `DaySchedule.isOpen()` — cross-midnight support applies to those systems as well.

* **Profession selector revoke button (Profile Manager GUI):** When navigating to a profession the selected player already owns, a **§c✖ Revoke license** button appears between the `◀` and `▶` arrows. Clicking it sends a revoke packet to the server, removes the license, applies the tag removal, marks the physical item as revoked, and updates the local list immediately for visual feedback.

* **Full i18n for admin GUIs:** All previously hardcoded French strings in `ProfessionEditorScreen` and `PlayerProfileScreen` are now translated via the Minecraft language system (`Component.translatable` / `I18n.get`). New keys added to `en_us.json` and `fr_fr.json`:
  - Color palette: `rpessentials.gui.color.*` (10 colors, shared between both screens)
  - Profession editor: `rpessentials.gui.profession_editor.*`
  - Player profile: `rpessentials.gui.player_profile.*`
  - Shared: `rpessentials.gui.btn_more`

* **Tab autocomplete for restrictions (Profession Editor GUI):** The restriction input field now supports keyboard-driven autocomplete identical to Minecraft command completion.
  - Typing any character immediately filters the item/block registry.
  - **Tab** cycles forward through suggestions, **Shift+Tab** cycles backward.
  - **↓ / ↑** arrows navigate the list.
  - **Enter** validates and adds the selected suggestion.
  - **Escape** closes the dropdown without adding.
  - **Click** on any line also selects it.
  - The dropdown is rendered as an overlay after `super.render()`, so it always appears above all other widgets and is never hidden behind them.
  - Two-pass matching: prefix matches first, then contains matches.

* **Full profession list in Profile Manager GUI:** `OpenPlayerProfileGuiPacket.PlayerData` now carries `List<String> currentLicenses` (the complete license list) instead of a single `String currentLicense`. The profession selector navigates all professions; owned ones are shown in red with a `✔ Already owned` indicator. The list of active licenses is displayed below the selector. On load, the cursor starts on the first unowned profession for convenience.

* **Profession save confirmation with summary (`SaveProfessionPacket`):** After saving a profession from the GUI, the admin now receives a detailed confirmation message listing the display name, color preview, and each restriction category with its entry count and the first 3 items (e.g. `Equipment: minecraft:diamond_sword, minecraft:iron_sword (2)`).

---

### Changed

* **`ProfessionEditorScreen` — "New profession" button relocated:** The button has moved from the right-hand form area to the bottom of the left panel (the profession list), which is the more instinctive position since that is where the list of professions lives.

* **`SetPlayerProfilePacket` — full license flow from GUI:** Granting a profession through the Profile Manager GUI now triggers the same complete flow as the `/license give` command: physical item created with correct name/lore/NBT, vanilla scoreboard tag added, cache invalidated, client restriction sync sent. Previously the item was never created and the tag was never set.

* **`SetPlayerProfilePacket` — duplicate license guard:** If the selected player already holds the chosen profession when clicking "Apply", the server returns an informational message to the admin (`already has this license — use /license reissue to give a replacement item`) instead of silently duplicating the entry.

* **`SetPlayerProfilePacket` — `revokeMode` field:** The packet now carries a `boolean revokeMode`. When `true`, the `licenseId` is revoked rather than granted. This cleanly separates the give and revoke paths in a single packet type without needing a second packet.

* **`ProfessionConfig.GLOBAL_UNBREAKABLE_BLOCKS` and `CONTAINER_OPEN_RESTRICTIONS` now shown in item tooltips:** `ProfessionRestrictionEventHandler.onItemTooltip` previously only showed craft, item-use, and equipment restrictions. It now also shows:
  - `Mining: ✘ — <profession>` for blocks in `globalUnbreakableBlocks`.
  - `Open: ✘ — <profession>` for containers in `containerOpenRestrictions` (wildcard patterns supported).
  - The whole method is wrapped in `try/catch (IllegalStateException)` to avoid crashes if the config is not yet loaded at tooltip render time.

---

### Fixed

* **License item name ignoring color code from GUI:** The GUI saves profession colors as `&e`-style codes. `Component.literal()` does not parse `&` or `§` — it renders them as literal characters. `LicenseHelper` now calls `.replace("&", "§")` on the color prefix before passing it through `ColorHelper.parseColors()`, producing a correctly colored item name regardless of whether the code was entered via the GUI (`&e`) or hand-edited in the config (`§e`).

* **Revoked license message displayed twice:** `TempLicenseExpirationManager.markRevokedLicenseItems()` was writing the revoke title and body directly into `DataComponents.LORE`, while `LicenseItem.appendHoverText()` was independently reading the `revoked` flag and appending the same lines at render time. Because the Minecraft tooltip system concatenates lore and `appendHoverText` output, the message appeared twice. `markRevokedLicenseItems()` now only sets the `revoked = true` flag in CUSTOM_DATA and leaves all visual rendering exclusively to `appendHoverText()`.

* **Cross-midnight session players kicked at midnight:** `isServerOpen()` only checked today's `DaySchedule`, so any session defined with `close < open` (e.g. 22:00 → 02:00) would appear closed from 00:00 onwards even though it should remain open until 02:00. Fixed by `getActiveSchedule()` which additionally checks yesterday's schedule for an ongoing cross-midnight session.

* **`SaveProfessionPacket` compilation error:** `String MAX_INLINE = 3;` — incompatible types (`int` assigned to `String`). Fixed to `int max = 3;`.

---

### Technical

* **`LicenseHelper.java`** — new shared class in `net.rp.rpessentials.profession`.
* **`OpenPlayerProfileGuiPacket.PlayerData`** — `String currentLicense` replaced by `List<String> currentLicenses`. StreamCodec updated accordingly.
* **`RequestOpenGuiPacket.handlePlayerProfileGui()`** — now populates the full license list via `LicenseManager.getLicenses()`.
* **`RpEssentialsScheduleManager`** — `getActiveSchedule()` added as the main entry point for all open/close checks. `DaySchedule` gains `crossesMidnight()` and `minutesUntilClose()`. `isInSlot()` refactored to delegate to `DaySchedule.isOpen()`.
* **`RpEssentials.onServerTick()`** — schedule block updated to use `getActiveSchedule()` for warning and closing detection. Opening detection still uses `getTodaySchedule()` to fire at the correct wall-clock time.
* **`MessagesConfig`** — three new keys: `LICENSE_REISSUE_STAFF`, `LICENSE_REISSUE_PLAYER`, `LICENSE_REISSUE_NOT_FOUND`.

## [4.1.2]

**Profession & Restriction System — Complete Overhaul**

Complete rewrite of the profession restriction enforcement system. The old tick-based polling approach has been replaced with event-driven handlers and Mixin injection points, eliminating all performance overhead and fixing several long-standing bugs.

---

### Added

* **`/myprofession` command (alias `/myjob`):** New player-facing command to view active licenses without needing staff.
  - Displays all active licenses with their formatted profession name and color.
  - Distinguishes permanent licenses (`[Permanent]`) from RP temporary licenses (`[RP] expires on dd/MM/yyyy`).
  - Accessible to all players — no permission required.

* **Container Open Restrictions:** New restriction type allowing admins to block specific containers from being opened without the required profession.
  - New config key `containerOpenRestrictions` in `rpessentials-professions.toml`.
  - Format: `block_id;profession1,profession2` — e.g. `minecraft:anvil;forgeron`.
  - Wildcard support (e.g. `minecraft:*_shulker_box`).
  - Implemented via `MixinServerPlayerGameMode` — fires exactly once per open attempt, zero overhead.
  - New message key `containerOpenBlockedMessage` in `[Messages]` section of `rpessentials-professions.toml`.
  - New methods in `ProfessionRestrictionManager`: `canOpenContainer()`, `getContainerOpenBlockedMessage()`, `getContainerRequiredProfessions()`.

* **New Mixins — Craft restrictions extended to all workstations:**
  - `MixinResultSlot` — Injects into `Slot.mayPickup()` to block pickup from any result slot whose container is a `ResultContainer` (covers `GrindstoneMenu`, `StonecutterMenu`, `LoomMenu`, `CartographyTableMenu`) or whose slot type is `ResultSlot` (vanilla crafting table). Zero tick polling.
  - `MixinItemCombinerMenuBase` — Abstract Mixin base declaring `@Shadow protected ResultContainer resultSlots`, shared by the two concrete subclass mixins below.
  - `MixinSmithingMenu` — Injects into `SmithingMenu.mayPickup()` to block netherite upgrades at the smithing table.
  - `MixinAnvilMenu` — Injects into `AnvilMenu.mayPickup()` to block repair/enchant results at the anvil.
  - `MixinServerPlayerGameMode` — Injects into the container open flow to enforce `containerOpenRestrictions`.

* **New Mixins — Armor equip restrictions:**
  - `ArmorSlotAccessor` — `@Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")` accessor interface exposing the `owner` field via `@Accessor`. Required because `ArmorSlot` is package-private.
  - `MixinArmorSlot` — `@Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")` injecting into `mayPlace(ItemStack)` to block armor from being dragged into an armor slot.
  - `MixinArmorItemUse` — `@Mixin(ArmorItem.class)` injecting into `use()` to block armor equip via right-click. Runs on **both sides**: client-side uses `ClientProfessionRestrictions` (synced at login) to prevent the equip animation before it starts; server-side enforces the restriction authoritatively. Eliminates the visual bug where armor briefly appeared equipped before being removed.

---

### Changed

* **`ProfessionRestrictionManager` — Simplified via generic `canPerformAction()`:**
  - `canCraft()`, `canBreakBlock()`, `canUseItem()`, `canEquip()` all previously duplicated the same guard logic (init check, exemption check, global block check, permission check). All four now delegate to a single private `canPerformAction(player, resourceId, globalList, allowedList)` method, reducing the class by ~60 lines.
  - Added `sendCraftBlockedMessage()` utility used by the new mixins.
  - No behavior change — all existing functionality preserved.

* **`ProfessionRestrictionEventHandler` — Refactored and bug-fixed:**
  - **Bug fix:** `onBlockBreak`, `onLeftClickBlock`, and `onAttackEntity` were missing the `if (player.isCreative()) return;` guard. Creative mode players were incorrectly blocked by profession restrictions.
  - `onRightClickItem` and `onRightClickBlock` now share a single `checkItemUse()` helper — eliminates duplicated logic.
  - Removed `onEquipmentChange` (`LivingEquipmentChangeEvent`) entirely — replaced by `MixinArmorSlot` which is event-driven and has no visual artifacts.
  - Removed `lastEquipmentWarning` cache and `EQUIPMENT_WARNING_COOLDOWN` constant (no longer needed).
  - `cleanupCaches()` updated accordingly.

* **`ProfessionConfig` — New entries:**
  - `containerOpenRestrictions` (List) — blocks container opening by profession. Default: empty.
  - `msgContainerOpenBlocked` (String) — message shown when container open is blocked. Variables: `{profession}`. Supports color codes.

* **`rpessentials.mixin.json` — New entries:**
  - `MixinResultSlot`
  - `ArmorSlotAccessor`
  - `MixinArmorSlot`
  - `MixinArmorItemUse`
  - `MixinItemCombinerMenuBase`
  - `MixinSmithingMenu`
  - `MixinAnvilMenu`
  - `MixinServerPlayerGameMode`

---

### Removed

* **`CraftingAndArmorRestrictionEventHandler`** — Entirely deleted.
  - Previously polled the craft result slot every 5 ticks for every player with a crafting menu open.
  - Tracked container open/close events (`PlayerContainerEvent.Open/Close`) to filter active players.
  - Replaced by `MixinResultSlot` which fires only when the player actually attempts to pick up the result — zero polling overhead.
  - `cleanupCaches()` call removed from `RpEssentials.onServerTick()`.

---

### Fixed

* **Creative mode bypass:** Creative players were incorrectly blocked by block break, left-click, and attack restrictions. All three handlers now return early for creative players.
* **Smithing Table (netherite upgrade) not restricted:** Upgrading items with netherite bypassed all profession restrictions because `SmithingMenu` uses `ItemCombinerMenu.mayPickup()` rather than `ResultSlot`. Fixed via `MixinSmithingMenu`.
* **Anvil not restricted:** Same root cause as smithing table. Fixed via `MixinAnvilMenu`.
* **Grindstone, Stonecutter, Loom, Cartography Table not restricted:** These menus use anonymous `Slot` subclasses with `ResultContainer` as their container — not `ResultSlot`. `MixinResultSlot` now also checks `slot.container instanceof ResultContainer` to cover all these cases.
* **Armor equip visual bug:** The previous `LivingEquipmentChangeEvent` approach removed armor server-side after it had already been equipped client-side, causing a visible flash. `MixinArmorItemUse` now blocks the equip on both sides simultaneously — the client never starts the equip animation.
* **Schedule system:** The previous version was not checking the schedule time on player login, it is now fixed and checks properly when a player login.

---

### Technical

**Mixin design notes:**

- `MixinItemCombinerMenuBase` exists solely to expose `@Shadow protected ResultContainer resultSlots` to `MixinSmithingMenu` and `MixinAnvilMenu` via Mixin inheritance. Direct `@Shadow` on a field declared in a parent class is not supported by the Mixin processor — the base abstract mixin pattern is the correct workaround.
- `ArmorSlot` is package-private (`class ArmorSlot` without `public`) — direct Java references to it cause compile errors. Both `ArmorSlotAccessor` and `MixinArmorSlot` use `@Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")` (string form) to avoid this.
- All `@Inject` annotations on mapped methods use `remap = false` to avoid obfuscation mapping failures during compilation.
- All new mixins guard against creative mode and client-side execution where appropriate.

**Performance comparison:**

| System | Before | After |
|:-------|:-------|:------|
| Craft restriction check | Every 5 ticks per player with open menu | On pickup attempt only |
| Armor equip restriction | Every tick via `LivingEquipmentChangeEvent` | On `mayPlace()` / `use()` only |
| Container open restriction | Not implemented | On open attempt only |
| Total tick overhead | ~12 checks/sec/player (crafting) + continuous armor | Zero |

**Migration Notes:**

- No breaking changes — fully backward compatible with 4.1.1.
- `CraftingAndArmorRestrictionEventHandler` is gone — remove any external references if you have custom patches.
- New config keys (`containerOpenRestrictions`, `msgContainerOpenBlocked`) are generated automatically on first launch with empty defaults.
- Clients connecting to a 4.1.2 server must also run 4.1.2 — `MixinArmorItemUse` adds a client-side restriction path that requires the `SyncProfessionRestrictionsPacket` already sent since 4.0.0.

## [4.1.1]

**Nametag system overhaul — Realistic Nametag behavior + nickname sync fix**
GUYS I FINALLY MADE IT OMG, THE NAMETAG ARE FINALLY HIDDEN EVEN WHEN BEHIND A BLOCK
I'M SO HAPPY GUYYYYSSSSS WOWOWOWOWOW, so just to be clear, you can now hide nametag, change them with the nickname and Im so happy wowowow

---

### Added

* **Realistic Nametag behavior:** Nametags are now hidden behind opaque blocks without any client-side raycast.
  - Implemented via `MixinEntityRenderer` — changes `Font.DisplayMode.SEE_THROUGH` to `Font.DisplayMode.NORMAL` on `drawInBatch`, activating the GPU depth test. This is the exact mechanism used by the Realistic Nametag mod.
  - Works on both `ordinal = 0` (background layer, visible while sneaking) and `ordinal = 1` (white text layer, visible when not sneaking).
  - No performance overhead — the depth test is handled entirely by the GPU.

* **Server nickname displayed on nametag:** Nametags now display the nickname set on the server (via `/rpessentials nick`) instead of any locally cached nickname.
  - `MixinEntityRenderer` captures the entity being rendered via `@Inject HEAD` into a `@Unique` field, then resolves the nickname from `ClientNametagCache` in each `@ModifyArg`.
  - Fallback to the real MC username (`getGameProfile().getName()`) if the server data has not yet been received — never falls back to a locally-injected nickname.
  - Supports LuckPerms prefix with color codes via `ColorHelper.parseColors()`.

* **Full nametag data sync on login:** When a player joins, the server now sends nametag data for all currently online players to the new player (in addition to broadcasting the new player's data to everyone else).
  - Both sends are deferred by 500ms via `CompletableFuture` to ensure the client has finished loading before receiving the packets.
  - This fixes a case where players already in-game would show their local nickname to a freshly connected player whose `ClientNametagCache` was empty.

* **Tab list player head hidden for obfuscated players:** The small face icon next to a player's name in the tab list is now hidden when that player is obfuscated (name replaced with `§k????`).
  - Implemented via `MixinPlayerTabOverlay` using `@WrapOperation` with `@Local` (MixinExtras) to intercept the `PlayerFaceRenderer.draw()` call inside `PlayerTabOverlay.render()`.
  - The `PlayerInfo` local variable is captured directly to check whether the player's display name contains `§k`, which is the obfuscation marker injected by `MixinServerCommonPacketListenerImpl`.
  - When obfuscated, the face draw call is simply skipped — no placeholder is drawn.
  - Non-obfuscated players, staff, whitelisted players, and always-visible players are unaffected.

---

### Changed

* **`MixinEntityRenderer`:** Completely rewritten.
  - Added `@Inject HEAD cancellable = true` → cancels `renderNameTag` entirely when `ClientNametagConfig.shouldHideNametags()` is true (global hide toggle).
  - Added `@Inject HEAD` → captures current entity into `rpessentials$currentEntity`.
  - Added `@Inject RETURN` → clears `rpessentials$currentEntity`.
  - Added `@ModifyArg ordinal=0 index=7` → forces `Font.DisplayMode.NORMAL` (depth test / block occlusion).
  - Added `@ModifyArg ordinal=0 index=0` and `@ModifyArg ordinal=1 index=0` → replaces the rendered `Component` with the server nickname. Never returns `null` (would crash `drawInBatch`) — falls back to `original` if `rpessentials$resolveNickname` returns null.
  - All injections use `remap = false` and the NeoForge 1.21.1 method signature `...MultiBufferSource;IF)V` (with the extra `float partialTick` parameter).

* **`ClientNametagRenderer`:** Rewritten to use `ClientNametagCache` (replaces the removed `ClientNametagConfig` player map).
  - Handles `hideNametags` check via `RpEssentialsConfig.HIDE_NAMETAGS`.
  - Sets `event.setContent()` with the nickname + prefix from cache.
  - Returns early (does not override content) if cache has no entry yet for the player — avoids showing stale data.

* **`ClientNametagConfig`:** Rebuilt as a minimal class — stores only the `hideNametags` boolean received via `HideNametagsPacket`. All advanced nametag config fields removed.

* **`NetworkHandler`:** Restored `HideNametagsPacket` and `SyncNametagDataPacket` registrations that had been accidentally dropped. All GUI admin packets also restored.

* **`RpEssentialsEventHandler`:** Nametag sync logic moved entirely inside the `CompletableFuture` block (500ms delay). Now sends data of all currently online players to the newly joined player in addition to broadcasting the new player's data to everyone.

* **`RpEssentialsConfig`:** Removed unused advanced nametag config fields (`NAMETAG_ADVANCED_ENABLED`, `NAMETAG_FORMAT`, `NAMETAG_OBFUSCATION_DISTANCE`, `NAMETAG_RENDER_DISTANCE`, `NAMETAG_HIDE_BEHIND_BLOCKS`, `NAMETAG_SHOW_WHILE_SNEAKING`, `NAMETAG_STAFF_ALWAYS_SEE_REAL`, `NAMETAG_OBFUSCATION_ENABLED`). Only `HIDE_NAMETAGS` (in `[Obfuscation Settings]`) is kept.

* **`RpEssentialsCommands`:** Removed all `/rpessentials config set nametag*` commands that referenced the now-deleted config fields.

---

### Removed

* `NametagSyncPacket.java` — replaced by the already-existing `SyncNametagDataPacket`.
* `NametagSyncHelper.java` — logic moved directly into `RpEssentialsEventHandler`.
* `NametagFormatter.java` — formatting now handled inline in `MixinEntityRenderer` and `ClientNametagRenderer`.
* `NametagConfig.java` — dedicated nametag config file removed; only `HIDE_NAMETAGS` survives in `rpessentials-core.toml`.
* The `rpessentials-nametag.toml` config file is no longer generated. Existing files can be deleted safely.

---

### Fixed

* **Nametag visible through blocks** — Fixed by switching `Font.DisplayMode` from `SEE_THROUGH` to `NORMAL`, activating the GPU depth test (same technique as Realistic Nametag mod).
* **Server nickname not shown on nametag** — Fixed by reading from `ClientNametagCache` (server data) instead of falling back to `original` (which contained the locally injected nickname from `MixinServerPlayer`).
* **`NullPointerException` in `Font.drawInBatch`** — Fixed by ensuring `@ModifyArg` handlers never return `null`; they now fall back to `original` when `rpessentials$resolveNickname` returns null (e.g. for the local player or non-player entities).
* **Players already online not synced to new joiner** — Fixed by sending `SyncNametagDataPacket` for each online player to the newly connected player in `RpEssentialsEventHandler`.
* **Player head visible in tab list for obfuscated players** — Fixed via `MixinPlayerTabOverlay`, which now skips the `PlayerFaceRenderer.draw()` call for any player whose display name contains the `§k` obfuscation marker, preventing skin-based identification of obfuscated players.

---

### Migration Notes

* No breaking changes for existing servers.
* `rpessentials-nametag.toml` is no longer loaded or generated — delete it from `config/rpessentials/` if present.
* All existing `/rpessentials config set nametag*` commands have been removed. Use `hideNametags` in `rpessentials-core.toml` or `/rpessentials config set hideNametags true/false` to control nametag visibility.
* Clients connecting to a 4.1.1 server must also run 4.1.1 — the packet registry version was bumped.

## [4.1.0]

**Admin GUI System — Two new in-game interfaces for server staff to manage professions and player RP profiles without editing config files.**

---

**Added**

* **Admin GUI — Profession Editor:** New in-game interface for creating and editing professions.
  - Browse all existing professions in a scrollable left-panel list with item count indicator.
  - Create new professions or edit existing ones with live preview.
  - Fields: ID (locked after creation), display name, color selector.
  - Color selector displays each option in its own Minecraft color with bold highlight on the selected one.
  - Live name preview rendered in the selected color next to the color buttons.
  - Per-profession restriction overrides split into four tabs: Crafts, Blocs, Items, Équipement.
  - Dynamic autocompletion for restriction entries, populated from `BuiltInRegistries.ITEM` and `BuiltInRegistries.BLOCK` — compatible with all loaded mods.
  - Wildcard entries (e.g. `minecraft:*_sword`) fully supported.
  - Scroll indicator on the profession list shows remaining hidden entries: `▼ (N de plus)`.
  - Changes saved immediately to `rpessentials-professions.toml` on disk.

* **Admin GUI — RP Profile Manager:** New in-game interface for configuring a player's RP profile in one click.
  - Lists all currently connected players with their active nickname (if any).
  - Select a player to load their current nickname, role, and primary license.
  - Set nickname with color selector (10 colors, live preview with `→ colored name`).
  - Set role via free-text field or one-click shortcut buttons built from the configured roles list.
  - Select primary profession with `◀ / ▶` navigation and `N/Total` counter.
  - Apply button sends all three changes to the server simultaneously.
  - Scroll support for large player lists with `▼ (N de plus)` indicator.

* **Keybindings:** Two configurable key mappings added under the `Oneria RP` category in Options → Controls.
  - `key.rpessentials.open_profession_gui` — Open Profession Editor (no default key).
  - `key.rpessentials.open_player_profile_gui` — Open RP Profile Manager (no default key).
  - No default bindings to avoid conflicts — staff assign their own keys.

* **New Packets (6 total):**
  - `RequestOpenGuiPacket` (Client→Server) — Staff keypress triggers a request; server validates `isStaff()` before responding.
  - `OpenProfessionGuiPacket` (Server→Client) — Sends full profession list with all override data.
  - `OpenPlayerProfileGuiPacket` (Server→Client) — Sends online player list, available professions, and available roles.
  - `SaveProfessionPacket` (Client→Server) — Saves a created or modified profession to config.
  - `SetPlayerProfilePacket` (Client→Server) — Applies nickname, role, and license to a target player.
  - All packets validated server-side with `isStaff()` — client cannot bypass the permission check.

* **New Classes:**
  - `RpKeyBindings` — Key mapping definitions, registered via `modEventBus.addListener()`.
  - `RpClientTickHandler` — Client tick handler detecting key presses and sending request packets.
  - `ClientGuiOpener` — `@OnlyIn(Dist.CLIENT)` indirection class to open Screens from packet handlers without loading client classes on the server.
  - `ProfessionEditorScreen` — Full profession editor GUI.
  - `PlayerProfileScreen` — Full RP profile manager GUI.
  - All five packet classes under `net.rp.rpessentials.network`.

* **Lang keys** (add to `fr_fr.json` and `en_us.json`):
  - `key.categories.rpessentials`
  - `key.rpessentials.open_profession_gui`
  - `key.rpessentials.open_player_profile_gui`

---

**Fixed**

* **`RpEssentialsPermissions` — Server crash on login when LuckPerms is absent:**
  - `checkStaffStatus()` was calling `LuckPermsProvider.get()` inside a `catch (Exception e)` block.
  - `NoClassDefFoundError` is a `java.lang.Error`, not an `Exception` — it was never caught, causing an unhandled crash that killed the server on every player login.
  - Fixed by adding an explicit `catch (NoClassDefFoundError e)` before the existing exception catches.
  - LuckPerms imports removed from the class header and replaced with fully-qualified references inside the method body, preventing the classloader from attempting to resolve LuckPerms classes at startup.

* **Profession GUI — Config not persisted after save:**
  - `SaveProfessionPacket` was calling `configValue.set()` without calling `configValue.save()`.
  - In NeoForge, `.set()` only updates the in-memory value — `.save()` is required to write the change to the `.toml` file on disk.
  - All five `ConfigValue` writes (`PROFESSIONS`, `PROFESSION_ALLOWED_CRAFTS`, `PROFESSION_ALLOWED_BLOCKS`, `PROFESSION_ALLOWED_ITEMS`, `PROFESSION_ALLOWED_EQUIPMENT`) now call both `.set()` and `.save()` via the new `setAndSave()` helper.

* **GUI Screens — All fields reset on every button click:**
  - All mutable form state is now stored in instance variables (`stateNick`, `stateName`, `stateRole`, `stateColorIndex`, etc.).
  - `EditBox` widgets use `setResponder()` to update state on each keystroke without triggering a full rebuild.
  - `rebuild()` is called only from button click handlers — never from `setResponder()`.
  - Fields are restored from state on every `init()` call, so clicking any button no longer clears typed text.

* **GUI Screens — Blur effect applied over the interface:**
  - `renderBackground()` from `Screen` was being called, which applies Minecraft's background blur effect on top of all GUI content.
  - Fixed by overriding `renderBackground()` with an empty body in both screens, and replacing the call in `render()` with a manual `g.fill(0, 0, width, height, 0x99000000)`.

* **Keybinding — Constructor error `Cannot resolve constructor 'KeyMapping(String, Type, Key, String)'`:**
  - `InputConstants.UNKNOWN` is a `Key` object, not an `int`.
  - Fixed by using `InputConstants.UNKNOWN.getValue()` to pass the underlying `int` to the `KeyMapping` constructor.

* **Keybinding — Category and key names displayed as raw translation keys:**
  - Lang keys `key.categories.rpessentials`, `key.rpessentials.open_profession_gui`, and `key.rpessentials.open_player_profile_gui` were missing from the language files.

* **`@EventBusSubscriber(bus = Bus.MOD/GAME)` deprecation warnings:**
  - `bus = EventBusSubscriber.Bus.MOD` and `Bus.GAME` are deprecated since NeoForge 1.21.1.
  - `RpKeyBindings` no longer uses `@EventBusSubscriber` — `RegisterKeyMappingsEvent` is now registered via `modEventBus.addListener(RpKeyBindings::onRegisterKeyMappings)` in the `RpEssentials` constructor.
  - `RpClientTickHandler` retains `@EventBusSubscriber` but without the `bus` parameter (GAME bus is the default).

* **`PlayerProfileScreen` — Compile error `package net.rp.rpessentials.RpEssentialsConfig does not exist`:**
  - `PlayerProfileScreen` is `@OnlyIn(Dist.CLIENT)` and cannot access server-side config classes.
  - Available roles are now sent by the server inside `OpenPlayerProfileGuiPacket` (alongside professions and player data) and passed to the screen via constructor.
  - `RpEssentialsConfig.ROLES` is read exclusively in `RequestOpenGuiPacket.handlePlayerProfileGui()`, which runs on the server thread.

---

**Technical**

* **Enhanced Classes:**
  - `NetworkHandler` — Five new packet registrations (two `playToServer`, three `playToClient`).
  - `RpEssentials` — Added `modEventBus.addListener(RpKeyBindings::onRegisterKeyMappings)`.
  - `RpEssentialsPermissions` — `checkStaffStatus()` rewritten with three-tier catch (`NoClassDefFoundError`, `IllegalStateException`, `Exception`) and fully-qualified LuckPerms references.
  - `SaveProfessionPacket` — New `setAndSave()` helper ensures every `ConfigValue` write is immediately persisted to disk.
  - `SetPlayerProfilePacket` — `applyRole()` extracted as a private method, mirrors the logic of `/rpessentials setrole` exactly.
  - `OpenPlayerProfileGuiPacket` — Added `List<String> availableRoles` field, serialized in the existing `StreamCodec`.

**Security**

* All five new packets validate `RpEssentialsPermissions.isStaff()` server-side before processing.
* Non-staff players receive no response and no error message — the GUI system is invisible to them.
* Config writes are only possible via server-side packet handlers — the client never writes directly to config.

**Migration Notes**

* No breaking changes — fully backward compatible with 4.0.1.
* No new config files.
* Add the three lang keys above to your `fr_fr.json` / `en_us.json` if you use custom language files.
* Clients connecting to a 4.1.0 server must also run 4.1.0 (new packet IDs).

## [4.0.1] 

**Bug Fixes & English Translation Pass + Updated the in-game logo of the mod**

### Fixed

* **Welcome Message — Placeholders Not Replaced:** `{player}` and `{nickname}` were never substituted in welcome lines. The code was using `%player%` (legacy format) while the config defined `{player}`. Both placeholders are now correctly replaced.
  - `{player}` → MC username
  - `{nickname}` → RP nickname (falls back to MC username if no nickname is set)
  - Affected file: `RpEssentialsEventHandler.java`

* **Death RP Messages — Wrong Placeholder Format:** All Death RP message handlers were using `%..%` placeholders while every other system in the mod uses `{..}`. This caused death messages, toggle notifications, and global broadcasts to display raw placeholder text instead of the actual values.
  - `%player%` → `{player}`, `%realname%` → `{realname}`, `%staff%` → `{staff}` in all `.replace()` calls
  - Affected file: `DeathRPManager.java`

* **Wrong Method Call in `onPlayerLogout`:** `RpEssentialsPermissions.clearCacheForPlayer()` was called but does not exist. Replaced with the correct `RpEssentialsPermissions.invalidateCache(UUID)`.
  - Affected file: `RpEssentialsEventHandler.java`

### Changed

* **Full English Translation — Config Default Values:** All remaining French strings in config default values have been translated to English.

  **`RpEssentialsConfig.java` — DeathRP section:**
  | Before | After |
  |---|---|
  | `"&6[Mort RP] &fVotre mort RP a ete &aactivee..."` | `"&6[Death RP] &fYour RP death has been &aenabled..."` |
  | `"&6[Mort RP] &fVotre mort RP a ete &cdesactivee..."` | `"&6[Death RP] &fYour RP death has been &cdisabled..."` |
  | `"&6[Mort RP] &fLe systeme de mort RP a ete &aactive &fpar %staff%."` | `"&6[Death RP] &fThe Death RP system has been &aenabled &fby {staff}."` |
  | `"&6[Mort RP] &fLe systeme de mort RP a ete &cdesactive &fpar %staff%."` | `"&6[Death RP] &fThe Death RP system has been &cdisabled &fby {staff}."` |
  | `"&c[Mort RP] &f%player% &7(%realname%)..."` | `"&c[Death RP] &f{player} &7({realname})..."` |

  **`ProfessionConfig.java` — Messages section:**
  | Before | After |
  |---|---|
  | `"§c✘ Vous ne pouvez pas crafter cet objet ! §7Métier requis: §e{profession}"` | `"§c✘ You cannot craft this item. §7Required profession: §e{profession}"` |
  | `"§c✘ Vous ne pouvez pas casser ce bloc ! §7Métier requis: §e{profession}"` | `"§c✘ You cannot break this block. §7Required profession: §e{profession}"` |
  | `"§c✘ Vous ne pouvez pas utiliser cet objet ! §7Métier requis: §e{profession}"` | `"§c✘ You cannot use this item. §7Required profession: §e{profession}"` |
  | `"§c✘ Vous ne pouvez pas équiper cet objet ! §7Métier requis: §e{profession}"` | `"§c✘ You cannot equip this item. §7Required profession: §e{profession}"` |

  **`RpEssentialsCommands.java` — `config status` output:**
  | Before | After |
  |---|---|
  | `§7Mort RP` | `§7Death RP` |
  | `§eMort RP global` | `§eGlobal enabled` |
  | `§eRetrait whitelist` | `§eWhitelist removal` |
  | `§eSon de mort` | `§eDeath sound` |

### Technical

* **Modified Files:**
  - `RpEssentialsEventHandler.java` — Welcome placeholder fix (`%player%` → `{player}`, added `{nickname}`), logout method fix (`clearCacheForPlayer` → `invalidateCache`)
  - `DeathRPManager.java` — All `.replace()` calls updated from `%..%` to `{..}` format, internal log comments translated to English
  - `RpEssentialsConfig.java` — 5 French default strings in `[DeathRP]` section translated and placeholder format unified
  - `ProfessionConfig.java` — 4 French default strings in `[Messages]` section translated
  - `RpEssentialsCommands.java` — 4 French labels in `showStatus()` translated

### Migration Notes

* **No breaking changes** — fully backward compatible with 4.0.0.
* **Existing config files are not affected** — default value changes only apply to new installations or if a key is missing from an existing config. To update Death RP messages on an existing server, edit the relevant keys in `rpessentials-core.toml` under `[DeathRP.deathEvent]`, `[DeathRP.playerToggle]`, and `[DeathRP.globalToggle]`. To update profession restriction messages, edit `rpessentials-professions.toml` under `[Messages]`.
* Clients connecting to a 4.0.1 server can still run 4.0.0 — no packet changes.

## [4.0.0]

**⚠ Breaking Change:** The mod ID has changed from `oneriaserverutilities` to `rpessentials`. Automatic migration is included — no manual action required on first launch.

---

**Added**

* **Per-Day Schedule System:** The schedule system now supports individual opening/closing times per day of the week.
  - Each day (`MONDAY` through `SUNDAY`) has its own `enabled`, `open`, and `close` fields.
  - Disabled days are treated as fully closed.
  - `/rpessentials config set scheduleDay <DAY> <open|close|enabled> <value>` — live update without restart.
  - `canPlayerJoin()` now displays the next open day and its hours in the kick message. Placeholders: `{day}`, `{open}`, `{close}`.
  - `/rpessentials schedule` and `/schedule` now display the full week at a glance with the current day highlighted.

* **Death Hours:** New optional schedule layer that activates RP death during configured time slots, independently of the global Death RP toggle.
  - Configurable via `[Death Hours]` section in `rpessentials-schedule.toml`.
  - Supports multiple slots and cross-midnight ranges.
  - When enabled, `isDeathRPEnabled()` checks the current time before applying the global state.
  - Disabled by default.

* **HRP Hours:** New optional schedule layer for HRP (out-of-roleplay) period management.
  - Two tiers: tolerated (noted but not punished) and allowed (fully free).
  - Broadcast message sent once per slot start to all connected players.
  - Configurable display mode: `CHAT`, `ACTION_BAR`, `TITLE`, `IMMERSIVE`.
  - Disabled by default — entirely ignored when `enableHrpHours = false`.

* **Auto-Unwhitelist:** Automatic removal of inactive players from the whitelist.
  - Configurable inactivity threshold (days).
  - Runs once per day at midnight.
  - Requires `enableLastConnection = true`.
  - Staff members online at the time receive a clickable cancel button to immediately re-whitelist the player.
  - Optional extra commands executed per removed player. Placeholders: `{player}`, `{uuid}`.
  - Disabled by default.

* **Vanilla Tag Auto-Management on License:** When a license is given or revoked, the corresponding vanilla `/tag` is automatically added or removed.
  - Tag name = profession ID. No configuration required.

* **`/rpessentials setrole`:** New command to assign a role to a player.
  - Removes all existing role tags, adds the new tag, and sets the corresponding LuckPerms group.
  - Roles configurable in `rpessentials-core.toml` under `[Roles]`. Format: `roleId;lpGroup`.
  - Autocompletion of available roles.
  - No recompilation required to add or modify roles.
  - Requires OP level 3.
  - Replaces `commandadmin.js` from KubeJS.

* **`/warn` — Player-First Autocomplete:** `/warn info` and `/warn remove` now accept a player name as the first argument, followed by a warn ID.
  - Autocompletion step 1: only players who have at least one warn are suggested.
  - Autocompletion step 2: only warn IDs belonging to the selected player are suggested, with the reason shown as tooltip.
  - Existing handlers `warnInfo` and `warnRemove` are reused unchanged — only the command tree structure changed.

**Improved**

* **`RpEssentials.onServerTick()`:**
  - Added `WorldBorderManager.tick()` — was missing, zones were completely silent.
  - Added `TempLicenseExpirationManager.tickMidnightSweep()` — was missing, RP license expiration was never triggered.
  - Added `LastConnectionManager.tickAutoUnwhitelist()` — new.
  - Added `CraftingAndArmorRestrictionEventHandler.cleanupCaches()` every 400 ticks — was missing.
  - `tickCounter` increments at the end of the method to ensure all modulo conditions fire correctly on tick 0.

* **`ScheduleConfig`:**
  - Replaced single `openingTime`/`closingTime` pair with per-day blocks.
  - Added `[Death Hours]` and `[HRP Hours]` sections.
  - Welcome sound volume range extended to 10.0 to match other sound configs.
  - All message placeholders unified: `{open}`, `{close}`, `{day}`, `{minutes}`.

* **`RpEssentialsScheduleManager`:**
  - Full rewrite. Now parses a `Map<DayOfWeek, DaySchedule>` at reload.
  - `isServerOpen()` checks the current day against the map.
  - `canPlayerJoin()` resolves and displays the next open day.
  - `getTimeUntilNextEvent()` walks forward up to 7 days to find the next opening.
  - HRP notification logic (`tickHrpNotifications`) is internal to `tick()` — no external call needed.
  - `getSchedules()` exposed for display in `/rpessentials schedule`.
  - `isInSlot()` public utility for cross-midnight time range checking, shared with Death Hours and HRP Hours.

* **`giveLicense()` / `revokeLicense()`:**
  - Added automatic vanilla tag management (`tag <player> add/remove <professionId>`).

**Technical**

* **New Classes:**
  - `NametagConfig` — Server-side nametag config (`rpessentials-nametag.toml`).
  - `SyncNametagDataPacket` — Server→client packet carrying display name, prefix, suffix, profession, isStaff.
  - `ClientNametagCache` — Thread-safe client-side cache for nametag data received via packet.
  - `NametagOcclusionCache` — Per-UUID raycast result cache with 50ms TTL.
  - `NametagFormatter` — Token resolution for nametag format strings.
  - `NametagEventHandler` — `@EventBusSubscriber(Dist.CLIENT)`, handles `RenderNameTagEvent`.

* **Enhanced Classes:**
  - `RpEssentials` — Registers `NametagConfig.SPEC`, fixed `onServerTick()` (see Improved).
  - `RpEssentialsConfig` — Added `[Roles]` section.
  - `ScheduleConfig` — Full rewrite (see Improved).
  - `RpEssentialsScheduleManager` — Full rewrite (see Improved).
  - `ModerationConfig` — Added `[Auto Unwhitelist]` section (`autoUnwhitelistEnabled`, `autoUnwhitelistDays`, `autoUnwhitelistExtraCommands`).
  - `LastConnectionManager` — Added `tickAutoUnwhitelist()` with staff notification and clickable undo button.
  - `RpEssentialsCommands` — Added `/setrole`, `/warn info <player> [id]`, `/warn remove <player> <id>`, `scheduleDay` config setter. Removed `setOpeningTime`/`setClosingTime` (replaced by `setDayTime`/`setDayEnabled`).
  - `NetworkHandler` — Registered `SyncNametagDataPacket`.
  - `NicknameManager` — `setNickname()`/`removeNickname()` now broadcast `SyncNametagDataPacket` to all players.
  - `LicenseManager` — `addLicense()`/`removeLicense()` now broadcast `SyncNametagDataPacket` to all players.
  - `ClientEventHandler` — Resets `ClientNametagCache` and `NametagOcclusionCache` on disconnect.
  - `DeathRPManager` — `isDeathRPEnabled()` now checks Death Hours before applying the global state.
  - `RpEssentialsEventHandler` — Broadcasts `SyncNametagDataPacket` for all online players on login.

* **Data Storage:**
  - No new files. Data directory path changed from `world/data/oneriamod/` to `world/data/rpessentials/` (migration automatic).

* **Removed:**
  - `commandadmin.js` (KubeJS) — replaced by `/rpessentials setrole`.

**Configuration**

* **New File: `rpessentials-nametag.toml`**

| Section | Key | Default | Description |
|---|---|---|---|
| `[Behaviour]` | `enabled` | `false` | Master switch |
| `[Behaviour]` | `hideBehindBlocks` | `true` | Block occlusion raycast |
| `[Obfuscation]` | `obfuscationEnabled` | `true` | Distance obfuscation |
| `[Obfuscation]` | `obfuscationDistance` | `10.0` | Distance threshold (blocks) |
| `[Obfuscation]` | `obfuscationColor` | `&8` | Color of obfuscated name |
| `[Obfuscation]` | `obfuscationLength` | `-1` | Fixed length (-1 = real name length) |
| `[Format]` | `format` | `$prefix$name` | Readable format |
| `[Format]` | `formatObfuscated` | `$obfuscated` | Obfuscated format |
| `[Rendering]` | `renderDistance` | `-1.0` | Max render distance (-1 = vanilla) |
| `[Rendering]` | `showWhileSneaking` | `false` | Show nametag while sneaking |
| `[Staff]` | `staffAlwaysSeeReal` | `true` | Staff bypass all restrictions |

* **New Section: `[Roles]` in `rpessentials-core.toml`**

| Key | Default | Description |
|---|---|---|
| `roles` | `["admin;admin", "modo;modo", "builder;builder", "joueur;joueur"]` | Role definitions (`roleId;lpGroup`) |

* **New Section: `[Auto Unwhitelist]` in `rpessentials-moderation.toml`**

| Key | Default | Description |
|---|---|---|
| `autoUnwhitelistEnabled` | `false` | Enable auto-unwhitelist |
| `autoUnwhitelistDays` | `30` | Days of inactivity threshold |
| `autoUnwhitelistExtraCommands` | `[]` | Extra commands on removal (`{player}`, `{uuid}`) |

* **New Sections in `rpessentials-schedule.toml`**

  - `[Days.MONDAY]` through `[Days.SUNDAY]` — each with `enabled`, `open`, `close`.
  - `[Death Hours]` — `deathHoursEnabled`, `deathHoursSlots`.
  - `[HRP Hours]` — `enableHrpHours`, `hrpToleratedSlots`, `hrpAllowedSlots`, `hrpToleratedMessage`, `hrpAllowedMessage`, `hrpMessageMode`.

**Migration Notes**

* **Fully automatic** — `ConfigMigrator` handles all four migration phases on first launch:
  - Phase 1: `oneriaserverutilities-server.toml` → `config/oneria/oneria-*.toml` (v1/v2).
  - Phase 2: `config/oneria-professions.toml` → `config/oneria/` (v2 root).
  - Phase 3: `config/oneria/oneria-*.toml` → `config/rpessentials/rpessentials-*.toml` (v3.x).
  - Phase 4: `world/data/oneriamod/` → `world/data/rpessentials/` (all versions, triggered on `ServerStartingEvent`).
* All original files are backed up as `.migrated.bak` — nothing is deleted.
* `rpessentials-schedule.toml` is regenerated with new per-day structure. Previous `openingTime`/`closingTime` values are not migrated — set the new per-day fields manually after first launch.
* The new `rpessentials-nametag.toml` is generated automatically with all defaults on first start.
* Clients connecting to a v4.0.0 server must also run v4.0.0 — packet IDs changed with the modid rename.

## [3.2.0] - 2026-03-14

**The mod is now fully translated into English. Every player-facing message is also configurable via a new dedicated config file.**

**Added**

* **Full English Translation:** Every player-facing message in the mod has been translated to English — this was long overdue.
  - All command feedback, warn notifications, private messaging prompts, last connection output, Death RP status, profession restriction messages, whois results, help menu, and player list are now in English.
  - The `"Hors-ligne"` fallback in `/whois`, `"Aucun joueur avec le nickname"`, `"Cliquer pour répondre"`, `"[MP] Vous écrivez à"`, and every other French string have been replaced.
  - The default value of `WARN_JOIN_MESSAGE` in `oneria-moderation.toml` is now in English for new installations.

* **New Config File — `oneria-messages.toml`:** All translated messages are exposed as configurable values.
  - Server admins can customize or re-translate every message without recompiling the mod.
  - Fully supports `§` and `&` color codes in all values.
  - Reloadable at runtime with `/oneria config reload` — no restart required.
  - Generated automatically on first server start under `config/oneria/oneria-messages.toml`.
  - Organized into clear sections: `[System]`, `[Private Messaging]`, `[Warn System]`, `[Last Connection]`, `[Death RP]`, `[Whois]`, `[Player List]`, `[Help]`, `[Profession Restrictions]`.

**Technical**

* **New Classes:**
  - `MessagesConfig` — NeoForge `ModConfigSpec`-based config class exposing all user-facing strings as `ConfigValue<String>`. Includes `get(configValue, replacements...)` and `formatDuration(minutes)` helpers for placeholder substitution and duration formatting.

* **Enhanced Classes:**
  - `RpEssentials` — Registers `MessagesConfig.SPEC` under `oneria/oneria-messages.toml`.
  - `OneriaCommands` — All French hardcoded strings replaced with `MessagesConfig.get(...)` calls across `warnSystemCheck()`, `updateConfigString()`, `updateConfigDouble()`, `showHelp()`, `playerList()`, `whoisCommand()`, `lastConnectionPlayer()`, `lastConnectionList()`, `warnAdd()`, `warnTemp()`, `warnRemove()`, `warnClear()`, `warnPurge()`, `myWarn()`, `displayWarnList()`, `warnInfo()`, `checkLicense()`, `deathRpSetGlobal()`, `deathRpSetPlayer()`, `deathRpResetPlayer()`, `deathRpStatus()`. All `config set deathRp*` labels also anglicised.
  - `OneriaMessagingManager` — `"Cliquer pour répondre"`, `"[MP] Vous écrivez à"`, `"[MP] ... vous écrit"`, `"[MP] Vous n'avez personne à qui répondre."`, `"[MP] Ce joueur n'est plus connecté."` all replaced with `MessagesConfig` calls.
  - `ProfessionRestrictionManager` — French fallback strings in `getCraftBlockedMessage()`, `getBlockBreakBlockedMessage()`, `getItemUseBlockedMessage()`, `getEquipmentBlockedMessage()`, and `getRequiredProfessions()` replaced with `MessagesConfig` calls.
  - `ModerationConfig` — Default value of `WARN_JOIN_MESSAGE` updated to English.

**Configuration**

* **New File: `config/oneria/oneria-messages.toml`**

| Section | Keys |
|---|---|
| `[System]` | `configNotLoaded`, `configUnavailable`, `configNotBuilt`, `configUpdated`, `commandPlayerOnly` |
| `[Private Messaging]` | `hoverReply`, `toSender`, `fromTarget`, `noOneToReply`, `targetOffline`, `consoleTo`, `consoleFrom` |
| `[Warn System]` | `receivedPermanent`, `receivedTemporary`, `notFound`, `removeFailed`, `removedPlayer`, `clearedPlayer`, `systemDisabled`, `systemDisabledConfig`, `listHeader`, `listNone`, `listNoneSelf`, `listNoneStaff`, `purgeDone`, `infoHeader`, label keys, type/tag keys, duration format keys |
| `[Last Connection]` | `disabled`, `playerNotFound`, `noData`, `noDataList`, `online`, `offline`, `unknown`, box label keys, `listHeader` |
| `[Death RP]` | `configUnavailable`, `globalEnabled`, `globalDisabled`, `playerEnabled`, `playerDisabled`, `overrideReset`, status display keys |
| `[Whois]` | `notFound`, `resultsHeader` |
| `[Player List]` | `header` |
| `[Help]` | All help menu line keys |
| `[Profession Restrictions]` | Fallback message keys, `noneAvailable`, `systemNotInit`, `hasLicense`, `noLicense` |

**Migration Notes**

* No breaking changes — fully backward compatible with 3.1.1.
* The new `oneria-messages.toml` file is generated automatically on first start — no manual action required.
* All existing config files (`oneria-core.toml`, `oneria-chat.toml`, etc.) are unchanged.
* Servers already running 3.1.1 will retain their `WARN_JOIN_MESSAGE` French value from their existing `oneria-moderation.toml` — only new installations get the English default. To update, edit the `joinMessage` key in `oneria-moderation.toml` manually.

## [3.1.1] - 2026-03-12

**Added**

* **Death RP System:** New system allowing staff to mark players as subject to permanent death (RP perma-death).
  - When a marked player dies, the vanilla death message is completely suppressed and replaced by a fully configurable custom message broadcast to all online players.
  - Suppression works reliably in both singleplayer and multiplayer via Mixin `@Redirect` on `PlayerList.broadcastSystemMessage()` inside `ServerPlayer.die()` — the player's death itself is never cancelled, only the broadcast.
  - A configurable sound is played to all online players on death.
  - Optional automatic whitelist removal on death.
  - **Global toggle:** `/oneria deathrp enable <true|false>` — enables or disables the system for all players without an individual override. Broadcasts a configurable message and sound to all online players when toggled.
  - **Individual override:** `/oneria deathrp player <player> enable <true|false>` — sets a per-player override, taking priority over the global state. Sends a configurable message and sound to the target player only.
  - **Override reset:** `/oneria deathrp player <player> reset` — removes the individual override; the player then follows the global state again.
  - **Status command:** `/oneria deathrp status` — displays the current global state, whitelist removal setting, and the full list of individual overrides with player names.
  - All four display modes supported for notification messages: `CHAT`, `ACTION_BAR`, `TITLE`, `IMMERSIVE` (with automatic fallback to `ACTION_BAR` if ImmersiveMessages is absent client-side).
  - Separate configurable messages and sounds for global activation vs. deactivation, and for individual activation vs. deactivation.
  - Individual overrides persisted in `world/data/oneriamod/deathrp.json` — `UUID (McUsername)` key format, async save, survives server restarts.
  - All commands require OP level 2.

**Technical**

* **New Classes:**
  - `DeathRPManager` — Core manager: in-memory state, JSON persistence (lazy init, async save, retrocompatible UUID key format), death handling, toggle notifications, sound broadcasting, and `sendMessageToPlayer()` utility with all four display modes.
  - `MixinDeathMessage` — `@Redirect` mixin on `ServerPlayer.die()` intercepting the single `broadcastSystemMessage()` call to suppress the vanilla death message for marked players without affecting the death itself.

* **Enhanced Classes:**
  - `OneriaConfig` — Added 19 new config entries in a dedicated `[DeathRP]` section (global enabled, whitelist remove, death message, death sound, individual toggle messages/modes/sounds, global toggle messages/modes/sounds).
  - `OneriaCommands` — Added `/oneria deathrp` subcommand tree (4 commands). Added `updateConfigString()` and `updateConfigDouble()` helper methods. Added all DeathRP keys to `/oneria config set`.

* **New Mixin:** `MixinDeathMessage` registered in `oneria.mixins.json`.

**Configuration**

* **New Section: `[DeathRP]` in `oneria-core.toml`**

| Clé | Défaut | Description |
|---|---|---|
| `globalEnabled` | `false` | Activation globale du système |
| `whitelistRemove` | `false` | Retirer de la whitelist à la mort |
| `deathMessage` | `"&c[Mort RP] &f%player%..."` | Message de mort (`%player%`, `%realname%`) |
| `deathSound` | `"minecraft:entity.wither.death"` | Son joué à tous à la mort |
| `deathSoundVolume` | `1.0` | Volume du son de mort |
| `deathSoundPitch` | `1.0` | Pitch du son de mort |
| `playerToggle.enableMessage` | `"&6[Mort RP] ..."` | Message d'activation individuelle |
| `playerToggle.enableMessageMode` | `"CHAT"` | Mode d'affichage (CHAT/ACTION_BAR/TITLE/IMMERSIVE) |
| `playerToggle.disableMessage` | `"&6[Mort RP] ..."` | Message de désactivation individuelle |
| `playerToggle.disableMessageMode` | `"CHAT"` | Mode d'affichage |
| `playerToggle.toggleSound` | `"minecraft:block.note_block.pling"` | Son de toggle individuel |
| `globalToggle.enableMessage` | `"&6[Mort RP] ..."` | Message d'activation globale (`%staff%`) |
| `globalToggle.enableMessageMode` | `"CHAT"` | Mode d'affichage |
| `globalToggle.disableMessage` | `"&6[Mort RP] ..."` | Message de désactivation globale (`%staff%`) |
| `globalToggle.disableMessageMode` | `"CHAT"` | Mode d'affichage |
| `globalToggle.globalToggleSound` | `"minecraft:ui.toast.challenge_complete"` | Son de toggle global |

Tous ces paramètres sont modifiables en live via `/oneria config set <clé> <valeur>` sans redémarrage.

**Migration Notes**

* Aucun changement cassant — entièrement rétrocompatible avec 3.1.0.
* Le système est désactivé par défaut (`globalEnabled = false`).
* Aucun joueur n'est marqué au démarrage — les overrides individuels sont vides jusqu'à usage explicite des commandes.

## [3.1.0] - 2026-03-08

**Added**

* **Last Connection Tracking:**
  - Automatic recording of each player's last login and logout times.
  - Data stored in `world/data/oneriamod/lastconnection.json` — `UUID (McUsername)` key format, consistent with all other mod data files.
  - Async save via `CompletableFuture`, synchronous load on startup.
  - Login is recorded immediately on connection; logout is recorded on disconnection.
  - Staff commands:
    - `/oneria lastconnection <player>` — displays a player's last login, last logout and current online status.
    - `/oneria lastconnection list [count]` — lists the N most recent connections sorted by descending date (default: 20).
  - Fully configurable in `oneria-moderation.toml`, new `[Last Connection]` section:
    - `enableLastConnection` — enable/disable the entire tracking system.
    - `trackLogout` — toggle logout time recording independently.
    - `dateFormat` — Java `SimpleDateFormat` pattern used for both storage and display.

* **Warn System:**
  - Full staff warning system with permanent and temporary warns.
  - Data stored in `world/data/oneriamod/warns.json` — auto-incremental integer IDs, recalculated from the current max after every deletion to avoid gaps and collisions.
  - Warned player is notified immediately in chat with the reason, duration, and an invite to run `/mywarn`.
  - Configurable staff broadcast on warn add and warn remove.
  - Active warn count notified to the player on every login (configurable message with `{count}` placeholder).
  - Optional automatic purge of expired temp-warns on player login.
  - Staff commands (requires `isStaff`):
    - `/oneria warn add <player> <reason>` — issue a permanent warn.
    - `/oneria warn temp <player> <minutes> <reason>` — issue a temporary warn with configurable max duration.
    - `/oneria warn remove <warnId>` — remove a specific warn; notifies the player if online.
    - `/oneria warn list [player]` — list all warns, or all warns for a specific player.
    - `/oneria warn info <warnId>` — show full details of a warn (issuer, reason, date, remaining time).
    - `/oneria warn clear <player>` — remove all warns for a player at once; notifies the player if online.
    - `/oneria warn purge` — manually purge all expired temp-warns.
  - Player command (available to all):
    - `/mywarn` — display own active warns with reason, issuer, date and remaining duration.
  - Fully configurable in `oneria-moderation.toml`, new `[Warn System]` section:
    - `enableWarnSystem` — enable/disable the entire system.
    - `notifyOnJoin` — toggle login notification.
    - `joinMessage` — customizable login notification message (`{count}` placeholder).
    - `maxTempDays` — maximum allowed duration for `/oneria warn temp` (0 = unlimited).
    - `autoPurgeExpired` — toggle automatic purge of expired warns on player login.
    - `addedBroadcastFormat` — staff broadcast format on warn add (`{id}`, `{staff}`, `{player}`, `{reason}`, `{expiry}`).
    - `removedBroadcastFormat` — staff broadcast format on warn remove (`{id}`, `{staff}`).

**Fixed**

* **`lastConnectionPlayer` — Lambda Capture:**
  - `targetUUID` was reassigned inside an `if/else` block, making it non-effectively-final and causing a compilation error when captured in a `sendSuccess` lambda.
  - Fixed by capturing `final UUID finalTargetUUID` after the null-check early return.

**Technical**

* **New Classes:**
  - `LastConnectionManager` — connection tracking manager, lazy init + async save pattern consistent with `NicknameManager`.
  - `WarnManager` — warn manager with `WarnEntry` inner class, auto-incremental IDs, async save pattern consistent with `LicenseManager`. Exposes `recalculateCounter()` called after every deletion (`removeWarn`, `clearWarns`, `purgeExpiredWarns`).

* **Modified Classes:**
  - `ModerationConfig` — two new config sections: `[Last Connection]` and `[Warn System]`.
  - `OneriaEventHandler` — `onPlayerLogin` now calls `LastConnectionManager.recordLogin()` immediately (before the deferred block), and the deferred block includes `notifyWarnsOnJoin()` and `autoPurgeWarnsOnJoin()`. `onPlayerLogout` now calls `LastConnectionManager.recordLogout()`.
  - `OneriaCommands` — two new command modules: `lastconnection` (2 handlers) and `warn` (13 handlers + `/mywarn` standalone alias).

* **Data Storage:**
  - `world/data/oneriamod/lastconnection.json` — last login/logout per player, keyed by `UUID (McUsername)`.
  - `world/data/oneriamod/warns.json` — full warn registry, JSON array of `WarnEntry` objects.

**Migration Notes**

* No breaking changes — fully backward compatible with 3.0.3.
* Both new data files are created automatically on first use; no manual action required.
* `oneria-moderation.toml` gains two new sections on first launch — existing options are untouched.
* Both systems are disabled-safe: setting `enableLastConnection` or `enableWarnSystem` to `false` completely bypasses all related logic with no side effects.

## [3.0.3] - 2026-03-03

**Added**

* **Custom `/list` Command:**
  - Replaces vanilla `/list` with a cleaner output showing nicknames and real usernames in parentheses.
  - Players without a nickname are displayed by their real username only.

* **`/oneria help` Command:**
  - Displays available commands to the player.
  - Staff players see an additional section with staff-only commands.

## [3.0.2] - 2026-03-03

**Added**

* **Revoked License Visual Marker:**
  - Physical license items are now visually marked when their license has been revoked.
  - Lore is updated with `✖ PERMIS RÉVOQUÉ` and `Ce permis n'est plus valide.` on the item directly.
  - Marking is triggered on player login, every 10 minutes server-side, and immediately on `/license revoke` if the player is online.
  - Uses a `revoked` flag stored in the item's `CUSTOM_DATA` to avoid duplicate marking.
  - Items given before this update (without `professionId` in CUSTOM_DATA) are not affected.

**Technical**

* **Modified Classes:**
  - `TempLicenseExpirationManager` — added `markRevokedLicenseItems(ServerPlayer)`, called on login and in midnight sweep.
  - `OneriaEventHandler` — calls `markRevokedLicenseItems()` on player login.
  - `OneriaCommands` — `revokeLicense()` now calls `markRevokedLicenseItems()` immediately if player is online.
  - `RpEssentials` — added 10-minute tick (`% 12000`) to sweep all online players.
  - `OneriaCommands` — `giveLicense()` now stores `professionId` in item `CUSTOM_DATA` for future revoke detection.

## [3.0.1] - 2026-03-03

**Fixed**

* **License Revocation — No Longer Removes Item From Inventory:**
  - `/license revoke` now only removes the profession from `licenses.json` and invalidates permissions.
  - The physical license item is kept in the player's inventory as a decorative object.
  - Profession restrictions are lifted immediately via `ProfessionSyncHelper.syncToPlayer()`.
  - Player is notified that their license has been revoked.

* **`RevokedLicenseManager` — Removed:**
  - The class has been entirely removed as it no longer serves a purpose.
  - All references in `OneriaEventHandler` and `OneriaCommands` have been cleaned up.

* **`OneriaEventHandler` — Raw Thread Replaced:**
  - The `new Thread(() -> { Thread.sleep(2000); ... }).start()` pattern on player login has been replaced with `CompletableFuture.runAsync()`.
  - Eliminates the creation of one OS thread per player connection under load.
  - `server.execute()` ensures the deferred logic still runs on the server thread.
  - Added imports `net.minecraft.server.MinecraftServer` and `net.neoforged.neoforge.server.ServerLifecycleHooks`.

* **`RpEssentials.onServerTick()` — `server` Variable Scope:**
  - `var server` was declared inside the `if (tickCounter++ % 40 == 0)` block, making it invisible to the rest of the method.
  - Now declared once at the top of the method and reused by all blocks.

**Added**

* **`TempLicenseExpirationManager` — Automatic RP License Expiration:**
  - New class handling automatic expiration of RP licenses issued via `/license giverp`.
  - Two triggers: `checkOnLogin(player, server)` on player connection, and `tickMidnightSweep(server, hour, minute)` called from `onServerTick()` every 60 seconds (effective once per day at midnight).
  - On expiration: removes from `licenses-temp.json`, removes from `licenses.json` as a safety measure, invalidates cache, syncs client restrictions, and notifies the player if online.
  - Physical item is kept in inventory — player is informed it is no longer valid.
  - All expirations logged to `license-audit.json` with action `EXPIRE_RP`.
  - Takes `MinecraftServer` as an explicit parameter — never uses `player.getServer()` which is `@Nullable`.

* **`LicenseManager` — Two New Methods:**
  - `removeTempLicense(TempLicenseEntry)` — removes a specific entry from `licenses-temp.json`, matched by `targetUUID` + `profession` + `expiresAt`.
  - `logActionSystem(action, targetName, targetUUID, profession, extra)` — logs an audit entry without a human staff actor, used for system-triggered actions such as `EXPIRE_RP`.

**Technical**

* **Removed Classes:**
  - `RevokedLicenseManager` — fully deleted, no replacement needed.

* **New Classes:**
  - `TempLicenseExpirationManager` — automatic expiration logic for RP licenses.

* **Modified Classes:**
  - `OneriaEventHandler` — removed `RevokedLicenseManager` calls, replaced raw thread, added `TempLicenseExpirationManager.checkOnLogin()`.
  - `RpEssentials` — fixed `server` scope in `onServerTick()`, added `tickMidnightSweep` call every 1200 ticks.
  - `OneriaCommands` — `revokeLicense()` no longer calls `RevokedLicenseManager`, now calls `ProfessionSyncHelper.syncToPlayer()` immediately after revocation. `giveLicense()` also calls `syncToPlayer()`.
  - `LicenseManager` — added `removeTempLicense()` and `logActionSystem()`.

**Migration Notes**

* No configuration changes required.
* `RevokedLicenseManager` is gone — if you have any custom patches referencing it, remove them.
* Players who had licenses revoked in 3.0.0 and still have the physical item in their inventory will keep it. Their permissions are already removed in `licenses.json` — no action needed.

## [3.0.0] - 2026-03-02

**⚠ Breaking Change:** Configuration entirely restructured into 5 separate files under `config/oneria/`.
Automatic migration is included — no manual action required on first launch.

---

**Added**

* **License Audit Log:** Every license action permanently recorded in `world/data/oneriamod/license-audit.json`:
  - Tracks `GIVE`, `REVOKE`, and `GIVE_RP` actions.
  - Stores timestamp, staff name & UUID, target name & UUID, profession, and extra info.
  - Persists across restarts — full history always available.
  - Logged to server console simultaneously for real-time monitoring.

* **Temporary License Registry:** RP licenses issued via `/license giverp` now tracked in `world/data/oneriamod/licenses-temp.json`:
  - Stores issuance date, expiration date, duration in days, staff emitter, and recipient.
  - Acts as a permanent administrative registry — no automatic expiration logic (date is printed on the physical item).
  - Also logged to `license-audit.json` with the expiration date as extra info.

* **Config Split — 5 separate files:** The monolithic `RpEssentials-server.toml` has been split into themed config files under `config/oneria/`:
  - `oneria-core.toml` — Obfuscation, Permissions, WorldBorder & Zones.
  - `oneria-chat.toml` — Chat formatting, timestamps, markdown, join/leave messages.
  - `oneria-schedule.toml` — Schedule system, warnings, welcome message & sound.
  - `oneria-moderation.toml` — Silent commands and teleportation platforms.
  - `oneria-professions.toml` — Profession definitions and restrictions (moved from `config/` root to `config/oneria/`).

* **ConfigMigrator — Automatic migration on first launch:**
  - Detects the legacy `RpEssentials-server.toml` on startup.
  - Parses all values and redistributes them into the 5 new files, preserving every custom value.
  - Handles renamed keys automatically (e.g. `serverClosedMessage` → `msgServerClosed`, `warningMessage` → `msgWarning`).
  - Renames the legacy file to `.migrated.bak` — your data is never deleted.
  - Skips migration entirely if new files already exist — safe to restart multiple times.
  - Full migration report logged to server console.

* **OneriaPatternUtils:** New shared wildcard pattern matching utility:
  - Used by both `ClientProfessionRestrictions` and `ProfessionSyncHelper`.
  - Eliminates duplicated matching logic across the codebase.

**Improved**

* **LicenseManager — Enriched API:**
  - New inner classes: `AuditEntry` and `TempLicenseEntry`.
  - New methods: `logAction()`, `addTempLicense()`, `getAuditLog()`, `getAllTempLicenses()`.
  - All three files share the same async save pattern via `CompletableFuture`.
  - `reload()` now resets and reloads all three files simultaneously.

* **Thread Safety — ConcurrentHashMap across all managers:**
  - `OneriaPermissions`, `LicenseManager`, `ProfessionRestrictionManager`, `NicknameManager`, and `ProfessionRestrictionEventHandler` migrated to `ConcurrentHashMap`.
  - Eliminates race conditions under high player count or concurrent server-side events.

* **Regex cache in ProfessionRestrictionManager:**
  - Wildcard patterns (e.g. `minecraft:*_sword`) are now compiled once via `computeIfAbsent()` and cached in a `ConcurrentHashMap`.
  - Avoids repeated `Pattern.compile()` calls on every craft, break, use, and equip check.

* **Async I/O in NicknameManager:**
  - File reads and writes now run via `CompletableFuture` to avoid blocking the server thread.

* **Tick-based filtering in CraftingAndArmorRestrictionEventHandler:**
  - Equipment checks no longer run on every tick.
  - Reduces CPU overhead on servers with many simultaneous online players.

* **OneriaCommands — modifyList() factorization:**
  - The 9 handlers for whitelist/blacklist/alwaysvisible (add/remove/list × 3 lists) are now delegated to a single `modifyList()` method.
  - Eliminates ~60 lines of duplicated logic.
  - Original formatting style preserved (1522 lines vs 1606 — reduction from factorization only, no logic removed).

* **OneriaCommands — giveLicense(), revokeLicense(), giveRPLicense():**
  - Now call `LicenseManager.logAction()` on every action.
  - `giveRPLicense()` additionally calls `LicenseManager.addTempLicense()` to register the temp entry.
  - Staff player resolved from `CommandSourceStack` — supports both player and console execution.

**Fixed**

* **UUID Bug in ProfessionRestrictionManager:**
  - `isExemptFromProfessionRestrictions()` was comparing by player name instead of UUID.
  - Player name changes no longer silently break profession exemptions.

**Technical**

* **New Classes:**
  - `ConfigMigrator` — One-shot migration utility, runs before `registerConfig()` on startup.
  - `OneriaPatternUtils` — Shared wildcard pattern matching, used by `ClientProfessionRestrictions` and `ProfessionSyncHelper`.
  - `ChatConfig` — Config class for chat system and join/leave messages (`oneria-chat.toml`).
  - `ScheduleConfig` — Config class for schedule, messages, and welcome system (`oneria-schedule.toml`).
  - `ModerationConfig` — Config class for silent commands and platforms (`oneria-moderation.toml`).

* **Enhanced Classes:**
  - `LicenseManager` — Three-file I/O, `AuditEntry`/`TempLicenseEntry` inner classes, full audit & temp license API.
  - `OneriaCommands` — `giveLicense()`, `revokeLicense()`, `giveRPLicense()` wired to audit log and temp registry. `modifyList()` factorization.
  - `OneriaConfig` — Now only contains Obfuscation, Permissions, and WorldBorder/Zones. Chat, Schedule, Moderation extracted to dedicated classes.
  - `RpEssentials` — Registers 5 configs with explicit `oneria/` paths, calls `ConfigMigrator.migrateIfNeeded()` before registration.
  - `ProfessionRestrictionManager` — ConcurrentHashMap, regex cache, UUID-based exemption check.
  - `NicknameManager` — Async I/O via CompletableFuture.
  - `CraftingAndArmorRestrictionEventHandler` — Tick-based equipment check filtering.
  - `ClientProfessionRestrictions` / `ProfessionSyncHelper` — Deduplicated via OneriaPatternUtils.

* **Data Storage:**
  - `world/data/oneriamod/license-audit.json` — Append-only audit log, JSON array of `AuditEntry` objects.
  - `world/data/oneriamod/licenses-temp.json` — RP license registry, JSON array of `TempLicenseEntry` objects.

**Migration Notes**

* **Fully automatic** — `ConfigMigrator` handles everything on first launch. No manual action required.
* Legacy `RpEssentials-server.toml` is backed up as `RpEssentials-server.toml.migrated.bak` in the same `config/` folder.
* `oneria-professions.toml` moves from `config/` root to `config/oneria/` — handled by the migrator.
* If migration fails for any reason, the legacy file is left completely untouched and a detailed error is logged. Contact the dev team for manual migration assistance.
* All custom values (whitelist, platforms, schedules, messages, zones, etc.) are fully preserved through migration.

## [2.1.1] - 2026-02-23

**Added**

* **Zone Message Mode Config:** New configuration option for zone and world border message display:
  - `IMMERSIVE` - ImmersiveMessageAPI overlay (requires client mod).
  - `CHAT` - Standard chat message.
  - `ACTION_BAR` - Action bar, vanilla, no client mod needed (default).
  - Command: `/oneria config set zoneMessageMode <IMMERSIVE|CHAT|ACTION_BAR>`.
  - Automatic fallback to action bar if ImmersiveMessageAPI is unavailable client-side.

**Migration Notes**

* Default mode is `ACTION_BAR` — no behavior change unless explicitly set to `IMMERSIVE` or `CHAT`.

## [2.1.0] - 2026-02-23

**Added**

* **Private Messaging System:** Custom `/msg` implementation replacing vanilla messaging:
  - `/msg <player> <message>` - Send a private message with Oneria formatting.
  - `/tell`, `/w`, `/whisper` - Aliases for `/msg`.
  - `/r <message>` - Reply to the last person who messaged you.
  - Sender sees: `[MP] Vous écrivez à [RecipientNick] : message`.
  - Recipient sees: `[MP] [SenderNick] vous écrit : message`.
  - Clickable nicknames — hover to see prompt, click to auto-fill `/msg <player> `.
  - Last interlocutor tracked per player, reset on logout.
  - Vanilla `/msg`, `/tell`, `/w`, `/whisper` fully replaced via `dispatcher.getRoot().getChildren().removeIf()`.

* **Whois Command:** Identity lookup tool for staff:
  - `/whois <nickname>` - Find the real MC username and UUID behind a nickname.
  - Case-insensitive search, strips color codes for comparison.
  - Clickable UUID — opens NameMC profile in browser on hover/click.
  - Works on offline players via profile cache.
  - Requires OP Level 2.
  - Also accessible as `/oneria whois <nickname>`.

* **Named Zone System:** Admin-configurable zones with entry/exit messages:
  - Zones defined in config: `name;centerX;centerZ;radius;messageEnter;messageExit`.
  - Entry/exit messages sent via ImmersiveMessageAPI (stylized overlay).
  - Multiple simultaneous zones supported.
  - Per-player zone state tracking — no message spam.
  - Commands: `/oneria config set addZone <definition>`, `removeZone <name>`, `listZones`.
  - New config option: `namedZones` in `[World Border Warning]` section.

* **ImmersiveMessageAPI Integration:** Stylized overlay messages for immersion:
  - World border warnings now display as stylized overlay.
  - Zone entry/exit messages use the same overlay system.
  - Fade-in and fade-out animations (0.5s each).
  - ⚠️ Requires ImmersiveMessages + TxniLib installed client-side to display — server won't crash without it.

**Improved**

* **Data Readability:** Nickname and license JSON files now include MC username for admin readability:
  - Keys stored as `UUID (McUsername)` instead of bare UUID.
  - Fully retrocompatible — old UUID-only keys still load correctly.
  - Applies to both `nicknames.json` and `licenses.json`.

* **Schedule Time Parsing:** More robust handling of `openingTime`/`closingTime`:
  - New `normalizeTime()` method handles TOML-corrupted time values.
  - Supports `HH:MM`, `HH:MM:SS`, and integer (total minutes) formats.
  - `/oneria config set openingTime/closingTime` now uses `greedyString()` — no quotes needed: `/oneria config set openingTime 02:00`.

**Fixed**

* **Whois Null Safety:** Added null checks to prevent crashes with third-party nickname mods (e.g. Better Forge Chat Reborn).
* **Vanilla Command Override:** Vanilla `/msg`, `/tell`, `/w`, `/whisper` now properly removed before re-registration.

**Technical**

* **New Classes:**
  - `OneriaMessagingManager` - Private messaging with last-interlocutor tracking and click-to-reply.

* **Enhanced Classes:**
  - `WorldBorderManager` - Named zone system, per-player state tracking, ImmersiveMessageAPI integration.
  - `OneriaCommands` - Added `/whois`, `/msg`, `/tell`, `/w`, `/whisper`, `/r`, zone management commands.
  - `OneriaConfig` - Added `NAMED_ZONES` config entry.
  - `OneriaScheduleManager` - Added `normalizeTime()` for robust time parsing.
  - `NicknameManager` - `saveToFile()`/`loadFromFile()` updated with UUID+McName key format.
  - `LicenseManager` - `saveToFile()`/`loadFromFile()` updated with UUID+McName key format.
  - `OneriaEventHandler` - Added `OneriaMessagingManager.clearCache()` on player logout.

* **Dependencies:**
  - Added ImmersiveMessages `neoforge-1.21.1:1.0.18` (optional client-side).
  - Added TxniLib `neoforge-1.21.1:1.0.23` (optional client-side).

**Configuration**

* **New Options:**
  - `namedZones` (List) - Named zone definitions with entry/exit messages (default: empty).
    - Location: `[World Border Warning]` section.
    - Format: `name;centerX;centerZ;radius;messageEnter;messageExit`.

**Migration Notes**

* No breaking changes — fully backward compatible with 2.0.1.
* Existing `nicknames.json` and `licenses.json` with bare UUID keys will be migrated automatically on next save.
* ImmersiveMessages is optional — without it, zone/border messages won't display but the server won't crash.
* Vanilla `/msg` and `/tell` are fully replaced — players must use the new system.

**Known Limitations**

* ImmersiveMessages requires client-side installation for messages to display.
* `/r` only tracks the last interlocutor of the current session — resets on server restart.
* Named zones use 2D distance (X/Z only) — altitude is ignored.

# [2.0.1] - 2026-02-05

### Added

**Profession & License System - Complete Overhaul**

* **Profession Restriction Manager:** Comprehensive system for managing craft, mining, item usage, and equipment restrictions based on player professions.
  - Global restriction lists for crafts, blocks, items, and equipment that apply to all players by default.
  - Profession-specific override system allowing licensed players to bypass restrictions.
  - Pattern matching support with wildcards (e.g., `minecraft:*_pickaxe` blocks all pickaxes).
  - Efficient caching system with 30-second cache duration for performance optimization.
  - Graceful fallback when configuration is not yet loaded.

* **License Management System:** Persistent license storage and validation.
  - `/oneria license give <player> <profession>` - Grant functional license with full access.
  - `/oneria license giverp <player> <profession> <expiration_date>` - Grant decorative RP-only license with no actual permissions.
  - `/oneria license revoke <player> <profession>` - Revoke license and remove from inventory.
  - `/oneria license list` - Display all licenses across all players.
  - `/oneria license list <player>` - Display licenses for specific player.
  - `/oneria license check <player> <profession>` - Verify if player has specific license.
  - Physical license items generated with custom names, lore, and profession colors.
  - Automatic license removal from inventory when revoked.
  - JSON-based persistent storage in `world/data/oneriamod/licenses.json`.

* **Profession Configuration System:** Dedicated configuration file for all profession-related settings.
  - New config file: `serverconfig/oneria-professions.toml` separate from main config.
  - Profession definitions with ID, display name, and color code (e.g., `chasseur;Chasseur;§a`).
  - Global restriction lists: `globalBlockedCrafts`, `globalUnbreakableBlocks`, `globalBlockedItems`, `globalBlockedEquipment`.
  - Profession-specific permission overrides: `professionAllowedCrafts`, `professionAllowedBlocks`, `professionAllowedItems`, `professionAllowedEquipment`.
  - Customizable restriction messages with variable support (`{item}`, `{profession}`).
  - Built-in examples for 8 professions: Hunter, Fisher, Miner, Lumberjack, Blacksmith, Alchemist, Merchant, Guard.

* **Restriction Enforcement System:** Real-time blocking of unauthorized actions.
  - Craft blocking via Mixin injection in crafting result slots.
  - Block break prevention for protected ores and resources.
  - Item usage blocking (right-click interactions).
  - Equipment restriction for armor and weapons.
  - Attack damage cancellation for unauthorized weapons.
  - Mining prevention with unauthorized tools (left-click block).
  - Client-side visual indicators via tooltips showing required professions.
  - Action bar notifications instead of chat spam (configurable cooldowns: 1-3 seconds).
  - Anti-spam cache system to prevent message flooding.

* **Whitelist Exemption System:** Allow privileged players to bypass all profession restrictions.
  - New config option: `whitelistExemptProfessions` (default: true).
  - Players in the obfuscation whitelist automatically exempt from all profession restrictions.
  - Useful for admins, event coordinators, or special roles.

* **Always Visible List:** Force specific players to always appear in TabList.
  - New config option: `alwaysVisibleList` (list of player names).
  - Players in this list are never blurred or hidden, regardless of distance.
  - Overrides blacklist, spectator blur, and distance-based obfuscation.
  - Useful for NPCs, important staff members, or event coordinators.

* **Spectator Blur Control:** Hide players in spectator mode from TabList.
  - New config option: `blurSpectators` (default: true).
  - When enabled, players in spectator gamemode are automatically blurred in TabList.
  - Bypassed by `alwaysVisibleList` for intentionally visible spectators.
  - Helps hide staff members observing in spectator mode.

* **Client-Side Restriction Sync:** Network packet system for profession restrictions.
  - New packet: `SyncProfessionRestrictionsPacket` sent on player login.
  - Synchronizes blocked crafts and equipment from server to client.
  - Enables client-side visual feedback and tooltip information.
  - Automatic sync when player receives or loses licenses.

* **Revoked License Tracker:** Automatic inventory cleanup for revoked licenses.
  - `RevokedLicenseManager` tracks pending license removals.
  - Automatic removal of physical license items from player inventory.
  - Player notification when license is removed.
  - Cleanup on player login and logout.

* **License Items:** Physical in-game items representing profession licenses.
  - New item: `RpEssentials:license` (max stack size: 1).
  - Custom item class: `LicenseItem` with tooltip enhancements.
  - Automatically generated with profession color, name, and metadata.
  - Includes issuance date and recipient information.
  - RP licenses include expiration date and "RP ONLY" warning.
  - Localization support (English and French).

### Improved

**Command System Enhancements**

* Enhanced command autocompletion across all license and profession commands.
* Smart suggestion system that only suggests relevant options:
  - `/license give` suggests professions player does NOT already have.
  - `/license revoke` suggests only professions player currently has.
  - Platform commands suggest configured platform names.
  - Whitelist/blacklist commands suggest online players.
* Improved feedback messages with color-coded success/error states.
* Consolidated `/oneria config status` now includes all new systems.

**Performance Optimizations**

* Profession permission checks use 30-second cache to reduce database lookups.
* Restriction event handlers use anti-spam cooldown maps (1-3 seconds).
* Cache cleanup system runs every 20 seconds to prevent memory leaks.
* Lazy initialization pattern for profession data loading.
* Efficient pattern matching with compiled regex for wildcard support.

**Configuration System**

* Split configuration into two files for better organization:
  - `oneriamod-server.toml` - Core mod features (blur, schedule, chat, etc.).
  - `oneria-professions.toml` - All profession and restriction settings.
* Extensive inline documentation in config files with examples.
* Graceful handling of config loading states to prevent startup crashes.
* Config reload now properly reinitializes profession restriction cache.

**Error Handling & Stability**

* Added `IllegalStateException` catching throughout config access.
* Null checks before accessing all configuration values.
* Graceful degradation when profession system is not yet initialized.
* Comprehensive error logging with debug messages for troubleshooting.
* Protection against config loading race conditions on server startup.

**Mixin Improvements**

* Enhanced `MixinServerCommonPacketListenerImpl` to support always visible list and spectator blur.
* Updated obfuscation logic to properly handle multiple visibility states.
* Better integration between nickname system and profession restrictions.

### Fixed

* **Config Loading Race Condition:** Fixed crashes on server startup when profession config loads late.
* **Creative Mode Duplication:** Profession restrictions now properly skip creative mode players.
* **Craft Result Spam:** Removed excessive message flooding when attempting blocked crafts.
* **Equipment Warning Spam:** Reduced armor/weapon restriction messages to action bar only.
* **License Inventory Sync:** Revoked licenses now properly removed from all inventory slots.
* **Profession Cache Stale Data:** Cache now properly invalidated when licenses are granted/revoked.
* **Tooltip Display:** Item tooltips now correctly show all applicable restrictions.
* **Pattern Matching:** Fixed wildcard matching for complex item ID patterns.
* **Null Pointer Exceptions:** Added comprehensive null checks in profession data retrieval.
* **Client Sync Issues:** Profession restrictions now properly synchronized on login.

### Technical

**New Classes**

* `ProfessionConfig` - Dedicated configuration class for profession system.
* `ProfessionRestrictionManager` - Core logic for permission checks and validation.
* `ProfessionRestrictionEventHandler` - Event handling for block/item/craft/equipment restrictions.
* `CraftingAndArmorRestrictionEventHandler` - Specialized craft restriction handling.
* `LicenseManager` - Persistent license storage and retrieval.
* `LicenseItem` - Custom item class for physical licenses.
* `RevokedLicenseManager` - Tracks and removes revoked licenses from inventory.
* `ProfessionSyncHelper` - Client-server synchronization for restrictions.
* `SyncProfessionRestrictionsPacket` - Network packet for profession data.
* `ClientProfessionRestrictions` - Client-side restriction data storage.
* `OneriaItems` - Item registry for mod items.

**Enhanced Classes**

* `OneriaConfig` - Added `ALWAYS_VISIBLE_LIST`, `BLUR_SPECTATORS`, `WHITELIST_EXEMPT_PROFESSIONS`.
* `OneriaCommands` - Complete license management command suite with autocomplete.
* `OneriaEventHandler` - Profession restriction sync on player login, revoked license cleanup.
* `RpEssentials` - Integration with profession system, cache cleanup tick.
* `NetworkHandler` - Registration of profession sync packet.
* `MixinServerCommonPacketListenerImpl` - Always visible list and spectator blur logic.

**Data Storage**

* New file: `world/data/oneriamod/licenses.json` - Stores player licenses with UUID keys.
* Pretty-printed JSON format for manual editing if needed.
* Automatic directory creation and error handling.

**Network Protocol**

* New packet: `RpEssentials:sync_profession_restrictions`.
* Payload contains sets of blocked crafts and equipment specific to player.
* Sent on player login and when licenses change.
* Enables client-side restriction visualization.

**Event Subscriptions**

* `BlockEvent.BreakEvent` - Block break restriction enforcement.
* `PlayerInteractEvent.RightClickItem` - Item usage restriction.
* `PlayerInteractEvent.RightClickBlock` - Block interaction restriction.
* `PlayerInteractEvent.LeftClickBlock` - Mining tool restriction.
* `LivingEquipmentChangeEvent` - Armor equipment restriction.
* `AttackEntityEvent` - Weapon damage restriction.
* `ItemTooltipEvent` - Restriction information display.

### Configuration

**New Config File: oneria-professions.toml**

* `professions` (List) - Profession definitions: `id;DisplayName;ColorCode`.
* `globalBlockedCrafts` (List) - Items blocked from crafting for everyone.
* `globalUnbreakableBlocks` (List) - Blocks that cannot be broken by anyone.
* `globalBlockedItems` (List) - Items that cannot be used/interacted with.
* `globalBlockedEquipment` (List) - Armor/weapons that cannot be equipped.
* `professionAllowedCrafts` (List) - Profession-specific craft permissions: `profession;item1,item2`.
* `professionAllowedBlocks` (List) - Profession-specific mining permissions.
* `professionAllowedItems` (List) - Profession-specific item usage permissions.
* `professionAllowedEquipment` (List) - Profession-specific equipment permissions.
* `craftBlockedMessage` (String) - Message shown when craft is blocked.
* `blockBreakBlockedMessage` (String) - Message shown when block break is blocked.
* `itemUseBlockedMessage` (String) - Message shown when item use is blocked.
* `equipmentBlockedMessage` (String) - Message shown when equipment is blocked.

**Updated Config: oneriamod-server.toml**

* `alwaysVisibleList` (List) - Players always shown in TabList, never blurred.
* `blurSpectators` (Boolean) - Hide spectator mode players in TabList (default: true).
* `whitelistExemptProfessions` (Boolean) - Whitelist bypasses profession restrictions (default: true).

### Commands

**License Management (OP Level 2)**

* `/oneria license give <player> <profession>` - Grant functional license with access.
* `/oneria license giverp <player> <profession> <date>` - Grant RP-only decorative license.
* `/oneria license revoke <player> <profession>` - Revoke license and remove from inventory.
* `/oneria license list` - Display all licenses for all players.
* `/oneria license list <player>` - Display licenses for specific player.
* `/oneria license check <player> <profession>` - Verify license ownership.

All commands include smart autocomplete that suggests contextually relevant options.

### Migration Notes

* **New Configuration File:** First launch will generate `serverconfig/oneria-professions.toml`.
* **Default Professions:** 8 example professions included (Hunter, Fisher, Miner, etc.).
* **Default Restrictions:** Some items/blocks restricted by default - review and customize.
* **Existing Players:** No automatic license migration - licenses must be granted manually.
* **Whitelist Behavior:** Whitelist now bypasses profession restrictions by default.
* **Performance Impact:** Minimal - caching system ensures efficient permission checks.
* **Compatibility:** Fully backward compatible with 1.2.2 - all existing features unchanged.

### Known Limitations

* Profession restrictions only apply to survival/adventure mode (creative mode bypassed).
* Wildcard patterns use simple regex - very complex patterns may not work.
* License items can be manually duplicated in creative mode.
* Client-side tooltips require server sync packet - may not show immediately on login.
* Revoked license removal requires player to be online or next login.
* RP licenses have no built-in expiration enforcement - purely visual.

### Performance Impact

* Profession checks: ~0.1ms per check (cached).
* License database queries: ~0.5ms (with caching).
* Network sync: ~1KB packet per player on login.
* Cache cleanup: ~2ms every 20 seconds.
* Estimated overhead: <1% CPU usage on active servers.

### Localization

* Added translations for license item in English (`en_us.json`) and French (`fr_fr.json`).
* All profession names and colors customizable via config.
* Restriction messages support color codes and variable replacement.

---

## [1.2.2] - 2026-02-02

**Added**

* **Client-Side Nametag Hiding:** New optional feature to hide player nametags above heads:
  - Implemented via NeoForge's `RenderNameTagEvent` for clean client-side rendering control.
  - Completely client-side solution using packet synchronization from server.
  - Configuration synced when players join via custom `HideNametagsPacket`.
  - No scoreboard teams involved - purely visual hiding on client.
  - Controlled by server config option `hideNametags` (default: false).
  - Command: `/oneria config set hideNametags true/false` (was already here, just ported to the new system)

* **Nametag Nickname Display:** Nicknames now visible above player heads:
  - Optional prefix/suffix display from LuckPerms.
  - Configurable via `showNametagPrefixSuffix` option.
  - Command: `/oneria config set showNametagPrefixSuffix true/false`
  - Full color code support for nicknames in nametags.

* **Platform Management Command:** New `/setplatform` command for easier platform creation:
  - Syntax: `/setplatform <name> <dimension> <x> <y> <z>`
  - Requires OP level 2.
  - Automatically creates or updates platform entries.
  - Simplifies platform configuration without manual config editing.

**Fixed**

* **LuckPerms Solo Crash:** Fixed crash when playing in singleplayer or on servers without LuckPerms:
  - Added `NoClassDefFoundError` catching in `getPlayerPrefix()` and `getPlayerSuffix()`.
  - Mod now gracefully handles LuckPerms absence with debug logging instead of crashes.
  - All LuckPerms-dependent features safely skip when mod is not present.
  - Enhanced error handling in `RpEssentials` for better stability.

* **Performance Issues:** Fixed severe FPS drops caused by tick loop:
  - Added server-side check to prevent client-side tick execution.
  - TabList update system now only runs on dedicated servers.
  - Eliminated unnecessary packet broadcasts on client.
  - Massive performance improvement in single-player and multiplayer.

**Technical**

* **New Classes:**
  - `ClientNametagRenderer` - Client-side event handler for nametag visibility control.
  - `HideNametagsPacket` - Custom packet for synchronizing nametag config from server to client.
  - `ClientNametagConfig` - Client-side config storage with server state tracking.
  - `ClientEventHandler` - Handles client disconnect events and config reset.
  - `NetworkHandler` - Packet registration and handling for client-server communication.

* **Enhanced Classes:**
  - `OneriaEventHandler` - Now sends nametag configuration packet to clients on login.
  - `RpEssentials` - Enhanced LuckPerms error handling with `NoClassDefFoundError` catching, added server-side tick protection.
  - `OneriaConfig` - Added `HIDE_NAMETAGS` and `SHOW_NAMETAG_PREFIX_SUFFIX` configuration options.
  - `OneriaCommands` - Added `/setplatform` command and nametag configuration commands.
  - `MixinEntity` - Enhanced to display nicknames with optional prefix/suffix above heads.

* **Network Protocol:**
  - Custom packet payload type: `RpEssentials:hide_nametags`.
  - Boolean payload for nametag visibility state.
  - Sent to players on login with current server configuration.
  - Client automatically resets state on disconnect.

**Configuration**

* **New Options:**
  - `hideNametags` (Boolean) - Hide all player nametags above heads (default: false).
  - `showNametagPrefixSuffix` (Boolean) - Show LuckPerms prefix/suffix with nicknames in nametags (default: false).
  - Both located in `[Obfuscation Settings]` section.
  - Both can be toggled via `/oneria config set <option> true/false`.

**Migration Notes**

* No breaking changes - fully backward compatible with 1.2.1.
* New nametag hiding feature is disabled by default.
* Existing configurations continue to work without modification.
* Feature can be enabled by setting `hideNametags = true` in server config.

**Known Behavior**

* Nametag hiding only affects player entities (not mobs or other entities).
* Client must receive configuration packet from server before feature activates.
* Configuration automatically syncs on player join/rejoin.
* Disconnect automatically clears client-side config state.
* Nicknames in nametags support full color codes (§ and &).

## [1.2.1] - 2026-02-01

**Fixed**

* **Double Join/Leave Messages:** Fixed critical bug where players would see duplicate connection messages:
  - Removed redundant message broadcasting in `OneriaEventHandler`.
  - Consolidated all join/leave message handling into `MixinPlayerList` for cleaner interception.
  - Messages are now sent exactly once per player connection/disconnection.
  - System properly respects the `enableCustomJoinLeave` configuration option.

**Technical**

* **Enhanced Classes:**
  - `OneriaEventHandler` - Removed duplicate join/leave message code (lines 20-35 and 70-88).
  - `MixinPlayerList` - Now the sole handler for vanilla message interception and custom message broadcasting.
  - `oneria.mixins.json` - Added `MixinPlayerList` to the mixin registry.

* **Code Quality:**
  - Eliminated code duplication between event handler and mixin system.
  - Improved separation of concerns (event handling vs. message interception).
  - Better debug logging for join/leave message flow.

**Migration Notes**

* No configuration changes required - fully backward compatible with 1.2.0.
* Existing `joinMessage` and `leaveMessage` settings continue to work as expected.
* Players will now see exactly one join message and one leave message as intended.
* If you experience any issues, ensure `MixinPlayerList` is properly registered in `oneria.mixins.json`.

**Known Behavior**

* Join/leave messages are handled via Mixin interception of vanilla messages.
* The system intercepts both English ("joined the game") and French ("a rejoint la partie") variants.
* Nickname resolution is performed dynamically when messages are sent.
* Debug logging can be enabled to track message flow: look for `[Join]` and `[Leave]` prefixes in logs.

## [1.2.1] - 2026-02-01

**Fixed**

* **Double Join/Leave Messages:** Fixed critical bug where players would see duplicate connection messages:
  - Removed redundant message broadcasting in `OneriaEventHandler`.
  - Consolidated all join/leave message handling into `MixinPlayerList` for cleaner interception.
  - Messages are now sent exactly once per player connection/disconnection.
  - System properly respects the `enableCustomJoinLeave` configuration option.

**Technical**

* **Enhanced Classes:**
  - `OneriaEventHandler` - Removed duplicate join/leave message code (lines 20-35 and 70-88).
  - `MixinPlayerList` - Now the sole handler for vanilla message interception and custom message broadcasting.
  - `oneria.mixins.json` - Added `MixinPlayerList` to the mixin registry.

* **Code Quality:**
  - Eliminated code duplication between event handler and mixin system.
  - Improved separation of concerns (event handling vs. message interception).
  - Better debug logging for join/leave message flow.

**Migration Notes**

* No configuration changes required - fully backward compatible with 1.2.0.
* Existing `joinMessage` and `leaveMessage` settings continue to work as expected.
* Players will now see exactly one join message and one leave message as intended.
* If you experience any issues, ensure `MixinPlayerList` is properly registered in `oneria.mixins.json`.

**Known Behavior**

* Join/leave messages are handled via Mixin interception of vanilla messages.
* The system intercepts both English ("joined the game") and French ("a rejoint la partie") variants.
* Nickname resolution is performed dynamically when messages are sent.
* Debug logging can be enabled to track message flow: look for `[Join]` and `[Leave]` prefixes in logs.

## [1.2.0] - 2026-01-21

**Added**

* **Join/Leave Messages System:** Fully customizable player connection messages:
  - Custom join messages with color code support and variables (`{player}`, `{nickname}`).
  - Custom leave messages with same variable support.
  - Option to disable messages completely by setting to "none".
  - Configuration commands: `/oneria config set joinMessage <message>` and `/oneria config set leaveMessage <message>`.
  - Toggle with `/oneria config set enableCustomJoinLeave true/false`.

* **World Border Warning System:** Automatic distance-based warnings from spawn:
  - Configurable warning distance (default: 2000 blocks from spawn).
  - Players receive ONE warning message when exceeding the limit.
  - Warning automatically resets when player returns to safe zone.
  - Configurable check interval for performance optimization (default: 40 ticks / 2 seconds).
  - Custom warning message with variables (`{distance}`, `{player}`).
  - Warning sound effect (note block bass) played on trigger.
  - Configuration commands:
    - `/oneria config set enableWorldBorderWarning true/false`
    - `/oneria config set worldBorderDistance <100-100000>`
    - `/oneria config set worldBorderMessage <message>`
    - `/oneria config set worldBorderCheckInterval <20-200>`

* **Blacklist System:** Always-hidden player functionality:
  - New blacklist to permanently hide specific players from TabList.
  - Players in blacklist are always obfuscated regardless of distance.
  - Useful for staff in stealth mode or hidden NPCs.
  - Commands:
    - `/oneria blacklist add <player>` - Add player to always-hidden list.
    - `/oneria blacklist remove <player>` - Remove from blacklist.
    - `/oneria blacklist list` - Display all blacklisted players.
  - Stored in config under `Obfuscation Settings`.

**Improved**

* **LuckPerms Compatibility:** Enhanced support for servers without LuckPerms:
  - Mod no longer crashes when LuckPerms is not installed.
  - Graceful fallback to vanilla permissions and scoreboard tags.
  - Better error handling with `IllegalStateException` catching.
  - Debug logging instead of error messages for missing LuckPerms.
  - All LuckPerms-dependent features (prefixes, suffixes, group permissions) safely disabled when unavailable.

* **Schedule System Reliability:** More robust initialization and error handling:
  - Fixed `NullPointerException` when config loads late.
  - Added null checks in `tick()`, `isServerOpen()`, and `getTimeUntilNextEvent()`.
  - Schedule now gracefully handles uninitialized state.
  - Better logging for initialization events.
  - Config loading listener ensures proper initialization timing.

* **Configuration System:** Better error handling across all config access:
  - All config-dependent systems check for null before accessing values.
  - Graceful degradation when config is not yet loaded.
  - Improved debug logging for initialization states.

**Fixed**

* **Config Loading Race Condition:** Fixed "Cannot get config value before spec is built" errors:
  - Moved Join/Leave and World Border config sections before `SPEC = BUILDER.build()`.
  - All config values now properly initialized on server start.
  - Fixed `/oneria config status` showing "N/A" for new features.

* **Schedule Initialization:** Fixed crash on world creation:
  - `OneriaScheduleManager.reload()` now checks for null config values.
  - No longer attempts to parse times before config is loaded.
  - Added proper return statements to prevent execution with null values.

* **LuckPerms Dependencies:** Fixed crashes in modpacks without LuckPerms:
  - `getPlayerPrefix()` and `getPlayerSuffix()` now catch `IllegalStateException`.
  - `OneriaPermissions.checkStaffStatus()` safely handles missing LuckPerms.
  - Staff detection falls back to vanilla tags and OP levels.

**Technical**

* **New Classes:**
  - `WorldBorderManager` - Distance-based warning system with spawn proximity checks.

* **Enhanced Classes:**
  - `OneriaConfig` - Added `ENABLE_CUSTOM_JOIN_LEAVE`, `JOIN_MESSAGE`, `LEAVE_MESSAGE`, `ENABLE_WORLD_BORDER_WARNING`, `WORLD_BORDER_DISTANCE`, `WORLD_BORDER_MESSAGE`, `WORLD_BORDER_CHECK_INTERVAL`, `BLACKLIST`.
  - `OneriaEventHandler` - Integrated custom join/leave messages with proper null checks.
  - `OneriaScheduleManager` - Added comprehensive null safety for all public methods.
  - `RpEssentials` - Enhanced LuckPerms error handling, added config loading listener.
  - `OneriaPermissions` - Improved LuckPerms fallback logic.
  - `OneriaCommands` - Added blacklist management commands and new config setters.
  - `MixinServerCommonPacketListenerImpl` - Integrated blacklist checking in obfuscation logic.

**Configuration**

* **New Config Sections:**
  - `[Join and Leave Messages]` - Join/leave message customization.
  - `[World Border Warning]` - Distance warning system settings.

* **New Options:**
  - `enableCustomJoinLeave` (Boolean) - Enable custom join/leave messages (default: true).
  - `joinMessage` (String) - Join message template with variables (default: "§e{player} §7joined the game").
  - `leaveMessage` (String) - Leave message template with variables (default: "§e{player} §7left the game").
  - `enableWorldBorderWarning` (Boolean) - Enable world border warnings (default: true).
  - `worldBorderDistance` (Integer) - Warning distance in blocks (default: 2000, range: 100-100000).
  - `worldBorderMessage` (String) - Warning message template (default: "§c§l⚠ WARNING §r§7You've reached the limit of the world! (§c{distance} blocks§7)").
  - `worldBorderCheckInterval` (Integer) - Check frequency in ticks (default: 40, range: 20-200).
  - `blacklist` (List) - Players who are always hidden (default: empty list).

**Performance**

* World border checks use configurable intervals (default 2 seconds) to minimize overhead.
* Distance calculation uses 2D (X, Z) coordinates only, ignoring Y for better performance.
* One-time warning system prevents message spam.
* Efficient state tracking with HashMap for warned players.

**Migration Notes**

* No breaking changes - fully backward compatible with 1.1.3.
* Delete `serverconfig/oneriamod-server.toml` to regenerate with new options.
* If upgrading from pre-1.2.0, verify config sections are before `SPEC = BUILDER.build()` line.
* LuckPerms is now truly optional - mod works without it using vanilla permissions.
* Join/leave messages are enabled by default - set to "none" to disable.
* World border warnings are enabled by default at 2000 blocks - adjust as needed.

**Known Limitations**

* World border warnings are based on distance from spawn (0,0), not world border entities.
* Blacklist applies to all contexts - no per-player exemptions.
* Join/leave messages appear to all players - no per-player filtering.

---

## [1.1.3] - 2026-01-16

**Added**

* **Sneak Stealth System:** Advanced stealth mechanics for enhanced roleplay immersion:
  - Players who are sneaking (crouching) become significantly harder to detect.
  - Configurable sneak detection distance (default: 2 blocks vs normal 8 blocks).
  - Sneaking players' names are obfuscated beyond the sneak distance, even if within normal proximity.
  - Admin exemption: Staff with `opsSeeAll` can always see sneaking players.
  - Toggle system with `/oneria config set enableSneakStealth true/false`.
  - Adjustable sneak distance with `/oneria config set sneakProximityDistance <1-32>`.
  - Perfect for stealth RP scenarios, hiding, and surprise interactions.

**Improved**

* **Obfuscation Logic:** Enhanced distance calculation for dynamic stealth:
  - System now checks if target player is crouching before applying distance rules.
  - Automatic switching between normal proximity distance and sneak proximity distance.
  - Seamless integration with existing blur system - no conflicts.
  - Performance-optimized with minimal overhead per tick.

* **Configuration Commands:** New sneak-related commands:
  - `/oneria config set enableSneakStealth <true/false>` - Toggle sneak stealth system.
  - `/oneria config set sneakProximityDistance <1-32>` - Set sneak detection range.
  - Sneak status displayed in `/oneria config status` output.

**Technical**

* **Enhanced Classes:**
  - `OneriaConfig` - Added `ENABLE_SNEAK_STEALTH` and `SNEAK_PROXIMITY_DISTANCE` configuration options.
  - `MixinServerCommonPacketListenerImpl` - Enhanced `modifyPacket()` with dynamic distance calculation based on crouch state.
  - `OneriaCommands` - Added sneak configuration commands and status display.

* **Performance:**
  - Crouch state check uses native Minecraft `isCrouching()` method - zero overhead.
  - Distance calculation only performed when blur system is active.
  - No additional packet modifications required.

**Configuration**

* **New Options:**
  - `enableSneakStealth` (Boolean) - Enable stealth mode for sneaking players.
    - Location: `[Obfuscation Settings]` section.
    - Default: `true`.
    - When enabled, sneaking players use reduced detection distance.

  - `sneakProximityDistance` (Integer) - Detection distance for sneaking players.
    - Location: `[Obfuscation Settings]` section.
    - Default: `2` blocks.
    - Range: 1-32 blocks.
    - Only applies when `enableSneakStealth` is enabled.

**Use Cases**

* **Stealth Roleplay:** Players can sneak to avoid being detected in crowded areas.
* **Hide and Seek:** Perfect for RP games where players need to hide.
* **Ambush Scenarios:** Players can set up surprise encounters without revealing their presence.
* **Privacy:** Players can move through areas without being immediately recognized.
* **Realistic Immersion:** Crouching for stealth mirrors real-world behavior.

**Migration Notes**

* No breaking changes - fully backward compatible with 1.1.2.
* Sneak stealth is enabled by default - disable with `/oneria config set enableSneakStealth false` if not desired.
* Existing blur system settings remain unchanged.
* Admin exemptions (`opsSeeAll`) automatically apply to sneak detection.

**Known Limitations**

* Sneak detection only affects TabList names, not physical player visibility.
* Players can still see other players' models when sneaking - only names are hidden.
* Sneak distance applies uniformly to all players (no per-player customization).

## [1.1.2] - 2026-01-15

**Added**

* **Nametag Visibility System:** Server-side nametag hiding using scoreboard teams:
  - Toggle nametag visibility for all players with `/oneria config set hideNametags true/false`.
  - Automatic synchronization on player login/logout.
  - Team-based implementation for full server-side control.
  - Configuration option `hideNametags` in Obfuscation Settings.
  - Nametag state automatically reloads with `/oneria config reload`.

* **Color System Improvements:** Fixed `/colors` command display issues:
  - Color codes in examples are no longer interpreted incorrectly.
  - Clean visual presentation with proper formatting.
  - Clear distinction between color preview and usage codes.
  - Usage examples show only `&` codes (typeable in-game).

**Improved**

* **Chat System:** Enhanced color parsing for better reliability:
  - `ColorHelper` class now properly parses all Minecraft color codes.
  - Improved segment-based parsing for complex formatting.
  - Better handling of mixed colors and formatting codes.
  - Full support for both `&` and `§` syntax throughout the mod.

* **Nametag Manager:** Robust synchronization system:
  - Automatic sync on every player connection/disconnection.
  - State verification on config reload to ensure consistency.
  - Proper team cleanup when system is disabled.
  - Detailed logging for debugging nametag operations.

* **Command Organization:** Added nametag configuration commands:
  - `/oneria config set hideNametags <true/false>` - Toggle nametag visibility.
  - Nametag status displayed in `/oneria config status`.
  - Instant application without server restart required.

**Fixed**

* **Colors Command Display:** Resolved visual glitches in `/colors` output:
  - Color codes in examples no longer interfere with display.
  - Proper spacing and alignment in color reference table.
  - Formatting codes display correctly with usage syntax.
  - Component construction prevents code interpretation in examples.

* **Nametag Synchronization:** Fixed edge cases in nametag visibility:
  - Nametags properly hide/show when config changes.
  - Team membership correctly updated on player events.
  - No lingering team data after system disable.

* **Chat Color Parsing:** Fixed color codes not working in chat:
  - `OneriaChatFormatter` now uses `ColorHelper.parseColors()`.
  - All chat messages properly display colors and formatting.
  - Markdown and color codes work together seamlessly.

**Technical**

* **New Classes:**
  - `NametagManager` - Centralized nametag visibility control using scoreboard teams.
  - `ColorHelper` - Advanced color code parser with segment-based processing.
  - `TextSegment` (inner class) - Represents text portions with their styling.

* **Enhanced Classes:**
  - `OneriaEventHandler` - Added nametag sync on player login/logout.
  - `OneriaCommands` - Added `hideNametags` configuration command.
  - `OneriaChatFormatter` - Refactored to use `ColorHelper` for color parsing.

**Performance**

* Nametag system uses native scoreboard teams - zero performance impact.
* Color parsing optimized with segment-based processing.
* Sync operations only trigger on player events and config changes.

**Configuration**

* **New Options:**
  - `hideNametags` (Boolean) - Hide all player nametags above heads.
    - Location: `[Obfuscation Settings]` section.
    - Default: `false`.
    - Instantly toggleable via command.

**Known Limitations**

* Nametag hiding uses scoreboard teams - may conflict with other mods using team-based systems.
* Individual nametag control per player is not supported (all or nothing).

**Migration Notes**

* No breaking changes - fully backward compatible with 1.1.1.
* Nametag visibility can be toggled at any time without restart.
* `hideNametags` defaults to `false` - no behavior change unless explicitly enabled.
* `/colors` command now displays correctly - no configuration needed.
* Color codes work seamlessly in all contexts (chat, commands, nicknames).

## [1.1.1] - 2026-01-10

**Added**

* **Advanced Chat System:** Fully integrated chat formatting system similar to Better Forge Chat Reborn:
  - Customizable player name format with LuckPerms prefix/suffix support (`$prefix $name $suffix`).
  - Flexible chat message format with timestamp and color support (`$time | $name: $msg`).
  - Global chat message color configuration (16 Minecraft colors available).
  - Timestamp system with customizable Java SimpleDateFormat.
  - **Markdown Support:** Real-time markdown styling in chat messages:
    - `**text**` → **Bold**
    - `*text*` → *Italic*
    - `__text__` → Underline
    - `~~text~~` → Strikethrough
  - `/colors` command to display all available colors and formatting codes with visual preview.
  - Full integration with existing nickname system - nicknames appear in chat automatically.
  - LuckPerms suffix support added to complement existing prefix system.

**Improved**

* **Chat Integration:** Chat system now respects all existing mod features:
  - Nicknames set via `/oneria nick` are automatically used in chat.
  - LuckPerms prefixes and suffixes are properly displayed.
  - Staff permissions work seamlessly with chat formatting.
  - All color codes (§ and &) are fully supported.

* **Configuration:** New unified chat configuration section in `OneriaConfig.java`:
  - `enableChatFormat` - Toggle entire chat system on/off.
  - `playerNameFormat` - Customize name display with variables.
  - `chatMessageFormat` - Full message template customization.
  - `chatMessageColor` - Global message color setting.
  - `enableTimestamp` - Show/hide timestamps.
  - `timestampFormat` - Custom timestamp format.
  - `markdownEnabled` - Enable/disable markdown parsing.
  - `enableColorsCommand` - Toggle `/colors` command availability.

**Technical**

* **New Classes:**
  - `OneriaChatFormatter` - Central chat formatting logic with markdown parser.
  - `MixinServerGamePacketListenerImpl` - Chat message interception and formatting.

* **Enhanced Classes:**
  - `OneriaConfig` - Added complete Chat System configuration section.
  - `RpEssentials` - Added `getPlayerSuffix()` method for LuckPerms suffix retrieval.
  - `OneriaCommands` - Added `/colors` command for color reference.

* **Mixin Updates:**
  - New mixin for `ServerGamePacketListenerImpl` to intercept chat messages.
  - Proper cancellation and custom message broadcasting.

**Performance**

* Efficient regex-based markdown parsing with minimal overhead.
* Chat formatting only applies when enabled in config.
* Cached LuckPerms data retrieval for better performance.

**Migration Notes**

* No breaking changes - chat system is fully backward compatible.
* Existing nicknames will automatically appear in formatted chat.
* Default configuration provides a clean, modern chat experience.
* Chat formatting can be disabled entirely by setting `enableChatFormat = false`.

**Known Compatibility**

* ✅ Fully compatible with LuckPerms for prefixes/suffixes.
* ✅ Works seamlessly with existing nickname system.
* ✅ Compatible with all existing mod features (blur, schedule, platforms, etc.).
* ✅ Does not conflict with Minecraft's vanilla chat system.

## [1.1.0] - 2026-01-07

**Breaking Changes**

* **Mod ID Changed:** The mod ID has been updated from `oneriamod` to its final identifier. If upgrading from 1.0.x, you may need to regenerate configuration files.

**Added**

* **Schedule System (Native):** Fully integrated automatic server opening/closing with customizable times, warnings, and staff bypass.
  - Configurable opening/closing times (format HH:MM).
  - Automated warnings at 45, 30, 10, and 1 minute before closing.
  - Smart kick system that only affects non-staff players.
  - Staff receives notifications when server opens/closes.

* **Permission System:** Advanced staff detection system with multiple layers:
  - Scoreboard tags support (`admin`, `modo`, `staff`, `builder`).
  - OP level bypass (configurable from 0 to 4).
  - LuckPerms groups integration (configurable staff groups).
  - Efficient caching system for performance (30-second cache).

* **Welcome System:** Customizable welcome messages on player login:
  - Multi-line welcome messages with color code support.
  - Variable support (`{player}`, `{nickname}`).
  - Customizable sound effects (volume and pitch configurable).
  - Integration with schedule system to display server status.

* **Platform Teleportation:** Staff-only teleportation system:
  - Define custom platforms with coordinates and dimensions.
  - Quick teleport to predefined RP zones.
  - Staff notifications when platforms are used.
  - Configurable platform list via config file.
  - New alias: `/platform` (shortcut for `/oneria staff platform`).

* **Silent Commands:** Stealth moderation tools for staff:
  - `/oneria staff gamemode <mode> [target]` - Silent gamemode changes.
  - `/oneria staff tp <target>` - Silent teleportation.
  - `/oneria staff effect <target> <effect> <duration> <amplifier>` - Silent effect application.
  - All actions logged to console and notified to other staff members.
  - Optional target notification (disabled by default for stealth).

* **Nickname System:** Advanced nickname management with persistence:
  - `/oneria nick <player> <nickname>` - Set custom nicknames with color code support (§ and &).
  - `/oneria nick <player>` - Reset nickname to original name.
  - `/oneria nick list` - Display all active nicknames.
  - Full integration with proximity blur system.
  - Nicknames displayed in TabList and overhead.
  - Persistent storage in `world/data/oneriamod/nicknames.json`.
  - Automatic save on every change.
  - Instant update without reconnection required.

* **Configuration Commands:** Comprehensive in-game configuration management:
  - `/oneria config reload` - Hot-reload configuration and nicknames without restart.
  - `/oneria config status` - View current mod status with visual formatting.
  - `/oneria config set <option> <value>` - Modify any config option in real-time.
  - Over 20 configurable options accessible via commands.

* **Schedule Commands with Aliases:**
  - `/oneria schedule`, `/schedule`, or `/horaires` - View server schedule with beautiful formatting.
  - Displays current status (OPEN/CLOSED).
  - Shows opening/closing times.
  - Calculates time remaining until next event.

**Improved**

* **Obfuscation System:** Enhanced proximity blur with better performance and security:
  - Now respects custom nicknames set via `/oneria nick`.
  - Improved obfuscation algorithm that preserves color codes length.
  - Configurable obfuscation length (1-16 characters).
  - **Security Enhancement:** Rank prefixes are now ALWAYS hidden when names are obfuscated to prevent metagaming and grade detection.
  - Better handling of LuckPerms prefixes.
  - Admin view: Staff members with `opsSeeAll` enabled see nicknames with real names in italic gray next to them: `Nickname (RealName)`.

* **Staff Detection:** More reliable permission checking:
  - Multi-layered permission system (tags → OP → LuckPerms).
  - Cached results for better performance (30-second cache).
  - Automatic cache invalidation on logout.
  - Debug mode for permission troubleshooting.

* **Command Organization:** Better command structure with aliases:
  - All mod commands unified under `/oneria`.
  - Logical subcommands: `config`, `staff`, `whitelist`, `nick`, `schedule`.
  - New convenient aliases: `/platform`, `/schedule`, `/horaires`.
  - Improved command suggestions and tab completion.
  - Consistent error messages and feedback.

**Fixed**

* **Packet Handling:** Fixed `ClientboundPlayerInfoUpdatePacket` constructor issues.
* **Mixin Compatibility:** Corrected casting errors with `ServerCommonPacketListenerImpl`.
* **Mixin Obfuscation:** Resolved "Unable to locate obfuscation mapping" errors by adding `remap = false` where needed.
* **Compact Source Files:** Fixed Java 21 compilation issues with unnamed classes.
* **Schedule Logic:** Fixed edge cases with midnight transitions.
* **Nickname Persistence:** Nicknames now properly persist across server restarts via JSON storage.
* **Configuration Reload:** All systems now properly reload when config changes, including nickname system.

**Technical**

* **New Classes:**
  - `OneriaPermissions` - Centralized permission management system with caching.
  - `OneriaScheduleManager` - Schedule system with tick-based checking and smart warnings.
  - `OneriaEventHandler` - Event handling for login/logout with delayed welcome messages.
  - `OneriaCommands` - Unified command registry with comprehensive subcommands.
  - `NicknameManager` - Persistent nickname storage with automatic JSON serialization.

* **Mixin Improvements:**
  - `MixinServerPlayer` - Injects into `getDisplayName()` to support nicknames in all contexts.
  - `MixinServerCommonPacketListenerImpl` - Enhanced packet modification with admin preview and security features.
  - `ClientboundPlayerInfoUpdatePacketAccessor` - Direct packet entry manipulation for TabList.

* **Performance:**
  - Permission caching reduces overhead by 90%.
  - Schedule system only checks every 20 seconds (400 ticks).
  - Efficient packet modification with minimal performance impact.
  - Nickname loading uses lazy initialization pattern.

* **Data Storage:**
  - Nicknames stored in `world/data/oneriamod/nicknames.json`.
  - Pretty-printed JSON format for easy manual editing.
  - Automatic directory creation and error handling.
  - UUID-based storage for reliability across name changes.

**Configuration**

* **New Config Sections:**
  - `[Permissions System]` - Staff detection settings with multiple layers.
  - `[Schedule System]` - Opening/closing configuration with automated warnings.
  - `[Messages]` - Customizable kick/warning messages with variable support.
  - `[Welcome Message]` - Welcome system settings with sound configuration.
  - `[Teleportation Platforms]` - Platform definitions with dimension support.
  - `[Silent Commands]` - Moderation logging options for transparency.

* **Updated Options:**
  - `obfuscatePrefix` - Now deprecated, prefixes are always hidden during obfuscation for security.
  - `debugSelfBlur` - Fixed to properly work with admin exemptions.

**Migration Notes**

* **Configuration:** The config file structure is unchanged, but you may want to review the `obfuscatePrefix` setting as it no longer affects obfuscated names.
* **Nicknames:** Nicknames from previous versions will need to be re-set as the storage location has changed to `world/data/oneriamod/`.
* **Commands:** Old KubeJS-based `/horaires` command is now fully replaced by native implementation.
* **Permissions:** Staff permissions now use unified `OneriaPermissions.isStaff()` check across all systems.

## [1.0.1] - 2026-01-05

**Added**

* **Full Release:** Combined all core modules into a stable build.
* **Obfuscation System:** Implemented a Proximity Blur system for player names in TabList and overhead.
* **Schedule System:** Added automatic server opening/closing logic with automated kick for non-staff players.
* **Silent Commands:** Implemented /oneria staff module (gamemode, tp, effects) with stealth logging.
* **Whitelist System:** Added a specific whitelist to bypass the blur system for selected players.
* **LuckPerms Integration:** Support for LuckPerms prefixes and group-based permissions.
* **Welcome System:** Customizable welcome messages with sound support upon login.

**Fixed**

* **Syntax Errors:** Fixed invalid switch block syntax in command classes.
* **Data Handling:** Fixed casting issues and dynamic list updates for the whitelist configuration.

**Security**

* **Permissions:** Added robust permission checks using LuckPerms groups, Vanilla tags, and OP levels.
* **Staff Logging:** Commands used by staff are now logged to the console and other online staff members.

## [1.0.0] - 2026-01-04

**Added**

* **Initial Beta:** Experimental implementation of the name obfuscation (blur) system.
* Basic configuration file generation.

---

## Legend

* **Breaking Changes:** Changes that may require manual intervention or break compatibility.
* **Added:** New features or functionality.
* **Improved:** Enhancements to existing features.
* **Fixed:** Bug fixes and corrections.
* **Security:** Security-related changes.
* **Technical:** Internal/technical changes.
* **Migration Notes:** Important information for upgrading.