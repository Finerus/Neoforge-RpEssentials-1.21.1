package net.rp.rpessentials.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rp.rpessentials.module.RpModule;
import net.rp.rpessentials.network.OpenWikiPacket;
import net.rp.rpessentials.permission.RpPerm;
import net.rp.rpessentials.permission.RpPerms;
import net.rp.rpessentials.wiki.WikiIndex;
import net.rp.rpessentials.wiki.WikiServer;

import java.util.Collection;

/**
 * /rpessentials wiki: the pages written on the server (config/rpessentials/wiki).
 * <ul>
 *   <li>{@code reload}: reads the folder again at once (it is also read by itself when a file changes).</li>
 *   <li>{@code list}: every page, hidden ones too, and where its text comes from.</li>
 *   <li>{@code show <players> [page] [heading]}: opens the wiki on a page for these players (rules at the first login...).</li>
 * </ul>
 */
public final class RpWikiCommands {

    private RpWikiCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        var node = Commands.literal("wiki").requires(src -> RpModule.WIKI.on()
                && (RpPerms.has(src, RpPerm.CONFIG) || RpPerms.has(src, RpPerm.STAFF_BROADCAST)));
        node.then(Commands.literal("reload").requires(RpPerms.cmd(RpPerm.CONFIG)).executes(ctx -> {
            WikiServer.load();
            WikiServer.syncAll(ctx.getSource().getServer());
            long own = WikiServer.pages().stream().filter(p -> !WikiServer.serverTexts(p.id()).isEmpty()).count();
            ctx.getSource().sendSuccess(() -> Component.translatable("rpessentials.wiki.reloaded", own), true);
            return 1;
        }));
        node.then(Commands.literal("list").requires(RpPerms.cmd(RpPerm.CONFIG)).executes(ctx -> {
            var pages = WikiServer.pages();
            ctx.getSource().sendSuccess(() -> Component.translatable("rpessentials.wiki.list", pages.size()), false);
            for (WikiIndex.Page p : pages) {
                boolean server = !WikiServer.serverTexts(p.id()).isEmpty();
                Component line = Component.literal(" §7- §f" + p.id() + " §8[" + p.section() + "§8]")
                        .append(server ? Component.literal(" §a").append(Component.translatable("rpessentials.wiki.list.server")) : Component.empty())
                        .append(p.hidden() ? Component.literal(" §6").append(Component.translatable("rpessentials.wiki.list.hidden")) : Component.empty());
                ctx.getSource().sendSuccess(() -> line, false);
            }
            return pages.size();
        }));
        node.then(Commands.literal("show").requires(RpPerms.cmd(RpPerm.STAFF_BROADCAST))
                .then(Commands.argument("players", EntityArgument.players())
                        .executes(ctx -> show(ctx.getSource(), EntityArgument.getPlayers(ctx, "players"), "", ""))
                        .then(Commands.argument("page", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(WikiServer.pages().stream().map(WikiIndex.Page::id), b))
                                .executes(ctx -> show(ctx.getSource(), EntityArgument.getPlayers(ctx, "players"),
                                        StringArgumentType.getString(ctx, "page"), ""))
                                .then(Commands.argument("heading", StringArgumentType.greedyString())
                                        .suggests(RpWikiCommands::suggestHeadings)
                                        .executes(ctx -> show(ctx.getSource(), EntityArgument.getPlayers(ctx, "players"),
                                                StringArgumentType.getString(ctx, "page"), StringArgumentType.getString(ctx, "heading")))))));
        return node;
    }

    /** Anchors of the headings of the page typed before (text of the server language, or of the player's). */
    public static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestHeadings(
            com.mojang.brigadier.context.CommandContext<CommandSourceStack> ctx, com.mojang.brigadier.suggestion.SuggestionsBuilder b) {
        String page = StringArgumentType.getString(ctx, "page");
        String text = WikiServer.text(page, WikiServer.lang(ctx.getSource().getPlayer()));
        if (text == null) return b.buildFuture();
        return SharedSuggestionProvider.suggest(net.rp.rpessentials.wiki.WikiText.headings(
                net.rp.rpessentials.wiki.WikiText.parse(text).lines()).stream().map(net.rp.rpessentials.wiki.WikiText.Heading::anchor), b);
    }

    /** "page" or "page#anchor" for the packet that opens the wiki. */
    public static String target(String page, String heading) {
        if (heading == null || heading.isBlank()) return page;
        return page + "#" + net.rp.rpessentials.wiki.WikiText.anchor(heading);
    }

    private static int show(CommandSourceStack src, Collection<ServerPlayer> players, String page, String heading) {
        if (!page.isEmpty() && WikiServer.page(page) == null) {
            src.sendFailure(Component.translatable("rpessentials.wiki.unknown_page", page));
            return 0;
        }
        String target = target(page, heading);
        for (ServerPlayer p : players) PacketDistributor.sendToPlayer(p, new OpenWikiPacket(target));
        String shown = page.isEmpty() ? "wiki" : page;
        src.sendSuccess(() -> Component.translatable("rpessentials.wiki.shown", shown, players.size()), true);
        return players.size();
    }
}
