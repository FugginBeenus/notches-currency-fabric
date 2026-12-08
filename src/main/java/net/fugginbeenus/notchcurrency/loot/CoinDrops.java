package net.fugginbeenus.notchcurrency.loot;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fugginbeenus.notchcurrency.compat.Reg;
import net.fugginbeenus.notchcurrency.config.NotchConfigIO;
import net.fugginbeenus.notchcurrency.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
//? if >=26.3 {
/*import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
*///?} else {
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
//?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CoinDrops {

    private static final Logger LOGGER = LoggerFactory.getLogger("NotchCurrency-CoinDrops");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("notchcurrency").resolve("coin_drops.json");
    private static final int MAX_COINS = 10_000;
    private static final String DEFAULT = """
            {
              "help": [
                "This list sets which mobs drop coins when they die.",
                "mob: the mob id, like minecraft:wither. Mobs from other mods work too.",
                "loot_table: use this in place of mob to put coins in any loot table, like minecraft:chests/simple_dungeon.",
                "chance: the chance in percent, from 0 to 100. Decimals are OK, like 0.5.",
                "min and max: how many coins drop.",
                "After you change this file, run /reload or restart the world.",
                "The Mob coin drops switch in the config turns all of these off.",
                "Delete this file to get the default list back."
              ],
              "drops": [
                { "mob": "minecraft:wither", "chance": 5, "min": 1, "max": 3 },
                { "mob": "minecraft:warden", "chance": 5, "min": 1, "max": 3 },
                { "mob": "minecraft:elder_guardian", "chance": 5, "min": 1, "max": 3 },
                { "mob": "minecraft:evoker", "chance": 3, "min": 1, "max": 2 },
                { "mob": "minecraft:piglin_brute", "chance": 3, "min": 1, "max": 2 }
              ]
            }
            """;

    private record Drop(float chance, int min, int max) {}

    private static Map<ResourceLocation, List<Drop>> drops = Map.of();
    private static String readStamp = "";

    private CoinDrops() {}

    public static void init() {
        writeDefaultIfMissing();
        //? if >=26.1 {
        /*LootTableEvents.MODIFY.register((key, table, source, registries) -> addPools(key.location(), table));
        *///?} elif >=1.21 {
        /*LootTableEvents.MODIFY.register((key, table, source) -> addPools(key.location(), table));
        *///?} else {
        LootTableEvents.MODIFY.register((resourceManager, lootManager, id, table, source) -> addPools(id, table));
        //?}
    }

    private static void addPools(ResourceLocation id, LootTable.Builder table) {
        if (!NotchConfigIO.get().mobCoinDrops) return;
        List<Drop> list = current().get(id);
        if (list == null) return;
        for (Drop drop : list) {
            table.withPool(LootPool.lootPool()
                    .when(LootItemRandomChanceCondition.randomChance(drop.chance()))
                    .add(LootItem.lootTableItem(ModItems.NOTCH_COIN))
                    //? if >=26.3 {
                    /*.apply(SetItemCountFunction.setCount(ContextIntProviders.between(drop.min(), drop.max()))));
                    *///?} else {
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(drop.min(), drop.max()))));
                    //?}
        }
    }

    private static synchronized Map<ResourceLocation, List<Drop>> current() {
        String stamp = stamp();
        if (!stamp.equals(readStamp)) {
            readStamp = stamp;
            drops = read();
        }
        return drops;
    }

    private static String stamp() {
        try {
            BasicFileAttributes attrs = Files.readAttributes(FILE, BasicFileAttributes.class);
            return attrs.lastModifiedTime() + "/" + attrs.size();
        } catch (IOException e) {
            return "missing";
        }
    }

    private static Map<ResourceLocation, List<Drop>> read() {
        writeDefaultIfMissing();
        Map<ResourceLocation, List<Drop>> out = new HashMap<>();
        JsonElement list;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
            list = root.get("drops");
            if (list == null || !list.isJsonArray()) throw new IllegalStateException("it has no \"drops\" list");
        } catch (Exception e) {
            LOGGER.warn("No mob drops coins, because coin_drops.json is not valid: {}", e.getMessage());
            return out;
        }
        int number = 0;
        for (JsonElement element : list.getAsJsonArray()) {
            number++;
            try {
                JsonObject entry = element.getAsJsonObject();
                ResourceLocation table = tableOf(entry);
                float chance = entry.has("chance") ? entry.get("chance").getAsFloat() : 100.0F;
                if (!(chance > 0.0F)) continue;
                int min = Math.min(MAX_COINS, Math.max(1, entry.has("min") ? entry.get("min").getAsInt() : 1));
                int max = Math.min(MAX_COINS, Math.max(min, entry.has("max") ? entry.get("max").getAsInt() : min));
                out.computeIfAbsent(table, key -> new ArrayList<>())
                        .add(new Drop(Math.min(chance, 100.0F) / 100.0F, min, max));
            } catch (Exception e) {
                LOGGER.warn("coin_drops.json: drop {} skipped: {}", number, e.getMessage());
            }
        }
        LOGGER.info("Coin drops: {} loot tables can drop coins", out.size());
        return out;
    }

    private static ResourceLocation tableOf(JsonObject entry) {
        if (entry.has("loot_table")) return Reg.parse(clean(entry.get("loot_table").getAsString()));
        if (!entry.has("mob")) throw new IllegalArgumentException("it needs a mob or a loot_table");
        ResourceLocation mob = Reg.parse(clean(entry.get("mob").getAsString()));
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(mob)) {
            throw new IllegalArgumentException("there is no mob called " + mob);
        }
        return Reg.id(mob.getNamespace(), "entities/" + mob.getPath());
    }

    private static String clean(String id) {
        return id.trim().toLowerCase(Locale.ROOT);
    }

    private static void writeDefaultIfMissing() {
        if (Files.exists(FILE)) return;
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, DEFAULT, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not write coin_drops.json: {}", e.getMessage());
        }
    }
}
