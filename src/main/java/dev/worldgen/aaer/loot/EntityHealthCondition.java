package dev.worldgen.aaer.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public record EntityHealthCondition(LootContext.EntityTarget target, InclusiveRange<Float> health) implements LootItemCondition {
    public static final MapCodec<EntityHealthCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        LootContext.EntityTarget.CODEC.fieldOf("entity").forGetter(EntityHealthCondition::target),
        InclusiveRange.codec(Codec.FLOAT).fieldOf("health").forGetter(EntityHealthCondition::health)
    ).apply(instance, EntityHealthCondition::new));
    public static final LootItemConditionType TYPE = new LootItemConditionType(CODEC);

    @Override
    public LootItemConditionType getType() {
        return TYPE;
    }

    @Override
    public boolean test(LootContext lootContext) {
        Entity entity = lootContext.getOptionalParameter(this.target.getParam());
        return entity instanceof LivingEntity living && this.health.isValueInRange(living.getHealth());
    }
}
