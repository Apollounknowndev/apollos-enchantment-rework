package dev.worldgen.aaer.registry;

import dev.worldgen.aaer.AAER;
import dev.worldgen.aaer.loot.EntityHealthCondition;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public interface AAERPredicates {
    static void init() {
        Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, AAER.id("entity_health"), EntityHealthCondition.TYPE);
    }
}
