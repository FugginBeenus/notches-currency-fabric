package net.fugginbeenus.notchcurrency.config.ui;

import net.fugginbeenus.notchcurrency.client.BalanceHudScreen;
import net.fugginbeenus.notchcurrency.client.NotchHud;
import net.fugginbeenus.notchcurrency.config.NotchConfig;
import net.fugginbeenus.notchcurrency.config.NotchConfigIO;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.ActionEntry;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.BoolEntry;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.NumberEntry;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.SelectEntry;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.SliderEntry;
import net.fugginbeenus.notchcurrency.config.ui.ConfigEntry.StringEntry;

import java.util.ArrayList;
import java.util.List;

final class ConfigEntries {

    private ConfigEntries() {}

    static List<ConfigEntry> build(NotchConfig cfg) {
        List<ConfigEntry> e = new ArrayList<>();

        String c = "Economy";
        e.add(new NumberEntry(c, "Auction listing fee - flat", cfg.auctionListingFeeFlat, 0, 0, 1_000_000,
                v -> cfg.auctionListingFeeFlat = v.intValue(),
                "Flat coin fee to create an auction listing, on top of the percent fee.",
                "A money SINK. 0 = no flat fee."));
        e.add(new NumberEntry(c, "Auction listing fee - % of price", cfg.auctionListingFeePercent, 0, 0, 100,
                v -> cfg.auctionListingFeePercent = v.intValue(),
                "Listing fee as a percent of the asking price - scales with the listing.",
                "A money SINK. 0 = no percent fee."));
        e.add(new NumberEntry(c, "Auction listing fee - max", cfg.auctionListingFeeMax, 0, 0, 10_000_000,
                v -> cfg.auctionListingFeeMax = v.intValue(),
                "Cap on the total listing fee. 0 = uncapped."));
        e.add(new NumberEntry(c, "Auction sale tax (%)", cfg.auctionSaleTaxPercent, 0, 0, 100,
                v -> cfg.auctionSaleTaxPercent = v.intValue(),
                "Percent taken from the seller's payout on a sale.", "A money SINK. 0 = no tax."));
        e.add(new NumberEntry(c, "Auction sale tax - max", cfg.auctionSaleTaxMax, 0, 0, 10_000_000,
                v -> cfg.auctionSaleTaxMax = v.intValue(),
                "Cap on the sale tax per sale. 0 = uncapped."));
        e.add(new BoolEntry(c, "Mob coin drops", cfg.mobCoinDrops, true,
                v -> cfg.mobCoinDrops = v,
                "Some mobs drop coins when they die, like the Wither and the Evoker.",
                "Set the mobs, chances and amounts in the file",
                "config/notchcurrency/coin_drops.json.",
                "A money FAUCET. A change applies after /reload or a world restart."));

        c = "Currency";
        e.add(new StringEntry(c, "Coin name", cfg.currency.itemName, "", 64,
                v -> cfg.currency.itemName = v,
                "Rename the coin everywhere - the item AND messages/GUIs (\"You won 50 Rupees\").",
                "Pick a name that reads well after a number. Blank keeps \"Notch Coin\"/\"coins\".",
                "Drop coin.png in config/notchcurrency/currency/ to reskin the art.",
                "A resource pack is built and switched on when you save; servers push it to every player."));
        e.add(new NumberEntry(c, "Starting balance", cfg.currency.startingBalance, 0, 0, 1_000_000_000,
                v -> cfg.currency.startingBalance = v,
                "Coins a brand-new player gets the first time they join.",
                "A money FAUCET. 0 = nothing."));
        e.add(new NumberEntry(c, "Confirm /pay above", cfg.currency.payConfirmAbove, 10_000, 0, Long.MAX_VALUE / 2,
                v -> cfg.currency.payConfirmAbove = v,
                "A payment this big or bigger asks the sender to confirm first.",
                "Catches a typo with one extra zero. 0 = never ask."));

        c = "Villager Trades";
        e.add(new BoolEntry(c, "Coin-priced villager trades", cfg.villagerTrades.enabled, true,
                v -> cfg.villagerTrades.enabled = v,
                "When villagers roll new trades, some may be priced in coins instead of",
                "emeralds - a rare find that makes currency spendable at villagers (a SINK)."));
        e.add(new SliderEntry(c, "Conversion chance", cfg.villagerTrades.chancePercent, 10, 0, 100, "%",
                v -> cfg.villagerTrades.chancePercent = v,
                "Chance per new emerald trade. High-value trades (8+ emeralds) get double."));
        e.add(new NumberEntry(c, "Coins per emerald", cfg.villagerTrades.coinsPerEmerald, 3, 1, 1000,
                v -> cfg.villagerTrades.coinsPerEmerald = v.intValue(),
                "Coin price for each emerald of the original trade.",
                "Trades too pricey to fit the two buy slots stay emerald-priced."));

        c = "Text";
        e.add(new BoolEntry(c, "Text tags (MiniMessage)", cfg.text.tags, true,
                v -> cfg.text.tags = v,
                "NPC names, subtitles, talk lines, floating signs and shop titles can use",
                "tags like <bold> or <gradient:red:blue>. Off: tags show as plain text.",
                "& color codes work either way. Only admins can save click tags."));

        c = "HUD";
        e.add(new BoolEntry(c, "Show balance", cfg.hud.balanceShow, true,
                v -> cfg.hud.balanceShow = v,
                "Shows your coins on the screen.",
                "Client-side: on a server each player sets their own.",
                "The Toggle Balance HUD key in Controls does this too."));
        SelectEntry balanceSpot = new SelectEntry(c, "Balance position", NotchHud.SPOTS, NotchHud.SPOT_NAMES,
                cfg.hud.balanceAnchor, NotchHud.AUTO,
                v -> cfg.hud.balanceAnchor = v,
                "Auto sits above the hunger bar and makes room for other bars.",
                "Pick a corner or an edge if another mod draws in that spot.");
        NumberEntry balanceX = new NumberEntry(c, "Balance X offset", cfg.hud.balanceX, 0, -4000, 4000,
                v -> cfg.hud.balanceX = v.intValue(),
                "Pixels in from the side it sits on. On Auto, more moves it left.");
        NumberEntry balanceY = new NumberEntry(c, "Balance Y offset", cfg.hud.balanceY, 0, -4000, 4000,
                v -> cfg.hud.balanceY = v.intValue(),
                "Pixels in from the top or the bottom. On Auto, more moves it up.");
        e.add(balanceSpot);
        e.add(balanceX);
        e.add(balanceY);
        e.add(new ActionEntry(c, "Move the balance", "Drag to move",
                () -> openBalanceMover(cfg, balanceSpot, balanceX, balanceY),
                "Opens a screen where you drag the coin to a new spot.",
                "Click Save there to keep the spot."));
        e.add(new BoolEntry(c, "Balance HUD on this server", cfg.hud.balanceAllowed, true,
                v -> cfg.hud.balanceAllowed = v,
                "OFF hides the balance for every player on this server.",
                "The server sends this to players when they join. /balance still works."));
        e.add(new SelectEntry(c, "Bounty tracker position",
                new String[]{"TOP_LEFT", "TOP_CENTER", "TOP_RIGHT", "BOTTOM_LEFT", "BOTTOM_CENTER", "BOTTOM_RIGHT"},
                new String[]{"Top left", "Top center", "Top right", "Bottom left", "Bottom center", "Bottom right"},
                cfg.hud.bountyTrackerCorner, "TOP_RIGHT",
                v -> cfg.hud.bountyTrackerCorner = v,
                "Screen anchor for the bounty tracker pills.",
                "Client-side: on a server each player sets their own."));
        e.add(new NumberEntry(c, "Bounty tracker X offset", cfg.hud.bountyTrackerX, 6, -500, 500,
                v -> cfg.hud.bountyTrackerX = v.intValue(),
                "Pixels inward from the anchor (left/right nudge on CENTER)."));
        e.add(new NumberEntry(c, "Bounty tracker Y offset", cfg.hud.bountyTrackerY, 6, -500, 500,
                v -> cfg.hud.bountyTrackerY = v.intValue(),
                "Pixels inward from the top or bottom edge."));
        e.add(new SliderEntry(c, "Bounty tracker scale", cfg.hud.bountyTrackerScale, 60, 50, 200, "%",
                v -> cfg.hud.bountyTrackerScale = v,
                "Shrink or grow the whole tracker."));
        e.add(new SliderEntry(c, "Bounty tracker opacity", cfg.hud.bountyTrackerOpacity, 25, 0, 100, "%",
                v -> cfg.hud.bountyTrackerOpacity = v,
                "Background darkness of the pills."));

        c = "Bounty Board";
        e.add(new BoolEntry(c, "Bounties enabled", cfg.bounty.enabled, true,
                v -> cfg.bounty.enabled = v,
                "Auto-generate rotating kill/deliver bounties from datapack pools.",
                "A coin/item FAUCET. Rewards are created money."));
        e.add(new BoolEntry(c, "Bounty boards in villages", cfg.bounty.villageBoards, true,
                v -> cfg.bounty.villageBoards = v,
                "Put one Bounty Board by the bell of each new village, modded ones too.",
                "A board that gets broken does not come back."));
        e.add(new NumberEntry(c, "Live bounties on the board", cfg.bounty.activeCount, 5, 0, 20,
                v -> cfg.bounty.activeCount = v.intValue(),
                "How many generated bounties are available at once.",
                "Set it to 0 to show only bounties that players post."));
        e.add(new NumberEntry(c, "Bounties per player", cfg.bounty.takeLimit, 3, 1, 5,
                v -> cfg.bounty.takeLimit = v.intValue(),
                "How many bounties a player may have in progress at a time."));
        e.add(new NumberEntry(c, "Bounty duration (minutes)", cfg.bounty.durationMinutes, 30, 1, 10_080,
                v -> cfg.bounty.durationMinutes = v.intValue(),
                "How long each bounty lasts before it rotates out."));
        e.add(new SliderEntry(c, "Coin reward scale", cfg.bounty.rewardMultiplierPercent, 100, 0, 1000, "%",
                v -> cfg.bounty.rewardMultiplierPercent = v,
                "Scales every coin reward. 100 = unchanged, 50 = half, 0 = no coins."));
        e.add(new NumberEntry(c, "Max coin reward", cfg.bounty.maxCoinReward, 250, 0, 10_000_000,
                v -> cfg.bounty.maxCoinReward = v,
                "Hard cap on the coins one bounty can pay (after scaling). 0 = no cap."));
        e.add(new BoolEntry(c, "Player bounties", cfg.bounty.playerBounties, false,
                v -> cfg.bounty.playerBounties = v,
                "Let players post their own bounties at a Bounty Board.",
                "The reward is held until someone finishes the job, then paid to them."));
        e.add(new NumberEntry(c, "Bounties a player can post", cfg.bounty.playerPostLimit, 3, 1, 20,
                v -> cfg.bounty.playerPostLimit = v.intValue(),
                "How many open bounties one player can have on the board."));
        e.add(new NumberEntry(c, "Player bounty lifetime (hours)", cfg.bounty.playerPostHours, 24, 1, 720,
                v -> cfg.bounty.playerPostHours = v.intValue(),
                "How long a posted bounty stays up. If nobody finishes it, the reward goes back."));
        e.add(new BoolEntry(c, "PvP bounties", cfg.bounty.pvpBounties, false,
                v -> cfg.bounty.pvpBounties = v,
                "Let players put a bounty on another player. Needs Player bounties on.",
                "The hunter who takes it and kills that player gets the reward."));

        c = "Enchanter";
        e.add(new BoolEntry(c, "Enchanter enabled", cfg.enchanter.enabled, true,
                v -> cfg.enchanter.enabled = v,
                "The enchant/repair/extract/uncraft service NPC. Every payment is a SINK."));
        e.add(new NumberEntry(c, "Full repair cost", cfg.enchanter.repairFullCost, 60, 0, 1_000_000,
                v -> cfg.enchanter.repairFullCost = v.intValue(),
                "Coins to fully repair a 100%-damaged item; scales down with less damage."));
        e.add(new NumberEntry(c, "Enchant price - Common (per level)", cfg.enchanter.costCommon, 15, 0, 100_000,
                v -> cfg.enchanter.costCommon = v.intValue(),
                "Per-level price for common enchantments (Sharpness, Protection...)."));
        e.add(new NumberEntry(c, "Enchant price - Uncommon (per level)", cfg.enchanter.costUncommon, 25, 0, 100_000,
                v -> cfg.enchanter.costUncommon = v.intValue(),
                "Per-level price for uncommon enchantments."));
        e.add(new NumberEntry(c, "Enchant price - Rare (per level)", cfg.enchanter.costRare, 45, 0, 100_000,
                v -> cfg.enchanter.costRare = v.intValue(),
                "Per-level price for rare enchantments."));
        e.add(new NumberEntry(c, "Enchant price - Very Rare (per level)", cfg.enchanter.costVeryRare, 80, 0, 100_000,
                v -> cfg.enchanter.costVeryRare = v.intValue(),
                "Per-level price for very rare enchantments (Mending, Infinity...)."));
        e.add(new SliderEntry(c, "Global price multiplier", cfg.enchanter.costMultiplierPercent, 100, 1, 1000, "%",
                v -> cfg.enchanter.costMultiplierPercent = v,
                "Scales all enchantment purchase prices. 200 = double."));
        e.add(new SliderEntry(c, "Treasure price multiplier", cfg.enchanter.treasureMultiplierPercent, 200, 100, 1000, "%",
                v -> cfg.enchanter.treasureMultiplierPercent = v,
                "Extra multiplier on treasure enchantments (Mending etc.)."));
        e.add(new BoolEntry(c, "Sell treasure enchants", cfg.enchanter.allowTreasure, true,
                v -> cfg.enchanter.allowTreasure = v,
                "Whether Mending and other treasure enchantments can be bought at all."));
        e.add(new NumberEntry(c, "Extract base cost", cfg.enchanter.extractCost, 25, 0, 1_000_000,
                v -> cfg.enchanter.extractCost = v.intValue(),
                "Base coins to pull one enchantment off an item onto a book."));
        e.add(new SliderEntry(c, "Extract value charge", cfg.enchanter.extractValuePercent, 100, 0, 1000, "%",
                v -> cfg.enchanter.extractValuePercent = v,
                "Extract price = base + the enchant's purchase value × this percent.",
                "Keeps extraction from undercutting enchant prices (anti book-farm)."));
        e.add(new NumberEntry(c, "Uncraft fee", cfg.enchanter.uncraftCost, 30, 0, 1_000_000,
                v -> cfg.enchanter.uncraftCost = v.intValue(),
                "Coins to break an undamaged item back into its crafting parts."));

        c = "Gambling";
        e.add(new BoolEntry(c, "Gambling enabled", cfg.gambling.enabled, true,
                v -> cfg.gambling.enabled = v,
                "Slots + coin flip. Bets are a SINK, winnings a FAUCET; the house edge nets a sink."));
        e.add(new NumberEntry(c, "Minimum bet", cfg.gambling.minBet, 10, 1, 1_000_000_000,
                v -> cfg.gambling.minBet = v));
        e.add(new NumberEntry(c, "Maximum bet", cfg.gambling.maxBet, 1_000, 1, 1_000_000_000,
                v -> cfg.gambling.maxBet = v));
        e.add(new SliderEntry(c, "Slots house edge", cfg.gambling.slotsHouseEdgePercent, 22, 0, 90, "%",
                v -> cfg.gambling.slotsHouseEdgePercent = v,
                "The cut the house keeps. 22 = players get ~78% back over time.",
                "Payouts auto-scale to hit this edge no matter the reel odds."));
        e.add(new SliderEntry(c, "Coin flip payout", cfg.gambling.coinFlipPayoutPercent, 195, 100, 300, "%",
                v -> cfg.gambling.coinFlipPayoutPercent = v,
                "Percent of the bet returned on a win. 200 = fair double; below 200 is the house edge."));
        e.add(new NumberEntry(c, "Coin flip reveal (ticks)", cfg.gambling.coinFlipRevealTicks, 30, 0, 200,
                v -> cfg.gambling.coinFlipRevealTicks = v.intValue(),
                "How long the coin-flip block spins before the result shows. 20 ticks = 1 second."));

        c = "Raffle";
        e.add(new BoolEntry(c, "Raffle enabled", cfg.raffle.enabled, false,
                v -> cfg.raffle.enabled = v,
                "Players buy tickets into a shared pot; one weighted winner takes it all.",
                "The house cut on each ticket is a SINK; the pot is redistributed."));
        e.add(new NumberEntry(c, "Ticket price", cfg.raffle.ticketPrice, 100, 1, 1_000_000_000,
                v -> cfg.raffle.ticketPrice = v));
        e.add(new SliderEntry(c, "House cut", cfg.raffle.houseCutPercent, 20, 0, 100, "%",
                v -> cfg.raffle.houseCutPercent = v,
                "Percent of each ticket destroyed as the house cut (a SINK).",
                "The rest funds the prize pot."));
        e.add(new NumberEntry(c, "Max tickets per player", cfg.raffle.maxTicketsPerPlayer, 0, 0, 100_000,
                v -> cfg.raffle.maxTicketsPerPlayer = v.intValue(),
                "Cap per player per round. 0 = unlimited."));
        e.add(new NumberEntry(c, "Auto-draw interval (minutes)", cfg.raffle.drawIntervalMinutes, 1440, 0, 100_000,
                v -> cfg.raffle.drawIntervalMinutes = v.intValue(),
                "How often a winner is drawn automatically. 1440 = once a day.",
                "0 = manual only (/raffle draw)."));
        e.add(new BoolEntry(c, "Announce entries & winner", cfg.raffle.announce, true,
                v -> cfg.raffle.announce = v));
        e.add(new BoolEntry(c, "Allow ticket redemption", cfg.raffle.redeemEnabled, true,
                v -> cfg.raffle.redeemEnabled = v,
                "Let players turn in an old losing ticket for a few free entries.",
                "<5 entries → 1, <10 → 5, else 10; once per player per round."));

        c = "Crates";
        e.add(new BoolEntry(c, "Crates enabled", cfg.crate.enabled, true,
                v -> cfg.crate.enabled = v,
                "Crate blocks opened with coin-bought keys.",
                "Buying keys is a SINK; loot is defined per-crate in datapacks."));
        e.add(new NumberEntry(c, "Crate key price", cfg.crate.keyPrice, 500, 0, 1_000_000_000,
                v -> cfg.crate.keyPrice = v,
                "Coin cost of one Crate Key. Higher-tier crates need more keys."));

        c = "Loans";
        e.add(new BoolEntry(c, "Loans enabled", cfg.loan.enabled, false,
                v -> cfg.loan.enabled = v,
                "Players borrow coins (created) up to a cap and repay with interest.",
                "Interest is a SINK. Off by default - it creates money."));
        e.add(new NumberEntry(c, "Borrowing limit (max debt)", cfg.loan.maxDebt, 10_000, 0, 1_000_000_000,
                v -> cfg.loan.maxDebt = v));
        e.add(new BoolEntry(c, "Loans need treasury money", cfg.loan.needsTreasury, false,
                v -> cfg.loan.needsTreasury = v,
                "Loans come out of the treasury. If it has too little, the loan is refused.",
                "Needs Treasury enabled. Off: loans are paid the same as before."));
        e.add(new SliderEntry(c, "Interest per cycle", cfg.loan.interestPercentPerCycle, 5, 0, 100, "%",
                v -> cfg.loan.interestPercentPerCycle = v));
        e.add(new NumberEntry(c, "Interest interval (minutes)", cfg.loan.intervalMinutes, 1440, 1, 100_000,
                v -> cfg.loan.intervalMinutes = v.intValue(),
                "How often interest is applied. 1440 = once a day."));
        e.add(new BoolEntry(c, "Auto-collect from balance", cfg.loan.autoCollect, true,
                v -> cfg.loan.autoCollect = v,
                "Each cycle, pull any spare balance toward the debt before charging interest."));
        e.add(new NumberEntry(c, "Loan term (days)", cfg.loan.termDays, 7, 1, 365,
                v -> cfg.loan.termDays = v.intValue(),
                "How long a borrower has to repay before the loan goes overdue."));
        e.add(new SliderEntry(c, "Late fee", cfg.loan.lateFeePercent, 10, 0, 100, "%",
                v -> cfg.loan.lateFeePercent = v,
                "One-time penalty added to the debt the first cycle it is overdue."));
        e.add(new SliderEntry(c, "Overdue interest", cfg.loan.overdueInterestPercent, 20, 0, 100, "%",
                v -> cfg.loan.overdueInterestPercent = v,
                "Interest rate charged each cycle while a loan is past due (replaces the normal rate)."));
        e.add(new NumberEntry(c, "Debt ceiling (x borrowing limit)", cfg.loan.debtCeilingMultiplier, 3, 0, 100,
                v -> cfg.loan.debtCeilingMultiplier = v.intValue(),
                "Interest and fees stop once a debt reaches this many times the borrowing limit.",
                "Keeps a forgotten loan from growing forever. 0 = no ceiling."));
        e.add(new BoolEntry(c, "Loan requests", cfg.loan.requests, false,
                v -> cfg.loan.requests = v,
                "Players can ask for more coins or more days than a lender gives at once.",
                "The lender answers by letter: the faction founder, or admins for server loans."));
        e.add(new NumberEntry(c, "Days to answer a request", cfg.loan.requestDays, 3, 1, 60,
                v -> cfg.loan.requestDays = v.intValue(),
                "An application or offer with no answer by then ends, and the player gets a letter."));
        e.add(new NumberEntry(c, "Days to collect an approved loan", cfg.loan.collectDays, 7, 1, 60,
                v -> cfg.loan.collectDays = v.intValue(),
                "An approved loan letter nobody opens by then ends, and the coins go back to the lender."));

        c = "Shops";
        e.add(new BoolEntry(c, "Admin shops", cfg.shops.adminShops, true,
                v -> cfg.shops.adminShops = v,
                "Let operators turn one of their shops into an admin shop.",
                "Stock never runs out and nobody is paid."));
        e.add(new BoolEntry(c, "Restock timers", cfg.shops.restock, true,
                v -> cfg.shops.restock = v,
                "Let a listing refill its stock on a game or real-world clock."));
        e.add(new BoolEntry(c, "Per-player buy limits", cfg.shops.buyLimits, true,
                v -> cfg.shops.buyLimits = v,
                "Let a listing cap how much one player takes before the next reset."));
        e.add(new BoolEntry(c, "Shops buy from players", cfg.shops.sellToShops, true,
                v -> cfg.shops.sellToShops = v,
                "Let a listing set what the shop pays, so players can sell to it."));
        e.add(new BoolEntry(c, "Prices follow demand", cfg.shops.dynamicPricing, true,
                v -> cfg.shops.dynamicPricing = v,
                "Let prices drift up as people buy and settle back over time."));
        e.add(new NumberEntry(c, "Price sensitivity", cfg.shops.priceSensitivity, 4, 1, 100,
                v -> cfg.shops.priceSensitivity = v.intValue(),
                "How far one sale moves the price. Higher swings harder."));
        e.add(new SliderEntry(c, "Price floor", cfg.shops.priceFloorPercent, 25, 10, 100, "%",
                v -> cfg.shops.priceFloorPercent = v,
                "Prices never fall below this share of the set price."));
        e.add(new SliderEntry(c, "Price ceiling", cfg.shops.priceCeilingPercent, 400, 100, 1000, "%",
                v -> cfg.shops.priceCeilingPercent = v,
                "Prices never rise above this share of the set price."));
        e.add(new SliderEntry(c, "Settle speed", cfg.shops.priceSettlePercent, 2, 1, 50, "%",
                v -> cfg.shops.priceSettlePercent = v,
                "How fast a drifted price creeps back every ten seconds."));

        c = "Shop Rent";
        e.add(new BoolEntry(c, "Shop rent enabled", cfg.shopRent.enabled, false,
                v -> cfg.shopRent.enabled = v,
                "Charge open player-shops rent each cycle (a SINK).",
                "Paid from shop earnings first, then the owner's balance."));
        e.add(new NumberEntry(c, "Base rent per shop", cfg.shopRent.baseRent, 100, 0, 1_000_000_000,
                v -> cfg.shopRent.baseRent = v));
        e.add(new NumberEntry(c, "Rent per listing", cfg.shopRent.perListing, 0, 0, 1_000_000_000,
                v -> cfg.shopRent.perListing = v,
                "Extra rent per active listing, scaling with shop size."));
        e.add(new NumberEntry(c, "Interval (minutes)", cfg.shopRent.intervalMinutes, 1440, 1, 100_000,
                v -> cfg.shopRent.intervalMinutes = v.intValue(),
                "How often rent is charged. 1440 = once a day."));
        e.add(new NumberEntry(c, "Grace cycles before close", cfg.shopRent.graceCycles, 3, 0, 100,
                v -> cfg.shopRent.graceCycles = v.intValue(),
                "Cycles a frozen shop survives before auto-closing."));
        e.add(new BoolEntry(c, "Announce to owners", cfg.shopRent.announce, true,
                v -> cfg.shopRent.announce = v));

        c = "Wealth Tax";
        e.add(new BoolEntry(c, "Wealth tax enabled", cfg.wealthTax.enabled, false,
                v -> cfg.wealthTax.enabled = v,
                "A periodic SINK that taxes only the wealthy.",
                "Off by default - it's an aggressive lever."));
        e.add(new NumberEntry(c, "Threshold", cfg.wealthTax.threshold, 100_000, 0, Long.MAX_VALUE / 2,
                v -> cfg.wealthTax.threshold = v,
                "Only the balance ABOVE this is taxed.", "Players below it pay nothing."));
        e.add(new SliderEntry(c, "Rate (of excess)", cfg.wealthTax.ratePercent, 1, 0, 100, "%",
                v -> cfg.wealthTax.ratePercent = v,
                "Percent of the above-threshold amount removed each cycle."));
        e.add(new NumberEntry(c, "Interval (minutes)", cfg.wealthTax.intervalMinutes, 1440, 1, 100_000,
                v -> cfg.wealthTax.intervalMinutes = v.intValue(),
                "How often the tax runs. 1440 = once a day."));
        e.add(new BoolEntry(c, "Announce to taxed players", cfg.wealthTax.announce, true,
                v -> cfg.wealthTax.announce = v));

        c = "Savings Interest";
        e.add(new BoolEntry(c, "Savings interest enabled", cfg.savings.enabled, false,
                v -> cfg.savings.enabled = v,
                "Pay every account a small percent of its balance on a timer.",
                "A money FAUCET. Off by default - it creates money."));
        e.add(new SliderEntry(c, "Rate (of balance)", cfg.savings.ratePercent, 1, 0, 100, "%",
                v -> cfg.savings.ratePercent = v));
        e.add(new NumberEntry(c, "Interval (minutes)", cfg.savings.intervalMinutes, 1440, 1, 100_000,
                v -> cfg.savings.intervalMinutes = v.intValue(),
                "How often interest is paid. 1440 = once a day."));
        e.add(new NumberEntry(c, "Max per payout", cfg.savings.maxPerCycle, 1_000, 0, Long.MAX_VALUE / 2,
                v -> cfg.savings.maxPerCycle = v,
                "Cap on one payout to one account, so a huge balance cannot snowball. 0 = uncapped."));
        e.add(new BoolEntry(c, "Announce to paid players", cfg.savings.announce, true,
                v -> cfg.savings.announce = v));

        c = "Treasury";
        e.add(new BoolEntry(c, "Treasury enabled", cfg.treasury.enabled, false,
                v -> cfg.treasury.enabled = v,
                "Money that would vanish (taxes, fees, rent) goes to a server bank instead.",
                "Admins check and spend it with /eco treasury."));
        e.add(new BoolEntry(c, "Treasury is the house", cfg.treasury.collectGambling, false,
                v -> cfg.treasury.collectGambling = v,
                "Gambling bets go to the treasury, and wins are paid from it while it has enough.",
                "Off: gambling skips the treasury, the same as before."));
        e.add(new BoolEntry(c, "Pay rewards from treasury", cfg.treasury.fundRewards, false,
                v -> cfg.treasury.fundRewards = v,
                "Money the mod hands out (bounties, interest, loans, NPC rewards) comes from",
                "the treasury while it has enough. Off: that money is new."));

        c = "Factions";
        e.add(new BoolEntry(c, "Permanent membership", cfg.factions.permanentMembership, false,
                v -> cfg.factions.permanentMembership = v,
                "Players (ops too) can't leave or switch faction once they join.",
                "Disbanding still frees everyone. Ops can use /faction admin."));
        e.add(new BoolEntry(c, "Faction banks", cfg.factions.factionBanks, false,
                v -> cfg.factions.factionBanks = v,
                "Each faction gets a bank. Join fees go into it, members",
                "deposit at the faction NPC, founders and admins withdraw."));
        e.add(new BoolEntry(c, "Houses", cfg.factions.houses, false,
                v -> cfg.factions.houses = v,
                "Founders and admins can make Houses: small groups inside a faction.",
                "Off: nobody can make a new House. Houses that exist keep working."));
        e.add(new NumberEntry(c, "Max Houses per faction", cfg.factions.maxHouses, 5, 1, 20,
                v -> cfg.factions.maxHouses = v.intValue(),
                "How many Houses one faction can have."));

        c = "NPCs";
        e.add(new SelectEntry(c, "NPC crafting",
                new String[]{"OFF", "SINGLE_PLAYER", "EVERYWHERE"},
                new String[]{"Off", "Single player only", "Everywhere"},
                cfg.npcs.crafting, "OFF",
                v -> cfg.npcs.crafting = v,
                "Players craft a blank NPC from an armor stand and 4 emeralds.",
                "Single player also covers LAN worlds. Takes effect after /reload or a restart."));
        e.add(new NumberEntry(c, "Max NPCs per player", cfg.npcs.maxPerPlayer, 0, 0, 1000,
                v -> cfg.npcs.maxPerPlayer = v.intValue(),
                "How many NPCs one player can own at a time. 0 = no limit.",
                "Admins have no limit. LuckPerms: notchcurrency.npc.nolimit"));

        c = "NPC look";
        e.add(new BoolEntry(c, "Change the name", cfg.npcs.editName, true,
                v -> cfg.npcs.editName = v,
                "Owners rename their NPC.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.name"));
        e.add(new BoolEntry(c, "Change skin and model", cfg.npcs.editSkin, true,
                v -> cfg.npcs.editSkin = v,
                "Preset, player and web-link skins, models and mob disguises.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.skin"));
        e.add(new BoolEntry(c, "Change size and hitbox", cfg.npcs.editSize, true,
                v -> cfg.npcs.editSize = v,
                "Model size, body height and the hitbox.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.size"));
        e.add(new BoolEntry(c, "Change effects", cfg.npcs.editEffects, true,
                v -> cfg.npcs.editEffects = v,
                "Tint, fade, glowing and invisible.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.effects"));
        e.add(new BoolEntry(c, "Change the name plate and sign", cfg.npcs.editPlate, true,
                v -> cfg.npcs.editPlate = v,
                "Name plate, name height, talk bubble, floating text and subtitle.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.plate"));

        c = "NPC moves";
        e.add(new BoolEntry(c, "Change movement", cfg.npcs.editMovement, true,
                v -> cfg.npcs.editMovement = v,
                "Stationary, wander, follow, patrol, guard, schedules, avoid monsters, watch players.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.movement"));
        e.add(new BoolEntry(c, "Change fighting", cfg.npcs.editFighting, true,
                v -> cfg.npcs.editFighting = v,
                "Protect owner, fight monsters, Fight players, fight back and fight rivals.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.fighting"));

        c = "NPC role";
        e.add(new SelectEntry(c, "Roles owners can pick",
                new String[]{"ALL", "SHOP", "NONE"},
                new String[]{"All roles", "Shop only", "None"},
                cfg.npcs.roles, "ALL",
                v -> cfg.npcs.roles = v,
                "Shop only lets owners pick Shop or Basic.",
                "Admins can always pick. LuckPerms: notchcurrency.npc.role.<role>"));

        c = "NPC talk";
        e.add(new BoolEntry(c, "Change dialogue", cfg.npcs.editDialogue, true,
                v -> cfg.npcs.editDialogue = v,
                "Dialogue pages, quick lines, window or chat, and the goodbye line.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.dialogue"));
        e.add(new BoolEntry(c, "Change sounds and voice", cfg.npcs.editSounds, true,
                v -> cfg.npcs.editSounds = v,
                "The voice, its pitch and the sound slots.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.sounds"));

        c = "NPC pose";
        e.add(new BoolEntry(c, "Change poses and animations", cfg.npcs.editPoses, true,
                v -> cfg.npcs.editPoses = v,
                "Poses, the pose editor, idle style, animations and clips.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.poses"));
        e.add(new BoolEntry(c, "Move and turn the NPC", cfg.npcs.editMove, true,
                v -> cfg.npcs.editMove = v,
                "The Move and Rotate tool.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.move"));

        c = "NPC manage";
        e.add(new BoolEntry(c, "Change stats and abilities", cfg.npcs.editStats, true,
                v -> cfg.npcs.editStats = v,
                "Health, speed, protected, gravity, doors, visibility, boss bar and more.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.stats"));
        e.add(new BoolEntry(c, "Change equipment", cfg.npcs.editEquipment, true,
                v -> cfg.npcs.editEquipment = v,
                "What the NPC wears and holds.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.equipment"));
        e.add(new BoolEntry(c, "Change reactions", cfg.npcs.editReactions, true,
                v -> cfg.npcs.editReactions = v,
                "What the NPC does when things happen to it.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.reactions"));
        e.add(new BoolEntry(c, "Use presets and share codes", cfg.npcs.editPresets, true,
                v -> cfg.npcs.editPresets = v,
                "Loading one changes the whole NPC, so it also needs every other part on.",
                "Admins can always do this. LuckPerms: notchcurrency.npc.edit.presets"));

        c = "Cosmetics";
        e.add(new BoolEntry(c, "Cosmetics shop enabled", cfg.cosmetic.enabled, true,
                v -> cfg.cosmetic.enabled = v,
                "The cosmetics shop NPC. Offers are datapack-driven - see",
                "data/notchcurrency/cosmetics/*.json. Buying is a coin SINK."));

        c = "Waystone Fee";
        e.add(new BoolEntry(c, "Waystone fee enabled", cfg.waystone.enabled, false,
                v -> cfg.waystone.enabled = v,
                "Charge a coin SINK to teleport via a Waystone. Needs the Waystones mod installed."));
        e.add(new NumberEntry(c, "Teleport fee", cfg.waystone.fee, 50, 0, 1_000_000,
                v -> cfg.waystone.fee = v.intValue(),
                "Coins for a normal same-dimension waystone teleport."));
        e.add(new NumberEntry(c, "Dimensional fee", cfg.waystone.dimensionalFee, 200, 0, 1_000_000,
                v -> cfg.waystone.dimensionalFee = v.intValue(),
                "Coins for a teleport that crosses dimensions."));
        e.add(new BoolEntry(c, "Announce fee", cfg.waystone.announce, true,
                v -> cfg.waystone.announce = v,
                "Tell the player how much they paid after each teleport."));

        c = "Trading";
        e.add(new BoolEntry(c, "Live trading", cfg.trade.live, true,
                v -> cfg.trade.live = v,
                "Players swap items and coins in a shared window, with /trade or the Mailbox.",
                "Off: /trade and the Mailbox Trade button stop. Offline trade offers still work."));

        c = "Audit Log";
        e.add(new BoolEntry(c, "Write audit file", cfg.ledger.fileLogEnabled, true,
                v -> cfg.ledger.fileLogEnabled = v,
                "Log every transaction to <world>/notchcurrency/ledger/."));
        e.add(new BoolEntry(c, "Discord webhook", cfg.ledger.webhookEnabled, false,
                v -> cfg.ledger.webhookEnabled = v,
                "Mirror admin-relevant events to a Discord webhook."));
        e.add(new StringEntry(c, "Webhook URL", cfg.ledger.webhookUrl, "", 256,
                v -> cfg.ledger.webhookUrl = v,
                "Paste a Discord channel webhook URL. Leave blank to disable."));
        e.add(new NumberEntry(c, "Webhook large-txn threshold", cfg.ledger.webhookLargeTxnThreshold,
                10_000, 0, Long.MAX_VALUE / 2,
                v -> cfg.ledger.webhookLargeTxnThreshold = v,
                "Transactions at or above this amount also post to the webhook.",
                "0 = never post by size (admin actions still post)."));

        c = "Balloon Crates";
        e.add(new BoolEntry(c, "Weekly waves", cfg.balloon.enabled, false,
                v -> cfg.balloon.enabled = v,
                "Off means no balloons at all, which is how a world starts.",
                "Set the area below before turning this on."));
        e.add(new BoolEntry(c, "Announce spawns", cfg.balloon.announce, true,
                v -> cfg.balloon.announce = v));
        e.add(new NumberEntry(c, "Spawn count per wave", cfg.balloon.perDay, 3, 0, 100,
                v -> cfg.balloon.perDay = v.intValue(),
                "How many balloon crates spawn each wave."));
        e.add(new BoolEntry(c, "One per player too", cfg.balloon.perPlayer, false,
                v -> cfg.balloon.perPlayer = v,
                "When a wave fires, everybody online also gets one above them.",
                "Nothing spawns for a player with no room overhead."));
        e.add(new BoolEntry(c, "Only inside the area", cfg.balloon.playerInAreaOnly, false,
                v -> cfg.balloon.playerInAreaOnly = v,
                "On: only players standing in the balloon area get their own."));
        e.add(new NumberEntry(c, "Player balloon height", cfg.balloon.playerHeight, 40, 5, 200,
                v -> cfg.balloon.playerHeight = v.intValue(),
                "How far above a player their own balloon appears."));
        e.add(new NumberEntry(c, "Player balloon spread", cfg.balloon.playerSpread, 12, 1, 64,
                v -> cfg.balloon.playerSpread = v.intValue(),
                "How far to the side it can drift from directly overhead."));
        e.add(new NumberEntry(c, "Center X", cfg.balloon.centerX, 0, -30_000_000, 30_000_000,
                v -> cfg.balloon.centerX = v.intValue()));
        e.add(new NumberEntry(c, "Center Y", cfg.balloon.centerY, 80, -64, 320,
                v -> cfg.balloon.centerY = v.intValue()));
        e.add(new NumberEntry(c, "Center Z", cfg.balloon.centerZ, 0, -30_000_000, 30_000_000,
                v -> cfg.balloon.centerZ = v.intValue()));
        e.add(new NumberEntry(c, "Spawn radius", cfg.balloon.radius, 25, 1, 10_000,
                v -> cfg.balloon.radius = v.intValue()));
        e.add(new NumberEntry(c, "Min Y", cfg.balloon.minY, 110, -64, 320,
                v -> cfg.balloon.minY = v.intValue()));
        e.add(new NumberEntry(c, "Max Y", cfg.balloon.maxY, 150, -64, 320,
                v -> cfg.balloon.maxY = v.intValue()));

        c = "Golden Cache";
        e.add(new BoolEntry(c, "Spawn under oaks", cfg.cache.naturalSpawns, true,
                v -> cfg.cache.naturalSpawns = v,
                "Caches are hidden under oaks as the world is explored.",
                "Off means they only appear where an admin puts one."));
        e.add(new NumberEntry(c, "Waiting at once", cfg.cache.maxOutstanding, 1, 1, 64,
                v -> cfg.cache.maxOutstanding = v.intValue(),
                "How many unopened caches may exist in the world at a time.",
                "At one, exploring faster finds the one that exists sooner",
                "rather than creating more."));
        e.add(new NumberEntry(c, "Odds (1 in N chunks)", cfg.cache.naturalOneIn, 3000, 2, 1_000_000,
                v -> cfg.cache.naturalOneIn = v.intValue(),
                "One chunk in this many hides a cache. Higher is rarer.",
                "Only chunks with an oak in them can win, so the real",
                "number placed is lower than this suggests."));
        e.add(new BoolEntry(c, "Announce spawns", cfg.cache.announce, true,
                v -> cfg.cache.announce = v,
                "Admin-placed caches only. Ones that spawn under oaks are never announced."));
        e.add(new NumberEntry(c, "Cooldown (minutes)", cfg.cache.cooldownMinutes, 60, 0, 100_000,
                v -> cfg.cache.cooldownMinutes = v.intValue()));
        e.add(new NumberEntry(c, "Currency stacks (min)", cfg.cache.currencyStacksMin, 1, 0, 27,
                v -> cfg.cache.currencyStacksMin = v.intValue()));
        e.add(new NumberEntry(c, "Currency stacks (max)", cfg.cache.currencyStacksMax, 3, 0, 27,
                v -> cfg.cache.currencyStacksMax = v.intValue()));
        e.add(new NumberEntry(c, "Coins per stack (min)", cfg.cache.currencyPerStackMin, 100, 1, 1_000_000,
                v -> cfg.cache.currencyPerStackMin = v.intValue()));
        e.add(new NumberEntry(c, "Coins per stack (max)", cfg.cache.currencyPerStackMax, 250, 1, 1_000_000,
                v -> cfg.cache.currencyPerStackMax = v.intValue()));

        return e;
    }

    private static void openBalanceMover(NotchConfig cfg, SelectEntry spot, NumberEntry x, NumberEntry y) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        mc.setScreen(new BalanceHudScreen(net.fugginbeenus.notchcurrency.compat.Render.currentScreen(),
                new BalanceHudScreen.Target() {
                    @Override public String anchor() { return spot.value(); }
                    @Override public int offsetX() { return (int) x.value; }
                    @Override public int offsetY() { return (int) y.value; }
                    @Override public void save(String anchor, int offsetX, int offsetY) {
                        spot.select(anchor);
                        x.set(offsetX);
                        y.set(offsetY);
                        spot.commit();
                        x.commit();
                        y.commit();
                        NotchConfigIO.save(cfg);
                    }
                }));
    }
}
