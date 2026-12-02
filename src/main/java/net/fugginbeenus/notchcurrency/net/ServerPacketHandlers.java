package net.fugginbeenus.notchcurrency.net;

import net.fugginbeenus.notchcurrency.compat.Give;
import net.fugginbeenus.notchcurrency.compat.Net;
import net.fugginbeenus.notchcurrency.compat.StackData;
import net.fugginbeenus.notchcurrency.core.BalanceStore;
import net.fugginbeenus.notchcurrency.core.CoinEconomy;
import net.fugginbeenus.notchcurrency.core.NotchCurrency;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.fugginbeenus.notchcurrency.auction.AuctionState;
import java.util.UUID;

import static net.fugginbeenus.notchcurrency.core.NotchCurrency.coinIcon;
import static net.fugginbeenus.notchcurrency.core.NotchCurrency.coins;

public final class ServerPacketHandlers {

    private ServerPacketHandlers() {}

    public static void register() {
        Net.registerServerReceiver(
                NotchPackets.BALANCE_REQUEST,
                (server, player, buf) ->
                        server.execute(() ->
                                NotchPackets.sendBalance(player, BalanceStore.get(player)))
        );

        Net.registerServerReceiver(
                NotchPackets.BID_REQUEST,
                (server, player, buf) -> {
                    UUID listingId = buf.readUUID();
                    long bidAmount = buf.readVarLong();

                    server.execute(() -> {
                        ServerPlayer sp = player;
                        ServerLevel world = sp.serverLevel();
                        AuctionState state = AuctionState.get(world);
                        state.placeBid(world, sp, listingId, bidAmount);
                    });
                }
        );

        Net.registerServerReceiver(
                NotchPackets.AUCTION_CANCEL,
                (server, player, buf) -> {
                    UUID listingId = buf.readUUID();

                    server.execute(() -> {
                        ServerPlayer sp = player;
                        ServerLevel world = sp.serverLevel();
                        AuctionState state = AuctionState.get(world);
                        net.fugginbeenus.notchcurrency.auction.AuctionListing l = state.getListing(listingId);

                        if (l == null) {
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("That listing is no longer available.").withStyle(ChatFormatting.RED));
                            return;
                        }
                        if (!sp.getUUID().equals(l.sellerUuid)) {
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Only the seller can cancel this listing.").withStyle(ChatFormatting.RED));
                            return;
                        }
                        long refunded = state.refundHighestBid(world, l);
                        state.removeListing(listingId);
                        if (refunded > 0) {
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("The high bidder was refunded " + refunded + " " + net.fugginbeenus.notchcurrency.core.CurrencyText.word() + ".")
                                    .withStyle(ChatFormatting.GRAY));
                        }

                        ItemStack toReturn = l.stack.copy();
                        if (StackData.hasData(toReturn)) {
                            net.minecraft.nbt.CompoundTag tag = StackData.editData(toReturn);
                            tag.remove("nc_price");
                            tag.remove("nc_seller");
                            tag.remove("nc_created");
                            tag.remove("nc_expires");
                            tag.remove("nc_highest_bid");
                            tag.remove("nc_highest_bidder");
                            tag.remove("nc_listing_id");
                            if (tag.isEmpty()) StackData.clearData(toReturn);
                            else StackData.commitData(toReturn, tag);
                        }
                        if (!sp.getInventory().add(toReturn) && !toReturn.isEmpty()) {
                            Give.drop(sp, toReturn);
                        }

                        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Cancelled listing for ").withStyle(ChatFormatting.GREEN)
                                .append(l.stack.getHoverName().copy().withStyle(ChatFormatting.YELLOW))
                                .append(Component.literal(" - item returned.").withStyle(ChatFormatting.GREEN)));

                        if (sp.containerMenu instanceof net.fugginbeenus.notchcurrency.auction.AuctionHouseScreenHandler ah) {
                            ah.reload();
                            ah.broadcastChanges();
                        }
                    });
                }
        );

        Net.registerServerReceiver(
                NotchPackets.AUCTION_LIST,
                (server, player, buf) -> {
                    long price = buf.readVarLong();
                    int days = buf.readVarInt();
                    server.execute(() -> {
                        if (player.containerMenu
                                instanceof net.fugginbeenus.notchcurrency.auction.AuctionListingScreenHandler listing) {
                            listing.listFromInput(player, price, days);
                        }
                    });
                }
        );

        Net.registerServerReceiver(
                NotchPackets.RAFFLE_ADMIN_SAVE,
                (server, player, buf) -> {
                    long price = buf.readVarLong();
                    int cut = buf.readVarInt();
                    int intervalDays = buf.readVarInt();
                    boolean enabled = buf.readBoolean();
                    long coinsPool = buf.readVarLong();
                    server.execute(() -> {
                        if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.RAFFLE)) return;
                        boolean wasEnabled = net.fugginbeenus.notchcurrency.economy.raffle.RaffleManager.isEnabled();
                        net.fugginbeenus.notchcurrency.config.NotchConfig cfg =
                                net.fugginbeenus.notchcurrency.config.NotchConfigIO.get();
                        cfg.raffle.ticketPrice = Math.max(1L, price);
                        cfg.raffle.houseCutPercent = Math.max(0, Math.min(100, cut));
                        cfg.raffle.drawIntervalMinutes = Math.max(0, intervalDays) * 1440;
                        cfg.raffle.enabled = enabled;
                        net.fugginbeenus.notchcurrency.config.NotchConfigIO.save(cfg);
                        net.fugginbeenus.notchcurrency.economy.raffle.RaffleManager.applyConfig(cfg);

                        net.fugginbeenus.notchcurrency.economy.raffle.RaffleState state =
                                net.fugginbeenus.notchcurrency.economy.raffle.RaffleState.get(server);

                        if (wasEnabled && !enabled) {
                            net.fugginbeenus.notchcurrency.economy.raffle.RaffleManager.resetAndReturn(player);
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("Raffle cancelled - entries & pot cleared, prize returned, tickets voided.")
                                    .withStyle(ChatFormatting.YELLOW));
                            return;
                        }

                        if (!wasEnabled && enabled && (state.getPot() > 0 || state.getTotalTickets() > 0)) {
                            state.clearEntries();
                        }

                        state.setCoinsPool(coinsPool);
                        if (player.containerMenu
                                instanceof net.fugginbeenus.notchcurrency.economy.raffle.RaffleAdminScreenHandler h) {
                            h.applyPrizeFromInput(player);
                        }
                        net.fugginbeenus.notchcurrency.economy.raffle.RaffleManager.refreshAllOnline(server);
                        net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("Raffle settings saved & applied.").withStyle(ChatFormatting.GREEN));
                    });
                }
        );

        Net.registerServerReceiver(
                NotchPackets.BOUNTY_ACTION,
                (server, player, buf) -> {
                    UUID bountyId = buf.readUUID();
                    int action = buf.readVarInt();
                    server.execute(() -> {
                        switch (action) {
                            case 0 -> net.fugginbeenus.notchcurrency.economy.bounty.BountyManager.take(player, bountyId);
                            case 1 -> net.fugginbeenus.notchcurrency.economy.bounty.BountyManager.claim(player, bountyId);
                            case 2 -> net.fugginbeenus.notchcurrency.economy.bounty.BountyManager.turnIn(player, bountyId);
                            case 3 -> net.fugginbeenus.notchcurrency.economy.bounty.BountyManager.cancelPost(player, bountyId);
                            default -> { }
                        }
                    });
                }
        );

        Net.registerServerReceiver(NotchPackets.BOUNTY_POST, (server, player, buf) -> {
            int type = buf.readVarInt();
            String mob = buf.readUtf(128);
            int amount = buf.readVarInt();
            long coins = buf.readVarLong();
            boolean fromBank = buf.readBoolean();
            server.execute(() -> {
                if (player.containerMenu instanceof net.fugginbeenus.notchcurrency.economy.bounty.BountyPostScreenHandler h) {
                    net.fugginbeenus.notchcurrency.economy.bounty.BountyManager.post(player, h, type, mob, amount, coins, fromBank);
                }
            });
        });

        Net.registerServerReceiver(
                NotchPackets.BOUNTY_ADMIN_SAVE,
                (server, player, buf) -> {
                    boolean enabled = buf.readBoolean();
                    int activeCount = buf.readVarInt();
                    int takeLimit = buf.readVarInt();
                    int durationMinutes = buf.readVarInt();
                    server.execute(() -> {
                        if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.BOUNTY)) return;
                        net.fugginbeenus.notchcurrency.config.NotchConfig cfg =
                                net.fugginbeenus.notchcurrency.config.NotchConfigIO.get();
                        cfg.bounty.enabled = enabled;
                        cfg.bounty.activeCount = Math.max(0, Math.min(20, activeCount));
                        cfg.bounty.takeLimit = Math.max(1, Math.min(5, takeLimit));
                        cfg.bounty.durationMinutes = Math.max(1, durationMinutes);
                        net.fugginbeenus.notchcurrency.config.NotchConfigIO.save(cfg);
                        net.fugginbeenus.notchcurrency.economy.bounty.BountyManager.applyConfig(cfg);
                        if (player.containerMenu
                                instanceof net.fugginbeenus.notchcurrency.economy.bounty.BountyAdminScreenHandler h) {
                            h.persistDecrees(player);
                        }
                        net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("Bounty settings saved & applied.").withStyle(ChatFormatting.GREEN));
                    });
                }
        );

        Net.registerServerReceiver(
                NotchPackets.LOAN_ACTION,
                (server, player, buf) -> {
                    int action = buf.readVarInt();
                    long amount = buf.readVarLong();
                    server.execute(() -> {
                        String lenderId = player.containerMenu instanceof net.fugginbeenus.notchcurrency.economy.loan.LoanScreenHandler h
                                ? h.lenderId() : "";
                        var lender = net.fugginbeenus.notchcurrency.economy.loan.LoanManager.lender(server, lenderId);
                        if (action == 0 && !lenderId.isEmpty() && lender == null) {
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal("That bank is gone.")
                                    .withStyle(ChatFormatting.RED));
                            return;
                        }
                        if (action == 0) net.fugginbeenus.notchcurrency.economy.loan.LoanManager.borrow(player, amount, lender,
                                player.containerMenu instanceof net.fugginbeenus.notchcurrency.economy.loan.LoanScreenHandler t
                                        ? t.terms() : net.fugginbeenus.notchcurrency.economy.loan.LoanTerms.server());
                        else net.fugginbeenus.notchcurrency.economy.loan.LoanManager.repay(player, amount);
                    });
                }
        );

        Net.registerServerReceiver(
                NotchPackets.SLOTS_SPIN,
                (server, player, buf) -> {
                    long bet = buf.readVarLong();
                    server.execute(() -> {
                        if (player.containerMenu
                                instanceof net.fugginbeenus.notchcurrency.economy.gambling.SlotMachineScreenHandler h) {
                            h.spin(bet);
                        }
                    });
                }
        );

        Net.registerServerReceiver(
                NotchPackets.COINFLIP_FLIP,
                (server, player, buf) -> {
                    boolean guessHeads = buf.readBoolean();
                    long bet = buf.readVarLong();
                    server.execute(() ->
                            net.fugginbeenus.notchcurrency.economy.gambling.CoinFlipManager.flipFromScreen(player, guessHeads, bet));
                }
        );

        Net.registerServerReceiver(NotchPackets.NPC_SET_ROLE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int ord = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (!(e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc)) return;
                net.fugginbeenus.notchcurrency.economy.npc.NpcRole[] all =
                        net.fugginbeenus.notchcurrency.economy.npc.NpcRole.values();
                net.fugginbeenus.notchcurrency.economy.npc.NpcRole role =
                        (ord >= 0 && ord < all.length) ? all[ord] : net.fugginbeenus.notchcurrency.economy.npc.NpcRole.NONE;
                net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setRole(player, npc, role);
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_NAME, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String name = buf.readUtf(256);
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setName(player, npc, name);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_FAREWELL, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String text = buf.readUtf(160);
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setFarewell(player, npc, text);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_PERMISSION, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String text = buf.readUtf(160);
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setPermission(player, npc, text);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_PICKUP, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.pickUp(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_DELETE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.delete(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_TRANSFER, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NpcTransfer.choose(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_DIALOGUE_CHOICE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String nodeId = buf.readUtf(64);
            int choice = buf.readVarInt();
            server.execute(() ->
                    net.fugginbeenus.notchcurrency.npc.dialogue.NpcDialogueManager.choose(player, id, nodeId, choice));
        });

        Net.registerServerReceiver(NotchPackets.NPC_DIALOGUE_TEMPLATE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.createDialogueTemplate(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_DIALOGUE_CLEAR, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.clearDialogue(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_NAME_PLATE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String plate = buf.readUtf(32);
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setNamePlate(player, npc, plate);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_DIALOGUE_MODE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int mode = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setDialogueMode(player, npc, mode);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_STUDIO_OPEN, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    sendQuestNames(player, server);
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.openStudio(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_STUDIO_SAVE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            net.minecraft.nbt.CompoundTag tree = buf.readNbt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.saveDialogue(player, npc, tree);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_BILLBOARD, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String text = buf.readUtf(400);
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setBillboard(player, npc, text);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.MAIL_TAB, (server, player, buf) -> {
            int tab = buf.readVarInt();
            UUID aim = buf.readBoolean() ? buf.readUUID() : null;
            server.execute(() -> {
                if (player.containerMenu instanceof net.fugginbeenus.notchcurrency.mail.MailInboxMenu
                        || player.containerMenu instanceof net.fugginbeenus.notchcurrency.mail.MailPostScreenHandler) {
                    player.doCloseContainer();
                }
                if (tab == 0) {
                    net.fugginbeenus.notchcurrency.mail.MailManager.openInbox(player);
                } else {
                    net.fugginbeenus.notchcurrency.mail.MailManager.openPost(player, aim);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.LOAN_APPLY, (server, player, buf) -> {
            long amount = buf.readVarLong();
            int days = buf.readVarInt();
            String note = buf.readUtf(128);
            boolean fromBanker = buf.readBoolean();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.economy.loan.LoanApplications.apply(player, amount, days, note,
                        fromBanker)) return;
                if (fromBanker && net.fugginbeenus.notchcurrency.economy.npc.BankerTabs.banker(player) != null) {
                    net.fugginbeenus.notchcurrency.economy.npc.BankerTabs.switchTo(player,
                            net.fugginbeenus.notchcurrency.economy.npc.BankerTabs.LOANS);
                } else {
                    net.fugginbeenus.notchcurrency.economy.loan.LoanManager.openScreen(player);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.LOAN_WITHDRAW, (server, player, buf) ->
                server.execute(() -> net.fugginbeenus.notchcurrency.economy.loan.LoanApplications.withdraw(player)));

        Net.registerServerReceiver(NotchPackets.LOAN_DECIDE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            boolean approve = buf.readBoolean();
            String message = buf.readUtf(256);
            long amount = buf.readVarLong();
            int days = buf.readVarInt();
            int interest = buf.readVarInt();
            server.execute(() -> {
                net.fugginbeenus.notchcurrency.economy.loan.LoanApplications.decide(player, id, approve, message,
                        amount, days, interest);
                if (net.fugginbeenus.notchcurrency.economy.loan.LoanApplications.waitingCount(player) > 0) {
                    net.fugginbeenus.notchcurrency.economy.loan.LoanApplications.openList(player);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.LOAN_OFFER_ANSWER, (server, player, buf) -> {
            UUID id = buf.readUUID();
            boolean accept = buf.readBoolean();
            server.execute(() -> net.fugginbeenus.notchcurrency.economy.loan.LoanApplications.answerOffer(player, id, accept));
        });

        Net.registerServerReceiver(NotchPackets.LOAN_APPS_OPEN, (server, player, buf) ->
                server.execute(() -> net.fugginbeenus.notchcurrency.economy.loan.LoanApplications.openList(player)));

        Net.registerServerReceiver(NotchPackets.LOAN_APP_OPEN, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> net.fugginbeenus.notchcurrency.economy.loan.LoanApplications.openApp(player, id));
        });

        Net.registerServerReceiver(NotchPackets.LOAN_TERMS_OPEN, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                if (player.serverLevel().getEntity(id) instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc
                        && npc.canEdit(player)) {
                    net.fugginbeenus.notchcurrency.economy.loan.LoanManager.sendTerms(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.LOAN_TERMS_SET, (server, player, buf) -> {
            UUID id = buf.readUUID();
            long limit = buf.readVarLong();
            int days = buf.readVarInt();
            int interest = buf.readVarInt();
            server.execute(() -> {
                if (player.serverLevel().getEntity(id) instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc
                        && npc.canEdit(player)) {
                    net.fugginbeenus.notchcurrency.economy.loan.LoanManager.setTerms(player, npc, limit, days, interest);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.BANK_TAB, (server, player, buf) -> {
            int tab = buf.readVarInt();
            server.execute(() -> net.fugginbeenus.notchcurrency.economy.npc.BankerTabs.switchTo(player, tab));
        });

        Net.registerServerReceiver(NotchPackets.FACTION_BANK_ACTION, (server, player, buf) -> {
            int action = buf.readVarInt();
            long amount = buf.readVarLong();
            server.execute(() -> net.fugginbeenus.notchcurrency.economy.npc.BankerTabs.factionAction(player, action, amount));
        });

        Net.registerServerReceiver(NotchPackets.NPC_FACTION_BANK, (server, player, buf) -> {
            UUID id = buf.readUUID();
            boolean on = buf.readBoolean();
            server.execute(() -> {
                if (player.serverLevel().getEntity(id) instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setFactionBank(player, npc, on);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.MAIL_POST_OPEN, (server, player, buf) ->
                server.execute(() ->
                        net.fugginbeenus.notchcurrency.mail.MailManager.openPost(player, null)));

        Net.registerServerReceiver(NotchPackets.MAIL_SEND, (server, player, buf) -> {
            UUID recipient = buf.readUUID();
            String note = buf.readUtf(128);
            long coins = buf.readVarLong();
            server.execute(() -> {
                if (player.containerMenu instanceof
                        net.fugginbeenus.notchcurrency.mail.MailPostScreenHandler parcel) {
                    net.fugginbeenus.notchcurrency.mail.MailManager.send(
                            player, recipient, note, coins, parcel);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.MAIL_TRADE, (server, player, buf) -> {
            UUID target = buf.readUUID();
            server.execute(() -> {
                net.minecraft.server.level.ServerPlayer other = server.getPlayerList().getPlayer(target);
                if (other == null) {
                    net.fugginbeenus.notchcurrency.compat.Msg.chat(player,
                            net.minecraft.network.chat.Component.literal("They are not online to trade.")
                                    .withStyle(net.minecraft.ChatFormatting.RED));
                    return;
                }
                player.closeContainer();
                net.fugginbeenus.notchcurrency.trade.TradeManager.invite(player, other, true);
            });
        });

        Net.registerServerReceiver(NotchPackets.MAIL_TAKE, (server, player, buf) -> {
            buf.readUUID();
            server.execute(() -> {
                if (player.containerMenu instanceof
                        net.fugginbeenus.notchcurrency.mail.MailInboxMenu inbox) {
                    inbox.takeAll(player);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_FACTION_PICK, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int action = buf.readVarInt();
            String factionId = buf.readUtf(64);
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    if (action == net.fugginbeenus.notchcurrency.npc.faction.RecruiterManager.PICK_LIST) {
                        net.fugginbeenus.notchcurrency.npc.faction.RecruiterManager.sendList(player, npc);
                    } else {
                        net.fugginbeenus.notchcurrency.npc.faction.RecruiterManager.pick(player, npc, action, factionId);
                    }
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.FACTION_BOARD_LINK, (server, player, buf) -> {
            net.minecraft.core.BlockPos pos = buf.readBlockPos();
            String factionId = buf.readUtf(64);
            server.execute(() -> net.fugginbeenus.notchcurrency.npc.faction.FactionBoards.link(player, pos, factionId));
        });

        Net.registerServerReceiver(NotchPackets.FACTION_BOARD_ACTION, (server, player, buf) -> {
            UUID questId = buf.readUUID();
            int action = buf.readVarInt();
            server.execute(() -> {
                if (player.containerMenu instanceof net.fugginbeenus.notchcurrency.economy.bounty.FactionBoardScreenHandler h
                        && h.board() != null) {
                    net.fugginbeenus.notchcurrency.npc.faction.FactionBoards.act(player, h.board(), questId, action);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_RECRUITER_ACTION, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int action = buf.readVarInt();
            String name = buf.readUtf(64);
            String color = buf.readUtf(24);
            int fee = buf.readVarInt();
            boolean open = buf.readBoolean();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc
                        && player.distanceToSqr(npc) <= 64.0) {
                    net.fugginbeenus.notchcurrency.npc.faction.RecruiterManager.act(player, npc, action,
                            name, color, fee, open);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_ACTIONS_OPEN, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    sendQuestNames(player, server);
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.openActions(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_ACTIONS_SAVE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            net.minecraft.nbt.CompoundTag actions = buf.readNbt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.saveActions(player, npc, actions);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_BEHAVIOR, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int mode = buf.readVarInt();
            int radius = buf.readVarInt();
            String followName = buf.readUtf(16);
            int movesBits = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setBehavior(player, npc, mode, radius, followName, movesBits);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_POSE_PART, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int part = buf.readVarInt();
            int x = buf.readVarInt();
            int y = buf.readVarInt();
            int z = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setPosePart(player, npc, part, x, y, z);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_ANIM, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int anim = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setPoseAnim(player, npc, anim);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.BALLOON_CONFIG, (server, player, buf) -> {
            var incoming = new net.fugginbeenus.notchcurrency.config.NotchConfig();
            net.fugginbeenus.notchcurrency.crate.BalloonConfigWire.read(buf, incoming);
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.CRATE)) return;
                net.fugginbeenus.notchcurrency.crate.DailyCrateManager.applyToWorld(server, incoming);
                for (net.minecraft.server.level.ServerPlayer other : server.getPlayerList().getPlayers()) {
                    net.fugginbeenus.notchcurrency.crate.DailyCrateManager.sendTo(other);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_TEXTURE_WANT, (server, player, buf) -> {
            int slot = buf.readVarInt();
            server.execute(() -> net.fugginbeenus.notchcurrency.npctexture.NpcTextureShare.sendTo(player, slot));
        });

        Net.registerServerReceiver(NotchPackets.NPC_TEXTURE_DROP, (server, player, buf) -> {
            int slot = buf.readVarInt();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC)) return;
                String problem = net.fugginbeenus.notchcurrency.npctexture.NpcTextureStore.remove(server, slot);
                net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal(
                        problem == null ? "Cleared slot " + slot + " on this server." : problem)
                        .withStyle(problem == null ? ChatFormatting.GREEN : ChatFormatting.RED));
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_TEXTURE_PUSH, (server, player, buf) -> {
            int phase = buf.readByte();
            String key = buf.readUtf(64);
            byte[] payload = phase == net.fugginbeenus.notchcurrency.npctexture.NpcTextureStream.PHASE_CHUNK
                    ? buf.readByteArray(net.fugginbeenus.notchcurrency.npctexture.NpcTextureStream.CHUNK_BYTES)
                    : new byte[0];
            int announced = phase == net.fugginbeenus.notchcurrency.npctexture.NpcTextureStream.PHASE_BEGIN
                    ? buf.readVarInt() : 0;
            server.execute(() -> net.fugginbeenus.notchcurrency.npctexture.NpcTextureShare
                    .receiveUpload(player, phase, key, payload, announced));
        });

        Net.registerServerReceiver(NotchPackets.NPC_SOUND_WANT, (server, player, buf) -> {
            String id = buf.readUtf(64);
            server.execute(() -> net.fugginbeenus.notchcurrency.npcsound.NpcSoundShare
                    .sendSoundTo(player, id));
        });

        Net.registerServerReceiver(NotchPackets.NPC_SOUND_DROP, (server, player, buf) -> {
            String id = buf.readUtf(64);
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC)) return;
                String problem = net.fugginbeenus.notchcurrency.npcsound.NpcSoundStore
                        .remove(server, id);
                net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal(
                        problem == null ? "Removed " + id + " from this server." : problem)
                        .withStyle(problem == null ? ChatFormatting.GREEN : ChatFormatting.RED));
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SOUND_PUSH, (server, player, buf) -> {
            int phase = buf.readByte();
            String id = buf.readUtf(64);
            byte[] payload = phase == net.fugginbeenus.notchcurrency.npcsound.NpcSoundStream.PHASE_CHUNK
                    ? buf.readByteArray(net.fugginbeenus.notchcurrency.npcsound.NpcSoundStream.CHUNK_BYTES)
                    : new byte[0];
            int announced = phase == net.fugginbeenus.notchcurrency.npcsound.NpcSoundStream.PHASE_BEGIN
                    ? buf.readVarInt() : 0;
            server.execute(() -> net.fugginbeenus.notchcurrency.npcsound.NpcSoundShare
                    .receiveUpload(player, phase, id, payload, announced));
        });

        Net.registerServerReceiver(NotchPackets.NPC_MODEL_WANT, (server, player, buf) -> {
            String id = buf.readUtf(64);
            server.execute(() -> net.fugginbeenus.notchcurrency.npcmodel.NpcModelShare
                    .sendModelTo(player, id));
        });

        Net.registerServerReceiver(NotchPackets.NPC_MODEL_PUSH, (server, player, buf) -> {
            int phase = buf.readByte();
            String id = buf.readUtf(64);
            byte[] payload = phase == net.fugginbeenus.notchcurrency.npcmodel.NpcModelStream.PHASE_CHUNK
                    ? buf.readByteArray(net.fugginbeenus.notchcurrency.npcmodel.NpcModelStream.CHUNK_BYTES)
                    : new byte[0];
            int announced = phase == net.fugginbeenus.notchcurrency.npcmodel.NpcModelStream.PHASE_BEGIN
                    ? buf.readVarInt() : 0;
            server.execute(() -> net.fugginbeenus.notchcurrency.npcmodel.NpcModelShare
                    .receiveUpload(player, phase, id, payload, announced));
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_CLIP, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String clip = buf.readUtf(128);
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setCustomClip(player, npc, clip);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_TRANSFORM, (server, player, buf) -> {
            UUID id = buf.readUUID();
            double dx = buf.readDouble();
            double dy = buf.readDouble();
            double dz = buf.readDouble();
            float yaw = buf.readFloat();
            boolean applyYaw = buf.readBoolean();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.transform(player, npc, dx, dy, dz, yaw, applyYaw);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_EDITOR_REOPEN, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.openEditor(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_LOOKS, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int field = buf.readVarInt();
            int value = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (!(e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc)) return;
                if (!npc.isOwnedBy(player) && !net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC)) return;
                if (!net.fugginbeenus.notchcurrency.npc.NpcEditLocks.check(player, field == 4 ? net.fugginbeenus.notchcurrency.npc.NpcEditLocks.STATS : field >= 2 ? net.fugginbeenus.notchcurrency.npc.NpcEditLocks.SIZE : net.fugginbeenus.notchcurrency.npc.NpcEditLocks.EFFECTS)) return;
                switch (field) {
                    case 0 -> npc.setTint(value);
                    case 1 -> npc.setAlpha(value / 100.0f);
                    case 2 -> npc.setHitboxWidth(value / 100.0f);
                    case 3 -> npc.setHitboxHeight(value / 100.0f);
                    case 4 -> npc.setBossBar(value != 0);
                    default -> { }
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_POSE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int pose = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setPose(player, npc, pose);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_PATROL, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int action = buf.readVarInt();
            int value = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.patrolAction(player, npc, action, value);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_EQUIP, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.openEquipScreen(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_STATS, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int bits = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setStats(player, npc, bits);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_ATTRS, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int maxHealth = buf.readVarInt();
            int speedPct = buf.readVarInt();
            int regen = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setAttrs(player, npc, maxHealth, speedPct, regen);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.SHOP_MANAGE_ACTION, (server, player, buf) -> {
            int action = buf.readVarInt();
            String text = buf.readUtf(256);
            UUID listingId = buf.readBoolean() ? buf.readUUID() : null;
            server.execute(() -> {
                if (player.containerMenu instanceof net.fugginbeenus.notchcurrency.shop.ShopManageScreenHandler h) {
                    h.handleAction(player, action, text, listingId);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.SHOP_EDIT_ACTION, (server, player, buf) -> {
            int action = buf.readVarInt();
            int price = buf.readVarInt();
            server.execute(() -> {
                if (player.containerMenu instanceof net.fugginbeenus.notchcurrency.shop.ShopListingEditScreenHandler h) {
                    h.handleAction(player, action, price);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.TRADE_OFFER_CREATE, (server, player, buf) -> {
            long price = buf.readVarLong();
            long giveCoins = buf.readVarLong();
            String target = buf.readUtf(16);
            server.execute(() -> {
                if (player.containerMenu instanceof net.fugginbeenus.notchcurrency.trade.TradeOfferCreateScreenHandler h) {
                    h.submit(player, price, giveCoins, target);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.TRADE_OFFER_ACTION, (server, player, buf) -> {
            java.util.UUID offerId = buf.readUUID();
            int action = buf.readVarInt();
            server.execute(() -> {
                if (action == 0) net.fugginbeenus.notchcurrency.trade.TradeOfferManager.accept(player, offerId);
                else if (action == 1) net.fugginbeenus.notchcurrency.trade.TradeOfferManager.cancel(player, offerId);
            });
        });

        Net.registerServerReceiver(NotchPackets.COSMETIC_BUY, (server, player, buf) -> {
            String offerId = buf.readUtf(128);
            server.execute(() -> {
                if (player.containerMenu instanceof net.fugginbeenus.notchcurrency.economy.cosmetic.CosmeticShopScreenHandler) {
                    net.fugginbeenus.notchcurrency.economy.cosmetic.CosmeticManager.buy(player, offerId);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.ENCHANTER_ACTION, (server, player, buf) -> {
            int action = buf.readVarInt();
            String enchId = buf.readUtf(128);
            server.execute(() -> {
                if (player.containerMenu instanceof net.fugginbeenus.notchcurrency.economy.enchanter.EnchanterScreenHandler h) {
                    h.handleAction(player, action, enchId);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_PRESET, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int action = buf.readVarInt();
            String name = buf.readUtf(64);
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NpcPresetManager.action(player, npc, action, name);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.QUEST_DESIGN, (server, player, buf) -> server.execute(() -> {
            if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.QUEST)) {
                net.fugginbeenus.notchcurrency.compat.Msg.chat(player, net.minecraft.network.chat.Component.literal(
                        "Only admins can write quests." + net.fugginbeenus.notchcurrency.compat.Perms.singlePlayerTip(player)).withStyle(net.minecraft.ChatFormatting.RED));
                return;
            }
            sendQuestNames(player, server);
            Net.sendToClient(player, NotchPackets.QUEST_DESIGN, Net.emptyBuf());
        }));

        Net.registerServerReceiver(NotchPackets.QUEST_DELETE, (server, player, buf) -> {
            String key = buf.readUtf();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.QUEST)) return;
                if (net.fugginbeenus.notchcurrency.economy.bounty.QuestManager.delete(server, key)) {
                    net.fugginbeenus.notchcurrency.compat.Msg.chat(player,
                            net.minecraft.network.chat.Component.literal("Deleted quest: " + key)
                                    .withStyle(net.minecraft.ChatFormatting.YELLOW));
                }
                sendQuestNames(player, server);
                Net.sendToClient(player, NotchPackets.QUEST_DESIGN, Net.emptyBuf());
            });
        });

        Net.registerServerReceiver(NotchPackets.QUEST_HAND_IN, (server, player, buf) -> {
            String key = buf.readUtf();
            server.execute(() ->
                    net.fugginbeenus.notchcurrency.economy.bounty.QuestManager.turnIn(player, key));
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_TIMED_ANIM, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String name = buf.readUtf();
            int every = buf.readVarInt();
            boolean random = buf.readBoolean();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc
                        && npc.canEdit(player) && net.fugginbeenus.notchcurrency.npc.NpcEditLocks.check(player, net.fugginbeenus.notchcurrency.npc.NpcEditLocks.POSES)) {
                    npc.setTimedAnimation(name);
                    npc.setTimedEvery(every);
                    npc.setTimedRandom(random);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_IDLE_ANIM, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String name = buf.readUtf();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc
                        && npc.canEdit(player) && net.fugginbeenus.notchcurrency.npc.NpcEditLocks.check(player, net.fugginbeenus.notchcurrency.npc.NpcEditLocks.POSES)) {
                    npc.setIdleAnimation(name);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.PARTICLE_DESIGN, (server, player, buf) -> server.execute(() -> {
            if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC)) {
                net.fugginbeenus.notchcurrency.compat.Msg.chat(player, net.minecraft.network.chat.Component.literal(
                        "Only admins can make particle looks." + net.fugginbeenus.notchcurrency.compat.Perms.singlePlayerTip(player)).withStyle(net.minecraft.ChatFormatting.RED));
                return;
            }
            net.fugginbeenus.notchcurrency.npc.particle.ParticleEffectManager.syncTo(player, server);
            Net.sendToClient(player, NotchPackets.PARTICLE_DESIGN, Net.emptyBuf());
        }));

        Net.registerServerReceiver(NotchPackets.PARTICLE_OPEN, (server, player, buf) -> {
            String name = buf.readUtf();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC)) return;
                var fx = net.fugginbeenus.notchcurrency.npc.particle.NpcParticleState.get(server).get(name);
                var out = Net.buf();
                out.writeUtf(name);
                out.writeBoolean(fx != null);
                if (fx != null) out.writeNbt(fx.toNbt());
                Net.sendToClient(player, NotchPackets.PARTICLE_DATA, out);
            });
        });

        Net.registerServerReceiver(NotchPackets.PARTICLE_SAVE, (server, player, buf) -> {
            net.minecraft.nbt.CompoundTag nbt = buf.readNbt();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC) || nbt == null) return;
                var fx = net.fugginbeenus.notchcurrency.npc.particle.ParticleEffect.fromNbt(nbt);
                if (fx.name().isBlank()) return;
                var state = net.fugginbeenus.notchcurrency.npc.particle.NpcParticleState.get(server);
                if (state.isFull() && state.get(fx.name()) == null) {
                    net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal(
                            "This world already holds 64 effects.").withStyle(ChatFormatting.RED));
                    return;
                }
                state.put(fx);
                net.fugginbeenus.notchcurrency.npc.particle.ParticleEffectManager.syncAll(server);
                net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal(
                        "Saved effect: " + fx.name()).withStyle(ChatFormatting.GREEN));
            });
        });

        Net.registerServerReceiver(NotchPackets.PARTICLE_DELETE, (server, player, buf) -> {
            String name = buf.readUtf();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC)) return;
                net.fugginbeenus.notchcurrency.npc.particle.NpcParticleState.get(server).remove(name);
                net.fugginbeenus.notchcurrency.npc.particle.ParticleEffectManager.syncAll(server);
                Net.sendToClient(player, NotchPackets.PARTICLE_DESIGN, Net.emptyBuf());
            });
        });

        Net.registerServerReceiver(NotchPackets.PARTICLE_TEST, (server, player, buf) -> {
            UUID npcId = buf.readUUID();
            net.minecraft.nbt.CompoundTag nbt = buf.readNbt();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC) || nbt == null) return;
                if (player.serverLevel().getEntity(npcId)
                        instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.particle.ParticleSprayer.burst(player.serverLevel(),
                            npc, net.fugginbeenus.notchcurrency.npc.particle.ParticleEffect.fromNbt(nbt));
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_FX, (server, player, buf) -> {
            UUID npcId = buf.readUUID();
            String name = buf.readUtf();
            server.execute(() -> {
                if (player.serverLevel().getEntity(npcId)
                        instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc
                        && npc.canEdit(player) && net.fugginbeenus.notchcurrency.npc.NpcEditLocks.check(player, net.fugginbeenus.notchcurrency.npc.NpcEditLocks.EFFECTS)) {
                    npc.setParticleFx(name);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.ANIM_DESIGN, (server, player, buf) -> server.execute(() -> {
            if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC)) {
                net.fugginbeenus.notchcurrency.compat.Msg.chat(player, net.minecraft.network.chat.Component.literal(
                        "Only admins can make animations." + net.fugginbeenus.notchcurrency.compat.Perms.singlePlayerTip(player)).withStyle(net.minecraft.ChatFormatting.RED));
                return;
            }
            net.fugginbeenus.notchcurrency.npc.anim.AnimationManager.syncTo(player, server);
            Net.sendToClient(player, NotchPackets.ANIM_DESIGN, Net.emptyBuf());
        }));

        Net.registerServerReceiver(NotchPackets.ANIM_OPEN, (server, player, buf) -> {
            String name = buf.readUtf();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC)) return;
                var anim = net.fugginbeenus.notchcurrency.npc.anim.NpcAnimationState.get(server).get(name);
                var out = Net.buf();
                out.writeUtf(name);
                out.writeBoolean(anim != null);
                if (anim != null) out.writeNbt(anim.toNbt());
                Net.sendToClient(player, NotchPackets.ANIM_DATA, out);
            });
        });

        Net.registerServerReceiver(NotchPackets.ANIM_SAVE, (server, player, buf) -> {
            net.minecraft.nbt.CompoundTag nbt = buf.readNbt();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC) || nbt == null) return;
                var anim = net.fugginbeenus.notchcurrency.npc.anim.NpcAnimation.fromNbt(nbt);
                if (anim.name().isBlank()) return;
                net.fugginbeenus.notchcurrency.npc.anim.NpcAnimationState.get(server).put(anim);
                net.fugginbeenus.notchcurrency.npc.anim.AnimationManager.syncAll(server);
                net.fugginbeenus.notchcurrency.compat.Msg.chat(player,
                        net.minecraft.network.chat.Component.literal("Saved animation: " + anim.name())
                                .withStyle(net.minecraft.ChatFormatting.GREEN));
            });
        });

        Net.registerServerReceiver(NotchPackets.ANIM_DELETE, (server, player, buf) -> {
            String name = buf.readUtf();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.NPC)) return;
                net.fugginbeenus.notchcurrency.npc.anim.NpcAnimationState.get(server).remove(name);
                net.fugginbeenus.notchcurrency.npc.anim.AnimationManager.syncAll(server);
                Net.sendToClient(player, NotchPackets.ANIM_DESIGN, Net.emptyBuf());
            });
        });

        Net.registerServerReceiver(NotchPackets.QUEST_OPEN, (server, player, buf) -> {
            String key = buf.readUtf();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.QUEST)) return;
                net.fugginbeenus.notchcurrency.economy.bounty.Bounty q =
                        net.fugginbeenus.notchcurrency.economy.bounty.QuestManager.find(server, key);
                var out = Net.buf();
                out.writeUtf(key);
                out.writeBoolean(q != null);
                if (q != null) out.writeNbt(q.toNbt());
                var all = net.fugginbeenus.notchcurrency.economy.bounty.QuestManager.allQuests(server);
                out.writeVarInt(all.size());
                for (var other : all) out.writeUtf(other.getQuestKey());
                Net.sendToClient(player, NotchPackets.QUEST_DATA, out);
            });
        });

        Net.registerServerReceiver(NotchPackets.QUEST_SAVE, (server, player, buf) -> {
            net.minecraft.nbt.CompoundTag nbt = buf.readNbt();
            server.execute(() -> {
                if (!net.fugginbeenus.notchcurrency.compat.Perms.isAdmin(player, net.fugginbeenus.notchcurrency.compat.Perms.QUEST) || nbt == null) return;
                net.fugginbeenus.notchcurrency.economy.bounty.Bounty q =
                        net.fugginbeenus.notchcurrency.economy.bounty.Bounty.fromNbt(nbt);
                if (!q.isQuest() || q.getQuestKey().isBlank()) return;
                String bad = badTarget(q);
                if (bad != null) {
                    net.fugginbeenus.notchcurrency.compat.Msg.chat(player,
                            net.minecraft.network.chat.Component.literal("Not saved: " + bad)
                                    .withStyle(net.minecraft.ChatFormatting.RED));
                    return;
                }
                net.fugginbeenus.notchcurrency.economy.bounty.QuestManager.define(server, q);
                net.fugginbeenus.notchcurrency.compat.Msg.chat(player,
                        net.minecraft.network.chat.Component.literal("Saved quest: " + q.getQuestKey())
                                .withStyle(net.minecraft.ChatFormatting.GREEN));
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SCHEDULE_OPEN, (server, player, buf) -> {
            UUID id = buf.readUUID();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.openSchedule(player, npc);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SCHEDULE_SAVE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            net.minecraft.nbt.CompoundTag nbt = buf.readNbt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.saveSchedule(player, npc, nbt);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_FLAVOR, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String subtitle = buf.readUtf(64);
            String voice = buf.readUtf(1024);
            int pitch = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setFlavor(player, npc, subtitle, voice, pitch);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_FLY_CEILING, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int y = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setFlyCeiling(player, npc, y);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_SOUNDS, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String voice = buf.readUtf(1024);
            int pitch = buf.readVarInt();
            String hurt = buf.readUtf(1024);
            String death = buf.readUtf(1024);
            String step = buf.readUtf(1024);
            String angry = buf.readUtf(1024);
            String ambient = buf.readUtf(1024);
            int every = buf.readVarInt();
            boolean random = buf.readBoolean();
            int listMode = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setSounds(player, npc, voice, pitch,
                            hurt, death, step, angry, ambient, every, random, listMode);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SCHEDULE_TOOL, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int entryIndex = buf.readVarInt();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.giveScheduleTool(player, npc, entryIndex);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SHARE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            int action = buf.readVarInt();
            String payload = buf.readUtf(net.fugginbeenus.notchcurrency.npc.NpcShareCodec.MAX_WIRE_CHARS);
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NpcShareManager.action(player, npc, action, payload);
                }
            });
        });

        Net.registerServerReceiver(NotchPackets.NPC_SET_APPEARANCE, (server, player, buf) -> {
            UUID id = buf.readUUID();
            String model = buf.readUtf(64);
            String skinType = buf.readUtf(16);
            String skinValue = buf.readUtf(256);
            boolean slim = buf.readBoolean();
            float scaleX = buf.readFloat();
            float scaleY = buf.readFloat();
            float scaleZ = buf.readFloat();
            float nameOffset = buf.readFloat();
            float bodyOffset = buf.readFloat();
            server.execute(() -> {
                net.minecraft.world.entity.Entity e = player.serverLevel().getEntity(id);
                if (e instanceof net.fugginbeenus.notchcurrency.entity.NotchNpcEntity npc) {
                    net.fugginbeenus.notchcurrency.npc.NotchNpcManager.setAppearance(player, npc, model,
                            skinType, skinValue, slim, scaleX, scaleY, scaleZ, nameOffset, bodyOffset);
                }
            });
        });

        Net.registerServerReceiver(
                NotchPackets.ATM_WITHDRAW,
                (server, player, buf) -> {
                    int requested = buf.readVarInt();

                    server.execute(() -> {
                        if (!(player instanceof ServerPlayer)) return;
                        ServerPlayer sp = (ServerPlayer) player;
                        if (requested <= 0) return;

                        long currentBal = BalanceStore.get(sp);
                        int toWithdraw = (int) Math.min(currentBal, requested);
                        if (toWithdraw <= 0) {
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("You don't have that many " + net.fugginbeenus.notchcurrency.core.CurrencyText.word() + " in your account.")
                                            .withStyle(ChatFormatting.RED));
                            return;
                        }

                        BalanceStore.subtract(sp, toWithdraw, net.fugginbeenus.notchcurrency.economy.TransactionReason.ATM_WITHDRAW, "ATM withdraw");
                        NotchPackets.sendBalance(sp, BalanceStore.get(sp));
                        CoinEconomy.give(sp, toWithdraw, false);

                        net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Withdrew " + toWithdraw + " ")
                                        .append(NotchCurrency.coinIcon())
                                        .withStyle(ChatFormatting.GREEN));
                    });
                }
        );
        Net.registerServerReceiver(NotchPackets.SHOP_SELL, (server, player, buf) -> {
            UUID shopId = buf.readUUID();
            UUID listingId = buf.readUUID();
            int quantity = buf.readVarInt();
            server.execute(() -> {
                var result = net.fugginbeenus.notchcurrency.shop.PlayerShopManager
                        .sellToShop(player, shopId, listingId, quantity);
                if (result != net.fugginbeenus.notchcurrency.shop.PlayerShopManager.PurchaseResult.SUCCESS) {
                    String msg = switch (result) {
                        case SHOP_NOT_FOUND -> "Shop not found!";
                        case SHOP_CLOSED -> "This shop is currently closed.";
                        case LISTING_NOT_FOUND -> "That item is no longer listed.";
                        case NOT_BUYING -> "This shop does not buy that.";
                        case INVALID_QUANTITY -> "Invalid quantity.";
                        case INSUFFICIENT_ITEMS -> "You don't have enough of that item.";
                        case SHOP_CANNOT_AFFORD -> "This shop cannot afford that right now.";
                        default -> "Sale failed.";
                    };
                    net.fugginbeenus.notchcurrency.compat.Msg.chat(player, Component.literal(msg).withStyle(ChatFormatting.RED));
                }
            });
        });

        Net.registerServerReceiver(
                NotchPackets.SHOP_PURCHASE,
                (server, player, buf) -> {
                    UUID shopId = buf.readUUID();
                    UUID listingId = buf.readUUID();
                    int quantity = buf.readVarInt();
                    buf.readBoolean();

                    server.execute(() -> {
                        ServerPlayer sp = player;
                        net.fugginbeenus.notchcurrency.shop.PlayerShopManager.PurchaseResult result =
                                net.fugginbeenus.notchcurrency.shop.PlayerShopManager.purchase(sp, shopId, listingId, quantity);

                        if (result != net.fugginbeenus.notchcurrency.shop.PlayerShopManager.PurchaseResult.SUCCESS) {
                            String errorMsg = switch (result) {
                                case SHOP_NOT_FOUND -> "Shop not found!";
                                case SHOP_CLOSED -> "This shop is currently closed.";
                                case OWN_SHOP -> "You can't buy from your own shop!";
                                case LISTING_NOT_FOUND -> "Item no longer available.";
                                case NOT_FOR_SALE -> "This shop only buys this item, it doesn't sell it.";
                                case COINS_NOT_ACCEPTED -> "This item doesn't accept coin payment.";
                                case BARTER_NOT_ACCEPTED -> "This item doesn't accept barter.";
                                case INVALID_QUANTITY -> "Invalid quantity.";
                                case INSUFFICIENT_STOCK -> "Not enough stock available.";
                                case LIMIT_REACHED -> "You have hit this shop's buying limit. Try again after the next restock.";
                                case INSUFFICIENT_FUNDS -> "You don't have enough " + net.fugginbeenus.notchcurrency.core.CurrencyText.word() + "!";
                                case INSUFFICIENT_ITEMS -> "You don't have the required items!";
                                default -> "Purchase failed.";
                            };
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal(errorMsg).withStyle(ChatFormatting.RED));
                        }
                    });
                }
        );

        Net.registerServerReceiver(
                NotchPackets.SHOP_WITHDRAW,
                (server, player, buf) -> {
                    UUID shopId = buf.readUUID();

                    server.execute(() -> {
                        ServerPlayer sp = player;
                        net.fugginbeenus.notchcurrency.shop.ShopState state =
                                net.fugginbeenus.notchcurrency.shop.ShopState.get(sp.serverLevel());
                        net.fugginbeenus.notchcurrency.shop.PlayerShop shop = state.getShop(shopId);

                        if (shop == null) {
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("Shop not found!").withStyle(ChatFormatting.RED));
                            return;
                        }

                        if (!shop.getOwnerId().equals(sp.getUUID())) {
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("You don't own this shop!").withStyle(ChatFormatting.RED));
                            return;
                        }

                        long amount = shop.withdrawBalance();
                        java.util.List<ItemStack> barterItems = shop.collectPendingBarterItems();

                        boolean hadCoins = amount > 0;
                        boolean hadItems = !barterItems.isEmpty();

                        if (hadCoins) {
                            net.fugginbeenus.notchcurrency.api.CurrencyApi.deposit(sp, amount,
                                    net.fugginbeenus.notchcurrency.economy.TransactionReason.SHOP_PAYOUT, "shop withdrawal");
                        }

                        for (ItemStack item : barterItems) {
                            if (!item.isEmpty()) {
                                int remaining = item.getCount();
                                while (remaining > 0) {
                                    int giveCount = Math.min(remaining, item.getMaxStackSize());
                                    ItemStack toGive = item.copy();
                                    toGive.setCount(giveCount);
                                    if (!sp.getInventory().add(toGive)) {
                                        Give.drop(sp, toGive);
                                    }
                                    remaining -= giveCount;
                                }
                            }
                        }

                        if (hadCoins || hadItems) {
                            MutableComponent message = Component.literal("Withdrew ");
                            if (hadCoins) {
                                message.append(coins(amount));
                            }
                            if (hadCoins && hadItems) {
                                message.append(Component.literal(" and "));
                            }
                            if (hadItems) {
                                int totalItems = barterItems.stream().mapToInt(ItemStack::getCount).sum();
                                message.append(Component.literal(totalItems + " barter items").withStyle(ChatFormatting.AQUA));
                            }
                            message.append(Component.literal(" from your shop!").withStyle(ChatFormatting.GREEN));
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, message);
                            state.markDirtyAndSave();
                        } else {
                            net.fugginbeenus.notchcurrency.compat.Msg.chat(sp, Component.literal("No balance to withdraw.").withStyle(ChatFormatting.YELLOW));
                        }
                    });
                }
        );
    }


    private static String badTarget(net.fugginbeenus.notchcurrency.economy.bounty.Bounty q) {
        var type = q.getType();
        boolean wantsItem = type.usesItem();
        boolean wantsMob = type == net.fugginbeenus.notchcurrency.economy.bounty.BountyType.KILL;
        if (!wantsItem && !wantsMob) return null;
        var id = q.getTarget();
        if (id == null) return "that is not a valid id.";
        if (wantsItem && !net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(id)) {
            return "no item called " + id + ".";
        }
        if (wantsMob && !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            return "no mob called " + id + ".";
        }
        return null;
    }

    private static void sendQuestNames(net.minecraft.server.level.ServerPlayer player,
                                      net.minecraft.server.MinecraftServer server) {
        var names = Net.buf();
        var all = net.fugginbeenus.notchcurrency.economy.bounty.QuestManager.allQuests(server);
        names.writeVarInt(all.size());
        for (var q : all) {
            names.writeUtf(q.getQuestKey());
            names.writeUtf(q.describe());
        }
        var factionState = net.fugginbeenus.notchcurrency.npc.faction.FactionState.get(server);
        var factions = net.fugginbeenus.notchcurrency.npc.faction.FactionBoards.pickerList(factionState, factionState.all());
        names.writeVarInt(factions.size());
        for (var f : factions) names.writeUtf(f.id());
        Net.sendToClient(player, NotchPackets.QUEST_NAMES, names);
    }

}
