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

public interface AAERLootModifications {
    ResourceKey<LootTable> ELDER_GUARDIAN = key("addon/elder_guardian");
    ResourceKey<LootTable> ANCIENT_CITY = key("addon/ancient_city");

    static void init() {
        LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
            if (key.location().equals(ResourceLocation.withDefaultNamespace("entities/elder_guardian"))) {
                builder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(ELDER_GUARDIAN)));
            } else if (key.equals(BuiltInLootTables.ANCIENT_CITY)) {
                builder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(ANCIENT_CITY)));
            }
        });

        LootTableEvents.MODIFY_DROPS.register((lootTable, context, items) -> {
            if (lootTable.is(BuiltInLootTables.ANCIENT_CITY)) {
                items.removeIf(stack -> stack.is(Items.ENCHANTED_BOOK) && !stack.has(AAERComponents.MARKER));
                items.forEach(stack -> stack.remove(AAERComponents.MARKER));
            }
        });
    }

    private static ResourceKey<LootTable> key(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, AAER.id(name));
    }
}
