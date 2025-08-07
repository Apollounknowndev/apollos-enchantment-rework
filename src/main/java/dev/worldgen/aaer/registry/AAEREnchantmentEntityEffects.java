package dev.worldgen.aaer.registry;

import dev.worldgen.aaer.AAER;
import dev.worldgen.aaer.enchantment.ApplyToNearbyEntitiesEffect;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public interface AAEREnchantmentEntityEffects {
    static void init() {
        Registry.register(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, AAER.id("apply_to_nearby_entities"), ApplyToNearbyEntitiesEffect.CODEC);
    }
}
