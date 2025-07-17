package dev.worldgen.aaer.registry;

import dev.worldgen.aaer.AAER;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;

public interface AAERTags {
    TagKey<Enchantment> TREASURE = of(Registries.ENCHANTMENT, "treasure");
    TagKey<Enchantment> REMOVED = of(Registries.ENCHANTMENT, "removed");

    private static <T> TagKey<T> of(ResourceKey<Registry<T>> registry, String name) {
        return TagKey.create(registry, AAER.id(name));
    }
}
