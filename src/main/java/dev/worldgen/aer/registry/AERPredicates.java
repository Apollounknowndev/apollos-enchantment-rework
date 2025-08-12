package dev.worldgen.aer.registry;

import dev.worldgen.aer.AER;
import dev.worldgen.aer.loot.EntityHealthCondition;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public interface AERPredicates {
    static void init() {
        Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, AER.id("entity_health"), EntityHealthCondition.TYPE);
    }
}
