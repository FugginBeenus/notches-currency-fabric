package net.fugginbeenus.notchcurrency.net;

import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.fugginbeenus.notchcurrency.compat.NetClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.LongConsumer;

public final class NotchPacketsClient {
    public static final ResourceLocation BALANCE_SYNC    = NotchPackets.BALANCE_SYNC;
    public static final ResourceLocation BALANCE_REQUEST = NotchPackets.BALANCE_REQUEST;
    public static final ResourceLocation TRADE_UPDATE   = NotchPackets.TRADE_UPDATE;
    public static final ResourceLocation TRADE_CANCEL   = NotchPackets.TRADE_CANCEL;
    public static final ResourceLocation TRADE_COMPLETE = NotchPackets.TRADE_COMPLETE;

    private NotchPacketsClient() {}

    public static void openPlain(net.minecraft.client.gui.screens.Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.containerMenu = mc.player.inventoryMenu;
        mc.setScreen(screen);
    }

    public static void requestBalance() {
        NetClient.sendToServer(BALANCE_REQUEST, net.fugginbeenus.notchcurrency.compat.Net.emptyBuf());
    }

    public static void registerBalanceReceiver(LongConsumer onBalance) {
        NetClient.registerClientReceiver(BALANCE_SYNC, (client, buf) -> {
            long bal = buf.readVarLong();
            client.execute(() -> onBalance.accept(bal));
        });
    }

    public static void registerNpcEditorReceiver() {
        NetClient.registerClientReceiver(NotchPackets.ADMIN_FLAGS, (client, buf) -> {
            int bits = buf.readVarInt();
            client.execute(() -> net.fugginbeenus.notchcurrency.compat.PermsClient.setFlags(bits));
        });
        NetClient.registerClientReceiver(NotchPackets.NPC_EDITOR_OPEN, (client, buf) -> {
            UUID npcId = buf.readUUID();
            int roleOrdinal = buf.readVarInt();
            String name = buf.readUtf();
            String ownerName = buf.readUtf();
            boolean canEdit = buf.readBoolean();
            String model = buf.readUtf();
            String skinType = buf.readUtf();
            String skinValue = buf.readUtf();
            boolean slim = buf.readBoolean();
            float scale = buf.readFloat();
            float scaleY = buf.readFloat();
            float scaleZ = buf.readFloat();
            float nameOffset = buf.readFloat();
            int behaviorOrdinal = buf.readVarInt();
            int wanderRadius = buf.readVarInt();
            int dialogueNodes = buf.readVarInt();
            boolean dialogueFlat = buf.readBoolean();
            int statsBits = buf.readVarInt();
            int dialogueMode = buf.readVarInt();
            int waypoints = buf.readVarInt();
            int patrolSpeedIdx = buf.readVarInt();
            int patrolWaitIdx = buf.readVarInt();
            int poseId = buf.readVarInt();
            int poseAnim = buf.readVarInt();
            int maxHealth = buf.readVarInt();
            int speedPct = buf.readVarInt();
            int regen = buf.readVarInt();
            String followName = buf.readUtf(16);
            int movesBits = buf.readVarInt();
            String farewell = buf.readUtf(160);
            String billboard = buf.readUtf(400);
            String subtitle = buf.readUtf(64);
            String voice = buf.readUtf(1024);
            int voicePitch = buf.readVarInt();
            int flyCeiling = buf.readVarInt();
            var sounds = new net.fugginbeenus.notchcurrency.client.npc.NpcSounds(
                    voice, voicePitch, buf.readUtf(1024), buf.readUtf(1024), buf.readUtf(1024),
                    buf.readUtf(1024), buf.readUtf(1024), buf.readVarInt(), buf.readBoolean(), buf.readVarInt());
            String permission = buf.readUtf(128);
            int lockedBits = buf.readVarInt();
            long allowedRoles = buf.readVarLong();
            boolean bankShown = buf.readBoolean();
            boolean bankOn = buf.readBoolean();
            boolean bankCanSet = buf.readBoolean();
            String bankName = buf.readUtf();
            var state = new net.fugginbeenus.notchcurrency.client.npc.NpcEditorState(
                    npcId, roleOrdinal, name, ownerName, canEdit, model, skinType, skinValue, slim,
                    scale, scaleY, scaleZ, nameOffset,
                    behaviorOrdinal, wanderRadius, dialogueNodes, dialogueFlat, statsBits, dialogueMode,
                    waypoints, patrolSpeedIdx, patrolWaitIdx, poseId, poseAnim, maxHealth, speedPct,
                    regen, followName, movesBits, farewell, billboard, subtitle, voice, voicePitch, sounds, flyCeiling,
                    permission, lockedBits, allowedRoles, bankShown, bankOn, bankCanSet, bankName);
            client.execute(() -> Minecraft.getInstance().setScreen(
                    new net.fugginbeenus.notchcurrency.client.NotchNpcEditorScreen(state)));
        });
    }

