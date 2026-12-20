package net.rp.rpessentials.api;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.rp.rpessentials.commands.RpChatUi;
import net.rp.rpessentials.config.MessagesConfig;
import net.rp.rpessentials.lang.Msg;
import net.rp.rpessentials.util.ColorHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * The chat layout of RpEssentials (title and line, sections, "label: value", rows, pages with clickable arrows), so
 * that the messages of another mod look like those of the mod. Server side.
 * <p>
 * Texts may hold color codes ({@code §} or {@code &}, {@code <#RRGGBB>}, {@code <grad:#RRGGBB:#RRGGBB>}). The words
 * of the mod (ON / OFF, "Page 1/3") are in the language of the reader.
 * <pre>{@code
 * List<Home> homes = ...;
 * int pages = RpText.pageCount(homes.size());
 * RpText.Message msg = RpText.message().header("Homes");
 * for (Home h : RpText.page(homes, page)) msg.keyValue(h.name(), h.position());
 * msg.pager(page, pages, "/homes list").send(source);
 * }</pre>
 */
public final class RpText {

    /** Lines in a page of {@link #page}. */
    public static final int PAGE_SIZE = RpChatUi.PAGE_SIZE;

    private RpText() {}

    // ── Pieces ───────────────────────────────────────────────────────────────

    /** The long line under a title. */
    public static Component line() { return ColorHelper.parseSection(RpChatUi.LINE); }

    /** The short line above a section. */
    public static Component miniLine() { return ColorHelper.parseSection(RpChatUi.MINI_LINE); }

    /** "label: value", label in gray. */
    public static Component keyValue(String label, String value) { return text(RpChatUi.kv(label, value)); }

    /** Items on one line, separated by a gray bar. */
    public static Component row(String... items) { return text(String.join(" §8| ", items)); }

    /** ON or OFF, in the language of the reader. */
    public static Component onOff(CommandSourceStack reader, boolean on) {
        return text(Msg.get(reader, on ? MessagesConfig.UI_ON : MessagesConfig.UI_OFF));
    }

    /** A text with color codes. */
    public static Component text(String text) { return ColorHelper.parseColors(text); }

    // ── Pages ────────────────────────────────────────────────────────────────

    /** Number of pages of {@link #PAGE_SIZE} lines (1 at least). */
    public static int pageCount(int total) { return pageCount(total, PAGE_SIZE); }

    public static int pageCount(int total, int perPage) {
        int size = Math.max(1, perPage);
        return Math.max(1, (total + size - 1) / size);
    }

    /** The items of a page (from 1; a page out of range gives the first or the last one). */
    public static <T> List<T> page(List<T> all, int page) { return page(all, page, PAGE_SIZE); }

    public static <T> List<T> page(List<T> all, int page, int perPage) {
        int size = Math.max(1, perPage);
        int current = Math.max(1, Math.min(page, pageCount(all.size(), size)));
        int from = (current - 1) * size;
        return List.copyOf(all.subList(Math.min(from, all.size()), Math.min(all.size(), from + size)));
    }

    /**
     * {@code [<<] Page 2/5 [>>]}: a click runs {@code command + " " + page} ("/homes list" gives "/homes list 3"),
     * an arrow with no page behind it is gray.
     */
    public static Component pager(CommandSourceStack reader, int page, int pages, String command) {
        return RpChatUi.pager(reader, page, pages, command);
    }

    // ── A whole message ──────────────────────────────────────────────────────

    public static Message message() { return new Message(); }

    /** Lines sent one by one: colors to a player, plain text to the console and the command blocks. */
    public static final class Message {

        private interface Line { Component get(CommandSourceStack reader); }

        private final List<Line> lines = new ArrayList<>();

        private Message() {}

        /** The title in bold gold, and the long line. */
        public Message header(String title) {
            lines.add(r -> RpText.text("§6§l" + title));
            lines.add(r -> RpText.line());
            return this;
        }

        /** The short line, and the name of the section in bold yellow. */
        public Message section(String label) {
            lines.add(r -> miniLine());
            lines.add(r -> RpText.text("§e§l" + label));
            return this;
        }

        public Message keyValue(String label, String value) {
            lines.add(r -> RpText.keyValue(label, value));
            return this;
        }

        /** "label: ON" or "label: OFF". */
        public Message flag(String label, boolean on) {
            lines.add(r -> RpText.text("§7" + label + ": ").copy().append(onOff(r, on)));
            return this;
        }

        public Message row(String... items) {
            lines.add(r -> RpText.row(items));
            return this;
        }

        public Message text(String text) {
            lines.add(r -> RpText.text(text));
            return this;
        }

        public Message add(Component line) {
            lines.add(r -> line);
            return this;
        }

        public Message line() {
            lines.add(r -> RpText.line());
            return this;
        }

        /** Arrows to the other pages; nothing when there is only one page. */
        public Message pager(int page, int pages, String command) {
            if (pages > 1) lines.add(r -> RpText.pager(r, page, pages, command));
            return this;
        }

        /** The lines as the reader gets them (for a book, a GUI...). */
        public List<Component> build(CommandSourceStack reader) {
            List<Component> out = new ArrayList<>(lines.size());
            for (Line l : lines) out.add(l.get(reader));
            return out;
        }

        public void send(CommandSourceStack to) {
            boolean player = to.getEntity() instanceof ServerPlayer;
            for (Component c : build(to)) {
                if (player) {
                    ((ServerPlayer) to.getEntity()).sendSystemMessage(c);
                } else {
                    MutableComponent plain = Component.literal(ColorHelper.stripAll(c.getString()));
                    to.sendSuccess(() -> plain, false);
                }
            }
        }

        public void send(ServerPlayer to) { send(to.createCommandSourceStack()); }
    }
}
