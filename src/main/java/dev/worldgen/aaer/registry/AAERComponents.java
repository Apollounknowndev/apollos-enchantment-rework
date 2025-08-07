package dev.worldgen.aaer.registry;

import dev.worldgen.aaer.AAER;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.function.UnaryOperator;

public interface AAERComponents {
    UnaryOperator<DataComponentType.Builder<Unit>> UNIT_BUILDER = builder -> builder.persistent(Unit.CODEC);

    // Data
    DataComponentType<Unit> MARKER = data("marker", UNIT_BUILDER);

    // Enchantment effect
    DataComponentType<Unit> PREVENTS_CROP_TRAMPLING = enchantment("prevents_crop_trampling", UNIT_BUILDER);

    DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> BLOCKING_DISABLED_SECONDS = enchantment("blocking_disabled_seconds", builder ->
        builder.persistent(ConditionalEffect.codec(EnchantmentValueEffect.CODEC, LootContextParamSets.ENCHANTED_ENTITY).listOf())
    );

    DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> PROJECTILE_UNCERTAINTY = enchantment("projectile_uncertainty", builder ->
        builder.persistent(ConditionalEffect.codec(EnchantmentValueEffect.CODEC, LootContextParamSets.ENCHANTED_ENTITY).listOf())
    );

    DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> KNOCKBACK = enchantment("knockback", builder ->
        builder.persistent(ConditionalEffect.codec(EnchantmentValueEffect.CODEC, LootContextParamSets.ENCHANTED_DAMAGE).listOf())
    );

    DataComponentType<List<ResourceLocation>> STORED_ICONS = enchantment("stored_icons", builder ->
        builder.persistent(ExtraCodecs.compactListCodec(ResourceLocation.CODEC))
    );

    static void init() {

    }

    private static <T> DataComponentType<T> data(String name, UnaryOperator<DataComponentType.Builder<T>> operator) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, AAER.id(name), operator.apply(new DataComponentType.Builder<>()).build());
    }

    private static <T> DataComponentType<T> enchantment(String name, UnaryOperator<DataComponentType.Builder<T>> operator) {
        return Registry.register(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, AAER.id(name), operator.apply(new DataComponentType.Builder<>()).build());
    }
}
