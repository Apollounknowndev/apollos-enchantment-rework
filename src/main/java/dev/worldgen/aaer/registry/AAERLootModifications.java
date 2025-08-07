package dev.worldgen.aaer.registry;

import dev.worldgen.aaer.AAER;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;

public interface AAERLootModifications {
    static void init() {
        LootTableEvents.MODIFY.register((key, builder, source, registries) -> {
            if (key.location().equals(AAER.idVanilla("entities/elder_guardian"))) {
                withAddon(builder, "elder_guardian");
            } else if (key.equals(BuiltInLootTables.ANCIENT_CITY)) {
                withAddon(builder, "ancient_city");
            } else if (key.equals(BuiltInLootTables.RUINED_PORTAL)) {
                withAddon(builder, "ruined_portal");
            }
        });

        LootTableEvents.MODIFY_DROPS.register((lootTable, context, items) -> {
            if (lootTable.is(BuiltInLootTables.ANCIENT_CITY)) {
                items.removeIf(stack -> stack.is(Items.ENCHANTED_BOOK) && !stack.has(AAERComponents.MARKER));
                items.forEach(stack -> stack.remove(AAERComponents.MARKER));
            }
        });
    }

    private static void withAddon(LootTable.Builder builder, String name) {
        builder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(key("addon/" + name))));
    }

    private static ResourceKey<LootTable> key(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, AAER.id(name));
    }
}
