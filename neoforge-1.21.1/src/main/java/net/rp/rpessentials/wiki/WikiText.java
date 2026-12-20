package net.rp.rpessentials.wiki;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import net.rp.rpessentials.util.ColorHelper;
import net.rp.rpessentials.util.ItemIcons;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The text of a wiki page, on both sides: the client draws it (WikiScreen), the server turns it into chat or item
 * texts for the API ({@link #toComponents}).
 * <p>
 * A page may start with a header between two lines {@code ---} ({@code section: Lore}, {@code icon: minecraft:map},
 * {@code perms: ...}, {@code modules: ...}, {@code hidden: true}, {@code order: 10}). Then: {@code # Title} (the
 * first one; the next ones are headings), {@code ## Heading}, {@code ### Small heading}, {@code #### Smaller heading}
 * (each heading has an anchor for the links {@code page:id#anchor}), {@code - item} (indented with two spaces: one level more),
 * {@code > tip}, {@code ---} (a line), {@code **bold**}, {@code *italic*}, {@code __underlined__},
 * {@code ~~struck~~}, {@code `code`}, links {@code [text](target)}, items {@code [item:minecraft:diamond]} (at the
 * start of a line: icons), colors {@code &a} {@code §a} {@code &#RRGGBB} {@code <#RRGGBB>}
 * {@code <grad:#RRGGBB:#RRGGBB>text</grad>} ({@code &r}: back to the color of the line), variables
 * {@code %rpessentials:nick%}, and images alone on their line {@code ![caption](target size)}.
 */
public final class WikiText {

    public static final Pattern PLACEHOLDER = Pattern.compile("%rpessentials:([a-z0-9_]+)%");
    private static final Pattern TOKEN = Pattern.compile("\\[item:([^]\\s]+)]|\\[([^]]+)]\\(([^)]+)\\)");
    private static final Pattern LEADING_ITEMS = Pattern.compile("^((?:\\[item:[^]\\s]+]\\s*)+)(.*)$");
    private static final Pattern ITEM = Pattern.compile("\\[item:([^]\\s]+)]");
    private static final Pattern LINK = Pattern.compile("\\[([^]]+)]\\(([^)]+)\\)");

    public static final int HEADING = 0xFFD700, SUBHEADING = 0xF0C060, TEXT = 0xCCCCCC, LIST = 0xDDDDDD, TIP = 0x88CCFF;

    private WikiText() {}

    // ── File ─────────────────────────────────────────────────────────────────

    /** Header of the file (keys in lowercase) and the lines after it. */
    public record Parsed(Map<String, String> meta, List<String> lines) {}

    public static Parsed parse(String content) {
        List<String> lines = new ArrayList<>(List.of(content.replace("\r", "").replace("﻿", "").split("\n", -1)));
        Map<String, String> meta = new LinkedHashMap<>();
        if (!lines.isEmpty() && lines.get(0).trim().equals("---")) {
            int end = -1;
            for (int i = 1; i < lines.size() && i < 64; i++) if (lines.get(i).trim().equals("---")) { end = i; break; }
            if (end > 0) {
                for (int i = 1; i < end; i++) {
                    String l = lines.get(i);
                    int c = l.indexOf(':');
                    if (c <= 0 || l.trim().startsWith("#")) continue;
                    meta.put(l.substring(0, c).trim().toLowerCase(Locale.ROOT), l.substring(c + 1).trim());
                }
                lines = new ArrayList<>(lines.subList(end + 1, lines.size()));
            }
        }
        while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) lines.remove(lines.size() - 1);
        return new Parsed(meta, lines);
    }

    /** "a, b c": the words of a list of the header. */
    public static List<String> list(String value) {
        List<String> out = new ArrayList<>();
        if (value == null) return out;
        for (String s : value.replace("[", "").replace("]", "").split("[,\\s]+")) if (!s.isBlank()) out.add(s.trim());
        return out;
    }

    /** A name made into a page id (file names, the editor): "Règles du serveur" → "regles-du-serveur". */
    public static String pageId(String name) {
        String n = java.text.Normalizer.normalize(name, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return n.replaceAll("[^a-z0-9_.-]+", "-").replaceAll("^-+|-+$", "");
    }

    // ── Headings ─────────────────────────────────────────────────────────────

    /** A heading of a page: level 1 ({@code #}) to 4 ({@code ####}), its text as written and its anchor. */
    public record Heading(int level, String text, String anchor) {}

    /** 1 to 4 for a heading line ({@code # } to {@code #### }), else 0. */
    public static int headingLevel(String line) {
        int n = 0;
        while (n < line.length() && n < 5 && line.charAt(n) == '#') n++;
        return n >= 1 && n <= 4 && line.length() > n && line.charAt(n) == ' ' ? n : 0;
    }

    /** The headings of a page, without its title (the first {@code # } line); anchors made unique (-1, -2...). */
    public static List<Heading> headings(List<String> lines) {
        List<Heading> out = new ArrayList<>();
        Map<String, Integer> seen = new java.util.HashMap<>();
        boolean title = false;
        for (String line : lines) {
            int level = headingLevel(line);
            if (level == 0) continue;
            if (level == 1 && !title) { title = true; continue; }
            String text = line.substring(level + 1).trim();
            String base = anchor(text);
            int n = seen.merge(base, 1, Integer::sum) - 1;
            out.add(new Heading(level, text, n == 0 ? base : base + "-" + n));
        }
        return out;
    }

    /** A heading as plain text: no colors, no format marks, links reduced to their text, items left out. */
    public static String headingText(String s) {
        String t = ITEM.matcher(s).replaceAll("");
        t = LINK.matcher(t).replaceAll("$1");
        t = ColorHelper.stripAll(ColorHelper.translateAlternateColorCodes(t));
        t = t.replace("**", "").replace("__", "").replace("~~", "").replace("`", "").replace("*", "");
        return t.replaceAll("\\s+", " ").trim();
    }

    /** Anchor of a heading, as on GitHub: "Chat & HRP rules" → "chat-hrp-rules" (accents taken away). */
    public static String anchor(String heading) {
        String t = java.text.Normalizer.normalize(headingText(heading).toLowerCase(Locale.ROOT), java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return t.replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
    }

    /** Text of the first {@code # } line, with its colors; {@code fallback} when there is none. */
    public static String title(List<String> lines, String fallback) {
        for (String line : lines) if (line.startsWith("# ")) return line.substring(2).trim();
        return fallback;
    }

    /**
     * The lines under a heading of any level, found by its text (case and colors ignored) or its anchor, up to the
     * next heading of that level or a higher one; the whole page without its title when {@code heading} is null or
     * empty. Empty when there is no such heading.
     */
    public static List<String> section(List<String> lines, String heading) {
        List<String> out = new ArrayList<>();
        boolean all = heading == null || heading.isBlank(), in = all, title = false;
        String want = all ? "" : plain(heading), wantAnchor = all ? "" : anchor(heading);
        int start = 0;
        for (String line : lines) {
            int level = headingLevel(line);
            if (level == 1 && !title) { title = true; continue; }
            if (!all && level > 0) {
                if (in && level <= start) break;
                if (!in) {
                    String t = line.substring(level + 1);
                    if (plain(t).equals(want) || (!wantAnchor.isEmpty() && anchor(t).equals(wantAnchor))) {
                        in = true;
                        start = level;
                    }
                    continue;
                }
            }
            if (in) out.add(line);
        }
        while (!out.isEmpty() && out.get(0).isBlank()) out.remove(0);
        while (!out.isEmpty() && out.get(out.size() - 1).isBlank()) out.remove(out.size() - 1);
        return out;
    }

    private static String plain(String s) {
        return ColorHelper.stripAll(ColorHelper.translateAlternateColorCodes(s)).replace("*", "").trim().toLowerCase(Locale.ROOT);
    }

    // ── Variables ────────────────────────────────────────────────────────────

    /** Names of the variables used in these lines (not in `code`, where they are shown as written). */
    public static Set<String> placeholders(List<String> lines) {
        Set<String> out = new LinkedHashSet<>();
        for (String l : lines) {
            if (l.indexOf('%') < 0) continue;
            String[] parts = l.split("`", -1);
            for (int i = 0; i < parts.length; i += 2) {
                Matcher m = PLACEHOLDER.matcher(parts[i]);
                while (m.find()) out.add(m.group(1));
            }
        }
        return out;
    }

    /** Replaces the variables {@code values} knows, outside `code`; the others stay as written. */
    public static String fill(String line, Function<String, String> values) {
        if (values == null || line.indexOf('%') < 0) return line;
        String[] parts = line.split("`", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append('`');
            if (i % 2 == 1) { sb.append(parts[i]); continue; }
            Matcher m = PLACEHOLDER.matcher(parts[i]);
            while (m.find()) {
                String v = values.apply(m.group(1));
                m.appendReplacement(sb, Matcher.quoteReplacement(v != null ? v : m.group()));
            }
            m.appendTail(sb);
        }
        return sb.toString();
    }

    // ── Items ────────────────────────────────────────────────────────────────

    /** A line that starts with items: their texts (id, #tag or pattern) and the text after them. */
    public record LeadingItems(List<String> items, String rest) {}

    /** The items at the start of {@code s}, null when it does not start with one. */
    public static LeadingItems leadingItems(String s) {
        Matcher m = LEADING_ITEMS.matcher(s);
        if (!m.matches()) return null;
        List<String> items = new ArrayList<>();
        Matcher i = ITEM.matcher(m.group(1));
        while (i.find()) items.add(i.group(1));
        return new LeadingItems(items, m.group(2));
    }

    // ── Inline formatting ────────────────────────────────────────────────────

    /** Turns a link into a text; the client makes it clickable, the server keeps only its text. */
    public interface Links {
        Component link(String text, String target, Style base);

        /** Text only, in the color of links: for chat, books and items. */
        Links PLAIN = (text, target, base) -> Component.literal(text).withStyle(base.withColor(0x55DDFF));
    }

    /** Style of the text while reading a line: colors and § formats, plus the markdown spans open. */
    private static final class State {
        final Style base;
        Style style;
        boolean colored, bold, italic, under, strike;

        State(Style base) { this.base = base; this.style = base; }

        Style current() {
            Style s = style;
            if (bold) s = s.withBold(true).withColor(colored ? s.getColor() : TextColor.fromRgb(0xFFFFFF));
            if (italic) s = s.withItalic(true);
            if (under) s = s.withUnderlined(true);
            if (strike) s = s.withStrikethrough(true);
            return s;
        }

        void code(char c) {
            ChatFormatting f = ChatFormatting.getByCode(c);
            if (f == null) return;
            if (f == ChatFormatting.RESET) { style = base; colored = false; }
            else if (f.isColor()) { style = base.withColor(f); colored = true; }
            else style = style.applyFormat(f);
        }
    }

    /** One line of text, without its kind ({@code - }, {@code > }...), on {@code base}. */
    public static MutableComponent inline(String s, Style base, Links links) {
        MutableComponent out = Component.empty();
        State st = new State(base);
        String[] parts = s.split("`", -1);
        for (int i = 0; i < parts.length; i++) {
            // An odd part is code (unless the last ` is not closed).
            if (i % 2 == 1 && i < parts.length - (parts.length % 2 == 0 ? 1 : 0)) {
                if (!parts[i].isEmpty()) out.append(code(parts[i], st.current()));
                continue;
            }
            String part = (i % 2 == 1 ? "`" : "") + ColorHelper.translateAlternateColorCodes(parts[i]);
            Matcher m = TOKEN.matcher(part);
            int last = 0;
            while (m.find()) {
                text(out, part.substring(last, m.start()), st);
                if (m.group(1) != null) out.append(item(m.group(1), st.current()));
                else out.append(links.link(ColorHelper.stripAll(m.group(2)), m.group(3).trim(), st.current()));
                last = m.end();
            }
            text(out, part.substring(last), st);
        }
        return out;
    }

    /** Text with § codes and markdown spans. */
    private static void text(MutableComponent out, String s, State st) {
        StringBuilder run = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c == '§' && i + 1 < s.length()) {
                flush(out, run, st);
                char k = s.charAt(i + 1);
                if (k == '#' && i + 8 <= s.length() && s.substring(i + 2, i + 8).matches("[0-9a-fA-F]{6}")) {
                    st.style = st.base.withColor(Integer.parseInt(s.substring(i + 2, i + 8), 16));
                    st.colored = true;
                    i += 8;
                } else {
                    st.code(Character.toLowerCase(k));
                    i += 2;
                }
                continue;
            }
            String token = s.startsWith("**", i) ? "**" : s.startsWith("__", i) ? "__" : s.startsWith("~~", i) ? "~~" : c == '*' ? "*" : null;
            if (token != null) {
                boolean open = switch (token) { case "**" -> st.bold; case "__" -> st.under; case "~~" -> st.strike; default -> st.italic; };
                if (open || closedLater(s, i + token.length(), token)) {
                    flush(out, run, st);
                    switch (token) {
                        case "**" -> st.bold = !open;
                        case "__" -> st.under = !open;
                        case "~~" -> st.strike = !open;
                        default -> st.italic = !open;
                    }
                    i += token.length();
                    continue;
                }
            }
            run.append(c);
            i++;
        }
        flush(out, run, st);
    }

    private static void flush(MutableComponent out, StringBuilder run, State st) {
        if (run.isEmpty()) return;
        out.append(Component.literal(run.toString()).withStyle(st.current()));
        run.setLength(0);
    }

    /** The span opened at {@code from} is closed later, and does not start with a space ("2 * 3" is no italic). */
    private static boolean closedLater(String s, int from, String token) {
        if (from >= s.length() || Character.isWhitespace(s.charAt(from))) return false;
        int at = s.indexOf(token, from);
        while (at >= 0 && token.equals("*") && s.startsWith("**", at)) at = s.indexOf('*', at + 2);
        return at > from;
    }

    /** `code`: in yellow; a code starting with / is a command, which goes into the chat on click. */
    private static Component code(String text, Style base) {
        Style s = base.withColor(ChatFormatting.YELLOW).withBold(false).withItalic(false);
        if (text.startsWith("/")) {
            s = s.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, text))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("rpessentials.wiki.link.command")));
        }
        return Component.literal(text).withStyle(s);
    }

    /** [item:id]: the name of the item, its tooltip on hover. */
    private static Component item(String raw, Style base) {
        ItemStack stack = ItemIcons.first(raw);
        if (stack.isEmpty()) return Component.literal(raw).withStyle(base.withColor(ChatFormatting.RED));
        return stack.getHoverName().copy().withStyle(base.withColor(0x7FDBFF)
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(stack))));
    }

    // ── Whole text (server side, API) ────────────────────────────────────────

    /**
     * One text per line, for a chat message, a book or the lines of an item: headings in gold, lists with a dot, tips
     * in blue; links keep their text. Images and the title are left out, the variables are filled by {@code values}.
     */
    public static List<Component> toComponents(List<String> lines, Function<String, String> values) {
        List<Component> out = new ArrayList<>();
        boolean gap = true;
        for (String raw : lines) {
            String line = fill(raw.stripTrailing(), values);
            int level = headingLevel(line);
            if ((level == 1 && out.isEmpty()) || line.startsWith("![")) continue; // the title, at the top
            if (line.isBlank()) {
                if (!gap) out.add(Component.empty());
                gap = true;
                continue;
            }
            gap = false;
            Style plain = Style.EMPTY.withItalic(false);
            if (level > 0) out.add(inline(line.substring(level + 1), headingStyle(level, plain), Links.PLAIN));
            else if (line.trim().equals("---")) out.add(Component.literal("────────────").withStyle(plain.withColor(0x555555)));
            else if (line.startsWith("> ")) out.add(inline(line.substring(2), plain.withColor(TIP).withItalic(true), Links.PLAIN));
            else {
                ListItem li = listItem(line);
                if (li != null) {
                    out.add(Component.literal("  ".repeat(li.level()) + (li.number() != null ? li.number() + ". " : "• ")).withStyle(plain.withColor(ChatFormatting.GOLD))
                            .append(inline(li.text(), plain.withColor(LIST), Links.PLAIN)));
                } else {
                    out.add(inline(line, plain.withColor(TEXT), Links.PLAIN));
                }
            }
        }
        while (!out.isEmpty() && out.get(out.size() - 1).getString().isEmpty()) out.remove(out.size() - 1);
        return out;
    }

    /** Look of a heading: {@code #} gold, bold and underlined, {@code ##} gold and bold, {@code ###} light gold, {@code ####} bold. */
    public static Style headingStyle(int level, Style base) {
        return switch (level) {
            case 1 -> base.withColor(HEADING).withBold(true).withUnderlined(true);
            case 2 -> base.withColor(HEADING).withBold(true);
            case 3 -> base.withColor(SUBHEADING);
            default -> base.withColor(TEXT).withBold(true);
        };
    }

    /** A line of a list: its level (0, 1, 2), its text, and its number for "1. " (null for "- "). */
    public record ListItem(int level, String text, String number) {}

    private static final java.util.regex.Pattern NUMBERED = java.util.regex.Pattern.compile("(\\d{1,2})\\. (.*)");

    public static ListItem listItem(String line) {
        int spaces = 0;
        while (spaces < line.length() && line.charAt(spaces) == ' ') spaces++;
        String rest = line.substring(spaces);
        java.util.regex.Matcher m = NUMBERED.matcher(rest);
        if (m.matches()) return new ListItem(Math.min(2, spaces / 2), m.group(2), m.group(1));
        if (!rest.startsWith("- ") && !rest.startsWith("* ")) return null;
        return new ListItem(Math.min(2, spaces / 2), rest.substring(2), null);
    }
}
