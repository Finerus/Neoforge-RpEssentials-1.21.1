package net.rp.rpessentials.client.gui;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.rp.rpessentials.client.ClientFeatures;

/** Tabs and buttons of a module that is off on the server: shown greyed out, with a tooltip that names the module. */
public final class ModuleLock {

    private ModuleLock() {}

    /** True when the module is off on the server ({@code id}: RpModule.id(), null = no module). */
    public static boolean off(String id) {
        return id != null && !ClientFeatures.moduleOn(id);
    }

    public static Tooltip tooltip(String id) {
        return Tooltip.create(Component.translatable("rpessentials.gui.module_off", Component.translatable("rpessentials.module." + id)));
    }

    /** Greys out the button while the module is off. */
    public static Button lock(Button button, String id) {
        if (off(id)) {
            button.active = false;
            button.setTooltip(tooltip(id));
        }
        return button;
    }
}
