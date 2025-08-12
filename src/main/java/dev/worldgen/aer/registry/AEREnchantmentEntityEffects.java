package dev.worldgen.aer.registry;

import dev.worldgen.aer.AER;
import dev.worldgen.aer.enchantment.ApplyToNearbyEntitiesEffect;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public interface AEREnchantmentEntityEffects {
    static void init() {
        Registry.register(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, AER.id("apply_to_nearby_entities"), ApplyToNearbyEntitiesEffect.CODEC);
    }
}
