package dev.worldgen.aaer.registry;

import dev.worldgen.aaer.AAER;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;

import java.util.List;
import java.util.function.UnaryOperator;

public interface AAERComponents {
    UnaryOperator<DataComponentType.Builder<Unit>> UNIT_BUILDER = builder -> builder.persistent(Unit.CODEC);

    // Data
    DataComponentType<Unit> MARKER = data("marker", UNIT_BUILDER);

    // Enchantment effect
    DataComponentType<Unit> PREVENTS_CROP_TRAMPLING = enchantment("prevents_crop_trampling", UNIT_BUILDER);
    DataComponentType<ResourceLocation> STORED_ICON = enchantment("stored_icon", builder -> builder.persistent(ResourceLocation.CODEC));

    static void init() {

    }

    private static <T> DataComponentType<T> data(String name, UnaryOperator<DataComponentType.Builder<T>> operator) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, AAER.id(name), operator.apply(new DataComponentType.Builder<>()).build());
    }

    private static <T> DataComponentType<T> enchantment(String name, UnaryOperator<DataComponentType.Builder<T>> operator) {
        return Registry.register(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, AAER.id(name), operator.apply(new DataComponentType.Builder<>()).build());
    }
}
