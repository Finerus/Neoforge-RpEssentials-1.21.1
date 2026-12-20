package net.rp.rpessentials.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Items written as text: an id ({@code minecraft:diamond}, a block works too), a tag ({@code #minecraft:logs}) or a
 * pattern ({@code minecraft:*_log}). Used by the lists of the Profession Editor and by the wiki. Both sides.
 */
public final class ItemIcons {

    private static final int MAX = 64;
    private static final Map<String, List<ItemStack>> CACHE = new ConcurrentHashMap<>();

    private ItemIcons() {}

    /** Every item the text stands for (64 at most); empty when there is none. Text after a ';' is ignored. */
    public static List<ItemStack> resolve(String raw) {
        String clean = (raw.contains(";") ? raw.substring(0, raw.indexOf(';')) : raw).trim();
        List<ItemStack> out = new ArrayList<>();
        if (clean.isEmpty()) return out;
        if (clean.startsWith("#")) {
            ResourceLocation rl = ResourceLocation.tryParse(clean.substring(1));
            if (rl == null) return out;
            BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM, rl)).ifPresent(set -> {
                for (var h : set) {
                    if (out.size() >= MAX) break;
                    out.add(new ItemStack(h.value()));
                }
            });
            if (out.isEmpty()) {
                BuiltInRegistries.BLOCK.getTag(TagKey.create(Registries.BLOCK, rl)).ifPresent(set -> {
                    for (var h : set) {
                        if (out.size() >= MAX) break;
                        Item it = h.value().asItem();
                        if (it != Items.AIR) out.add(new ItemStack(it));
                    }
                });
            }
            return out;
        }
        if (clean.contains("*")) {
            for (ResourceLocation id : BuiltInRegistries.ITEM.keySet()) {
                if (out.size() >= MAX) break;
                if (RpEssentialsPatternUtils.matchesPattern(id.toString(), clean)) {
                    Item it = BuiltInRegistries.ITEM.get(id);
                    if (it != Items.AIR) out.add(new ItemStack(it));
                }
            }
            return out;
        }
        ResourceLocation rl = ResourceLocation.tryParse(clean);
        if (rl == null) return out;
        Item item = BuiltInRegistries.ITEM.getOptional(rl).orElse(Items.AIR);
        if (item == Items.AIR) item = BuiltInRegistries.BLOCK.getOptional(rl).map(Block::asItem).orElse(Items.AIR);
        if (item != Items.AIR) out.add(new ItemStack(item));
        return out;
    }

    /** Same, kept: the lists of a tag do not change while the game runs. */
    public static List<ItemStack> cached(String raw) {
        return CACHE.computeIfAbsent(raw, ItemIcons::resolve);
    }

    /** The item to show now: a tag or a pattern shows its items in turn, one per second. Empty when there is none. */
    public static ItemStack cycle(String raw) {
        List<ItemStack> l = cached(raw);
        if (l.isEmpty()) return ItemStack.EMPTY;
        return l.get((int) ((System.currentTimeMillis() / 1000L) % l.size()));
    }

    /** The first item, or empty. */
    public static ItemStack first(String raw) {
        List<ItemStack> l = cached(raw);
        return l.isEmpty() ? ItemStack.EMPTY : l.get(0);
    }

    /** Lists of tags can change with a datapack reload. */
    public static void clearCache() { CACHE.clear(); }
}
