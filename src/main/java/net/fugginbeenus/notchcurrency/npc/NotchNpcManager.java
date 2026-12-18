package net.fugginbeenus.notchcurrency.npc;

import net.fugginbeenus.notchcurrency.compat.Give;
import net.fugginbeenus.notchcurrency.compat.Net;
import net.fugginbeenus.notchcurrency.compat.StackData;
import net.fugginbeenus.notchcurrency.economy.npc.NpcRole;
import net.fugginbeenus.notchcurrency.economy.npc.NpcRoleDispatch;
import net.fugginbeenus.notchcurrency.entity.NotchNpcEntity;
import net.fugginbeenus.notchcurrency.net.NotchPackets;
import net.fugginbeenus.notchcurrency.registry.ModItems;
import net.fugginbeenus.notchcurrency.shop.PlayerShop;
import net.fugginbeenus.notchcurrency.shop.PlayerShopManager;
import net.fugginbeenus.notchcurrency.shop.ShopState;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import java.util.UUID;

public final class NotchNpcManager {

    public static final String ITEM_TAG = "NotchNpc";

    private NotchNpcManager() {}

    public static void dispatchRole(ServerPlayer sp, NotchNpcEntity npc) {
        NpcRoleDispatch.open(sp, npc.getRole(), npc.getRoleTarget(), npc);
    }

    public static void openEditor(ServerPlayer sp, NotchNpcEntity npc) {
        if (!npc.canEdit(sp)) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Only the owner can edit this NPC.").withStyle(ChatFormatting.RED));
            return;
        }

