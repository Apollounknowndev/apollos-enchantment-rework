package dev.worldgen.aaer.enchantment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record ApplyToNearbyEntitiesEffect(EnchantmentEntityEffect effect, LevelBasedValue horizontalRadius, LevelBasedValue verticalRadius, boolean mustMatchTargetType) implements EnchantmentEntityEffect {
    public static final MapCodec<ApplyToNearbyEntitiesEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        EnchantmentEntityEffect.CODEC.fieldOf("effect").forGetter(ApplyToNearbyEntitiesEffect::effect),
        LevelBasedValue.CODEC.fieldOf("horizontal_radius").forGetter(ApplyToNearbyEntitiesEffect::horizontalRadius),
        LevelBasedValue.CODEC.fieldOf("vertical_radius").forGetter(ApplyToNearbyEntitiesEffect::verticalRadius),
        Codec.BOOL.fieldOf("must_match_target_type").forGetter(ApplyToNearbyEntitiesEffect::mustMatchTargetType)
    ).apply(instance, ApplyToNearbyEntitiesEffect::new));

    @Override
    public void apply(ServerLevel serverLevel, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 pos) {
        float xz = horizontalRadius.calculate(enchantmentLevel);
        float y = verticalRadius.calculate(enchantmentLevel);
        var box = AABB.ofSize(pos, xz * 2, xz * 2, y * 2);
        for (Entity nearbyEntity : serverLevel.getEntities(entity, box)) {
            if (mustMatchTargetType && !nearbyEntity.getType().equals(entity.getType())) continue;
            this.effect.apply(serverLevel, enchantmentLevel, item, nearbyEntity, pos);
        }
    }

    @Override
    public MapCodec<? extends EnchantmentEntityEffect> codec() {
        return CODEC;
    }
}