    public static void sendNpcPatrol(UUID npcId, int action, int value) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(action);
        buf.writeVarInt(value);
        NetClient.sendToServer(NotchPackets.NPC_PATROL, buf);
    }

    public static void sendNpcEditorReopen(UUID npcId) {
        sendNpcEditorReopen(npcId, 0);
    }

    public static void sendNpcEditorReopen(UUID npcId, int returnTab) {
        net.fugginbeenus.notchcurrency.client.NotchNpcEditorScreen.reopenAtTab = returnTab;
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.NPC_EDITOR_REOPEN, buf);
    }

    public static void sendNpcLooks(UUID npcId, int field, int value) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(field);
        buf.writeVarInt(value);
        NetClient.sendToServer(NotchPackets.NPC_LOOKS, buf);
    }

    public static void sendNpcSetPose(UUID npcId, int pose) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(pose);
        NetClient.sendToServer(NotchPackets.NPC_SET_POSE, buf);
    }

    public static void sendNpcPosePart(UUID npcId, int part, int degX, int degY, int degZ) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(part);
        buf.writeVarInt(degX);
        buf.writeVarInt(degY);
        buf.writeVarInt(degZ);
        NetClient.sendToServer(NotchPackets.NPC_POSE_PART, buf);
    }

    public static void sendNpcSetClip(UUID npcId, String clip) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(clip == null ? "" : clip, 128);
        NetClient.sendToServer(NotchPackets.NPC_SET_CLIP, buf);
    }

    public static void sendNpcSetAnim(UUID npcId, int anim) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(anim);
        NetClient.sendToServer(NotchPackets.NPC_SET_ANIM, buf);
    }

    public static void sendNpcTransform(UUID npcId, double dx, double dy, double dz, float yawDeg, boolean applyYaw) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeDouble(dx);
        buf.writeDouble(dy);
        buf.writeDouble(dz);
        buf.writeFloat(yawDeg);
        buf.writeBoolean(applyYaw);
        NetClient.sendToServer(NotchPackets.NPC_TRANSFORM, buf);
    }

    public static void sendNpcNamePlate(UUID npcId, String plate) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(plate);
        NetClient.sendToServer(NotchPackets.NPC_NAME_PLATE, buf);
    }

    public static void sendNpcDialogueMode(UUID npcId, int modeOrdinal) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(modeOrdinal);
        NetClient.sendToServer(NotchPackets.NPC_DIALOGUE_MODE, buf);
    }

    public static void sendNpcSetStats(UUID npcId, int bits) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(bits);
        NetClient.sendToServer(NotchPackets.NPC_SET_STATS, buf);
    }

    public static void sendNpcSetAttrs(UUID npcId, int maxHealth, int speedPct, int regen) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(maxHealth);
        buf.writeVarInt(speedPct);
        buf.writeVarInt(regen);
        NetClient.sendToServer(NotchPackets.NPC_SET_ATTRS, buf);
    }

    public static void sendShopPurchase(UUID shopId, UUID listingId, int quantity) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(shopId);
        buf.writeUUID(listingId);
        buf.writeVarInt(quantity);
        buf.writeBoolean(false);
        NetClient.sendToServer(NotchPackets.SHOP_PURCHASE, buf);
    }

    public static void sendShopSell(UUID shopId, UUID listingId, int quantity) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(shopId);
        buf.writeUUID(listingId);
        buf.writeVarInt(quantity);
        NetClient.sendToServer(NotchPackets.SHOP_SELL, buf);
    }

    public static void sendShopManageAction(int action, String text, @Nullable UUID listingId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarInt(action);
        buf.writeUtf(text);
        buf.writeBoolean(listingId != null);
        if (listingId != null) buf.writeUUID(listingId);
        NetClient.sendToServer(NotchPackets.SHOP_MANAGE_ACTION, buf);
    }

    public static void sendShopEditAction(int action, int price) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarInt(action);
        buf.writeVarInt(price);
        NetClient.sendToServer(NotchPackets.SHOP_EDIT_ACTION, buf);
    }

    public static void sendShopWithdraw(UUID shopId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(shopId);
        NetClient.sendToServer(NotchPackets.SHOP_WITHDRAW, buf);
    }

    public static void sendTradeOfferCreate(long price, long giveCoins, String target) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarLong(price);
        buf.writeVarLong(giveCoins);
        buf.writeUtf(target);
        NetClient.sendToServer(NotchPackets.TRADE_OFFER_CREATE, buf);
    }

    public static void sendTradeOfferAction(UUID offerId, int action) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(offerId);
        buf.writeVarInt(action);
        NetClient.sendToServer(NotchPackets.TRADE_OFFER_ACTION, buf);
    }

    public static void sendCosmeticBuy(String offerId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(offerId);
        NetClient.sendToServer(NotchPackets.COSMETIC_BUY, buf);
    }

    public static void sendEnchanterAction(int action, String enchantId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarInt(action);
        buf.writeUtf(enchantId);
        NetClient.sendToServer(NotchPackets.ENCHANTER_ACTION, buf);
    }

    public static void sendNpcPreset(UUID npcId, int action, String name) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(action);
        buf.writeUtf(name);
        NetClient.sendToServer(NotchPackets.NPC_PRESET, buf);
    }

    public static void sendNpcShare(UUID npcId, int action, String payload) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(action);
        buf.writeUtf(payload, net.fugginbeenus.notchcurrency.npc.NpcShareCodec.MAX_WIRE_CHARS);
        NetClient.sendToServer(NotchPackets.NPC_SHARE, buf);
    }

    public static void sendNpcFlyCeiling(UUID npcId, int y) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(y);
        NetClient.sendToServer(NotchPackets.NPC_SET_FLY_CEILING, buf);
    }

    public static void sendNpcSounds(UUID npcId, net.fugginbeenus.notchcurrency.client.npc.NpcSounds s) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(s.voice());
        buf.writeVarInt(s.pitch());
        buf.writeUtf(s.hurt());
        buf.writeUtf(s.death());
        buf.writeUtf(s.step());
        buf.writeUtf(s.angry());
        buf.writeUtf(s.ambient());
        buf.writeVarInt(s.every());
        buf.writeBoolean(s.random());
        buf.writeVarInt(s.listMode());
        NetClient.sendToServer(NotchPackets.NPC_SET_SOUNDS, buf);
    }

    public static void sendNpcFlavor(UUID npcId, String subtitle, String voice, int voicePitch) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(subtitle);
        buf.writeUtf(voice);
        buf.writeVarInt(voicePitch);
        NetClient.sendToServer(NotchPackets.NPC_SET_FLAVOR, buf);
    }

    public static void sendNpcScheduleOpen(UUID npcId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.NPC_SCHEDULE_OPEN, buf);
    }

    public static void sendNpcScheduleSave(UUID npcId, net.minecraft.nbt.CompoundTag nbt) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeNbt(nbt);
        NetClient.sendToServer(NotchPackets.NPC_SCHEDULE_SAVE, buf);
    }

    /** Ask for the anchor tool bound to one schedule entry. */
    public static void sendNpcScheduleTool(UUID npcId, int entryIndex) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(entryIndex);
        NetClient.sendToServer(NotchPackets.NPC_SCHEDULE_TOOL, buf);
    }

    public static void sendQuestHandIn(String key) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(key == null ? "" : key);
        NetClient.sendToServer(NotchPackets.QUEST_HAND_IN, buf);
    }

    public static void sendNpcSetTimedAnim(UUID npcId, String name, int every, boolean random) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(name == null ? "" : name);
        buf.writeVarInt(every);
        buf.writeBoolean(random);
        NetClient.sendToServer(NotchPackets.NPC_SET_TIMED_ANIM, buf);
    }

    public static void sendNpcSetIdleAnim(UUID npcId, String name) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(name == null ? "" : name);
        NetClient.sendToServer(NotchPackets.NPC_SET_IDLE_ANIM, buf);
    }

    public static void sendAnimDesign() {
        NetClient.sendToServer(NotchPackets.ANIM_DESIGN, net.fugginbeenus.notchcurrency.compat.Net.emptyBuf());
    }

    public static void sendAnimOpen(String name) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(name == null ? "" : name);
        NetClient.sendToServer(NotchPackets.ANIM_OPEN, buf);
    }

    public static void sendAnimSave(net.minecraft.nbt.CompoundTag nbt) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeNbt(nbt);
        NetClient.sendToServer(NotchPackets.ANIM_SAVE, buf);
    }

    public static void sendAnimDelete(String name) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(name == null ? "" : name);
        NetClient.sendToServer(NotchPackets.ANIM_DELETE, buf);
    }

    public static void sendQuestDesign() {
        NetClient.sendToServer(NotchPackets.QUEST_DESIGN, net.fugginbeenus.notchcurrency.compat.Net.emptyBuf());
    }

    public static void sendQuestDelete(String key) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(key == null ? "" : key);
        NetClient.sendToServer(NotchPackets.QUEST_DELETE, buf);
    }

    public static void sendQuestOpen(String key) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(key == null ? "" : key);
        NetClient.sendToServer(NotchPackets.QUEST_OPEN, buf);
    }

    public static void sendQuestSave(net.minecraft.nbt.CompoundTag nbt) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeNbt(nbt);
        NetClient.sendToServer(NotchPackets.QUEST_SAVE, buf);
    }

    public static void sendParticleDesign() {
        NetClient.sendToServer(NotchPackets.PARTICLE_DESIGN, net.fugginbeenus.notchcurrency.compat.Net.buf());
    }

    public static void sendParticleOpen(String name) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(name);
        NetClient.sendToServer(NotchPackets.PARTICLE_OPEN, buf);
    }

    public static void sendParticleSave(net.minecraft.nbt.CompoundTag nbt) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeNbt(nbt);
        NetClient.sendToServer(NotchPackets.PARTICLE_SAVE, buf);
    }

    public static void sendParticleDelete(String name) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(name);
        NetClient.sendToServer(NotchPackets.PARTICLE_DELETE, buf);
    }

    public static void sendParticleTest(UUID npcId, net.minecraft.nbt.CompoundTag nbt) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeNbt(nbt);
        NetClient.sendToServer(NotchPackets.PARTICLE_TEST, buf);
    }

    public static void sendNpcSetFx(UUID npcId, String name) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(name == null ? "" : name);
        NetClient.sendToServer(NotchPackets.NPC_SET_FX, buf);
    }

    public static void registerParticleReceiver() {
        NetClient.registerClientReceiver(NotchPackets.PARTICLE_LIST, (client, buf) -> {
            net.minecraft.nbt.CompoundTag nbt = buf.readNbt();
            client.execute(() -> net.fugginbeenus.notchcurrency.client.particle.ParticleLibrary.load(nbt));
        });
        NetClient.registerClientReceiver(NotchPackets.PARTICLE_DESIGN, (client, buf) ->
                client.execute(() -> Minecraft.getInstance().setScreen(
                        new net.fugginbeenus.notchcurrency.client.ParticleDesignerScreen())));
        NetClient.registerClientReceiver(NotchPackets.PARTICLE_DATA, (client, buf) -> {
            String name = buf.readUtf();
            boolean exists = buf.readBoolean();
            net.minecraft.nbt.CompoundTag nbt = exists ? buf.readNbt() : null;
            client.execute(() -> Minecraft.getInstance().setScreen(
                    new net.fugginbeenus.notchcurrency.client.ParticleEditorScreen(name, nbt)));
        });
    }

    public static void registerAnimReceiver() {
        NetClient.registerClientReceiver(NotchPackets.ANIM_LIST, (client, buf) -> {
            net.minecraft.nbt.CompoundTag nbt = buf.readNbt();
            client.execute(() -> net.fugginbeenus.notchcurrency.client.npc.AnimationLibrary.load(nbt));
        });
        NetClient.registerClientReceiver(NotchPackets.ANIM_DESIGN, (client, buf) ->
                client.execute(() -> Minecraft.getInstance().setScreen(
                        new net.fugginbeenus.notchcurrency.client.AnimationDesignerScreen())));
        NetClient.registerClientReceiver(NotchPackets.ANIM_DATA, (client, buf) -> {
            String name = buf.readUtf();
            boolean exists = buf.readBoolean();
            net.minecraft.nbt.CompoundTag nbt = exists ? buf.readNbt() : null;
            client.execute(() -> Minecraft.getInstance().setScreen(
                    new net.fugginbeenus.notchcurrency.client.AnimationEditorScreen(name, nbt)));
        });
    }

    public static void registerQuestReceiver() {
        NetClient.registerClientReceiver(NotchPackets.QUEST_DESIGN, (client, buf) ->
                client.execute(() -> Minecraft.getInstance().setScreen(
                        new net.fugginbeenus.notchcurrency.client.QuestDesignerScreen())));
        NetClient.registerClientReceiver(NotchPackets.QUEST_NAMES, (client, buf) -> {
            int n = buf.readVarInt();
            java.util.List<net.fugginbeenus.notchcurrency.client.QuestNames.Entry> names =
                    new java.util.ArrayList<>();
            for (int i = 0; i < n; i++) {
                names.add(new net.fugginbeenus.notchcurrency.client.QuestNames.Entry(
                        buf.readUtf(), buf.readUtf()));
            }
            int fc = buf.readVarInt();
            java.util.List<String> facs = new java.util.ArrayList<>();
            for (int i = 0; i < fc; i++) facs.add(buf.readUtf());
            client.execute(() -> {
                net.fugginbeenus.notchcurrency.client.QuestNames.set(names);
                net.fugginbeenus.notchcurrency.client.QuestNames.setFactions(facs);
            });
        });
        NetClient.registerClientReceiver(NotchPackets.QUEST_LOG, (client, buf) ->
                client.execute(() -> Minecraft.getInstance().setScreen(
                        new net.fugginbeenus.notchcurrency.client.QuestLogScreen())));
        NetClient.registerClientReceiver(NotchPackets.QUEST_DATA, (client, buf) -> {
            String key = buf.readUtf();
            boolean exists = buf.readBoolean();
            net.minecraft.nbt.CompoundTag nbt = exists ? buf.readNbt() : null;
            int count = buf.readVarInt();
            java.util.List<String> names = new java.util.ArrayList<>();
            for (int i = 0; i < count; i++) names.add(buf.readUtf());
            client.execute(() -> Minecraft.getInstance().setScreen(
                    new net.fugginbeenus.notchcurrency.client.QuestEditorScreen(key, nbt, names)));
        });
    }

    public static void registerNpcScheduleReceiver() {
        NetClient.registerClientReceiver(NotchPackets.NPC_SCHEDULE_DATA, (client, buf) -> {
            UUID npcId = buf.readUUID();
            boolean dimensionOk = buf.readBoolean();
            net.minecraft.nbt.CompoundTag nbt = buf.readNbt();
            client.execute(() -> {
                var schedule = nbt == null
                        ? new net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule()
                        : net.fugginbeenus.notchcurrency.npc.schedule.NpcSchedule.fromNbt(nbt);
                Minecraft.getInstance().setScreen(
                        new net.fugginbeenus.notchcurrency.client.NpcScheduleScreen(npcId, dimensionOk, schedule));
            });
        });
    }

    public static void registerNpcPresetReceiver() {
        NetClient.registerClientReceiver(NotchPackets.NPC_PRESET_LIST, (client, buf) -> {
            UUID npcId = buf.readUUID();
            int count = buf.readVarInt();
            java.util.List<String> names = new java.util.ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                names.add(buf.readUtf(64));
            }
            client.execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (net.fugginbeenus.notchcurrency.compat.Render.currentScreen() instanceof net.fugginbeenus.notchcurrency.client.NpcPresetScreen s
                        && s.isFor(npcId)) {
                    s.setPresets(names);
                } else {
                    mc.setScreen(new net.fugginbeenus.notchcurrency.client.NpcPresetScreen(npcId, names));
                }
            });
        });

        NetClient.registerClientReceiver(NotchPackets.NPC_SHARE_CODE, (client, buf) -> {
            String code = buf.readUtf(net.fugginbeenus.notchcurrency.npc.NpcShareCodec.MAX_WIRE_CHARS);
            client.execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                mc.keyboardHandler.setClipboard(code);
                if (mc.player != null) {
                    net.fugginbeenus.notchcurrency.compat.Msg.chat(mc.player, net.minecraft.network.chat.Component.literal(
                                    "Share code copied. Paste it anywhere, or into a .npc file.")
                            .withStyle(net.minecraft.ChatFormatting.GREEN));
                }
            });
        });
    }

    public static void sendNpcOpenEquip(UUID npcId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.NPC_EQUIP, buf);
    }

    public static void registerNpcDialogueReceiver() {
        NetClient.registerClientReceiver(NotchPackets.NPC_DIALOGUE_OPEN, (client, buf) -> {
            UUID npcId = buf.readUUID();
            String npcName = buf.readUtf();
            String nodeId = buf.readUtf();
            String text = buf.readUtf();
            int count = buf.readVarInt();
            int[] indices = new int[count];
            String[] labels = new String[count];
            boolean[] enabled = new boolean[count];
            for (int i = 0; i < count; i++) {
                indices[i] = buf.readVarInt();
                labels[i] = buf.readUtf();
                enabled[i] = buf.readBoolean();
            }
            client.execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (nodeId.isEmpty()) {
                    if (net.fugginbeenus.notchcurrency.compat.Render.currentScreen() instanceof net.fugginbeenus.notchcurrency.client.NpcDialogueScreen) {
                        mc.setScreen(null);
                    }
                } else {
                    mc.setScreen(new net.fugginbeenus.notchcurrency.client.NpcDialogueScreen(
                            npcId, npcName, nodeId, text, indices, labels, enabled));
                }
            });
        });
    }

    public static void sendNpcDialogueChoice(UUID npcId, String nodeId, int choiceIndex) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(nodeId);
        buf.writeVarInt(choiceIndex);
        NetClient.sendToServer(NotchPackets.NPC_DIALOGUE_CHOICE, buf);
    }

    public static void sendNpcDialogueTemplate(UUID npcId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.NPC_DIALOGUE_TEMPLATE, buf);
    }

    public static void sendNpcDialogueClear(UUID npcId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.NPC_DIALOGUE_CLEAR, buf);
    }

    public static void registerNpcStudioReceiver() {
        NetClient.registerClientReceiver(NotchPackets.NPC_STUDIO_DATA, (client, buf) -> {
            UUID npcId = buf.readUUID();
            net.minecraft.nbt.CompoundTag tree = buf.readNbt();
            client.execute(() -> {
                var parsed = net.fugginbeenus.notchcurrency.npc.dialogue.DialogueTree.fromNbt(
                        tree == null ? new net.minecraft.nbt.CompoundTag() : tree);
                if (nextStudioOpensQuickLines) {
                    nextStudioOpensQuickLines = false;
                    Minecraft.getInstance().setScreen(
                            new net.fugginbeenus.notchcurrency.client.QuickLinesScreen(npcId, parsed));
                } else {
                    Minecraft.getInstance().setScreen(
                            new net.fugginbeenus.notchcurrency.client.DialogueStudioScreen(npcId, parsed));
                }
            });
        });
    }

    public static void registerNpcActionsReceiver() {
        NetClient.registerClientReceiver(NotchPackets.NPC_ACTIONS_DATA, (client, buf) -> {
            UUID npcId = buf.readUUID();
            net.minecraft.nbt.CompoundTag nbt = buf.readNbt();
            client.execute(() -> {
                var parsed = net.fugginbeenus.notchcurrency.npc.action.NpcActions.fromNbt(nbt);
                Minecraft.getInstance().setScreen(
                        new net.fugginbeenus.notchcurrency.client.NpcActionsScreen(npcId, parsed));
            });
        });
    }

    public static void registerCurrencySyncReceiver() {
        NetClient.registerClientReceiver(NotchPackets.WAYSTONE_FEE_SYNC, (client, buf) -> {
            boolean enabled = buf.readBoolean();
            int fee = buf.readVarInt();
            int dimensionalFee = buf.readVarInt();
            client.execute(() -> net.fugginbeenus.notchcurrency.client.WaystoneFees.set(enabled, fee, dimensionalFee));
        });

        NetClient.registerClientReceiver(NotchPackets.BANK_TABS, (client, buf) -> {
            int mask = buf.readVarInt();
            int active = buf.readVarInt();
            String lender = buf.readUtf();
            client.execute(() -> net.fugginbeenus.notchcurrency.client.BankTabs.arm(
                    new net.fugginbeenus.notchcurrency.client.BankTabs.State(mask, active, lender)));
        });

        NetClient.registerClientReceiver(NotchPackets.FACTION_BANK_OPEN, (client, buf) -> {
            String name = buf.readUtf();
            String color = buf.readUtf();
            long balance = buf.readVarLong();
            boolean canDeposit = buf.readBoolean();
            boolean canWithdraw = buf.readBoolean();
            int waiting = buf.readVarInt();
            client.execute(() -> openPlain(new net.fugginbeenus.notchcurrency.client.FactionBankScreen(
                    name, color, balance, canDeposit, canWithdraw, waiting)));
        });

        NetClient.registerClientReceiver(NotchPackets.LOAN_APPS, (client, buf) -> {
            int n = buf.readVarInt();
            java.util.List<net.fugginbeenus.notchcurrency.client.LoanAppsScreen.Row> rows = new java.util.ArrayList<>();
            for (int i = 0; i < n; i++) {
                rows.add(new net.fugginbeenus.notchcurrency.client.LoanAppsScreen.Row(buf.readUUID(), buf.readUtf(),
                        buf.readVarLong(), buf.readVarInt(), buf.readUtf()));
            }
            client.execute(() -> Minecraft.getInstance().setScreen(new net.fugginbeenus.notchcurrency.client.LoanAppsScreen(rows)));
        });

        NetClient.registerClientReceiver(NotchPackets.LOAN_APP_VIEW, (client, buf) -> {
            var view = new net.fugginbeenus.notchcurrency.client.LoanAppScreen.View(buf.readUUID(), buf.readUtf(),
                    buf.readVarLong(), buf.readVarInt(), buf.readVarInt(), buf.readUtf(), buf.readUtf(), buf.readUtf(),
                    buf.readBoolean(), buf.readVarLong(), buf.readVarInt(), buf.readVarInt(), buf.readUtf(), buf.readBoolean());
            client.execute(() -> Minecraft.getInstance().setScreen(view.canAnswer()
                    ? new net.fugginbeenus.notchcurrency.client.LoanOfferScreen(view)
                    : new net.fugginbeenus.notchcurrency.client.LoanAppScreen(view)));
        });

        NetClient.registerClientReceiver(NotchPackets.LOAN_TERMS, (client, buf) -> {
            var terms = new net.fugginbeenus.notchcurrency.client.LoanTermsScreen.Terms(buf.readUUID(), buf.readVarLong(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarLong(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
            client.execute(() -> Minecraft.getInstance().setScreen(new net.fugginbeenus.notchcurrency.client.LoanTermsScreen(terms)));
        });

        NetClient.registerClientReceiver(NotchPackets.TEXT_TAGS, (client, buf) -> {
            boolean on = buf.readBoolean();
            client.execute(() -> net.fugginbeenus.notchcurrency.text.TextTags.setSynced(on));
        });

        NetClient.registerClientReceiver(NotchPackets.BALANCE_HUD, (client, buf) -> {
            boolean on = buf.readBoolean();
            client.execute(() -> net.fugginbeenus.notchcurrency.client.NotchHud.setServerAllows(on));
        });

        NetClient.registerClientReceiver(NotchPackets.CURRENCY_SYNC, (client, buf) -> {
            String itemName = buf.readUtf(64);
            byte[] coin = buf.readBoolean() ? buf.readByteArray() : null;
            byte[] tails = buf.readBoolean() ? buf.readByteArray() : null;
            client.execute(() -> net.fugginbeenus.notchcurrency.client.CurrencyPackGenerator
                    .applyServerData(Minecraft.getInstance(), itemName, coin, tails));
        });
    }

    public static void registerBountyTrackerReceiver() {
        NetClient.registerClientReceiver(NotchPackets.BOUNTY_TRACKER, (client, buf) -> {
            int count = buf.readVarInt();
            var list = new java.util.ArrayList<net.fugginbeenus.notchcurrency.client.BountyTrackerHud.Entry>();
            for (int i = 0; i < count; i++) {
                String desc = buf.readUtf();
                boolean kill = buf.readBoolean();
                String target = buf.readUtf();
                int prog = buf.readVarInt();
                int req = buf.readVarInt();
                long expiry = buf.readLong();
                String rarity = buf.readUtf();
                boolean quest = buf.readBoolean();
                String questKey = buf.readUtf();
                boolean handIn = buf.readBoolean();
                String giver = buf.readUtf();
                list.add(new net.fugginbeenus.notchcurrency.client.BountyTrackerHud.Entry(
                        desc, kill, target, prog, req, expiry, rarity, quest, questKey, handIn, giver));
            }
            client.execute(() -> net.fugginbeenus.notchcurrency.client.BountyTrackerHud.setEntries(list));
        });
    }

    private static boolean nextStudioOpensQuickLines = false;

    public static void sendNpcStudioOpen(UUID npcId) {
        sendNpcStudioOpen(npcId, false);
    }

    public static void sendNpcStudioOpen(UUID npcId, boolean quickLines) {
        nextStudioOpensQuickLines = quickLines;
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.NPC_STUDIO_OPEN, buf);
    }

    public static void sendNpcBillboard(UUID npcId, String text) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(text);
        NetClient.sendToServer(NotchPackets.NPC_BILLBOARD, buf);
    }

    public static void sendFactionPick(UUID npcId, int action, String factionId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(action);
        buf.writeUtf(factionId);
        NetClient.sendToServer(NotchPackets.NPC_FACTION_PICK, buf);
    }

    public static void sendMailTakeAll() {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(new java.util.UUID(0L, 0L));
        NetClient.sendToServer(NotchPackets.MAIL_TAKE, buf);
    }

    public static void sendLoanApply(long amount, int days, String note, boolean fromBanker) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarLong(amount);
        buf.writeVarInt(days);
        buf.writeUtf(note, 128);
        buf.writeBoolean(fromBanker);
        NetClient.sendToServer(NotchPackets.LOAN_APPLY, buf);
    }

    public static void sendLoanWithdraw() {
        NetClient.sendToServer(NotchPackets.LOAN_WITHDRAW, net.fugginbeenus.notchcurrency.compat.Net.emptyBuf());
    }

    public static void sendLoanDecide(UUID id, boolean approve, String message, long amount, int days, int interest) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(id);
        buf.writeBoolean(approve);
        buf.writeUtf(message, 256);
        buf.writeVarLong(amount);
        buf.writeVarInt(days);
        buf.writeVarInt(interest);
        NetClient.sendToServer(NotchPackets.LOAN_DECIDE, buf);
    }

    public static void sendLoanOfferAnswer(UUID id, boolean accept) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(id);
        buf.writeBoolean(accept);
        NetClient.sendToServer(NotchPackets.LOAN_OFFER_ANSWER, buf);
    }

    public static void sendLoanAppsOpen() {
        NetClient.sendToServer(NotchPackets.LOAN_APPS_OPEN, net.fugginbeenus.notchcurrency.compat.Net.emptyBuf());
    }

    public static void sendLoanAppOpen(UUID id) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(id);
        NetClient.sendToServer(NotchPackets.LOAN_APP_OPEN, buf);
    }

    public static void sendLoanTermsOpen(UUID npcId) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.LOAN_TERMS_OPEN, buf);
    }

    public static void sendLoanTermsSet(UUID npcId, long limit, int days, int interest) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarLong(limit);
        buf.writeVarInt(days);
        buf.writeVarInt(interest);
        NetClient.sendToServer(NotchPackets.LOAN_TERMS_SET, buf);
    }

    public static void sendBankTab(int tab) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarInt(tab);
        NetClient.sendToServer(NotchPackets.BANK_TAB, buf);
    }

    public static void sendFactionBankAction(int action, long amount) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarInt(action);
        buf.writeVarLong(amount);
        NetClient.sendToServer(NotchPackets.FACTION_BANK_ACTION, buf);
    }

    public static void sendNpcFactionBank(UUID npcId, boolean on) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeBoolean(on);
        NetClient.sendToServer(NotchPackets.NPC_FACTION_BANK, buf);
    }

    public static void sendMailTab(int tab, UUID aim) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarInt(tab);
        buf.writeBoolean(aim != null);
        if (aim != null) buf.writeUUID(aim);
        NetClient.sendToServer(NotchPackets.MAIL_TAB, buf);
    }

    public static void sendMailPostOpen() {
        NetClient.sendToServer(NotchPackets.MAIL_POST_OPEN,
                net.fugginbeenus.notchcurrency.compat.Net.buf());
    }

    public static void sendMailTrade(UUID recipient) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(recipient);
        NetClient.sendToServer(NotchPackets.MAIL_TRADE, buf);
    }

    public static void sendMailPost(UUID recipient, String note, long coins) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(recipient);
        buf.writeUtf(note, 128);
        buf.writeVarLong(Math.max(0L, coins));
        NetClient.sendToServer(NotchPackets.MAIL_SEND, buf);
    }

    public static void sendNpcTextureWant(int slot) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarInt(slot);
        NetClient.sendToServer(NotchPackets.NPC_TEXTURE_WANT, buf);
    }

    public static void sendNpcTextureDrop(int slot) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarInt(slot);
        NetClient.sendToServer(NotchPackets.NPC_TEXTURE_DROP, buf);
    }

    public static void sendNpcTexturePush(int phase, String key, byte[] part, int announcedBytes) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeByte(phase);
        buf.writeUtf(key, 64);
        if (phase == net.fugginbeenus.notchcurrency.npctexture.NpcTextureStream.PHASE_CHUNK) {
            buf.writeByteArray(part);
        }
        if (phase == net.fugginbeenus.notchcurrency.npctexture.NpcTextureStream.PHASE_BEGIN) {
            buf.writeVarInt(announcedBytes);
        }
        NetClient.sendToServer(NotchPackets.NPC_TEXTURE_PUSH, buf);
    }

    public static void registerNpcTextureReceivers() {
        NetClient.registerClientReceiver(NotchPackets.NPC_TEXTURE_LIST, (client, buf) -> {
            boolean mayShare = buf.readBoolean();
            int count = buf.readVarInt();
            java.util.Map<Integer, String[]> offered = new java.util.LinkedHashMap<>();
            for (int i = 0; i < count; i++) {
                int slot = buf.readVarInt();
                offered.put(slot, new String[]{buf.readUtf(64), buf.readUtf(32)});
            }
            client.execute(() -> net.fugginbeenus.notchcurrency.client.npctexture.NpcTextureDownloads
                    .onList(offered, mayShare));
        });
        NetClient.registerClientReceiver(NotchPackets.NPC_TEXTURE_SEND, (client, buf) -> {
            int phase = buf.readByte();
            String key = buf.readUtf(64);
            byte[] part = phase == net.fugginbeenus.notchcurrency.npctexture.NpcTextureStream.PHASE_CHUNK
                    ? buf.readByteArray(net.fugginbeenus.notchcurrency.npctexture.NpcTextureStream.CHUNK_BYTES)
                    : new byte[0];
            int announced = phase == net.fugginbeenus.notchcurrency.npctexture.NpcTextureStream.PHASE_BEGIN
                    ? buf.readVarInt() : 0;
            client.execute(() -> net.fugginbeenus.notchcurrency.client.npctexture.NpcTextureDownloads
                    .onPiece(phase, key, part, announced));
        });
    }

    public static void sendNpcSoundWant(String id) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(id, 64);
        NetClient.sendToServer(NotchPackets.NPC_SOUND_WANT, buf);
    }

    public static void sendNpcSoundDrop(String id) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(id, 64);
        NetClient.sendToServer(NotchPackets.NPC_SOUND_DROP, buf);
    }

    public static void sendNpcSoundPush(int phase, String id, byte[] part, int announcedBytes) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeByte(phase);
        buf.writeUtf(id, 64);
        if (phase == net.fugginbeenus.notchcurrency.npcsound.NpcSoundStream.PHASE_CHUNK) {
            buf.writeByteArray(part);
        }
        if (phase == net.fugginbeenus.notchcurrency.npcsound.NpcSoundStream.PHASE_BEGIN) {
            buf.writeVarInt(announcedBytes);
        }
        NetClient.sendToServer(NotchPackets.NPC_SOUND_PUSH, buf);
    }

    public static void registerNpcSoundReceivers() {
        NetClient.registerClientReceiver(NotchPackets.NPC_SOUND_LIST, (client, buf) -> {
            boolean mayShare = buf.readBoolean();
            int count = buf.readVarInt();
            java.util.Map<String, String> offered = new java.util.LinkedHashMap<>();
            for (int i = 0; i < count; i++) {
                String id = buf.readUtf(64);
                offered.put(id, buf.readUtf(32));
            }
            client.execute(() ->
                    net.fugginbeenus.notchcurrency.client.npcsound.NpcSoundDownloads
                            .onList(offered, mayShare));
        });

        NetClient.registerClientReceiver(NotchPackets.NPC_SOUND_SEND, (client, buf) -> {
            int phase = buf.readByte();
            String id = buf.readUtf(64);
            byte[] part = phase == net.fugginbeenus.notchcurrency.npcsound.NpcSoundStream.PHASE_CHUNK
                    ? buf.readByteArray(net.fugginbeenus.notchcurrency.npcsound.NpcSoundStream.CHUNK_BYTES)
                    : new byte[0];
            int announced = phase == net.fugginbeenus.notchcurrency.npcsound.NpcSoundStream.PHASE_BEGIN
                    ? buf.readVarInt() : 0;
            client.execute(() -> net.fugginbeenus.notchcurrency.client.npcsound.NpcSoundDownloads
                    .onPiece(phase, id, part, announced));
        });
    }

    public static void sendNpcModelWant(String id) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUtf(id, 64);
        NetClient.sendToServer(NotchPackets.NPC_MODEL_WANT, buf);
    }

    public static void sendNpcModelPush(int phase, String id, byte[] part, int announcedBytes) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeByte(phase);
        buf.writeUtf(id, 64);
        if (phase == net.fugginbeenus.notchcurrency.npcmodel.NpcModelStream.PHASE_CHUNK) {
            buf.writeByteArray(part);
        }
        if (phase == net.fugginbeenus.notchcurrency.npcmodel.NpcModelStream.PHASE_BEGIN) {
            buf.writeVarInt(announcedBytes);
        }
        NetClient.sendToServer(NotchPackets.NPC_MODEL_PUSH, buf);
    }

    public static void sendBalloonConfig(net.fugginbeenus.notchcurrency.config.NotchConfig cfg) {
        var buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        net.fugginbeenus.notchcurrency.crate.BalloonConfigWire.write(buf, cfg);
        NetClient.sendToServer(NotchPackets.BALLOON_CONFIG, buf);
    }

    public static void registerBalloonConfigReceiver() {
        NetClient.registerClientReceiver(NotchPackets.BALLOON_CONFIG_SYNC, (client, buf) -> {
            var cfg = net.fugginbeenus.notchcurrency.config.NotchConfigIO.get();
            net.fugginbeenus.notchcurrency.crate.BalloonConfigWire.read(buf, cfg);
        });
    }

    public static void registerNpcModelReceivers() {
        NetClient.registerClientReceiver(NotchPackets.NPC_MODEL_LIST, (client, buf) -> {
            boolean mayShare = buf.readBoolean();
            int count = buf.readVarInt();
            java.util.Map<String, String> offered = new java.util.LinkedHashMap<>();
            for (int i = 0; i < count; i++) {
                String id = buf.readUtf(64);
                offered.put(id, buf.readUtf(32));
            }
            client.execute(() ->
                    net.fugginbeenus.notchcurrency.client.npcmodel.NpcModelDownloads
                            .onList(offered, mayShare));
        });

        NetClient.registerClientReceiver(NotchPackets.NPC_MODEL_SEND, (client, buf) -> {
            int phase = buf.readByte();
            String id = buf.readUtf(64);
            byte[] part = phase == net.fugginbeenus.notchcurrency.npcmodel.NpcModelStream.PHASE_CHUNK
                    ? buf.readByteArray(net.fugginbeenus.notchcurrency.npcmodel.NpcModelStream.CHUNK_BYTES)
                    : new byte[0];
            int announced = phase == net.fugginbeenus.notchcurrency.npcmodel.NpcModelStream.PHASE_BEGIN
                    ? buf.readVarInt() : 0;
            client.execute(() -> net.fugginbeenus.notchcurrency.client.npcmodel.NpcModelDownloads
                    .onPiece(phase, id, part, announced));
        });
    }


    public static void registerMailAimReceiver() {
        NetClient.registerClientReceiver(NotchPackets.MAIL_AIM, (client, buf) -> {
            UUID recipient = buf.readUUID();
            client.execute(() -> {
                net.fugginbeenus.notchcurrency.client.MailTabs.aimAt(recipient);
                net.fugginbeenus.notchcurrency.client.MailPostScreen.preselect(recipient);
            });
        });
    }

    public static void registerMailRecipientsReceiver() {
        NetClient.registerClientReceiver(NotchPackets.MAIL_RECIPIENTS, (client, buf) -> {
            int count = buf.readVarInt();
            java.util.List<net.fugginbeenus.notchcurrency.client.MailPostScreen.Recipient> list =
                    new java.util.ArrayList<>();
            for (int i = 0; i < count; i++) {
                UUID id = buf.readUUID();
                String name = buf.readUtf(32);
                boolean online = buf.readBoolean();
                list.add(new net.fugginbeenus.notchcurrency.client.MailPostScreen.Recipient(id, name, online));
            }
            boolean liveTrade = buf.readBoolean();
            client.execute(() -> net.fugginbeenus.notchcurrency.client.MailPostScreen.setRecipients(list, liveTrade));
        });
    }

    public static void registerFactionListReceiver() {
        NetClient.registerClientReceiver(NotchPackets.NPC_FACTION_LIST, (client, buf) -> {
            UUID npcId = buf.readUUID();
            String currentId = buf.readUtf();
            int count = buf.readVarInt();
            java.util.List<net.fugginbeenus.notchcurrency.client.NpcFactionPickerScreen.Entry> entries =
                    new java.util.ArrayList<>();
            for (int i = 0; i < count; i++) {
                String id = buf.readUtf();
                String name = buf.readUtf();
                net.minecraft.ChatFormatting color = net.fugginbeenus.notchcurrency.compat.Colors.byName(buf.readUtf());
                int members = buf.readVarInt();
                entries.add(new net.fugginbeenus.notchcurrency.client.NpcFactionPickerScreen.Entry(
                        id, name, color == null ? net.minecraft.ChatFormatting.WHITE : color, members));
            }
            client.execute(() -> Minecraft.getInstance().setScreen(
                    new net.fugginbeenus.notchcurrency.client.NpcFactionPickerScreen(
                            "Who this NPC stands with.", "Back", currentId, entries,
                            id -> sendFactionPick(npcId, net.fugginbeenus.notchcurrency.npc.faction.RecruiterManager.PICK_SET, id),
                            () -> sendFactionPick(npcId, net.fugginbeenus.notchcurrency.npc.faction.RecruiterManager.PICK_CLEAR, ""),
                            () -> sendNpcEditorReopen(npcId, 2))));
        });
        NetClient.registerClientReceiver(NotchPackets.FACTION_BOARD_PICKER, (client, buf) -> {
            net.minecraft.core.BlockPos pos = buf.readBlockPos();
            String currentId = buf.readUtf();
            boolean canClear = buf.readBoolean();
            int count = buf.readVarInt();
            java.util.List<net.fugginbeenus.notchcurrency.client.NpcFactionPickerScreen.Entry> entries =
                    new java.util.ArrayList<>();
            for (int i = 0; i < count; i++) {
                String id = buf.readUtf();
                String name = buf.readUtf();
                net.minecraft.ChatFormatting color = net.fugginbeenus.notchcurrency.compat.Colors.byName(buf.readUtf());
                int members = buf.readVarInt();
                entries.add(new net.fugginbeenus.notchcurrency.client.NpcFactionPickerScreen.Entry(
                        id, name, color == null ? net.minecraft.ChatFormatting.WHITE : color, members));
            }
            client.execute(() -> openPlain(
                    new net.fugginbeenus.notchcurrency.client.NpcFactionPickerScreen(
                            "Who this board belongs to.", "Close", currentId, entries,
                            id -> {
                                sendFactionBoardLink(pos, id);
                                Minecraft.getInstance().setScreen(null);
                            },
                            canClear ? () -> {
                                sendFactionBoardLink(pos, "");
                                Minecraft.getInstance().setScreen(null);
                            } : null,
                            () -> Minecraft.getInstance().setScreen(null))));
        });
    }

    public static void sendFactionBoardLink(net.minecraft.core.BlockPos pos, String factionId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeBlockPos(pos);
        buf.writeUtf(factionId);
        NetClient.sendToServer(NotchPackets.FACTION_BOARD_LINK, buf);
    }

    public static void sendRecruiterAction(UUID npcId, int action, String name, String color,
                                          int fee, boolean open) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(action);
        buf.writeUtf(name);
        buf.writeUtf(color);
        buf.writeVarInt(fee);
        buf.writeBoolean(open);
        NetClient.sendToServer(NotchPackets.NPC_RECRUITER_ACTION, buf);
    }

    public static void registerRecruiterReceiver() {
        NetClient.registerClientReceiver(NotchPackets.NPC_RECRUITER_OPEN, (client, buf) -> {
            UUID npcId = buf.readUUID();
            String factionId = buf.readUtf();
            String factionName = buf.readUtf();
            String colorName = buf.readUtf();
            int members = buf.readVarInt();
            boolean alreadyIn = buf.readBoolean();
            boolean canFound = buf.readBoolean();
            buf.readBoolean();
            String motto = buf.readUtf();
            int fee = buf.readVarInt();
            boolean open = buf.readBoolean();
            boolean canManage = buf.readBoolean();
            boolean locked = buf.readBoolean();
            boolean bank = buf.readBoolean();
            long balance = buf.readVarLong();
            boolean canDeposit = buf.readBoolean();
            boolean canWithdraw = buf.readBoolean();
            int page = buf.readVarInt();
            boolean isHouse = buf.readBoolean();
            boolean canMakeHouses = buf.readBoolean();
            boolean runsHouses = buf.readBoolean();
            int houseCount = buf.readVarInt();
            java.util.List<net.fugginbeenus.notchcurrency.client.NpcRecruiterScreen.House> houses = new java.util.ArrayList<>();
            for (int i = 0; i < houseCount; i++) {
                String id = buf.readUtf();
                String name = buf.readUtf();
                int houseMembers = buf.readVarInt();
                int houseFee = buf.readVarInt();
                boolean houseOpen = buf.readBoolean();
                long cost = buf.readVarLong();
                int status = buf.readVarInt();
                boolean canEdit = buf.readBoolean();
                String leader = buf.readUtf();
                int n = buf.readVarInt();
                java.util.List<String> names = new java.util.ArrayList<>();
                for (int k = 0; k < n; k++) names.add(buf.readUtf());
                houses.add(new net.fugginbeenus.notchcurrency.client.NpcRecruiterScreen.House(id, name, houseMembers,
                        houseFee, houseOpen, cost, status, canEdit, leader, names));
            }
            client.execute(() -> {
                net.minecraft.ChatFormatting color = net.fugginbeenus.notchcurrency.compat.Colors.byName(colorName);
                Minecraft.getInstance().setScreen(
                        new net.fugginbeenus.notchcurrency.client.NpcRecruiterScreen(npcId, factionId,
                                factionName, color == null ? net.minecraft.ChatFormatting.WHITE : color,
                                members, alreadyIn, canFound, motto, fee, open, canManage, locked,
                                bank, balance, canDeposit, canWithdraw, page,
                                isHouse, canMakeHouses, runsHouses, houses));
            });
        });
    }

    public static void sendNpcActionsOpen(UUID npcId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.NPC_ACTIONS_OPEN, buf);
    }

    public static void sendNpcActionsSave(UUID npcId, net.minecraft.nbt.CompoundTag actionsNbt) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeNbt(actionsNbt);
        NetClient.sendToServer(NotchPackets.NPC_ACTIONS_SAVE, buf);
    }

    public static void sendNpcStudioSave(UUID npcId, net.minecraft.nbt.CompoundTag treeNbt) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeNbt(treeNbt);
        NetClient.sendToServer(NotchPackets.NPC_STUDIO_SAVE, buf);
    }

    public static void sendNpcSetBehavior(UUID npcId, int modeOrdinal, int radius, String followName, int movesBits) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(modeOrdinal);
        buf.writeVarInt(radius);
        buf.writeUtf(followName);
        buf.writeVarInt(movesBits);
        NetClient.sendToServer(NotchPackets.NPC_SET_BEHAVIOR, buf);
    }

    public static void sendNpcSetAppearance(UUID npcId, String model, String skinType, String skinValue,
                                            boolean slim, float scaleX, float scaleY, float scaleZ,
                                            float nameOffset, float bodyOffset) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(model);
        buf.writeUtf(skinType);
        buf.writeUtf(skinValue);
        buf.writeBoolean(slim);
        buf.writeFloat(scaleX);
        buf.writeFloat(scaleY);
        buf.writeFloat(scaleZ);
        buf.writeFloat(nameOffset);
        buf.writeFloat(bodyOffset);
        NetClient.sendToServer(NotchPackets.NPC_SET_APPEARANCE, buf);
    }

    public static void sendNpcSetRole(UUID npcId, int roleOrdinal) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeVarInt(roleOrdinal);
        NetClient.sendToServer(NotchPackets.NPC_SET_ROLE, buf);
    }

    public static void sendNpcSetName(UUID npcId, String name) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(name);
        NetClient.sendToServer(NotchPackets.NPC_SET_NAME, buf);
    }

    public static void sendBountyPost(int type, String mob, int amount, long coins, boolean fromBank) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeVarInt(type);
        buf.writeUtf(mob);
        buf.writeVarInt(amount);
        buf.writeVarLong(coins);
        buf.writeBoolean(fromBank);
        NetClient.sendToServer(NotchPackets.BOUNTY_POST, buf);
    }

    public static void sendNpcSetPermission(UUID npcId, String node) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(node);
        NetClient.sendToServer(NotchPackets.NPC_SET_PERMISSION, buf);
    }

    public static void sendNpcSetFarewell(UUID npcId, String text) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        buf.writeUtf(text);
        NetClient.sendToServer(NotchPackets.NPC_SET_FAREWELL, buf);
    }

    public static void sendNpcPickup(UUID npcId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.NPC_PICKUP, buf);
    }

    public static void sendNpcDelete(UUID npcId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.NPC_DELETE, buf);
    }

    public static void sendNpcTransfer(UUID npcId) {
        FriendlyByteBuf buf = net.fugginbeenus.notchcurrency.compat.Net.buf();
        buf.writeUUID(npcId);
        NetClient.sendToServer(NotchPackets.NPC_TRANSFER, buf);
    }

}