package dev.worldgen.aaer.mixin.enchantment;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(Enchantment.class)
public interface EnchantmentAccessor {
    @Invoker("modifyEntityFilteredValue")
    void modifyValueEntityContext(DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> type, ServerLevel serverLevel, int enchantmentLevel, ItemStack stack, Entity entity, MutableFloat value);

    @Invoker("modifyDamageFilteredValue")
    void modifyValueDamageContext(DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> type, ServerLevel serverLevel, int enchantmentLevel, ItemStack stack, Entity entity, DamageSource source, MutableFloat value);
}
