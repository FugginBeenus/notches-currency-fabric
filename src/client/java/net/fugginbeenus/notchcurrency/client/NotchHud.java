package net.fugginbeenus.notchcurrency.client;

//? if >=1.21.11 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//?}
import net.fugginbeenus.notchcurrency.config.NotchConfig;
import net.fugginbeenus.notchcurrency.config.NotchConfigIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

//? if >=1.21.11 {
/*public final class NotchHud implements HudElement {
*///?} else {
public final class NotchHud implements HudRenderCallback {
//?}

    public static final ResourceLocation ID = net.fugginbeenus.notchcurrency.core.NotchCurrency.id("balance");
    public static final String AUTO = "AUTO";
    public static final String[] SPOTS = {"AUTO", "TOP_LEFT", "TOP_CENTER", "TOP_RIGHT",
            "BOTTOM_LEFT", "BOTTOM_CENTER", "BOTTOM_RIGHT"};
    public static final String[] SPOT_NAMES = {"Auto", "Top left", "Top center", "Top right",
            "Bottom left", "Bottom center", "Bottom right"};
    public static final int TEXT_H = 9;
    public static final int EDGE = 4;
    public static final int ROW_H = 10;
    private static final int GAP = 4;
    private static final String COIN_GLYPH = "";

    private static long BALANCE = 0;
    private static Boolean serverAllows = null;
    private static ItemStack lastHeld = ItemStack.EMPTY;
    private static int nameTicks;

    public static void setBalance(long value) {
        BALANCE = value;
    }
    public static long getBalance() {
        return BALANCE;
    }

    public static void setServerAllows(Boolean value) {
        serverAllows = value;
    }

    public static boolean allowed() {
        Boolean s = serverAllows;
        return s != null ? s : NotchConfigIO.get().hud.balanceAllowed;
    }

    public static boolean wanted() {
        return NotchConfigIO.get().hud.balanceShow && allowed();
    }

    public static boolean inAutoRow() {
        return wanted() && isAuto(NotchConfigIO.get().hud.balanceAnchor);
    }

    public static boolean isAuto(String anchor) {
        return anchor == null || !anchor.contains("_");
    }

    public static String spotName(String anchor) {
        for (int i = 0; i < SPOTS.length; i++) if (SPOTS[i].equals(anchor)) return SPOT_NAMES[i];
        return SPOT_NAMES[0];
    }

    public static void toggle(Minecraft mc) {
        if (!allowed()) {
            say(mc, "The server turned the balance HUD off.");
            return;
        }
        NotchConfig cfg = NotchConfigIO.get();
        cfg.hud.balanceShow = !cfg.hud.balanceShow;
        NotchConfigIO.save(cfg);
        say(mc, cfg.hud.balanceShow ? "Balance HUD on" : "Balance HUD off");
    }

    private static void say(Minecraft mc, String text) {
        if (mc.player != null) net.fugginbeenus.notchcurrency.compat.Msg.actionBar(mc.player, Component.literal(text));
    }

    public static void tick(Minecraft mc) {
        if (mc.player == null) {
            lastHeld = ItemStack.EMPTY;
            nameTicks = 0;
            return;
        }
        if (mc.isPaused()) return;
        ItemStack held = mc.player.getMainHandItem();
        if (held.isEmpty()) {
            nameTicks = 0;
        } else if (lastHeld.isEmpty() || !held.is(lastHeld.getItem())
                || !held.getHoverName().equals(lastHeld.getHoverName())) {
            nameTicks = (int) (40.0 * mc.options.notificationDisplayTime().get()) + 2;
        } else if (nameTicks > 0) {
            nameTicks--;
        }
        lastHeld = held;
    }

    private static boolean nameInTheWay(Minecraft mc, int x, int y, int w, int sw, int sh, boolean auto) {
        if (nameTicks <= 0 || lastHeld.isEmpty() || mc.gameMode == null || mc.player.isSpectator()) return false;
        boolean creative = !mc.gameMode.canHurtPlayer();
        //? if >=1.21.11 {
        /*if (auto && !creative) return false;
        boolean sameRow = auto || overlapsY(y, sh - 59 + (creative ? 14 : 0));
        *///?} else {
        boolean sameRow = overlapsY(y, sh - 59 + (creative ? 14 : 0));
        //?}
        if (!sameRow) return false;
        int nw = mc.font.width(lastHeld.getHoverName());
        int nx = (sw - nw) / 2;
        return x < nx + nw + 2 && x + w > nx - 2;
    }