        String name = !npc.getRawName().isEmpty() ? npc.getRawName()
                : (npc.hasCustomName() && npc.getCustomName() != null)
                ? npc.getCustomName().getString().replace('\u00a7', '&') : "";
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npc.getUUID());
        buf.writeVarInt(npc.getRole().ordinal());
        buf.writeUtf(name);
        buf.writeUtf(npc.getOwnerName());
        buf.writeBoolean(true);
        buf.writeUtf(npc.getModelId());
        buf.writeUtf(npc.getSkinType());
        buf.writeUtf(npc.getSkinValue());
        buf.writeBoolean(npc.isSlim());
        buf.writeFloat(npc.npcScale());
        buf.writeFloat(npc.getScaleY());
        buf.writeFloat(npc.getScaleZ());
        buf.writeFloat(npc.getNameOffset());
        buf.writeVarInt(npc.getBehavior().ordinal());
        buf.writeVarInt(npc.getWanderRadius());
        buf.writeVarInt(npc.getDialogue().size());
        buf.writeBoolean(npc.getDialogue().isFlat());
        buf.writeVarInt(statsBits(npc));
        buf.writeVarInt(npc.getDialogueMode().ordinal());
        buf.writeVarInt(npc.getWaypoints().size());
        buf.writeVarInt(patrolSpeedIndex(npc));
        buf.writeVarInt(patrolWaitIndex(npc));
        buf.writeVarInt(npc.getNpcPose());
        buf.writeVarInt(npc.getPoseAnim());
        buf.writeVarInt((int) Math.round(npc.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)));
        buf.writeVarInt((int) Math.round(npc.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) * 100));
        buf.writeVarInt(npc.getRegen());
        buf.writeUtf(npc.getFollowPlayerName());
        buf.writeVarInt((npc.avoidsMonsters() ? 1 : 0) | (npc.watchesPlayers() ? 2 : 0)
                | (npc.protectsOwner() ? 4 : 0) | (npc.attacksMonsters() ? 8 : 0)
                | (npc.isHostileToPlayers() ? 16 : 0) | (npc.fightsBack() ? 32 : 0)
                | (npc.fightsRivalFactions() ? 64 : 0));
        buf.writeUtf(npc.getFarewellText());
        buf.writeUtf(npc.getBillboard());
        buf.writeUtf(npc.getSubtitle());
        buf.writeUtf(npc.getVoice());
        buf.writeVarInt(npc.getVoicePitchPercent());
        buf.writeVarInt(npc.getFlyCeiling());
        buf.writeUtf(npc.getHurtSoundId());
        buf.writeUtf(npc.getDeathSoundId());
        buf.writeUtf(npc.getStepSoundId());
        buf.writeUtf(npc.getAngrySoundId());
        buf.writeUtf(npc.getAmbientSoundId());
        buf.writeVarInt(npc.getAmbientEvery());
        buf.writeBoolean(npc.isAmbientRandom());
        buf.writeVarInt(npc.getSoundListMode());
        buf.writeUtf(npc.getRequiredPermission());
        buf.writeVarInt(NpcEditLocks.lockedBits(sp));
        buf.writeVarLong(NpcEditLocks.allowedRoles(sp));
        net.fugginbeenus.notchcurrency.npc.faction.Faction group = bankGroup(sp, npc);
        buf.writeBoolean(group != null);
        buf.writeBoolean(npc.usesFactionBank());
        buf.writeBoolean(group != null && net.fugginbeenus.notchcurrency.economy.FactionBank.canWithdraw(sp, group));
        buf.writeUtf(group == null ? "" : net.fugginbeenus.notchcurrency.economy.NpcBank.name(group));
        net.fugginbeenus.notchcurrency.net.AdminFlags.send(sp);
        Net.sendToClient(sp, NotchPackets.NPC_EDITOR_OPEN, buf);
    }

    public static void setNamePlate(ServerPlayer sp, NotchNpcEntity npc, String plate) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.PLATE)) return;
        npc.setNamePlate(plate);
    }

    public static void setDialogueMode(ServerPlayer sp, NotchNpcEntity npc, int modeOrdinal) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.DIALOGUE)) return;
        NotchNpcEntity.DialogueMode[] modes = NotchNpcEntity.DialogueMode.values();
        npc.setDialogueMode((modeOrdinal >= 0 && modeOrdinal < modes.length)
                ? modes[modeOrdinal] : NotchNpcEntity.DialogueMode.WINDOW);
    }

    public static int statsBits(NotchNpcEntity npc) {
        int bits = 0;
        if (npc.showsTalkBubble()) bits |= 2048;
        if (npc.isProtectedNpc()) bits |= 1;
        if (npc.isSilent()) bits |= 2;
        if (npc.isCurrentlyGlowing()) bits |= 4;
        if (npc.isCustomNameVisible()) bits |= 8;
        if (npc.isNoGravity()) bits |= 16;
        if (npc.opensDoors()) bits |= 32;
        if (npc.isLeashable()) bits |= 64;
        if (npc.isManualInvisible()) bits |= 128;
        bits |= (npc.getVisibility() & 3) << 8;
        if (npc.isNpcPushable()) bits |= 1024;
        return bits;
    }

    public static void setStats(ServerPlayer sp, NotchNpcEntity npc, int bits) {
        if (!guard(sp, npc)) return;
        int changed = statsBits(npc) ^ bits;
        if ((changed & NpcEditLocks.STATS_EFFECT_BITS) != 0 && !NpcEditLocks.check(sp, NpcEditLocks.EFFECTS)) return;
        if ((changed & NpcEditLocks.STATS_PLATE_BITS) != 0 && !NpcEditLocks.check(sp, NpcEditLocks.PLATE)) return;
        if ((changed & ~(NpcEditLocks.STATS_EFFECT_BITS | NpcEditLocks.STATS_PLATE_BITS)) != 0
                && !NpcEditLocks.check(sp, NpcEditLocks.STATS)) return;
        npc.setTalkBubble((bits & 2048) != 0);
        npc.setProtectedNpc((bits & 1) != 0);
        npc.setSilent((bits & 2) != 0);
        npc.setGlowingTag((bits & 4) != 0);
        npc.setCustomNameVisible((bits & 8) != 0);
        npc.setNoGravity((bits & 16) != 0);
        npc.setOpensDoors((bits & 32) != 0);
        npc.setLeashable((bits & 64) != 0);
        npc.setManualInvisible((bits & 128) != 0);
        npc.setVisibility((bits >> 8) & 3);
        npc.setNpcPushable((bits & 1024) != 0);
        npc.setInvisible(npc.isManualInvisible() || npc.isRuleHidden());
    }

    public static void setAttrs(ServerPlayer sp, NotchNpcEntity npc, int maxHealth, int speedPct, int regen) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.STATS)) return;
        npc.setBaseStats(maxHealth, speedPct);
        npc.setRegen(regen);
    }

    public static void openEquipScreen(ServerPlayer sp, NotchNpcEntity npc) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.EQUIPMENT)) return;
        net.fugginbeenus.notchcurrency.compat.Screens.openExtended(sp, Component.literal("NPC Equipment"),
                (containerId, inv, p) -> new NpcEquipScreenHandler(containerId, inv, new NpcEquipmentInventory(npc), npc),
                buf -> {
                    buf.writeBoolean(true);
                    buf.writeUUID(npc.getUUID());
                });
    }

    public static void setAppearance(ServerPlayer sp, NotchNpcEntity npc,
                                     String model, String skinType, String skinValue, boolean slim,
                                     float scaleX, float scaleY, float scaleZ, float nameOffset,
                                     float bodyOffset) {
        if (!guard(sp, npc)) return;
        boolean skinChanged = !java.util.Objects.equals(model, npc.getModelId())
                || !java.util.Objects.equals(skinType, npc.getSkinType())
                || !java.util.Objects.equals(skinValue, npc.getSkinValue()) || slim != npc.isSlim();
        boolean sizeChanged = scaleX != npc.npcScale() || scaleY != npc.getScaleY() || scaleZ != npc.getScaleZ()
                || bodyOffset != npc.getBodyOffset();
        if (skinChanged && !NpcEditLocks.check(sp, NpcEditLocks.SKIN)) return;
        if (sizeChanged && !NpcEditLocks.check(sp, NpcEditLocks.SIZE)) return;
        if (nameOffset != npc.getNameOffset() && !NpcEditLocks.check(sp, NpcEditLocks.PLATE)) return;
        if (NotchNpcEntity.SKIN_URL.equals(skinType) && !skinValue.isBlank()) {
            String lower = skinValue.trim().toLowerCase();
            if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
                net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Skin URLs must start with http:// or https://.")
                        .withStyle(ChatFormatting.RED));
                return;
            }
        }
        npc.setAppearance(model, skinType, skinValue, slim, scaleX, scaleY, scaleZ, nameOffset);
        npc.setBodyOffset(bodyOffset);
    }

    public static void setBillboard(ServerPlayer sp, NotchNpcEntity npc, String text) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.PLATE)) return;
        npc.setBillboard(net.fugginbeenus.notchcurrency.text.TextTags.forSave(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC, text));
    }

    public static void setPose(ServerPlayer sp, NotchNpcEntity npc, int pose) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.POSES)) return;
        npc.setNpcPose(pose);
    }

    public static void setPosePart(ServerPlayer sp, NotchNpcEntity npc, int part, int x, int y, int z) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.POSES)) return;
        npc.setCustomPosePart(part, x, y, z);
        if (npc.getNpcPose() != NotchNpcEntity.POSE_CUSTOM) {
            npc.setNpcPose(NotchNpcEntity.POSE_CUSTOM);
        }
    }

    public static void setPoseAnim(ServerPlayer sp, NotchNpcEntity npc, int anim) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.POSES)) return;
        npc.setPoseAnim(anim);
    }

    public static void setCustomClip(ServerPlayer sp, NotchNpcEntity npc, String clip) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.POSES)) return;
        npc.setCustomClip(clip);
    }

    public static void transform(ServerPlayer sp, NotchNpcEntity npc, double dx, double dy, double dz,
                                 float yawDeg, boolean applyYaw) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.MOVE)) return;
        dx = net.minecraft.util.Mth.clamp(dx, -16.0, 16.0);
        dy = net.minecraft.util.Mth.clamp(dy, -16.0, 16.0);
        dz = net.minecraft.util.Mth.clamp(dz, -16.0, 16.0);
        double x = npc.getX() + dx;
        double y = Math.max(npc.level().getMinBuildHeight(), npc.getY() + dy);
        double z = npc.getZ() + dz;
        float yaw = applyYaw ? net.minecraft.util.Mth.wrapDegrees(yawDeg) : npc.getYRot();
        npc.moveTo(x, y, z, yaw, npc.getXRot());
        npc.setYHeadRot(yaw);
        npc.yBodyRot = yaw;
        npc.getNavigation().stop();
        npc.setHome(npc.blockPosition());
    }

    public static void setBehavior(ServerPlayer sp, NotchNpcEntity npc, int modeOrdinal, int radius,
                                   String followName, int movesBits) {
        if (!guard(sp, npc)) return;
        int oldBits = (npc.avoidsMonsters() ? 1 : 0) | (npc.watchesPlayers() ? 2 : 0)
                | (npc.protectsOwner() ? 4 : 0) | (npc.attacksMonsters() ? 8 : 0)
                | (npc.isHostileToPlayers() ? 16 : 0) | (npc.fightsBack() ? 32 : 0)
                | (npc.fightsRivalFactions() ? 64 : 0);
        int flipped = oldBits ^ movesBits;
        boolean moving = modeOrdinal != npc.getBehavior().ordinal() || radius != npc.getWanderRadius()
                || !java.util.Objects.equals(followName, npc.getFollowPlayerName())
                || (flipped & ~NpcEditLocks.MOVES_FIGHT_BITS) != 0;
        if (moving && !NpcEditLocks.check(sp, NpcEditLocks.MOVEMENT)) return;
        if ((flipped & NpcEditLocks.MOVES_FIGHT_BITS) != 0 && !NpcEditLocks.check(sp, NpcEditLocks.FIGHTING)) return;
        NotchNpcEntity.Behavior[] all = NotchNpcEntity.Behavior.values();
        NotchNpcEntity.Behavior mode = (modeOrdinal >= 0 && modeOrdinal < all.length)
                ? all[modeOrdinal] : NotchNpcEntity.Behavior.STATIONARY;
        npc.setWanderRadius(radius);
        npc.setFollowPlayerName(followName);
        npc.setAvoidMonsters((movesBits & 1) != 0);
        npc.setWatchPlayers((movesBits & 2) != 0);
        npc.setProtectOwner((movesBits & 4) != 0);
        npc.setAttackMonsters((movesBits & 8) != 0);
        npc.setHostileToPlayers((movesBits & 16) != 0);
        npc.setFightsBack((movesBits & 32) != 0);
        npc.setFightRivalFactions((movesBits & 64) != 0);
        npc.setBehavior(mode);
        String desc = switch (mode) {
            case STATIONARY -> "Stationary";
            case WANDER -> "Wander (radius " + npc.getWanderRadius() + ")";
            case FOLLOW_OWNER -> npc.getFollowPlayerName().isEmpty()
                    ? "Follow owner" : "Follow " + npc.getFollowPlayerName();
            case PATROL -> "Patrol (" + npc.getWaypoints().size() + " waypoint"
                    + (npc.getWaypoints().size() == 1 ? "" : "s") + ")";
            case GUARD -> "Guard (radius " + npc.getWanderRadius() + ")";
        };
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Behavior set: " + desc + ".").withStyle(ChatFormatting.GREEN));

        if (mode == NotchNpcEntity.Behavior.FOLLOW_OWNER && npc.resolveFollowTarget() == null) {
            String who = npc.getFollowPlayerName().isEmpty()
                    ? "its owner (" + (npc.getOwnerName().isEmpty() ? "unknown" : npc.getOwnerName()) + ")"
                    : npc.getFollowPlayerName();
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Note: " + who + " isn't online, so it has no one to follow.")
                    .withStyle(ChatFormatting.YELLOW));
        }
        if (mode == NotchNpcEntity.Behavior.PATROL && npc.getWaypoints().isEmpty()) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Add waypoints (stand somewhere and click 'Add waypoint here') so it has a route.")
                    .withStyle(ChatFormatting.YELLOW));
        }
    }

    public static final float[] PATROL_SPEEDS = {0.6f, 0.9f, 1.2f};
    public static final String[] PATROL_SPEED_NAMES = {"Stroll", "Walk", "Jog"};

    public static int patrolSpeedIndex(NotchNpcEntity npc) {
        int best = 0;
        for (int i = 1; i < PATROL_SPEEDS.length; i++) {
            if (Math.abs(npc.getPatrolSpeed() - PATROL_SPEEDS[i]) < Math.abs(npc.getPatrolSpeed() - PATROL_SPEEDS[best])) {
                best = i;
            }
        }
        return best;
    }

    public static final int[] PATROL_WAITS = {0, 40, 100, 200, 400};
    public static final String[] PATROL_WAIT_NAMES = {"None", "2s", "5s", "10s", "20s"};

    public static int patrolWaitIndex(NotchNpcEntity npc) {
        int best = 0;
        for (int i = 1; i < PATROL_WAITS.length; i++) {
            if (Math.abs(npc.getPatrolWaitTicks() - PATROL_WAITS[i]) < Math.abs(npc.getPatrolWaitTicks() - PATROL_WAITS[best])) {
                best = i;
            }
        }
        return best;
    }

    public static void patrolAction(ServerPlayer sp, NotchNpcEntity npc, int action, int value) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.MOVEMENT)) return;
        switch (action) {
            case 0 -> {
                ItemStack tool = new ItemStack(ModItems.ROUTE_PLANNER);
                String npcName = (npc.hasCustomName() && npc.getCustomName() != null)
                        ? npc.getCustomName().getString() : "NPC";
                StackData.putUuid(tool, net.fugginbeenus.notchcurrency.item.RoutePlannerItem.NPC_KEY, npc.getUUID());
                StackData.putString(tool, net.fugginbeenus.notchcurrency.item.RoutePlannerItem.NPC_NAME_KEY, npcName);
                if (!sp.getInventory().add(tool)) {
                    Give.drop(sp, tool);
                }
                net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Route tool added - walk the route and right-click the ground to drop waypoints.")
                        .withStyle(ChatFormatting.GREEN));
            }
            case 1 -> {
                npc.clearWaypoints();
                net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Waypoints cleared.").withStyle(ChatFormatting.GREEN));
            }
            case 2 -> confirmRoute(sp, npc);
            case 3 -> {
                int idx = Math.max(0, Math.min(PATROL_SPEEDS.length - 1, value));
                npc.setPatrolSpeed(PATROL_SPEEDS[idx]);
                net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Patrol speed: " + PATROL_SPEED_NAMES[idx] + ".").withStyle(ChatFormatting.GREEN));
            }
            case 4 -> {
                int idx = Math.max(0, Math.min(PATROL_WAITS.length - 1, value));
                npc.setPatrolWaitTicks(PATROL_WAITS[idx]);
                net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Waypoint wait: " + PATROL_WAIT_NAMES[idx] + ".").withStyle(ChatFormatting.GREEN));
            }
            default -> { }
        }
    }

    public static void addWaypointAt(ServerPlayer sp, NotchNpcEntity npc, net.minecraft.core.BlockPos pos) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.MOVEMENT)) return;
        if (npc.addWaypoint(pos)) {
            net.fugginbeenus.notchcurrency.compat.Msg.actionBar(sp, Component.literal("Waypoint " + npc.getWaypoints().size() + " added.")
                    .withStyle(ChatFormatting.GREEN));
        } else {
            net.fugginbeenus.notchcurrency.compat.Msg.actionBar(sp, Component.literal("Route is full (16 waypoints).").withStyle(ChatFormatting.RED));
        }
    }

    public static void removeLastWaypoint(ServerPlayer sp, NotchNpcEntity npc) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.MOVEMENT)) return;
        if (npc.removeLastWaypoint()) {
            net.fugginbeenus.notchcurrency.compat.Msg.actionBar(sp, Component.literal("Removed last waypoint (" + npc.getWaypoints().size() + " left).")
                    .withStyle(ChatFormatting.YELLOW));
        } else {
            net.fugginbeenus.notchcurrency.compat.Msg.actionBar(sp, Component.literal("The route is already empty.").withStyle(ChatFormatting.YELLOW));
        }
    }

    public static void confirmRoute(ServerPlayer sp, NotchNpcEntity npc) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.MOVEMENT)) return;
        if (npc.getWaypoints().size() < 2) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Add at least 2 waypoints first (right-click the ground).")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }
        int removed = 0;
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
            ItemStack st = sp.getInventory().getItem(i);
            if (st.getItem() instanceof net.fugginbeenus.notchcurrency.item.RoutePlannerItem
                    && npc.getUUID().equals(StackData.getUuid(st, net.fugginbeenus.notchcurrency.item.RoutePlannerItem.NPC_KEY))) {
                sp.getInventory().setItem(i, ItemStack.EMPTY);
                removed++;
            }
        }
        npc.setBehavior(NotchNpcEntity.Behavior.PATROL);
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Route confirmed - " + npc.getWaypoints().size()
                + " waypoints, patrol started." + (removed > 0 ? " The route tool vanished." : ""))
                .withStyle(ChatFormatting.GREEN));
    }

    private static net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree buildStarterTree(NotchNpcEntity npc) {
        var tree = new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree();

        var about = new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueNode("about");
        about.setText("I'm %npc%. I work here! Come see me any time.");
        about.withChoice(new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueChoice("Back", "start"));
        about.withChoice(new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueChoice("Goodbye", ""));

        var start = new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueNode("start");
        start.setText("Hello, %player%! What can I do for you?");
        start.withChoice(new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueChoice("Who are you?", "about"));
        if (npc.getRole() != net.fugginbeenus.notchcurrency.economy.npc.NpcRole.NONE
                && npc.getRole() != net.fugginbeenus.notchcurrency.economy.npc.NpcRole.GREETER) {
            start.withChoice(roleEntryChoice(npc));
        }
        start.withChoice(new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueChoice("Goodbye", ""));

        tree.put(start);
        tree.put(about);
        tree.setStartId("start");
        return tree;
    }

    public static void createDialogueTemplate(ServerPlayer sp, NotchNpcEntity npc) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.DIALOGUE)) return;
        npc.setDialogue(buildStarterTree(npc));
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Starter dialogue created - talk to the NPC to try it.").withStyle(ChatFormatting.GREEN));
    }

    public static void clearDialogue(ServerPlayer sp, NotchNpcEntity npc) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.DIALOGUE)) return;
        npc.getDialogue().clear();
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Dialogue cleared.").withStyle(ChatFormatting.GREEN));
    }

    public static void openStudio(ServerPlayer sp, NotchNpcEntity npc) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.DIALOGUE)) return;
        var tree = npc.getDialogue().isEmpty() ? buildStarterTree(npc) : npc.getDialogue();
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npc.getUUID());
        buf.writeNbt(tree.toNbt());
        Net.sendToClient(sp, NotchPackets.NPC_STUDIO_DATA, buf);
    }

    public static void saveDialogue(ServerPlayer sp, NotchNpcEntity npc,
                                    net.minecraft.nbt.CompoundTag treeNbt) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.DIALOGUE)) return;
        if (treeNbt == null) return;
        var tree = net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree.fromNbt(treeNbt);
        if (tree.size() > 64) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("That dialogue is too large (max 64 pages).").withStyle(ChatFormatting.RED));
            return;
        }
        var clean = new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree();
        boolean allowCommands = net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC_COMMANDS);
        boolean strippedCommands = false;
        for (var node : tree.nodes().values()) {
            if (node.id().isBlank() || node.id().length() > 32) continue;
            if (node.text().length() > 500) node.setText(node.text().substring(0, 500));
            node.setText(net.fugginbeenus.notchcurrency.text.TextTags.forSave(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC, node.text()));
            while (node.choices().size() > 6) node.choices().remove(node.choices().size() - 1);
            for (var choice : node.choices()) choice.setLabel(net.fugginbeenus.notchcurrency.text.TextTags.forSave(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC, choice.label()));
            if (!allowCommands) {
                for (var choice : node.choices()) {
                    strippedCommands |= choice.actions().removeIf(a ->
                            net.fugginbeenus.notchcurrency.npc.dialogue.DialogueAction.isAdminOnly(a.type()));
                }
            }
            clean.put(node);
        }
        if (strippedCommands) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Actions that move coins, hand out items or run commands were removed. Only admins can use them."
                    + net.fugginbeenus.notchcurrency.compat.Perms.singlePlayerTip(sp))
                    .withStyle(ChatFormatting.YELLOW));
        }
        clean.setStartId(tree.startId());
        if (clean.get(clean.startId()) == null && clean.size() > 0) {
            clean.setStartId(clean.nodes().keySet().iterator().next());
        }
        npc.setDialogue(clean);
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Dialogue saved (" + clean.size() + " page" + (clean.size() == 1 ? "" : "s") + ").")
                .withStyle(ChatFormatting.GREEN));
    }

    public static void openActions(ServerPlayer sp, NotchNpcEntity npc) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.REACTIONS)) return;
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npc.getUUID());
        buf.writeNbt(npc.getActions().toNbt());
        net.fugginbeenus.notchcurrency.net.AdminFlags.send(sp);
        Net.sendToClient(sp, NotchPackets.NPC_ACTIONS_DATA, buf);
    }

    public static void saveActions(ServerPlayer sp, NotchNpcEntity npc,
                                   net.minecraft.nbt.CompoundTag nbt) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.REACTIONS)) return;
        if (nbt == null) return;
        var actions = net.fugginbeenus.notchcurrency.npc.action.NpcActions.fromNbt(nbt);
        boolean stripped = false;
        boolean allowAdminActions = net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC_COMMANDS);
        for (var trigger : net.fugginbeenus.notchcurrency.npc.action.NpcTrigger.values()) {
            var kept = new java.util.ArrayList<>(actions.get(trigger));
            if (!allowAdminActions) {
                stripped |= kept.removeIf(a ->
                        net.fugginbeenus.notchcurrency.npc.dialogue.DialogueAction.isAdminOnly(a.type()));
            }
            for (var a : kept) {
                if (a.value().length() > 200) a.setValue(a.value().substring(0, 200));
                a.setValue(net.fugginbeenus.notchcurrency.text.TextTags.forSave(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC, a.value()));
                if (a.amount() < 0) a.setAmount(0);
            }
            actions.set(trigger, kept);
        }
        if (stripped) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Actions that move coins, hand out items or run commands were removed. Only admins can use them."
                    + net.fugginbeenus.notchcurrency.compat.Perms.singlePlayerTip(sp))
                    .withStyle(ChatFormatting.YELLOW));
        }
        npc.setActions(actions);
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Reactions saved.").withStyle(ChatFormatting.GREEN));
    }

    public static void openSchedule(ServerPlayer sp, NotchNpcEntity npc) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.MOVEMENT)) return;
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npc.getUUID());
        buf.writeBoolean(net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule
                .dimensionSupports(npc.level()));
        buf.writeNbt(npc.getSchedule().toNbt());
        Net.sendToClient(sp, NotchPackets.NPC_SCHEDULE_DATA, buf);
    }

    public static void saveSchedule(ServerPlayer sp, NotchNpcEntity npc,
                                    net.minecraft.nbt.CompoundTag nbt) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.MOVEMENT)) return;
        if (nbt == null) return;
        var schedule = net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule.fromNbt(nbt);
        boolean stripped = false;
        boolean allowAdminActions = net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC_COMMANDS);

        var cleaned = new java.util.ArrayList<net.fugginbeenus.notchcurrency.npc.schedule.ScheduleEntry>();
        for (var entry : schedule.entries()) {
            var kept = new java.util.ArrayList<>(entry.onBegin());
            if (!allowAdminActions) {
                stripped |= kept.removeIf(a ->
                        net.fugginbeenus.notchcurrency.npc.dialogue.DialogueAction.isAdminOnly(a.type()));
            }
            for (var a : kept) {
                if (a.value().length() > 200) a.setValue(a.value().substring(0, 200));
                a.setValue(net.fugginbeenus.notchcurrency.text.TextTags.forSave(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC, a.value()));
                if (a.amount() < 0) a.setAmount(0);
            }
            String closed = entry.closedLine();
            if (closed.length() > 200) closed = closed.substring(0, 200);
            closed = net.fugginbeenus.notchcurrency.text.TextTags.forSave(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC, closed);
            cleaned.add(entry.withActions(kept).withClosedLine(closed));
        }
        schedule.setEntries(cleaned);

        if (stripped) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Actions that move coins, hand out items or run commands were removed. Only admins can use them."
                    + net.fugginbeenus.notchcurrency.compat.Perms.singlePlayerTip(sp))
                    .withStyle(ChatFormatting.YELLOW));
        }
        npc.setSchedule(schedule);
        int broken = schedule.brokenCount();
        if (broken > 0) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Schedule saved. " + broken
                            + (broken == 1 ? " entry still needs a spot." : " entries still need a spot."))
                    .withStyle(ChatFormatting.YELLOW));
        } else {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Schedule saved.").withStyle(ChatFormatting.GREEN));
        }
    }

    public static void giveScheduleTool(ServerPlayer sp, NotchNpcEntity npc, int entryIndex) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.MOVEMENT)) return;
        var entry = npc.getSchedule().get(entryIndex);
        if (entry == null) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("That schedule entry is gone.").withStyle(ChatFormatting.RED));
            return;
        }

        clearScheduleTools(sp);
        ItemStack tool = new ItemStack(net.fugginbeenus.notchcurrency.registry.ModItems.ROUTE_PLANNER);
        StackData.putUuid(tool, net.fugginbeenus.notchcurrency.item.RoutePlannerItem.NPC_KEY, npc.getUUID());
        StackData.putString(tool, net.fugginbeenus.notchcurrency.item.RoutePlannerItem.NPC_NAME_KEY,
                net.fugginbeenus.notchcurrency.npc.NpcText.npcName(npc));
        StackData.putInt(tool, net.fugginbeenus.notchcurrency.item.RoutePlannerItem.ENTRY_KEY, entryIndex);
        if (!sp.getInventory().add(tool)) {
            Give.drop(sp, tool);
        }
        boolean bed = entry.stance() == net.fugginbeenus.notchcurrency.npc.schedule.NpcStance.SLEEP;
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(bed
                        ? "Right-click the bed for the " + entry.clock() + " entry. Right-click the air to cancel."
                        : "Right-click the spot for the " + entry.clock() + " entry. Right-click the air to cancel.")
                .withStyle(ChatFormatting.GREEN));
    }

    public static void setScheduleAnchor(ServerPlayer sp, NotchNpcEntity npc, int entryIndex,
                                         net.minecraft.core.BlockPos pos, float facing) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.MOVEMENT)) return;
        var schedule = npc.getSchedule();
        var entry = schedule.get(entryIndex);
        if (entry == null) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("That schedule entry is gone.").withStyle(ChatFormatting.RED));
            return;
        }
        var entries = new java.util.ArrayList<>(schedule.entries());
        entries.set(entryIndex, entry.withAnchor(pos, facing));
        schedule.setEntries(entries);
        npc.setSchedule(schedule);
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Spot set for the " + entry.clock() + " entry.").withStyle(ChatFormatting.GREEN));
        openSchedule(sp, npc);
    }

    public static void clearScheduleTools(ServerPlayer sp) {
        var inv = sp.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (st.getItem() instanceof net.fugginbeenus.notchcurrency.item.RoutePlannerItem
                    && StackData.has(st, net.fugginbeenus.notchcurrency.item.RoutePlannerItem.ENTRY_KEY)) {
                inv.setItem(i, ItemStack.EMPTY);
            }
        }
        inv.setChanged();
        sp.containerMenu.broadcastChanges();
    }

    public static void reopenScheduleFor(ServerPlayer sp, ItemStack tool) {
        UUID npcId = StackData.getUuid(tool, net.fugginbeenus.notchcurrency.item.RoutePlannerItem.NPC_KEY);
        if (npcId == null) return;
        if (sp.serverLevel().getEntity(npcId) instanceof NotchNpcEntity npc) {
            openSchedule(sp, npc);
        }
    }

    private static String validSound(ServerPlayer sp, String raw, String current) {
        java.util.List<String> ids = NotchNpcEntity.soundIds(raw);
        if (ids.isEmpty()) return "";
        if (ids.size() > NotchNpcEntity.MAX_SOUNDS) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(
                    "A sound box holds up to " + NotchNpcEntity.MAX_SOUNDS + " sounds.").withStyle(ChatFormatting.RED));
            return current;
        }
        for (String id : ids) {
            if (!validSoundId(sp, id)) return current;
        }
        return String.join(", ", ids);
    }

    private static boolean validSoundId(ServerPlayer sp, String cleaned) {
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.tryParse(cleaned);
        if (id == null) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(
                    "'" + cleaned + "' is not a sound name.").withStyle(ChatFormatting.RED));
            return false;
        }
        if (net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.containsKey(id)) return true;
        if (id.getNamespace().equals("notchcurrency")
                && net.fugginbeenus.notchcurrency.npcsound.NpcSoundStore.has(id.getPath())) {
            return true;
        }
        if (id.getNamespace().equals("minecraft")) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(
                    "No sound called '" + cleaned + "'.").withStyle(ChatFormatting.RED));
            return false;
        }
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(
                "'" + cleaned + "' is not built in. It plays only for players who have a resource pack with it.")
                .withStyle(ChatFormatting.YELLOW));
        return true;
    }

    public static void setFlyCeiling(ServerPlayer sp, NotchNpcEntity npc, int y) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.STATS)) return;
        npc.setFlyCeiling(y);
    }

    public static void setSounds(ServerPlayer sp, NotchNpcEntity npc, String voice, int pitch,
                                 String hurt, String death, String step, String angry,
                                 String ambient, int every, boolean random, int listMode) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.SOUNDS)) return;
        npc.setVoice(validSound(sp, voice, npc.getVoice()));
        npc.setVoicePitchPercent(pitch);
        npc.setHurtSoundId(validSound(sp, hurt, npc.getHurtSoundId()));
        npc.setDeathSoundId(validSound(sp, death, npc.getDeathSoundId()));
        npc.setStepSoundId(validSound(sp, step, npc.getStepSoundId()));
        npc.setAngrySoundId(validSound(sp, angry, npc.getAngrySoundId()));
        npc.setAmbientSoundId(validSound(sp, ambient, npc.getAmbientSoundId()));
        npc.setAmbientEvery(every);
        npc.setAmbientRandom(random);
        npc.setSoundListMode(listMode);
    }

    public static void setFlavor(ServerPlayer sp, NotchNpcEntity npc,
                                 String subtitle, String voice, int voicePitch) {
        if (!guard(sp, npc)) return;
        subtitle = net.fugginbeenus.notchcurrency.text.TextTags.forSave(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC, subtitle);
        boolean voiceChanged = !String.join(", ", NotchNpcEntity.soundIds(voice)).equals(npc.getVoice())
                || voicePitch != npc.getVoicePitchPercent();
        if (!java.util.Objects.equals(subtitle, npc.getSubtitle()) && !NpcEditLocks.check(sp, NpcEditLocks.PLATE)) return;
        if (voiceChanged && !NpcEditLocks.check(sp, NpcEditLocks.SOUNDS)) return;
        npc.setSubtitle(subtitle);
        String cleaned = String.join(", ", NotchNpcEntity.soundIds(voice));
        if (!cleaned.equals(npc.getVoice())) cleaned = validSound(sp, cleaned, npc.getVoice());
        npc.setVoice(cleaned);
        npc.setVoicePitchPercent(voicePitch);
        npc.playVoice();
    }

    public static void setRole(ServerPlayer sp, NotchNpcEntity npc, NpcRole role) {
        if (!guard(sp, npc)) return;
        if (role != npc.getRole() && !NpcEditLocks.mayPick(sp, role)) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("An admin locked that role.").withStyle(ChatFormatting.RED));
            return;
        }
        NpcRole previous = npc.getRole();
        npc.setRole(role);
        if (role == NpcRole.SHOP) {
            ensureShopForNpc(sp.serverLevel(), npc, sp);
        } else if (previous == NpcRole.SHOP) {
            removeLinkedShop(sp, npc.getUUID());
        }
        seedRoleEntryChoice(sp, npc);
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Role set to " + role.name() + ".").withStyle(ChatFormatting.GREEN));
    }

    private static net.fugginbeenus.notchcurrency.npc.dialogue.DialogueChoice roleEntryChoice(NotchNpcEntity npc) {
        var entry = new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueChoice(
                net.fugginbeenus.notchcurrency.economy.npc.NpcRoleDispatch.entryLabel(npc.getRole()), "");
        entry.withAction(new net.fugginbeenus.notchcurrency.npc.dialogue.DialogueAction(
                net.fugginbeenus.notchcurrency.npc.dialogue.DialogueAction.Type.OPEN_ROLE, "", 0));
        return entry;
    }

    private static void seedRoleEntryChoice(ServerPlayer sp, NotchNpcEntity npc) {
        var role = npc.getRole();
        if (role == NpcRole.NONE || role == NpcRole.GREETER) return;
        var tree = npc.getDialogue();
        if (tree.isEmpty() || tree.isFlat()) return;
        var start = tree.start();
        if (start == null || start.choices().size() >= 6) return;
        for (var node : tree.nodes().values()) {
            for (var choice : node.choices()) {
                for (var action : choice.actions()) {
                    var t = action.type();
                    if (t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueAction.Type.OPEN_ROLE
                            || t == net.fugginbeenus.notchcurrency.npc.dialogue.DialogueAction.Type.OPEN_SCREEN) {
                        return;
                    }
                }
            }
        }
        start.withChoice(roleEntryChoice(npc));
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Added a \""
                + net.fugginbeenus.notchcurrency.economy.npc.NpcRoleDispatch.entryLabel(npc.getRole())
                + "\" choice to its dialogue: edit or remove it in the Studio.")
                .withStyle(ChatFormatting.YELLOW));
    }

    public static void setFarewell(ServerPlayer sp, NotchNpcEntity npc, String text) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.DIALOGUE)) return;
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.length() > 150) trimmed = trimmed.substring(0, 150);
        trimmed = net.fugginbeenus.notchcurrency.text.TextTags.forSave(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC, trimmed);
        npc.setFarewellText(trimmed);
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(trimmed.isEmpty() ? "Goodbye line cleared." : "Goodbye line saved.")
                .withStyle(ChatFormatting.GREEN));
    }

    public static void setPermission(ServerPlayer sp, NotchNpcEntity npc, String text) {
        if (!guard(sp, npc)) return;
        if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC)) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Only admins can choose who may use an NPC." + net.fugginbeenus.notchcurrency.compat.Perms.singlePlayerTip(sp))
                    .withStyle(ChatFormatting.RED));
            return;
        }
        String node = text == null ? "" : text.trim().toLowerCase(java.util.Locale.ROOT);
        if (node.length() > 128 || !node.matches("[a-z0-9_.\\-]*")) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(
                    "A permission can only use letters, numbers, dots, dashes and underscores.").withStyle(ChatFormatting.RED));
            return;
        }
        npc.setRequiredPermission(node);
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(node.isEmpty()
                ? "Anyone can use this NPC now." : "Players now need " + node + " to use this NPC.")
                .withStyle(ChatFormatting.GREEN));
    }

    public static void setName(ServerPlayer sp, NotchNpcEntity npc, String name) {
        if (!guard(sp, npc)) return;
        if (!NpcEditLocks.check(sp, NpcEditLocks.NAME)) return;
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.length() > 256) trimmed = trimmed.substring(0, 256);
        trimmed = net.fugginbeenus.notchcurrency.text.TextTags.forSave(sp, net.fugginbeenus.notchcurrency.compat.Perms.NPC, trimmed);
        if (net.fugginbeenus.notchcurrency.text.TextTags.plain(trimmed).length() > 48) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("A name can show up to 48 letters. Tags do not count.")
                    .withStyle(ChatFormatting.RED));
            return;
        }
        boolean hadName = npc.getCustomName() != null;
        if (trimmed.isEmpty()) {
            npc.setRawName("");
            npc.setCustomName(null);
            npc.setCustomNameVisible(false);
        } else {
            npc.setRawName(trimmed);
            npc.setCustomName(net.fugginbeenus.notchcurrency.text.TextTags.parse(trimmed));
            if (!hadName) npc.setCustomNameVisible(true);
        }
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("NPC name updated.").withStyle(ChatFormatting.GREEN));
    }

    public static final String PACKED_SHOP = "PackedShop", PACKED_SHOP_OPEN = "PackedShopOpen",
            PACKED_SHOP_NAME = "PackedShopName";

    public static void pickUp(ServerPlayer sp, NotchNpcEntity npc) {
        if (!guard(sp, npc)) return;
        net.minecraft.nbt.CompoundTag tag = npc.writeToItem();
        boolean kept = packShop(sp, npc, tag);

        ItemStack stack = new ItemStack(ModItems.NOTCH_NPC_ITEM);
        StackData.putCompound(stack, ITEM_TAG, tag);
        npc.discard();
        if (!sp.getInventory().add(stack)) {
            Give.drop(sp, stack);
        }
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(kept
                ? "Picked up the NPC. Its shop is closed and keeps its listings until you place it again."
                : "Picked up the NPC - place the item to set it down again.").withStyle(ChatFormatting.GREEN));
    }

    private static boolean packShop(ServerPlayer sp, NotchNpcEntity npc, net.minecraft.nbt.CompoundTag tag) {
        ShopState state = ShopState.get(sp.serverLevel());
        PlayerShop shop = state.getShopByNpc(npc.getUUID());
        if (shop == null) return false;
        if (shop.getListings().isEmpty() && shop.getPendingBalance() <= 0 && !shop.hasPendingBarterItems()) {
            removeLinkedShop(sp, npc.getUUID());
            return false;
        }
        net.fugginbeenus.notchcurrency.compat.Nbt.putUuid(tag, PACKED_SHOP, shop.getShopId());
        tag.putBoolean(PACKED_SHOP_OPEN, shop.isOpen());
        tag.putString(PACKED_SHOP_NAME, shop.getShopName());
        shop.setOpen(false);
        state.unlinkNpc(npc.getUUID());
        state.markDirtyAndSave();
        return true;
    }

    public static boolean restorePackedShop(ServerLevel world, NotchNpcEntity npc, net.minecraft.nbt.CompoundTag tag) {
        if (!net.fugginbeenus.notchcurrency.compat.Nbt.hasUuid(tag, PACKED_SHOP)) return false;
        ShopState state = ShopState.get(world);
        PlayerShop shop = state.getShop(net.fugginbeenus.notchcurrency.compat.Nbt.getUuid(tag, PACKED_SHOP));
        if (shop == null || npc.getOwner() == null || !npc.getOwner().equals(shop.getOwnerId())) return false;
        UUID linked = shop.getLinkedNpcId();
        if (linked != null) {
            for (ServerLevel level : world.getServer().getAllLevels()) {
                if (level.getEntity(linked) != null) return false;
            }
        }
        state.linkNpcToShop(npc.getUUID(), shop.getShopId());
        shop.setOpen(tag.getBoolean(PACKED_SHOP_OPEN));
        state.markDirtyAndSave();
        return true;
    }

    public static void delete(ServerPlayer sp, NotchNpcEntity npc) {
        if (!guard(sp, npc)) return;
        removeLinkedShop(sp, npc.getUUID());
        npc.discard();
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("NPC deleted.").withStyle(ChatFormatting.GREEN));
    }

    public static void ensureShopForNpc(ServerLevel world, NotchNpcEntity npc, ServerPlayer fallbackOwner) {
        ShopState state = ShopState.get(world);
        if (state.getShopByNpc(npc.getUUID()) != null) return;
        UUID ownerId = npc.getOwner() != null ? npc.getOwner() : fallbackOwner.getUUID();

        var stranded = state.shopsWithoutNpc(world.getServer(), ownerId);
        if (!stranded.isEmpty()) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(fallbackOwner, Component.literal(
                    "You have " + stranded.size() + " shop(s) with no shopkeeper. To put this NPC "
                            + "behind one instead of opening an empty shop:").withStyle(ChatFormatting.YELLOW));
            for (var s : stranded) {
                net.fugginbeenus.notchcurrency.compat.Msg.chat(fallbackOwner, Component.literal(
                        "  /shop relink " + s.getShopId().toString().substring(0, 8)
                                + "   (" + s.plainName() + ")").withStyle(ChatFormatting.GRAY));
            }
        }

        String ownerName = npc.getOwnerName().isEmpty() ? fallbackOwner.getName().getString() : npc.getOwnerName();
        PlayerShop shop = new PlayerShop(ownerId, ownerName, ownerName + "'s Shop");
        shop.setLinkedNpcId(npc.getUUID());
        state.addShop(shop);
        state.markDirtyAndSave();
    }

    static void removeLinkedShop(ServerPlayer sp, UUID npcUuid) {
        ShopState state = ShopState.get(sp.serverLevel());
        PlayerShop shop = state.getShopByNpc(npcUuid);
        if (shop == null) return;
        PlayerShopManager.returnAllShopContents(sp.level().getServer(), shop, sp);
        state.removeShop(shop.getShopId());
        state.markDirtyAndSave();
    }

    @org.jetbrains.annotations.Nullable
    private static net.fugginbeenus.notchcurrency.npc.faction.Faction bankGroup(ServerPlayer sp, NotchNpcEntity npc) {
        if (!net.fugginbeenus.notchcurrency.economy.FactionBank.enabled() || npc.getFactionId().isEmpty()) return null;
        return net.fugginbeenus.notchcurrency.npc.faction.FactionState.get(sp.level().getServer()).get(npc.getFactionId());
    }

    public static void setFactionBank(ServerPlayer sp, NotchNpcEntity npc, boolean on) {
        if (!guard(sp, npc)) return;
        net.fugginbeenus.notchcurrency.npc.faction.Faction group = bankGroup(sp, npc);
        if (group == null) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(
                    net.fugginbeenus.notchcurrency.economy.FactionBank.enabled()
                            ? "Give this NPC a faction first." : "Faction banks are off on this server.")
                    .withStyle(ChatFormatting.RED));
            return;
        }
        if (!net.fugginbeenus.notchcurrency.economy.FactionBank.canWithdraw(sp, group)) {
            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Only admins and the founder of "
                    + group.displayName() + " can change this.").withStyle(ChatFormatting.RED));
            return;
        }
        npc.setUsesFactionBank(on);
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(on
                ? "This NPC now pays and takes coins through " + net.fugginbeenus.notchcurrency.economy.NpcBank.name(group) + "."
                : "This NPC no longer uses " + net.fugginbeenus.notchcurrency.economy.NpcBank.name(group) + ".")
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        if (on) net.fugginbeenus.notchcurrency.economy.loan.LoanApplications.followBanker(sp.level().getServer(), npc);
    }

    static boolean guard(ServerPlayer sp, NotchNpcEntity npc) {
        if (npc.canEdit(sp)) return true;
        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Only the owner can edit this NPC.").withStyle(ChatFormatting.RED));
        return false;
    }
}
