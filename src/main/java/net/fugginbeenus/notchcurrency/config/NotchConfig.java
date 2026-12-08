package net.fugginbeenus.notchcurrency.config;

public final class NotchConfig {
    public Balloon balloon = new Balloon();
    public Cache   cache   = new Cache();
    public Ledger  ledger  = new Ledger();
    public WealthTax wealthTax = new WealthTax();
    public Savings savings = new Savings();
    public ShopRent shopRent = new ShopRent();
    public Shops shops = new Shops();
    public Raffle raffle = new Raffle();
    public Bounty bounty = new Bounty();
    public Crate crate = new Crate();
    public Loan loan = new Loan();
    public Gambling gambling = new Gambling();
    public Enchanter enchanter = new Enchanter();
    public Currency currency = new Currency();
    public Waystone waystone = new Waystone();
    public Cosmetic cosmetic = new Cosmetic();
    public Hud hud = new Hud();
    public VillagerTrades villagerTrades = new VillagerTrades();
    public Treasury treasury = new Treasury();
    public Factions factions = new Factions();
    public Npcs npcs = new Npcs();
    public Text text = new Text();
    public Trade trade = new Trade();

    public static final class Trade {
        public boolean live = true;
    }

    public static final class Text {
        public boolean tags = true;
    }

    public static final class Npcs {
        public String crafting = "OFF";
        public int maxPerPlayer = 0;
        public String roles = "ALL";
        public boolean editName = true;
        public boolean editSkin = true;
        public boolean editSize = true;
        public boolean editEffects = true;
        public boolean editPlate = true;
        public boolean editMovement = true;
        public boolean editFighting = true;
        public boolean editDialogue = true;
        public boolean editSounds = true;
        public boolean editPoses = true;
        public boolean editMove = true;
        public boolean editStats = true;
        public boolean editEquipment = true;
        public boolean editReactions = true;
        public boolean editPresets = true;
    }

    public static final class Treasury {
        public boolean enabled = false;
        public boolean collectGambling = false;
        public boolean fundRewards = false;
    }

    public static final class Factions {
        public boolean permanentMembership = false;
        public boolean factionBanks = false;
        public boolean houses = false;
        public int maxHouses = 5;
    }

    public static final class VillagerTrades {
        public boolean enabled = true;
        public int chancePercent = 10;
        public int coinsPerEmerald = 3;
    }

    public static final class Hud {
        public boolean balanceShow = true;
        public String balanceAnchor = "AUTO";
        public int balanceX = 0;
        public int balanceY = 0;
        public boolean balanceAllowed = true;
        public String bountyTrackerCorner = "TOP_RIGHT";
        public int bountyTrackerX = 6;
        public int bountyTrackerY = 40;
        public int bountyTrackerScale = 60;
        public int bountyTrackerOpacity = 25;
        public String bountyTrackerTextColour = "FFFFFF";
        public String bountyTrackerBackColour = "000000";
        public String bountyTrackerDoneColour = "55BB55";
        public boolean bountyTrackerShowBar = true;
        public boolean bountyTrackerWrap = true;
    }

    public static final class Cosmetic {
        public boolean enabled = true;
    }

    public static final class Waystone {
        public boolean enabled = false;
        public int fee = 50;
        public int dimensionalFee = 200;
        public boolean announce = true;
    }

    public static final class Currency {
        public String itemName = "";
        public long payConfirmAbove = 10_000L;
        public long startingBalance = 0L;
    }

    public static final class Enchanter {
        public boolean enabled = true;
        public int repairFullCost = 60;
        public int costMultiplierPercent = 100;
        public int costCommon = 15;
        public int costUncommon = 25;
        public int costRare = 45;
        public int costVeryRare = 80;
        public int treasureMultiplierPercent = 200;
        public int extractCost = 25;
        public int extractValuePercent = 100;
        public boolean allowTreasure = true;
        public int uncraftCost = 30;
    }