    private static boolean overlapsY(int y, int nameY) {
        return y < nameY + TEXT_H && y + TEXT_H > nameY;
    }

    @Override
    //? if >=26.1 {
    /*public void extractRenderState(GuiGraphics ctx, net.minecraft.client.DeltaTracker tickCounter) {
    *///?} elif >=1.21.11 {
    /*public void render(GuiGraphics ctx, net.minecraft.client.DeltaTracker tickCounter) {
    *///?} elif >=1.21 {
    /*public void onHudRender(GuiGraphics ctx, net.minecraft.client.DeltaTracker tickCounter) {
    *///?} else {
    public void onHudRender(GuiGraphics ctx, float tickDelta) {
    //?}
        final Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) return;
        //? if <26.1 {
        if (mc.options.hideGui) return;
        //?}
        if (!wanted() || net.fugginbeenus.notchcurrency.compat.Render.currentScreen() instanceof BalanceHudScreen) return;

        NotchConfig.Hud hud = NotchConfigIO.get().hud;
        String text = String.valueOf(BALANCE);
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int w = width(mc.font, text);
        int[] at = place(mc, hud.balanceAnchor, hud.balanceX, hud.balanceY, sw, sh, w);
        if (at == null || nameInTheWay(mc, at[0], at[1], w, sw, sh, isAuto(hud.balanceAnchor))) return;
        draw(ctx, mc.font, text, at[0], at[1]);
    }

    public static int width(Font font, String text) {
        return font.width(COIN_GLYPH) - 1 + GAP + font.width(text);
    }

    public static void draw(GuiGraphics ctx, Font font, String text, int x, int y) {
        ctx.drawString(font, COIN_GLYPH, x, y, 0xFFFFFFFF, false);
        ctx.drawString(font, text, x + font.width(COIN_GLYPH) - 1 + GAP, y, 0xFFFFFFFF, true);
    }

    public static int[] place(Minecraft mc, String anchor, int offsetX, int offsetY, int sw, int sh, int w) {
        Integer row = isAuto(anchor) ? autoRowY(mc, sh) : Integer.valueOf(0);
        return row == null ? null : place(anchor, offsetX, offsetY, sw, sh, w, row);
    }

    public static int[] offsets(String anchor, int x, int y, int sw, int sh, int w, int autoRow) {
        if (isAuto(anchor)) return new int[]{sw / 2 + 91 - w - x, autoRow - y};
        int ox = anchor.endsWith("LEFT") ? x - EDGE
                : anchor.endsWith("RIGHT") ? sw - w - EDGE - x
                : x - (sw - w) / 2;
        int oy = anchor.startsWith("TOP") ? y - EDGE : sh - TEXT_H - EDGE - y;
        return new int[]{ox, oy};
    }

    public static int[] place(String anchor, int offsetX, int offsetY, int sw, int sh, int w, int autoRow) {
        int x, y;
        if (isAuto(anchor)) {
            x = sw / 2 + 91 - w - offsetX;
            y = autoRow - offsetY;
        } else {
            x = anchor.endsWith("LEFT") ? EDGE + offsetX
                    : anchor.endsWith("RIGHT") ? sw - w - EDGE - offsetX
                    : (sw - w) / 2 + offsetX;
            y = anchor.startsWith("TOP") ? EDGE + offsetY : sh - TEXT_H - EDGE - offsetY;
        }
        x = Math.max(0, Math.min(x, sw - w));
        y = Math.max(0, Math.min(y, sh - TEXT_H));
        return new int[]{x, y};
    }

    public static Integer autoRowY(Minecraft mc, int sh) {
        if (!(mc.getCameraEntity() instanceof Player player)) return null;
        //? if >=1.21.11 {
        /*return sh - net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry.getHeight(ID);
        *///?} else {
        int rows = 1;
        if (player.getVehicle() instanceof net.minecraft.world.entity.LivingEntity mount && mount.showVehicleHealth()) {
            int hearts = Math.min(30, (int) (mount.getMaxHealth() + 0.5F) / 2);
            if (hearts > 0) rows = (hearts + 9) / 10;
        }
        int maxAir = player.getMaxAirSupply();
        if (player.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) || Math.min(player.getAirSupply(), maxAir) < maxAir) {
            rows++;
        }
        return rows >= 3 ? null : sh - 39 - rows * ROW_H;
        //?}
    }
}
