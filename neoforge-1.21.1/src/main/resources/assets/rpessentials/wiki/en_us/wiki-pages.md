# Writing pages
The server can add its own pages (lore, rules, guides...) or replace those of the mod, without building anything: they are text files in the folder of the server.

## Set it up quickly
1. Open the folder `config/rpessentials/wiki/` of the server.
2. Make a file `Server rules.md`, write `# Server rules` on the first line, then your text.
3. Save: the page is in the wiki within 2 seconds, as `server-rules`.
4. Or in game: **New** at the bottom of the wiki (permission `wiki.edit`).

## Where to put them
- `config/rpessentials/wiki/<page>.md`: a page, for every language. The name of the file becomes the name of the page (`Server rules.md` gives `server-rules`).
- `config/rpessentials/wiki/en_us/<page>.md`: the same page, for one language (it goes before the one above).
- `config/rpessentials/wiki/images/`: the images (PNG, 1 MB at most), sent to the players when a page shows them.
- A file with the name of a page of the mod (`start.md`...) replaces its text.
- A file whose name starts with _ is left out: drafts, and `_example.md`, the example made at the first start.
- Save the file: the wiki is updated in game by itself, within 2 seconds. `/rpessentials wiki reload` does it at once, `/rpessentials wiki list` shows every page.

## The header (optional)
Between two lines `---`, at the very top of the file, one option per line:
- `section: Lore`: the section of the page; `players`, `staff` (only the staff see it when the page has no `perms`), or a name of your own (with colors): the sections of the server are listed first.
- `icon: minecraft:map`: an item before its name in the list (a tag `#minecraft:logs` too).
- `perms: moderation.warn`: only for who has one of these RpEssentials permissions; `modules: dice`: only while one of these modules is on.
- `hidden: true`: not in the list; opened by a link, `/rp wiki <page>` or the API.
- `order: 10`: smaller first in its section (without it, after the pages of the mod).

## The text
- First line: a title after "# ". Then: "# ", "## ", "### " and "#### " for headings, from the biggest to the smallest, "- " for a list (two spaces before: one level more), "1. " for steps, "1. " for steps, "> " for a tip, "---" for a line.
- **Bold** between two pairs of stars, *italic* between two stars, __underlined__, ~~struck~~.
- Colors: `&a`, `&#FF8800`, `<#FF8800>` and gradients `<grad:#FF5555:#5555FF>text</grad>`; `&r` goes back to the color of the line.
- Code between two backticks; a code starting with / is a command, which goes into the chat on click: `/rp wiki`.
- Variables of the player who reads: `%rpessentials:display%`, `%rpessentials:role%`, `%rpessentials:playtime%`... (those of RpEssentials and of other mods). See [the list](#the-variables).
- A link: the text in square brackets, followed by its target in parentheses. Targets: `page:dice` (a page), `page:dice#rolling` (a heading of a page), `#the-text` (a heading of this page), `config:chat:Chat System.proximityChatDistance` (an option of the Config Manager, highlighted), `/rp afk` (a command), an https address.
Example: [the distance of the proximity chat](config:chat:Chat System.proximityChatDistance).

## Contents and links to a heading
- The headings of the open page are listed under it, on the left, as on GitHub: a click goes there, the one you are reading is in yellow.
- Each heading has an anchor: its text in lowercase, without accents or colors, spaces made into dashes ("Chat rules" gives `chat-rules`). Two same headings: `-1`, `-2` after it.
- `/rp wiki <page> [heading]` opens a page at a heading; the headings are suggested while typing.

## The variables
- Player: `nick`, `name`, `display` (nickname, else name), `role`, `role_group`, `professions`, `professions_ids`, `profession_count`, `warns`, `muted`, `playtime`, `vanished`, `vanish_level`.
- Server: `online` (visible players online).
- Schedule: `server_open` (true/false), `schedule` (short status: open, closing in...), `next_opening` and `next_closing` ("18:00" today, else "Monday 18:00"), `until_opening` and `until_closing` ("2h 15min"), `death_hour` (true/false), `hrp` (allowed, tolerated or no).
- Written `%rpessentials:<name>%`. They also work in the other texts of the mod that take them, and other mods can add their own (`RpPlaceholders.register`).
- They are updated each time the wiki is opened.

## In-game editor
- With the permission `wiki.edit` (operators of level 2 by default), two buttons at the bottom of the wiki: **Edit** (the open page) and **New**.
- On the left the text of the file, header included; on the right the preview, as the players will see it, made again while typing.
- The buttons at the top write at the cursor: colors, bold, headings, lists, links, the item in your hand, an image, a variable, and the whole header (lines commented out, remove the "#" to use one).
- **For:** chooses the file: every language, or one only (its folder). The green dot: that file exists already. A page of the mod is written for your language only by default, its other translations stay.
- **Delete** removes the file of that language (a page of the mod gets its text back). Saving writes the same file again, even when its name has accents or spaces.
- If someone saved the page after you opened it, your save is refused and the editor stays open with your text: **Overwrite** writes it anyway.

## Items and images
- `[item:minecraft:diamond]` at the start of a line: the icon of the item, with its tooltip on hover (several in a row: a row of icons; a tag: its items in turn). In a sentence: its name.
- An image, alone on its line: an exclamation mark, a caption in square brackets (may be empty), then the target in parentheses.
- Target: `map.png` (images folder of the server) or `rpessentials:textures/item/license_card.png` (a resource pack).
- Size, after the target: nothing (its own size), `120` (width, the height follows), `x60` (height) or `120x60` (both). Too wide, it is made smaller without being stretched. Then `left`, `center` (default) or `right`.
![](rpessentials:textures/item/license_card.png 32)

## API (other mods)
- `RpWiki.getLines(player, page, section)`: a page or one of its sections (a heading of any level, by its text or its anchor) as texts, ready for the lines of an item, a book or the chat; `getText`, `getSection` for the raw text.
- `RpWiki.setPage`, `setText` (while the server runs), `save` (written in the folder), `open` (opens the wiki for a player).
- `RpEssentialsAPI.registerWikiPage(...)`: a page whose text is in the assets of a mod, on both sides.
- `RpText`: messages laid out like those of the mod (title and line, sections, `label: value`, pages with clickable arrows).

## Access
- The **Wiki** module turns it off for everyone; [who may open it](config:modules:Wiki.wikiAccess): everyone or the staff.
- `/rpessentials wiki show <players> [page] [heading]` opens a page for some players (the rules, for example).
- The texts of the server of a page kept for some permissions are only sent to those who can read it; while the wiki is off, or kept for the staff, nothing of the server is sent to the others.

---
> More details: [In-game Wiki](https://github.com/Finerus/Neoforge-RpEssentials-1.21.1/wiki/15.-In-game-Wiki) on the GitHub wiki.
