package dev.worldgen.aer.registry;

import dev.worldgen.aer.AER;
import dev.worldgen.aer.loot.EnchantFunction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

public interface AERItemModifiers {
    LootItemFunctionType<EnchantFunction> ENCHANT = Registry.register(
        BuiltInRegistries.LOOT_FUNCTION_TYPE,
        AER.id("enchant"),
        new LootItemFunctionType<>(EnchantFunction.CODEC)
    );

    static void init() {
    }
}
