package dev.worldgen.aaer.registry;

import dev.worldgen.aaer.AAER;
import dev.worldgen.aaer.loot.EnchantFunction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

public interface AAERItemModifiers {
    LootItemFunctionType<EnchantFunction> ENCHANT = Registry.register(
        BuiltInRegistries.LOOT_FUNCTION_TYPE,
        AAER.id("enchant"),
        new LootItemFunctionType<>(EnchantFunction.CODEC)
    );

    static void init() {
    }
}
