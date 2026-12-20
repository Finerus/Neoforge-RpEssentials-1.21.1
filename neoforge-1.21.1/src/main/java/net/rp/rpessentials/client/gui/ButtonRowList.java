package net.rp.rpessentials.client.gui;

import net.rp.rpessentials.client.skin.GuiSkin;
import net.rp.rpessentials.util.ColorHelper;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.gui.Font;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * List of rows that each hold one or more widgets (a main button, a small delete button...),
 * built on the Minecraft list widget: smooth scrolling, mouse wheel, draggable vanilla scroll bar.
 * <p>
 * The screen keeps one instance, calls {@link #layout} and {@link #setRows} when it rebuilds,
 * and adds the list again: the scroll position is kept.
 */
public class ButtonRowList extends ContainerObjectSelectionList<ButtonRowList.Row> {

    /** Space kept on each side of the rows (the scroll bar sits in the right one). */
    private static final int SIDE = 6;

    private boolean scrollToEnd;

    public ButtonRowList(Minecraft mc, int rowHeight) {
        //#if forge
        //? super(mc, 100, 100, 0, 100, rowHeight);
        //? setRenderBackground(false);
        //? setRenderTopAndBottom(false);
        //#else
        super(mc, 100, 100, 0, rowHeight);
        //#endif
    }

    /** Places the list. */
    public void layout(int x, int y, int w, int h) {
        //#if forge
        //? updateSize(w, h, y, y + h);
        //? setLeftPos(x);
        //? setScrollAmount(getScrollAmount()); // clamps to the new size
        //#else
        // Not updateSizeAndPosition(): in 1.21.1 it also moves the list back to x = 0.
        setSize(w, h);
        setPosition(x, y);
        clampScrollAmount();
        //#endif
    }

    /** Width available for the widgets of a row. */
    public int rowWidth() {
        return getRowWidth();
    }

    /** Replaces the rows and keeps the scroll position (or goes to the end after {@link #scrollToEndOnce}). */
    public void setRows(List<Row> rows) {
        double keep = getScrollAmount();
        replaceEntries(rows);
        setScrollAmount(scrollToEnd ? getMaxScroll() : keep);
        scrollToEnd = false;
    }

    /** The next {@link #setRows} shows the end of the list (for a row that was just added). */
    public void scrollToEndOnce() {
        scrollToEnd = true;
    }

    /** Space between the rows and the scroll bar. */
    private static final int BAR_GAP = 3;

    @Override
    public int getRowWidth() {
        // Rows stay centered (same hit area as the vanilla list) and leave BAR_GAP px before the bar.
        return getWidth() - SIDE * 2 - BAR_GAP * 2;
    }

    /** Same as the hit area of the vanilla list, so what is drawn is what is clicked. */
    @Override
    public int getRowLeft() {
        //#if forge
        //? return getLeft() + getWidth() / 2 - getRowWidth() / 2;
        //#else
        return getX() + getWidth() / 2 - getRowWidth() / 2;
        //#endif
    }

    @Override
    protected int getScrollbarPosition() {
        return getRight() - SIDE;
    }

    //#if forge
    //#else
    @Override
    protected void renderListBackground(GuiGraphics g) {}
    //#endif

    @Override
    //#if forge
    //? public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        //? super.render(g, mouseX, mouseY, partialTick);
    //#else
    public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(g, mouseX, mouseY, partialTick);
    //#endif
        // F8: the buttons of rows scrolled out of view are exported too.
        if (net.rp.rpessentials.client.skin.GuiTemplateExporter.capturing()) {
            for (Row row : children()) {
                for (AbstractWidget w : row.widgets) {
                    if (w instanceof net.rp.rpessentials.client.skin.SkinnedButton b) b.recordForExport();
                }
            }
        }
    }

    //#if forge
    //#else
    @Override
    protected void renderListSeparators(GuiGraphics g) {}
    //#endif

    /**
     * One line of the list: widgets and texts placed at an offset from the top left corner of the row,
     * with an optional background shared by several consecutive rows (a "block", e.g. one note).
     */
    public static class Row extends ContainerObjectSelectionList.Entry<Row> {
        private final List<AbstractWidget> widgets = new ArrayList<>();
        private final List<int[]> offsets = new ArrayList<>();
        private final List<FormattedCharSequence> texts = new ArrayList<>();
        private final List<int[]> textPos = new ArrayList<>();
        private final List<java.util.function.Supplier<net.minecraft.world.item.ItemStack>> items = new ArrayList<>();
        private final List<int[]> itemPos = new ArrayList<>();
        private String blockSprite;
        private String blockId;
        /** Built as content of the open tab: its block texture is in the tab folder (see GuiSkin). */
        private final boolean tabContent = GuiSkin.inTab();
        private int blockColor, blockIndex, blockSize = 1;
        /** Row whose widgets reach into this one (taller than a row): clicks here go to it. */
        private Row owner;
        private int ownerDistance;

        /** Rows under {@code owner}, for widgets taller than one row: clicks on them are sent to {@code owner}. */
        public static List<Row> under(Row owner, int count) {
            List<Row> out = new ArrayList<>();
            for (int i = 1; i <= count; i++) {
                Row r = new Row();
                r.owner = owner;
                r.ownerDistance = i;
                out.add(r);
            }
            return out;
        }

        /** Adds a widget at {@code offsetX} pixels from the left of the row. */
        public Row add(AbstractWidget w, int offsetX) {
            return add(w, offsetX, 0);
        }

        /** Adds a widget at ({@code offsetX}, {@code offsetY}) from the top left corner of the row. */
        public Row add(AbstractWidget w, int offsetX, int offsetY) {
            widgets.add(w);
            offsets.add(new int[]{offsetX, offsetY});
            return this;
        }

        /** Adds a text (§ codes and hex colors kept) at ({@code offsetX}, {@code offsetY}). */
        public Row text(String text, int offsetX, int offsetY) {
            return text(ColorHelper.parseSection(text).getVisualOrderText(), offsetX, offsetY);
        }

        public Row text(FormattedCharSequence text, int offsetX, int offsetY) {
            texts.add(text);
            textPos.add(new int[]{offsetX, offsetY});
            return this;
        }

        /** Adds an item icon (16×16) at ({@code offsetX}, {@code offsetY}). Empty stacks are ignored. */
        public Row item(net.minecraft.world.item.ItemStack stack, int offsetX, int offsetY) {
            if (stack != null && !stack.isEmpty()) {
                items.add(() -> stack);
                itemPos.add(new int[]{offsetX, offsetY});
            }
            return this;
        }

        /**
         * Adds an item icon asked again at every frame, for icons that change over time
         * (a {@code *} pattern or a {@code #tag} shows its items in turn). Empty stacks are not drawn.
         */
        public Row item(java.util.function.Supplier<net.minecraft.world.item.ItemStack> icon, int offsetX, int offsetY) {
            items.add(icon);
            itemPos.add(new int[]{offsetX, offsetY});
            return this;
        }

        /**
         * Background of a block of {@code size} rows; this row is number {@code index} (0 = first).
         * With the drawn interface, {@code sprite} is drawn once over the whole block; otherwise each
         * row fills its part with {@code legacyColor}.
         */
        /** Same, with its own texture: &lt;sprite&gt;_&lt;id&gt;.png first (see GuiSkin). */
        public Row block(String sprite, String id, int legacyColor, int index, int size) {
            this.blockId = id;
            return block(sprite, legacyColor, index, size);
        }

        public Row block(String sprite, int legacyColor, int index, int size) {
            this.blockSprite = sprite;
            this.blockColor = legacyColor;
            this.blockIndex = index;
            this.blockSize = Math.max(1, size);
            return this;
        }

        @Override
        public void render(GuiGraphics g, int index, int top, int left, int width, int height,
                           int mouseX, int mouseY, boolean hovering, float partialTick) {
            int rowH = ((ButtonRowList) list).itemHeight;
            boolean oldTab = GuiSkin.setTab(tabContent);
            if (blockColor != 0 || blockSprite != null) {
                boolean sprite = blockSprite != null && GuiSkin.resolve(blockSprite, blockId, "") != null;
                if (sprite) {
                    // Drawn once, by the first visible row of the block.
                    //#if forge
                    //? if (blockIndex == 0 || top < list.getTop()) {
                    //#else
                    if (blockIndex == 0 || top < list.getY()) {
                    //#endif
                        int blockTop = top - blockIndex * rowH;
                        GuiSkin.draw(g, blockSprite, blockId, "", left, blockTop, width, blockSize * rowH - 2);
                    }
                } else {
                    int bottom = blockIndex == blockSize - 1 ? top + rowH - 2 : top + rowH;
                    g.fill(left, top, left + width, bottom, blockColor);
                }
            }
            GuiSkin.setTab(oldTab);
            //#if forge
            //? int listTop = list.getTop();
            //#else
            int listTop = list.getY();
            //#endif
            // The row above is out of the list: this one draws what reaches into it.
            if (owner != null && top < listTop) owner.drawContent(g, top - ownerDistance * rowH, left, mouseX, mouseY, partialTick);
            drawContent(g, top, left, mouseX, mouseY, partialTick);
        }

        private void drawContent(GuiGraphics g, int top, int left, int mouseX, int mouseY, float partialTick) {
            for (int i = 0; i < items.size(); i++) {
                net.minecraft.world.item.ItemStack stack = items.get(i).get();
                if (stack != null && !stack.isEmpty()) {
                    g.renderItem(stack, left + itemPos.get(i)[0], top + itemPos.get(i)[1]);
                }
            }
            Font font = Minecraft.getInstance().font;
            for (int i = 0; i < texts.size(); i++) {
                g.drawString(font, texts.get(i), left + textPos.get(i)[0], top + textPos.get(i)[1], 0xFFFFFF, net.rp.rpessentials.client.skin.GuiSkin.textShadow());
            }
            for (int i = 0; i < widgets.size(); i++) {
                AbstractWidget w = widgets.get(i);
                w.setPosition(left + offsets.get(i)[0], top + offsets.get(i)[1]);
                w.render(g, mouseX, mouseY, partialTick);
            }
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (super.mouseClicked(mouseX, mouseY, button)) return true;
            return owner != null && owner.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return widgets;
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return widgets;
        }
    }
}
