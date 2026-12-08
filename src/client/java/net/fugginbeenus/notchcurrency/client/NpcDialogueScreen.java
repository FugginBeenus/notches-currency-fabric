package net.fugginbeenus.notchcurrency.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fugginbeenus.notchcurrency.client.ui.NotchTheme;
import net.fugginbeenus.notchcurrency.client.ui.NotchWidgets;
import net.fugginbeenus.notchcurrency.entity.NotchNpcEntity;
import net.fugginbeenus.notchcurrency.net.NotchPacketsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import java.util.List;
import java.util.UUID;

public class NpcDialogueScreen extends Screen {

    private static final int W = 280, H = 190;
    private static final int PORTRAIT_X = 10, PORTRAIT_Y = 26, PORTRAIT_W = 70, PORTRAIT_H = 149;
    private static final int TEXT_X = 90, TEXT_Y = 30, TEXT_W = 180;
    private static final int CHOICE_H = 16;

    protected final UUID npcId;
    protected final String npcName;
    protected final String nodeId;
    private final String text;
    protected final int[] indices;
    protected final String[] labels;
    protected final boolean[] enabled;

    private int px, py;
    private List<FormattedCharSequence> wrapped;
    private NotchNpcEntity portrait;
    protected boolean chose = false;

    public NpcDialogueScreen(UUID npcId, String npcName, String nodeId, String text,
                             int[] indices, String[] labels, boolean[] enabled) {
        super(Component.literal(npcName));
        this.npcId = npcId;
        this.npcName = npcName;
        this.nodeId = nodeId;
        this.text = text;
        this.indices = indices;
        this.labels = labels;
        this.enabled = enabled;
    }

    @Override
    protected void init() {
        px = (this.width - W) / 2;
        py = (this.height - H) / 2;
        wrapped = this.font.split(net.fugginbeenus.notchcurrency.text.TextTags.parse(text), TEXT_W);
    }

    private int choiceY(int i) {
        return py + H - 12 - (Math.max(1, labels.length) - i) * (CHOICE_H + 3);
    }

