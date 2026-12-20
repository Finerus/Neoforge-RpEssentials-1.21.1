package net.rp.rpessentials.module;

import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.rp.rpessentials.RpEssentials;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Removes the commands of a module that is off: their requirement also asks the module. Like any requirement, it hides
 * the command from the tree sent to the players, from the suggestions, and refuses it when typed. Done before the
 * unprefixed copies are made (CommandToggles, lowest priority), so the copies follow too.
 */
@EventBusSubscriber(modid = RpEssentials.MODID)
public final class ModuleCommands {

    private static final List<String> MISSING = new ArrayList<>();
    private static Field requirement;

    private ModuleCommands() {}

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        MISSING.clear();
        CommandNode<CommandSourceStack> root = event.getDispatcher().getRoot();
        for (RpModule module : RpModule.values()) {
            for (String path : module.commands()) {
                CommandNode<CommandSourceStack> node = root;
                for (String part : path.split(" ")) {
                    node = node.getChild(part);
                    if (node == null) break;
                }
                if (node == null) MISSING.add(path);
                else guard(node, module);
            }
        }
        if (!MISSING.isEmpty()) RpEssentials.LOGGER.debug("[Modules] Commands not found (other mod, or option off): {}", MISSING);
    }

    private static void guard(CommandNode<CommandSourceStack> node, RpModule module) {
        Predicate<CommandSourceStack> before = node.getRequirement();
        try {
            if (requirement == null) {
                requirement = CommandNode.class.getDeclaredField("requirement");
                requirement.setAccessible(true);
            }
            requirement.set(node, (Predicate<CommandSourceStack>) src -> module.on() && before.test(src));
        } catch (ReflectiveOperationException | RuntimeException e) {
            RpEssentials.LOGGER.warn("[Modules] The commands of a module that is off cannot be hidden: {}", e.toString());
        }
    }

    /** Paths of the modules that were not found in the last registration. */
    public static List<String> missing() { return List.copyOf(MISSING); }
}
