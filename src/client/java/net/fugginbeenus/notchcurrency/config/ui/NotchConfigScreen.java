package net.fugginbeenus.notchcurrency.config.ui;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.config.NotchConfig;
import net.fugginbeenus.notchcurrency.config.NotchConfigIO;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.ActionEntry;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.BoolEntry;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.NumberEntry;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.SelectEntry;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.SliderEntry;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.StringEntry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class NotchConfigScreen extends Screen implements net.fugginbeenus.notchcurrency.compat.GuiScale.Wide {

    private static final int ROW_H = 17, HEADER_H = 18, TOGGLE_W = 34;
    private static final Set<String> COLLAPSED = new HashSet<>();
    private static final int RAIL_W = 122, RAIL_ROW = 17, RAIL_MIN = 500;
    private record Group(String name, List<String> sections) {}
    private static final List<Group> GROUPS = List.of(
            new Group("Money", List.of("Economy", "Currency", "Treasury", "Loans", "Savings Interest",
                    "Wealth Tax", "Trading", "Audit Log")),
            new Group("Shops", List.of("Shops", "Shop Rent", "Villager Trades")),
            new Group("Services", List.of("Enchanter", "Cosmetics", "Waystone Fee")),
            new Group("Games", List.of("Gambling", "Raffle", "Crates")),
            new Group("Bounties", List.of("Bounty Board")),
            new Group("NPCs and factions", List.of("NPCs", "Factions")),
            new Group("NPC owners", List.of("NPC look", "NPC moves", "NPC role", "NPC talk", "NPC pose",
                    "NPC manage")),
            new Group("World and HUD", List.of("Balloon Crates", "Golden Cache", "Text", "HUD")));
    private static int lastGroup = 0;

    private final Screen parent;
    private final NotchConfig cfg;
    private final List<ConfigEntry> entries;
    private int px, py, pw, ph;
    private int listTop, listBottom;
    private double scroll;
    private boolean draggingBar;
    private SliderEntry draggingSlider;
    private EditBox search;
    private EditBox editField;
    private ConfigEntry editing;
    private int editingY;
    private record Row(String header, ConfigEntry entry, int y) {}
    private final List<Row> rows = new ArrayList<>();
    private int contentH;
    private boolean rail;
    private int lx;
    private final int[] groupCounts = new int[GROUPS.size() + 1];

    public static Screen create(Screen parent) {
        return new NotchConfigScreen(parent);
    }

    private NotchConfigScreen(Screen parent) {
        super(Component.literal("Notch Currency"));
        this.parent = parent;
        this.cfg = NotchConfigIO.get();
        this.entries = ConfigEntries.build(cfg);
    }

    @Override
    public int guiWidth() {
        return RAIL_MIN + 8;
    }

    @Override
    protected void init() {
        pw = Math.min(530, this.width - 8);
        rail = pw >= RAIL_MIN;
        if (!rail) pw = Math.min(400, this.width - 8);
        ph = this.height - 16;
        px = (this.width - pw) / 2;
        lx = rail ? px + RAIL_W + 10 : px;
        py = 8;
        listTop = py + 42;
        listBottom = py + ph - 28;

        String keep = search == null ? "" : search.getValue();
        search = new EditBox(this.font, px + 27, py + 24, pw - 42, 10, Component.literal("search"));
        search.setBordered(false);
        search.setMaxLength(64);
        search.setValue(keep);
        search.setResponder(s -> scroll = 0);
        addWidget(search);
        closeEdit(false);
    }

    private void buildRows() {
        rows.clear();
        String query = search.getValue().trim().toLowerCase();
        boolean searching = !query.isEmpty();
        java.util.Arrays.fill(groupCounts, 0);
        for (ConfigEntry e : entries) {
            if (!searching || e.matches(query)) groupCounts[groupOf(e.category)]++;
        }
        if (rail && !searching && groupCounts[lastGroup] == 0) {
            for (int i = 0; i < groupCounts.length; i++) {
                if (groupCounts[i] > 0) { lastGroup = i; break; }
            }
        }
        int y = 0;
        String open = null;
        for (ConfigEntry e : entries) {
            if (searching && !e.matches(query)) continue;
            if (rail && !searching && groupOf(e.category) != lastGroup) continue;
            if (!e.category.equals(open)) {
                if (open != null) y += 6;
                open = e.category;
                rows.add(new Row(open, null, y));
                y += HEADER_H;
            }
            if (!searching && COLLAPSED.contains(e.category)) continue;
            rows.add(new Row(null, e, y));
            y += ROW_H;
        }
        contentH = y;
    }

    private static int groupOf(String category) {
        for (int i = 0; i < GROUPS.size(); i++) {
            if (GROUPS.get(i).sections().contains(category)) return i;
        }
        return GROUPS.size();
    }

    private int railY(int i) { return listTop + 3 + i * RAIL_ROW; }

    private void drawRail(GuiGraphics ctx, int mouseX, int mouseY) {
        boolean searching = !search.getValue().trim().isEmpty();
        int x = px + 11;
        NotchWidgets.inset(ctx, x, listTop, RAIL_W, listBottom - listTop, 0xFFC6C6C6);
        for (int i = 0; i < groupCounts.length; i++) {
            if (i == GROUPS.size() && groupCounts[i] == 0) break;
            String name = i < GROUPS.size() ? GROUPS.get(i).name() : "Other";
            String count = Integer.toString(groupCounts[i]);
            int ry = railY(i);
            boolean selected = !searching && i == lastGroup;
            boolean hover = hit(mouseX, mouseY, x + 2, ry, RAIL_W - 4, RAIL_ROW - 1);
            int text = groupCounts[i] == 0 ? NotchTheme.TEXT_MUTED : NotchTheme.TEXT_DARK;
            if (selected) {
                NotchWidgets.primaryButton(ctx, this.font, x + 2, ry, RAIL_W - 4, RAIL_ROW - 1, "", hover);
                text = NotchTheme.TEXT_LIGHT;
            } else if (hover) {
                ctx.fill(x + 2, ry, x + RAIL_W - 2, ry + RAIL_ROW - 1, 0x20000000);
            }
            String shown = this.font.plainSubstrByWidth(name, RAIL_W - 12 - this.font.width(count) - 4);
            ctx.drawString(this.font, shown, x + 6, ry + 4, text, selected);
            ctx.drawString(this.font, count, x + RAIL_W - 6 - this.font.width(count), ry + 4,
                    selected ? NotchTheme.TEXT_LIGHT : NotchTheme.TEXT_MUTED, selected);
        }
    }

    private boolean clickRail(double mouseX, double mouseY) {
        if (!rail) return false;
        for (int i = 0; i < groupCounts.length; i++) {
            if (i == GROUPS.size() && groupCounts[i] == 0) break;
            if (!hit((int) mouseX, (int) mouseY, px + 13, railY(i), RAIL_W - 4, RAIL_ROW - 1)) continue;
            if (!search.getValue().isEmpty()) search.setValue("");
            if (lastGroup != i) NotchWidgets.tick();
            lastGroup = i;
            scroll = 0;
            return true;
        }
        return false;
    }

    private double maxScroll() {
        return Math.max(0, contentH - (listBottom - listTop));
    }


    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    //?}
        //? if >=26.1 {
        /*if (this.minecraft != null && this.minecraft.level == null) extractPanorama(ctx, delta);
        renderTransparentBackground(ctx);
        *///?} elif >=1.21 {
        /*if (this.minecraft != null && this.minecraft.level == null) renderPanorama(ctx, delta);
        renderTransparentBackground(ctx);
        *///?} else {
        renderBackground(ctx);
        //?}
        buildRows();
        scroll = Math.max(0, Math.min(scroll, maxScroll()));

        NotchWidgets.panel(ctx, px, py, pw, ph);
        NotchWidgets.title(ctx, this.font, "Notch Currency", px + pw / 2, py + 7, NotchWidgets.Plate.STEEL);
        NotchWidgets.inset(ctx, px + 11, py + 19, pw - 22, 18, NotchTheme.DEEP);
        magnifier(ctx, px + 16, py + 23, 0xFFA0A0A0);
        if (rail) drawRail(ctx, mouseX, mouseY);

        ConfigEntry hoveredEntry = null;
        boolean hoveredReset = false;
        int stripe = 0;

        ctx.enableScissor(lx + 1, listTop, px + pw - 1, listBottom);
        for (Row row : rows) {
            int ry = listTop + row.y() - (int) scroll;
            if (ry + HEADER_H < listTop || ry > listBottom) continue;

            if (row.header() != null) {
                stripe = 0;
                boolean folded = COLLAPSED.contains(row.header());
                Component title = Component.literal(row.header()).withStyle(net.minecraft.ChatFormatting.BOLD);
                ctx.fill(lx + 8, ry + 1, px + pw - 18, ry + HEADER_H - 1, 0xFFBDBDBD);
                ctx.fill(lx + 8, ry + HEADER_H - 2, px + pw - 18, ry + HEADER_H - 1, 0xFF9A9A9A);
                NotchWidgets.triangle(ctx, lx + 19, ry + 7, folded, NotchTheme.TEXT_DARK);
                ctx.drawString(this.font, title, lx + 28, ry + 5, NotchTheme.TEXT_DARK, false);
            } else {
                ConfigEntry e = row.entry();
                boolean rowHover = mouseY >= ry && mouseY < ry + ROW_H
                        && mouseX >= lx + 8 && mouseX < px + pw - 18
                        && mouseY >= listTop && mouseY < listBottom;
                if (stripe++ % 2 == 1) ctx.fill(lx + 8, ry, px + pw - 18, ry + ROW_H, 0x10000000);
                if (rowHover) {
                    ctx.fill(lx + 8, ry, px + pw - 18, ry + ROW_H, 0x18000000);
                    hoveredEntry = e;
                }
                ctx.drawString(this.font,
                        this.font.plainSubstrByWidth(e.label, labelW()), lx + 16, ry + 4,
                        NotchTheme.TEXT_DARK, false);
                if (!e.isDefault()) {
                    boolean rh = rowHover && mouseX >= resetX() && mouseX < resetX() + 13;
                    NotchWidgets.neutralButton(ctx, this.font, resetX(), ry + 2, 13, 13, "", rh);
                    leftTriangle(ctx, resetX() + 6, ry + 8, rh ? NotchTheme.TEXT_DARK : NotchTheme.TEXT_MUTED);
                    if (rh) hoveredReset = true;
                }
                drawControl(ctx, e, ry, mouseX, mouseY, rowHover);
            }
        }
        ctx.disableScissor();

        if (maxScroll() > 0) {
            int trackX = px + pw - 14, trackW = 6;
            int trackH = listBottom - listTop;
            NotchWidgets.inset(ctx, trackX, listTop, trackW, trackH, NotchTheme.PANEL_MID);
            int thumbH = Math.max(16, (int) ((long) trackH * trackH / contentH));
            int thumbY = listTop + (int) ((trackH - thumbH) * (scroll / maxScroll()));
            NotchWidgets.button(ctx, trackX, thumbY, trackW, thumbH, draggingBar, false);
        }

        NotchWidgets.divider(ctx, px + 10, listBottom + 3, pw - 20);
        ctx.drawString(this.font, "config/notchcurrency.json", px + 12, py + ph - 18, NotchTheme.TEXT_MUTED, false);
        NotchWidgets.neutralButton(ctx, this.font, cancelX(), footerY(), 64, 16, "Cancel",
                hit(mouseX, mouseY, cancelX(), footerY(), 64, 16));
        NotchWidgets.primaryButton(ctx, this.font, saveX(), footerY(), 104, 16, "Save & Apply",
                hit(mouseX, mouseY, saveX(), footerY(), 104, 16));

        //? if >=26.1 {
        /*super.extractRenderState(ctx, mouseX, mouseY, delta);
        *///?} else {
        super.render(ctx, mouseX, mouseY, delta);
        //?}
        if (search.getValue().isEmpty() && !search.isFocused()) {
            ctx.drawString(this.font, "Search settings…", px + 27, py + 24, 0xFF808080, false);
        }
        //? if >=26.1 {
        /*search.extractRenderState(ctx, mouseX, mouseY, delta);
        if (editField != null) editField.extractRenderState(ctx, mouseX, mouseY, delta);
        *///?} else {
        search.render(ctx, mouseX, mouseY, delta);
        if (editField != null) editField.render(ctx, mouseX, mouseY, delta);
        //?}

        // Tooltip last, above everything.
        if (hoveredEntry != null && editing == null) {
            if (hoveredReset) {
                ctx.renderTooltip(this.font, Component.literal("Reset to default"), mouseX, mouseY);
            } else if (hoveredEntry.tooltip.length > 0 || hoveredEntry instanceof NumberEntry) {
                List<Component> lines = new ArrayList<>();
                for (String s : hoveredEntry.tooltip) addWrapped(lines, s, Math.max(100, this.width - 16));
                if (hoveredEntry instanceof NumberEntry n) {
                    lines.add(Component.literal("Range: " + n.min + " – " + n.max)
                            .withStyle(st -> st.withColor(0xFF808080)));
                }
                ctx.renderComponentTooltip(this.font, lines, mouseX, mouseY);
            }
        }
    }

    private void addWrapped(List<Component> out, String text, int maxW) {
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && this.font.width(line + " " + word) > maxW) {
                out.add(Component.literal(line.toString()));
                line.setLength(0);
            }
            if (line.length() > 0) line.append(' ');
            line.append(word);
        }
        out.add(Component.literal(line.toString()));
    }

    private void drawControl(GuiGraphics ctx, ConfigEntry e, int ry, int mouseX, int mouseY, boolean rowHover) {
        int right = px + pw - 20;
        if (e == editing) return;
        if (e instanceof BoolEntry b) {
            int bx = right - TOGGLE_W;
            boolean hov = rowHover && mouseX >= bx;
            if (b.value) {
                NotchWidgets.primaryButton(ctx, this.font, bx, ry + 2, TOGGLE_W, 13, "ON", hov);
            } else {
                NotchWidgets.neutralButton(ctx, this.font, bx, ry + 2, TOGGLE_W, 13, "OFF", hov);
            }
        } else if (e instanceof SliderEntry s) {
            String val = s.value + s.suffix;
            ctx.drawString(this.font, val, right - this.font.width(val), ry + 5,
                    NotchTheme.TEXT_DARK, false);
            int tx = sliderX(), tw = sliderW();
            NotchWidgets.inset(ctx, tx, ry + 6, tw, 6, NotchTheme.DEEP);
            int thumb = tx + (int) ((tw - 8) * s.fraction());
            NotchWidgets.button(ctx, thumb, ry + 3, 8, 12,
                    draggingSlider == s || (rowHover && mouseX >= tx && mouseX < tx + tw), false);
        } else if (e instanceof SelectEntry sel) {
            int bx = right - 110;
            NotchWidgets.neutralButton(ctx, this.font, bx, ry + 2, 110, 13, sel.display(),
                    rowHover && mouseX >= bx);
            leftTriangle(ctx, bx + 7, ry + 8, NotchTheme.TEXT_MUTED);
            rightTriangle(ctx, bx + 103, ry + 8, NotchTheme.TEXT_MUTED);
        } else if (e instanceof ActionEntry a) {
            int bx = right - 110;
            NotchWidgets.neutralButton(ctx, this.font, bx, ry + 2, 110, 13, a.button, rowHover && mouseX >= bx);
        } else {
            String val = e instanceof NumberEntry n ? Long.toString(n.value)
                    : ((StringEntry) e).value.isEmpty() ? "(blank)" : ((StringEntry) e).value;
            val = this.font.plainSubstrByWidth(val, 106);
            boolean hov = rowHover && mouseX >= right - 116;
            NotchWidgets.inset(ctx, right - 116, ry + 2, 116, 13, hov ? 0xFFF4F4F4 : 0xFFE6E6E6);
            ctx.drawString(this.font, val, right - 112, ry + 5,
                    e instanceof StringEntry && ((StringEntry) e).value.isEmpty()
                            ? NotchTheme.TEXT_MUTED : NotchTheme.TEXT_DARK, false);
        }
    }

    private static void leftTriangle(GuiGraphics ctx, int cx, int cy, int color) {
        for (int c = 0; c < 4; c++) {
            int half = 3 - c;
            ctx.fill(cx - 3 + c, cy - half, cx - 2 + c, cy + half + 1, color);
        }
    }

    private static void rightTriangle(GuiGraphics ctx, int cx, int cy, int color) {
        for (int c = 0; c < 4; c++) {
            int half = 3 - c;
            ctx.fill(cx + 2 - c, cy - half, cx + 3 - c, cy + half + 1, color);
        }
    }

    private static void magnifier(GuiGraphics ctx, int x, int y, int color) {
        ctx.fill(x + 1, y, x + 5, y + 1, color);
        ctx.fill(x, y + 1, x + 1, y + 5, color);
        ctx.fill(x + 5, y + 1, x + 6, y + 5, color);
        ctx.fill(x + 1, y + 5, x + 5, y + 6, color);
        ctx.fill(x + 5, y + 5, x + 7, y + 7, color);
        ctx.fill(x + 6, y + 6, x + 9, y + 9, color);
    }

    private int labelW() { return px + pw - 200 - lx; }
    private int resetX() { return px + pw - 160; }
    private int sliderX() { return px + pw - 142; }
    private int sliderW() { return 88; }
    private int footerY() { return py + ph - 22; }
    private int saveX() { return px + pw - 114; }
    private int cancelX() { return px + pw - 184; }

    private static boolean hit(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
    *///?} else {
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
    //?}
        //? if >=1.21.11 {
        /*if (editField != null && editField.mouseClicked(event, doubleClick)) return true;
        *///?} else {
        if (editField != null && editField.mouseClicked(mouseX, mouseY, button)) return true;
        //?}
        if (editing != null) closeEdit(true);

        if (hit((int) mouseX, (int) mouseY, saveX(), footerY(), 104, 16)) {
            NotchWidgets.click();
            saveAndApply();
            return true;
        }
        if (hit((int) mouseX, (int) mouseY, cancelX(), footerY(), 64, 16)) {
            NotchWidgets.click();
            this.onClose();
            return true;
        }

        if (clickRail(mouseX, mouseY)) return true;

        if (maxScroll() > 0 && mouseX >= px + pw - 16 && mouseX <= px + pw - 6
                && mouseY >= listTop && mouseY <= listBottom) {
            draggingBar = true;
            scrollBarTo(mouseY);
            return true;
        }

        if (mouseY >= listTop && mouseY < listBottom) {
            for (Row row : rows) {
                int ry = listTop + row.y() - (int) scroll;
                if (row.header() != null) {
                    if (mouseY >= ry && mouseY < ry + HEADER_H && mouseX >= lx + 8 && mouseX < px + pw - 18
                            && search.getValue().trim().isEmpty()) {
                        if (!COLLAPSED.remove(row.header())) COLLAPSED.add(row.header());
                        NotchWidgets.tick();
                        return true;
                    }
                    continue;
                }
                if (mouseY < ry || mouseY >= ry + ROW_H) continue;
                if (clickRow(row.entry(), ry, mouseX, mouseY, button)) return true;
            }
        }
        //? if >=1.21.11 {
        /*return super.mouseClicked(event, doubleClick);
        *///?} else {
        return super.mouseClicked(mouseX, mouseY, button);
        //?}
    }

    private boolean clickRow(ConfigEntry e, int ry, double mouseX, double mouseY, int button) {
        int right = px + pw - 20;
        if (!e.isDefault() && hit((int) mouseX, (int) mouseY, resetX(), ry + 2, 13, 13)) {
            e.reset();
            NotchWidgets.tick();
            return true;
        }
        if (e instanceof BoolEntry b && mouseX >= right - TOGGLE_W && mouseX < right) {
            b.value = !b.value;
            NotchWidgets.tick();
            return true;
        }
        if (e instanceof SliderEntry s && mouseX >= sliderX() - 2 && mouseX < sliderX() + sliderW() + 2) {
            draggingSlider = s;
            s.setFromFraction((mouseX - sliderX()) / (double) (sliderW() - 6));
            return true;
        }
        if (e instanceof ActionEntry a && mouseX >= right - 110 && mouseX < right) {
            NotchWidgets.click();
            a.action.run();
            return true;
        }
        if (e instanceof SelectEntry sel && mouseX >= right - 110 && mouseX < right) {
            sel.cycle(button == InputConstants.MOUSE_BUTTON_RIGHT || net.fugginbeenus.notchcurrency.compat.Render.shiftDown() ? -1 : 1);
            NotchWidgets.tick();
            return true;
        }
        if ((e instanceof NumberEntry || e instanceof StringEntry) && mouseX >= right - 116 && mouseX < right) {
            openEdit(e, ry);
            return true;
        }
        return false;
    }

    private void openEdit(ConfigEntry e, int ry) {
        editing = e;
        editingY = ry;
        int w = 116;
        editField = new EditBox(this.font, px + pw - 20 - w, ry + 2, w, 13, Component.literal("value"));
        if (e instanceof NumberEntry n) {
            editField.setMaxLength(14);
            net.fugginbeenus.notchcurrency.compat.Render.setFilter(editField, s -> s.matches("-?[0-9]*"));
            editField.setValue(Long.toString(n.value));
        } else {
            editField.setMaxLength(((StringEntry) e).maxLength);
            editField.setValue(((StringEntry) e).value);
        }
        editField.setFocused(true);
        setFocused(editField);
        NotchWidgets.tick();
    }

    private void closeEdit(boolean commit) {
        if (editing == null) return;
        if (commit) {
            if (editing instanceof NumberEntry n) {
                try {
                    n.set(Long.parseLong(editField.getValue().trim()));
                } catch (NumberFormatException ignored) { /* keep the old value */ }
            } else if (editing instanceof StringEntry s) {
                s.value = editField.getValue().trim();
            }
        }
        editing = null;
        editField = null;
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
    *///?} else {
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
    //?}
        if (draggingBar) {
            scrollBarTo(mouseY);
            return true;
        }
        if (draggingSlider != null) {
            draggingSlider.setFromFraction((mouseX - sliderX()) / (double) (sliderW() - 6));
            return true;
        }
        //? if >=1.21.11 {
        /*return super.mouseDragged(event, dx, dy);
        *///?} else {
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
        //?}
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        double mouseX = event.x(), mouseY = event.y();
        int button = event.button();
    *///?} else {
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
    //?}
        if (draggingSlider != null) {
            draggingSlider = null;
            NotchWidgets.tick();
        }
        draggingBar = false;
        //? if >=1.21.11 {
        /*return super.mouseReleased(event);
        *///?} else {
        return super.mouseReleased(mouseX, mouseY, button);
        //?}
    }

    @Override
    //? if >=1.21 {
    /*public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double amount) {
    *///?} else {
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
    //?}
        if (editing != null) closeEdit(true);
        scroll = Math.max(0, Math.min(scroll - amount * 22, maxScroll()));
        return true;
    }

    private void scrollBarTo(double mouseY) {
        double f = (mouseY - listTop - 8) / (double) (listBottom - listTop - 16);
        scroll = Math.max(0, Math.min(f, 1)) * maxScroll();
    }

    //? if >=1.21.11 {
    /*@Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        int keyCode = event.key(), scanCode = event.scancode(), modifiers = event.modifiers();
    *///?} else {
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
    //?}
        if (editing != null) {
            if (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER) {
                closeEdit(true);
                NotchWidgets.tick();
                return true;
            }
            if (keyCode == InputConstants.KEY_ESCAPE) {
                closeEdit(false);
                return true;
            }
            if (NotchWidgets.typingInField(keyCode, scanCode, modifiers, editField)) return true;
        }
        if (NotchWidgets.typingInField(keyCode, scanCode, modifiers, search)) return true;
        //? if >=1.21.11 {
        /*return super.keyPressed(event);
        *///?} else {
        return super.keyPressed(keyCode, scanCode, modifiers);
        //?}
    }

    // 26.2 dropped the modifier bits from a character event; nothing here reads them.
    //? if >=26.1 {
    /*@Override
    public boolean charTyped(net.minecraft.client.input.CharacterEvent event) {
        char chr = (char) event.codepoint();
        int modifiers = 0;
    *///?} elif >=1.21.11 {
    /*@Override
    public boolean charTyped(net.minecraft.client.input.CharacterEvent event) {
        char chr = (char) event.codepoint();
        int modifiers = event.modifiers();
    *///?} else {
    @Override
    public boolean charTyped(char chr, int modifiers) {
    //?}
        //? if >=1.21.11 {
        /*if (editField != null && editField.charTyped(event)) return true;
        *///?} else {
        if (editField != null && editField.charTyped(chr, modifiers)) return true;
        //?}
        //? if >=1.21.11 {
        /*return super.charTyped(event);
        *///?} else {
        return super.charTyped(chr, modifiers);
        //?}
    }

    @Override
    public void tick() {
        //? if <1.21 {
        search.tick();
        if (editField != null) editField.tick();
        //?}
    }

    /* saving */

    private void saveAndApply() {
        closeEdit(true);
        for (ConfigEntry e : entries) e.commit();
        if (cfg.gambling.maxBet < cfg.gambling.minBet) cfg.gambling.maxBet = cfg.gambling.minBet;
        if (cfg.cache.currencyStacksMax < cfg.cache.currencyStacksMin) cfg.cache.currencyStacksMax = cfg.cache.currencyStacksMin;
        if (cfg.cache.currencyPerStackMax < cfg.cache.currencyPerStackMin) cfg.cache.currencyPerStackMax = cfg.cache.currencyPerStackMin;
        if (cfg.balloon.maxY < cfg.balloon.minY) cfg.balloon.maxY = cfg.balloon.minY;

        NotchConfigIO.save(cfg);
        net.fugginbeenus.notchcurrency.config.NotchConfigApply.applyAll(cfg);
        if (net.minecraft.client.Minecraft.getInstance().getConnection() != null) {
            net.fugginbeenus.notchcurrency.net.NotchPacketsClient.sendBalloonConfig(cfg);
        }
        net.fugginbeenus.notchcurrency.client.CurrencyPackGenerator.generate(
                net.minecraft.client.Minecraft.getInstance());
        this.onClose();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) this.minecraft.setScreen(parent);
    }

    //? if >=1.21.11 {
    /*@Override
    protected void renderBlurredBackground(net.minecraft.client.gui.GuiGraphics ctx) {
    }
    *///?} elif >=1.21 {
    /*@Override
    protected void renderBlurredBackground(float delta) {
    }
    *///?}

    //? if >=1.21 {
    /*@Override
    public void renderBackground(net.minecraft.client.gui.GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    }
    *///?}
}