    //? if >=26.1 {
    /*@Override
    public void extractRenderState(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    *///?} else {
    @Override
    public void render(GuiGraphics ctx, int mouseX, int mouseY, float delta) {
    //?}
        //? if >=1.21 {
        /*renderTransparentBackground(ctx);
        *///?} else {
        this.renderBackground(ctx);
        //?}
        NotchNpcEntity npc = findNpc();
        NotchWidgets.panel(ctx, px, py, W, H);

        String heading = npc != null && npc.hasCustomName()
                ? npc.getCustomName().getString()
                : npcName;
        net.fugginbeenus.notchcurrency.client.ui.Signs.draw(ctx, this.font,
                npc != null ? npc.getNamePlate() : net.fugginbeenus.notchcurrency.shop.SignStyles.NPC_DEFAULT,
                net.fugginbeenus.notchcurrency.shop.SignStyles.NPC_DEFAULT, heading, px + W / 2, py + 8 - 14);
        if (!bannerText().isEmpty()) {
            NotchWidgets.centerText(ctx, this.font, bannerText(), px + W / 2, py + 18,
                    NotchTheme.TEXT_MUTED, false);
        }

        NotchWidgets.inset(ctx, px + PORTRAIT_X, py + PORTRAIT_Y, PORTRAIT_W, PORTRAIT_H, NotchTheme.DEEP);
        if (npc != null) {
            float oldYaw = npc.getYRot(), oldBody = npc.yBodyRot;
            boolean showedName = npc.isCustomNameVisible();
            npc.setYRot(180);
            npc.yBodyRot = 180;
            npc.setCustomNameVisible(false);
            net.fugginbeenus.notchcurrency.compat.Render.drawEntityAt(ctx, px + PORTRAIT_X + PORTRAIT_W / 2, py + PORTRAIT_Y + PORTRAIT_H - 14, 40,
                    (px + PORTRAIT_X + PORTRAIT_W / 2f) - mouseX, (py + PORTRAIT_Y + 56f) - mouseY, npc);
            npc.setYRot(oldYaw);
            npc.yBodyRot = oldBody;
            npc.setCustomNameVisible(showedName);
        }

        int ty = py + TEXT_Y;
        for (FormattedCharSequence line : wrapped) {
            ctx.drawString(this.font, line, px + TEXT_X, ty, NotchTheme.TEXT_DARK, false);
            ty += 10;
            if (ty > choiceY(0) - 12) break;
        }

        for (int i = 0; i < labels.length; i++) {
            int cy = choiceY(i);
            boolean hover = enabled[i] && over(mouseX, mouseY, px + TEXT_X, cy, TEXT_W, CHOICE_H);
            if (enabled[i]) {
                NotchWidgets.primaryButton(ctx, this.font, px + TEXT_X, cy, TEXT_W, CHOICE_H,
                        NotchWidgets.fit(this.font, net.fugginbeenus.notchcurrency.text.TextTags.parse(labels[i]), TEXT_W - 8), hover);
            } else {
                NotchWidgets.button(ctx, px + TEXT_X, cy, TEXT_W, CHOICE_H, false, false);
                NotchWidgets.centerText(ctx, this.font, NotchWidgets.fit(this.font,
                                net.fugginbeenus.notchcurrency.text.TextTags.plain(labels[i]) + " (locked)", TEXT_W - 8),
                        px + TEXT_X + TEXT_W / 2, cy + (CHOICE_H - 8) / 2, NotchTheme.TEXT_MUTED, false);
            }
        }

        if (labels.length == 0) {
            int cy = choiceY(0);
            NotchWidgets.primaryButton(ctx, this.font, px + TEXT_X, cy, TEXT_W, CHOICE_H, "Close",
                    over(mouseX, mouseY, px + TEXT_X, cy, TEXT_W, CHOICE_H));
        }

        //? if >=26.1 {
        /*super.extractRenderState(ctx, mouseX, mouseY, delta);
        *///?} else {
        super.render(ctx, mouseX, mouseY, delta);
        //?}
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
        if (button == InputConstants.MOUSE_BUTTON_LEFT && !chose) {
            int mx = (int) mouseX, my = (int) mouseY;
            if (labels.length == 0 && over(mx, my, px + TEXT_X, choiceY(0), TEXT_W, CHOICE_H)) {
                NotchWidgets.tick();
                this.onClose();
                return true;
            }
            for (int i = 0; i < labels.length; i++) {
                if (enabled[i] && over(mx, my, px + TEXT_X, choiceY(i), TEXT_W, CHOICE_H)) {
                    NotchWidgets.tick();
                    onChoice(i);
                    return true;
                }
            }
        }
        //? if >=1.21.11 {
        /*return super.mouseClicked(event, doubleClick);
        *///?} else {
        return super.mouseClicked(mouseX, mouseY, button);
        //?}
    }

    @Override
    public void onClose() {
        NotchPacketsClient.sendNpcDialogueChoice(npcId, nodeId, -1);
        super.onClose();
    }

    protected void onChoice(int i) {
        chose = true;
        NotchPacketsClient.sendNpcDialogueChoice(npcId, nodeId, indices[i]);
    }

    protected String bannerText() {
        return "";
    }

    private NotchNpcEntity findNpc() {
        Minecraft c = Minecraft.getInstance();
        if (c.level == null) return null;
        if (portrait != null && !portrait.isRemoved()) return portrait;
        for (Entity e : c.level.entitiesForRendering()) {
            if (e instanceof NotchNpcEntity n && n.getUUID().equals(npcId)) {
                portrait = n;
                return n;
            }
        }
        return null;
    }

    private boolean over(int mx, int my, int bx, int by, int bw, int bh) {
        return mx >= bx && mx < bx + bw && my >= by && my < by + bh;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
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
