package dev.worldgen.aaer.registry;

import dev.worldgen.aaer.AAER;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

import java.util.Map;

import static java.util.Map.entry;

public interface AAERLootModifications {
    Map<ResourceKey<LootTable>, String> LOOT_ADDONS = Map.ofEntries(
        entry(key(AAER.idVanilla("entity/elder_guardian")), "elder_guardian"),
        entry(BuiltInLootTables.ANCIENT_CITY, "ancient_city"),
        entry(BuiltInLootTables.SIMPLE_DUNGEON, "dungeon"),
        entry(BuiltInLootTables.JUNGLE_TEMPLE, "jungle_temple"),
        entry(BuiltInLootTables.ABANDONED_MINESHAFT, "mineshaft"),
        entry(BuiltInLootTables.NETHER_BRIDGE, "nether_fortress"),
        entry(BuiltInLootTables.UNDERWATER_RUIN_BIG, "ocean_ruins"),
        entry(BuiltInLootTables.UNDERWATER_RUIN_SMALL, "ocean_ruins"),
        entry(BuiltInLootTables.PILLAGER_OUTPOST, "pillager_outpost"),
        entry(BuiltInLootTables.RUINED_PORTAL, "ruined_portal"),
        entry(BuiltInLootTables.STRONGHOLD_CORRIDOR, "stronghold/corridor"),
        entry(BuiltInLootTables.STRONGHOLD_CROSSING, "stronghold/crossing"),
        entry(BuiltInLootTables.STRONGHOLD_LIBRARY, "stronghold/library"),
        entry(BuiltInLootTables.TRIAL_CHAMBERS_SUPPLY, "trial_chamber_supply"),
        entry(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_OMINOUS_RARE, "ominous_vault_rare"),
        entry(BuiltInLootTables.WOODLAND_MANSION, "woodland_mansion")
    );


    static void init() {
        LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
            if (LOOT_ADDONS.containsKey(key)) {
                withAddon(builder, LOOT_ADDONS.get(key));
            }
        });

        LootTableEvents.MODIFY_DROPS.register((lootTable, context, items) -> {
            if (
                lootTable.unwrapKey().isPresent() &&
                LOOT_ADDONS.containsKey(lootTable.unwrapKey().get()) &&
                !lootTable.is(BuiltInLootTables.TRIAL_CHAMBERS_REWARD_OMINOUS_RARE)
            ) {
                items.removeIf(stack -> stack.is(Items.ENCHANTED_BOOK) && !stack.has(AAERComponents.MARKER));
                items.forEach(stack -> stack.remove(AAERComponents.MARKER));
            }
        });
    }

    private static void withAddon(LootTable.Builder builder, String name) {
        builder.withPool(LootPool.lootPool().add(
            NestedLootTable.lootTableReference(key(AAER.id("addon/" + name)))
        ));
    }

    private static ResourceKey<LootTable> key(ResourceLocation id) {
        return ResourceKey.create(Registries.LOOT_TABLE, id);
    }
}
