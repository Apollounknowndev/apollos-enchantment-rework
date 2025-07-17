package dev.worldgen.aaer.registry;

import dev.worldgen.aaer.AAER;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

public interface AAERAttributes {
    Holder<Attribute> VERTICAL_FLUID_MOVEMENT_SPEED = register("vertical_fluid_movement_speed", 0.04, 0, 64.0, Attribute.Sentiment.POSITIVE);
    Holder<Attribute> FIRE_OPACITY = register("fire_opacity", 0.9, 0, 1, Attribute.Sentiment.NEGATIVE);

    static Holder<Attribute> register(String name, double base, double min, double max, Attribute.Sentiment sentiment) {
        return Registry.registerForHolder(
            BuiltInRegistries.ATTRIBUTE,
            AAER.id(name),
            new RangedAttribute("attribute.aaer." + name, base, min, max).setSentiment(sentiment).setSyncable(true)
        );
    }

    static void init() {

    }
}