    public static final class Gambling {
        public boolean enabled = true;
        public long minBet = 10L;
        public long maxBet = 1_000L;
        public int slotsHouseEdgePercent = 22;
        public int coinFlipPayoutPercent = 195;
        public int coinFlipRevealTicks = 30;
    }

    public static final class Loan {
        public boolean enabled = false;
        public long maxDebt = 10_000L;
        public int interestPercentPerCycle = 5;
        public int intervalMinutes = 1440;
        public boolean autoCollect = true;
        public int termDays = 7;
        public int lateFeePercent = 10;
        public int overdueInterestPercent = 20;
        public int debtCeilingMultiplier = 3;
        public boolean needsTreasury = false;
        public boolean requests = false;
        public int requestDays = 3;
        public int collectDays = 7;
    }

    public static final class Crate {
        public boolean enabled = true;
        public long keyPrice = 500L;
    }

    public static final class Bounty {
        public boolean enabled = true;
        public boolean villageBoards = true;
        public int activeCount = 5;
        public int takeLimit = 3;
        public int durationMinutes = 30;
        public int rewardMultiplierPercent = 100;
        public long maxCoinReward = 250;
        public boolean playerBounties = false;
        public int playerPostLimit = 3;
        public int playerPostHours = 24;
        public boolean pvpBounties = false;
    }

    public static final class Raffle {
        public boolean enabled = false;
        public long ticketPrice = 100L;
        public int houseCutPercent = 20;
        public int maxTicketsPerPlayer = 0;
        public int drawIntervalMinutes = 1440;
        public boolean announce = true;
        public boolean redeemEnabled = true;
    }

    public static final class Shops {
        public boolean adminShops = true;
        public boolean restock = true;
        public boolean buyLimits = true;
        public boolean sellToShops = true;
        public boolean dynamicPricing = true;
        public int priceSensitivity = 4;
        public int priceFloorPercent = 25;
        public int priceCeilingPercent = 400;
        public int priceSettlePercent = 2;
    }

    public static final class ShopRent {
        public boolean enabled = false;
        public long baseRent = 100L;
        public long perListing = 0L;
        public int intervalMinutes = 1440;
        public int graceCycles = 3;
        public boolean announce = true;
    }

    public static final class WealthTax {
        public boolean enabled = false;
        public long threshold = 100_000L;
        public int ratePercent = 1;
        public int intervalMinutes = 1440;
        public boolean announce = true;
    }

    public static final class Savings {
        public boolean enabled = false;
        public int ratePercent = 1;
        public int intervalMinutes = 1440;
        public long maxPerCycle = 1_000L;
        public boolean announce = true;
    }

    public static final class Ledger {
        public boolean fileLogEnabled = true;
        public boolean webhookEnabled = false;
        public String webhookUrl = "";
        public long webhookLargeTxnThreshold = 10_000L;
    }

    public static final class Balloon {

        public boolean enabled = false;

        public int centerX = 0;
        public int centerY = 80;
        public int centerZ = 0;
        public int radius  = 25;
        public int minY = 110;
        public int maxY = 150;
        public int perDay = 3;
        public boolean announce = true;
        public boolean perPlayer = false;
        public boolean playerInAreaOnly = false;
        public int playerHeight = 40;
        public int playerSpread = 12;
        public long windowStart = 1000;
        public long windowEnd   = 2000;
    }

    public static final class Cache {
        public boolean announce = true;
        public int     cooldownMinutes = 60;
        public boolean naturalSpawns = true;
        public int     naturalOneIn = 3000;
        public int     maxOutstanding = 1;
        public int currencyStacksMin = 1;
        public int currencyStacksMax = 3;
        public int currencyPerStackMin = 100;
        public int currencyPerStackMax = 250;
    }

    public int auctionListingFeeFlat = 0;
    public int auctionListingFeePercent = 0;
    public int auctionListingFeeMax = 0;
    public int auctionSaleTaxPercent = 0;
    public int auctionSaleTaxMax = 0;
    public boolean mobCoinDrops = true;
}
