---
# Example page of the server wiki. Files starting with _ are not shown: copy this one as lore.md (any name) to try it.
# The header (between the two --- lines) is optional. Every key is optional too.
section: &6Server
icon: minecraft:writable_book
order: 10
# perms: moderation.warn          (only players with one of these RpEssentials permissions see it)
# modules: dice                   (only while one of these modules is on)
# hidden: true                    (not in the list: opened by a link, /rp wiki <page> or the API)
---
# &6Welcome to the server
Hello **%rpessentials:display%**! This page is written in config/rpessentials/wiki/ and shown at once, no restart.

## Text
- **bold**, *italic*, __underlined__, ~~struck~~, `code`, a command: `/rp help`.
- Colors: &aMinecraft codes&r, &#FF8800hex codes&r, <#55CCFF>tags<#CCCCCC> and <grad:#FF5555:#5555FF>gradients</grad>.
  - Two spaces before the dash: one level more.
> A tip, in blue.

---

## Links
- [Another page](page:start), [a command](/rp afk), [a website](https://minecraft.net).

## Items
[item:minecraft:diamond] At the start of a line, an item is an icon (its tooltip on hover).
[item:minecraft:iron_ingot][item:minecraft:gold_ingot][item:#minecraft:logs] Several, or a tag shown in turn.
In a sentence it is a name: [item:minecraft:emerald].

## Images
Put a PNG in config/rpessentials/wiki/images/, then write its name. Without a size, the image keeps its own size.
![The caption, under the image](map.png 200)
![](minecraft:textures/item/compass_00.png 32 left)
