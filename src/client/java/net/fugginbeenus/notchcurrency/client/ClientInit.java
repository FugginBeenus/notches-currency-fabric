package net.fugginbeenus.notchcurrency.client;

import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fugginbeenus.notchcurrency.compat.NetClient;
//? if <1.21.11 {
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
//?}
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

import net.fugginbeenus.notchcurrency.auction.AuctionHouseScreenHandler;
import net.fugginbeenus.notchcurrency.client.AuctionTooltips;
import net.fugginbeenus.notchcurrency.crate.BarrelCleanupManager;
import net.fugginbeenus.notchcurrency.net.NotchPackets;
import net.fugginbeenus.notchcurrency.net.NotchPacketsClient;
import net.fugginbeenus.notchcurrency.registry.ModEntities;
import net.fugginbeenus.notchcurrency.registry.ModScreenHandlers;
import net.fugginbeenus.notchcurrency.trade.TradeScreen;
import net.fugginbeenus.notchcurrency.ui.ATMScreen;
import net.minecraft.client.gui.screens.MenuScreens;

public final class ClientInit implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        net.fugginbeenus.notchcurrency.compat.Net.declareChannels();
        net.fugginbeenus.notchcurrency.compat.Render.trackScreens();
        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (net.fugginbeenus.notchcurrency.compat.GuiScale.isOurs(screen)) {
                net.fugginbeenus.notchcurrency.compat.GuiScale.fit(client, screen);
                net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.remove(screen).register(
                        closed -> net.fugginbeenus.notchcurrency.compat.GuiScale.release(client, null));
            } else {
                net.fugginbeenus.notchcurrency.compat.GuiScale.release(client, screen);
            }
        });
        net.fugginbeenus.notchcurrency.compat.RegistryAccess.setClientThreadCheck(
                () -> net.minecraft.client.Minecraft.getInstance().isSameThread());
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("waystones")) {
            WaystoneFeeOverlay.register();
        }
        CurrencyPackGenerator.generate();
        net.fugginbeenus.notchcurrency.client.npc.NpcModelLayers.register();
        EntityRendererRegistry.register(ModEntities.BALLOON, BalloonRenderer::new);
        EntityRendererRegistry.register(ModEntities.NOTCH_NPC,
                net.fugginbeenus.notchcurrency.client.npc.NotchNpcRenderer::new);

        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.fugginbeenus.notchcurrency.registry.ModBlockEntities.LEDGER_BOARD,
                net.fugginbeenus.notchcurrency.client.render.LedgerBoardBlockEntityRenderer::new);

        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.fugginbeenus.notchcurrency.registry.ModBlockEntities.COIN_FLIP,
                net.fugginbeenus.notchcurrency.client.render.CoinFlipBlockEntityRenderer::new);

        net.fabricmc.fabric.api.resource.ResourceManagerHelper
                .get(net.minecraft.server.packs.PackType.CLIENT_RESOURCES)
                .registerReloadListener(net.fugginbeenus.notchcurrency.client.ui.Signs.LOADER);
        net.fabricmc.fabric.api.resource.ResourceManagerHelper
                .get(net.minecraft.server.packs.PackType.CLIENT_RESOURCES)
                .registerReloadListener(net.fugginbeenus.notchcurrency.client.bounty.BookPaper.LOADER);

        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.fugginbeenus.notchcurrency.registry.ModBlockEntities.ATM,
                net.fugginbeenus.notchcurrency.client.render.ATMBlockEntityRenderer::new);

        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.fugginbeenus.notchcurrency.registry.ModBlockEntities.COMMON_CRATE,
                ctx -> new net.fugginbeenus.notchcurrency.client.crate.CrateBlockRenderer(ctx, "common"));
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.fugginbeenus.notchcurrency.registry.ModBlockEntities.RARE_CRATE,
                ctx -> new net.fugginbeenus.notchcurrency.client.crate.CrateBlockRenderer(ctx, "rare"));
        net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry.register(
                net.fugginbeenus.notchcurrency.registry.ModBlockEntities.EPIC_CRATE,
                ctx -> new net.fugginbeenus.notchcurrency.client.crate.CrateBlockRenderer(ctx, "epic"));

        //? if >=26.1 {
        /*
        *///?} elif >=1.21.11 {
        /*net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap.putBlocks(
                net.minecraft.client.renderer.chunk.ChunkSectionLayer.CUTOUT,
                net.fugginbeenus.notchcurrency.registry.ModBlocks.LEDGER_BOARD,
                net.fugginbeenus.notchcurrency.registry.ModBlocks.COIN_FLIP,
                net.fugginbeenus.notchcurrency.registry.ModBlocks.FACTION_BOARD);
        *///?} else {
        net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap.INSTANCE.putBlocks(
                net.minecraft.client.renderer.RenderType.cutout(),
                net.fugginbeenus.notchcurrency.registry.ModBlocks.LEDGER_BOARD,
                net.fugginbeenus.notchcurrency.registry.ModBlocks.COIN_FLIP,
                net.fugginbeenus.notchcurrency.registry.ModBlocks.FACTION_BOARD);
        //?}

        BarrelCleanupManager.init();

        AuctionTooltips.init();

        MenuScreens.register(ModScreenHandlers.ATM, ATMScreen::new);
        MenuScreens.register(ModScreenHandlers.TRADE, TradeScreen::new);
        MenuScreens.register(ModScreenHandlers.RAFFLE, RaffleScreen::new);
        MenuScreens.register(ModScreenHandlers.RAFFLE_ADMIN, RaffleAdminScreen::new);
        MenuScreens.register(ModScreenHandlers.AUCTION_LISTING, AuctionListingScreen::new);
        MenuScreens.register(ModScreenHandlers.BOUNTY_BOARD, BountyBoardScreen::new);
        MenuScreens.<net.fugginbeenus.notchcurrency.economy.bounty.BountyBoardScreenHandler, BountyBoardScreen>register(ModScreenHandlers.FACTION_BOARD,
                (handler, inv, title) -> new FactionBoardScreen(
                        (net.fugginbeenus.notchcurrency.economy.bounty.FactionBoardScreenHandler) handler, inv, title));
        MenuScreens.register(ModScreenHandlers.BOUNTY_POST, BountyPostScreen::new);
        MenuScreens.register(ModScreenHandlers.BOUNTY_ADMIN, BountyAdminScreen::new);
        MenuScreens.register(ModScreenHandlers.LOAN, LoanScreen::new);
        MenuScreens.register(ModScreenHandlers.SLOT_MACHINE, SlotMachineScreen::new);
        MenuScreens.register(ModScreenHandlers.ENCHANTER, EnchanterScreen::new);
        MenuScreens.register(ModScreenHandlers.COSMETIC_SHOP, CosmeticShopScreen::new);
        MenuScreens.register(ModScreenHandlers.TRADE_OFFER_CREATE, TradeOfferCreateScreen::new);
        MenuScreens.register(ModScreenHandlers.TRADE_OFFERS, TradeOffersScreen::new);
        MenuScreens.register(ModScreenHandlers.RECEIPTS, ReceiptsScreen::new);
        MenuScreens.register(ModScreenHandlers.SHOP_BROWSE, ShopBrowseScreen::new);
        MenuScreens.register(ModScreenHandlers.SHOP_MANAGE, ShopManageScreen::new);
        MenuScreens.register(ModScreenHandlers.SHOP_LISTING_EDIT, ShopListingEditScreen::new);
        MenuScreens.register(ModScreenHandlers.COIN_FLIP, CoinFlipScreen::new);
        MenuScreens.register(ModScreenHandlers.NPC_EQUIP, NpcEquipScreen::new);
        MenuScreens.register(ModScreenHandlers.MAIL_POST, MailPostScreen::new);
        MenuScreens.register(ModScreenHandlers.MAIL_INBOX, MailInboxScreen::new);

        //? if >=1.21.11 {
        /*net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.attachElementBefore(
                net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CHAT,
                NotchHud.ID, new NotchHud());
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry.addRight(
                NotchHud.ID, player -> NotchHud.inAutoRow() ? NotchHud.ROW_H : 0);
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.attachElementBefore(
                net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CHAT,
                net.fugginbeenus.notchcurrency.core.NotchCurrency.id("route"), new RouteHud());
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.attachElementBefore(
                net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements.CHAT,
                net.fugginbeenus.notchcurrency.core.NotchCurrency.id("bounty_tracker"), new BountyTrackerHud());
        *///?} else {
        HudRenderCallback.EVENT.register(new RouteHud());
        HudRenderCallback.EVENT.register(new BountyTrackerHud());
        //?}
        NotchPacketsClient.registerBountyTrackerReceiver();
        NotchPacketsClient.registerCurrencySyncReceiver();

        var trackerKey = //? if >=26.1 {
                /*net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(
                *///?} else {
                net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
                //?}
                //? if >=1.21.11 {
                /*new net.minecraft.client.KeyMapping("key.notchcurrency.bounty_tracker",
                        com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, com.mojang.blaze3d.platform.InputConstants.KEY_B,
                        net.minecraft.client.KeyMapping.Category.MISC));
                *///?} else {
                new net.minecraft.client.KeyMapping("key.notchcurrency.bounty_tracker",
                        com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, com.mojang.blaze3d.platform.InputConstants.KEY_B,
                        "key.categories.notchcurrency"));
                //?}
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
                net.fugginbeenus.notchcurrency.client.particle.NpcFxRenderer::tick);
        var balanceKey = //? if >=26.1 {
                /*net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(
                *///?} else {
                net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
                //?}
                //? if >=1.21.11 {
                /*new net.minecraft.client.KeyMapping("key.notchcurrency.balance_hud",
                        com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
                        com.mojang.blaze3d.platform.InputConstants.UNKNOWN.getValue(),
                        net.minecraft.client.KeyMapping.Category.MISC));
                *///?} else {
                new net.minecraft.client.KeyMapping("key.notchcurrency.balance_hud",
                        com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
                        com.mojang.blaze3d.platform.InputConstants.UNKNOWN.getValue(),
                        "key.categories.notchcurrency"));
                //?}
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (trackerKey.consumeClick()) {
                BountyTrackerHud.toggle();
            }
            while (balanceKey.consumeClick()) {
                NotchHud.toggle(client);
            }
            NotchHud.tick(client);
        });

        NotchPacketsClient.registerBalanceReceiver(NotchHud::setBalance);
        NotchPacketsClient.registerNpcEditorReceiver();
        NotchPacketsClient.registerNpcDialogueReceiver();
        NotchPacketsClient.registerNpcStudioReceiver();
        NotchPacketsClient.registerNpcActionsReceiver();
        NotchPacketsClient.registerRecruiterReceiver();
        NotchPacketsClient.registerFactionListReceiver();
        NotchPacketsClient.registerMailRecipientsReceiver();
        NotchPacketsClient.registerNpcModelReceivers();
        NotchPacketsClient.registerNpcSoundReceivers();
        NotchPacketsClient.registerNpcTextureReceivers();
        NotchPacketsClient.registerBalloonConfigReceiver();
        net.fugginbeenus.notchcurrency.client.npcmodel.NpcModelHint.register();
        NotchPacketsClient.registerMailAimReceiver();
        NotchPacketsClient.registerNpcPresetReceiver();
        NotchPacketsClient.registerNpcScheduleReceiver();
        NotchPacketsClient.registerQuestReceiver();
        NotchPacketsClient.registerAnimReceiver();
        NotchPacketsClient.registerParticleReceiver();
        net.fugginbeenus.notchcurrency.client.particle.ModParticleFactories.register();

        NetClient.registerClientReceiver(NotchPackets.TRADE_CANCEL, (client, buf) -> {
            String reason = buf.readUtf(64);
            client.execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    net.fugginbeenus.notchcurrency.compat.Msg.chat(mc.player, Component.literal("Trade cancelled: " + reason).withStyle(ChatFormatting.RED));
                }
                if (net.fugginbeenus.notchcurrency.compat.Render.currentScreen() instanceof TradeScreen) mc.setScreen(null);
            });
        });
        NetClient.registerClientReceiver(NotchPackets.TRADE_COMPLETE, (client, buf) -> {
            client.execute(() -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) {
                    net.fugginbeenus.notchcurrency.compat.Msg.chat(mc.player, Component.literal("Trade complete!").withStyle(ChatFormatting.GREEN));
                }
                if (net.fugginbeenus.notchcurrency.compat.Render.currentScreen() instanceof TradeScreen) mc.setScreen(null);
            });
        });

        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.JOIN.register(
                (handler, sender, client) -> client.execute(() ->
                        net.fugginbeenus.notchcurrency.client.npcmodel.NpcModelPacks.reload(client, false)));

        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> {
                    net.fugginbeenus.notchcurrency.client.npcmodel.NpcModelDownloads.reset();
                    net.fugginbeenus.notchcurrency.client.npcmodel.NpcModelHint.reset();
                    net.fugginbeenus.notchcurrency.text.TextTags.setSynced(null);
                    NotchHud.setServerAllows(null);
                });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {

            if (client.level != null) {
                net.fugginbeenus.notchcurrency.compat.RegistryAccess.setClient(client.level.registryAccess());
            }
            NotchPacketsClient.requestBalance();
            CurrencyPackGenerator.enableLocalPack(client);
        });

        MenuScreens.register(
                ModScreenHandlers.AUCTION_HOUSE,
                AuctionHouseScreen::new
        );

        AuctionTooltips.init();
    }
}