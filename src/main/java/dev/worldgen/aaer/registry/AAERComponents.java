package dev.worldgen.aaer.registry;

import dev.worldgen.aaer.AAER;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Unit;

import java.util.function.UnaryOperator;

public interface AAERComponents {
    DataComponentType<Unit> MARKER = register("marker", builder -> builder.persistent(Unit.CODEC));

    static void init() {

    }

    private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> operator) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, AAER.id(name), operator.apply(new DataComponentType.Builder<>()).build());
    }
}
