package dev.worldgen.aaer.enchantment;

import dev.worldgen.aaer.AAER;
import dev.worldgen.aaer.mixin.enchantment.EnchantmentAccessor;
import dev.worldgen.aaer.registry.AAERComponents;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.apache.commons.lang3.mutable.MutableFloat;

public class AAEREnchantmentHelper {
    public static float modifyBlockingDisabledSeconds(ServerLevel serverLevel, ItemStack stack, Entity entity, float amount) {
        MutableFloat value = new MutableFloat(amount);
        runIterationOnItem(stack, (enchantment, enchantmentLevel) -> {
            ((EnchantmentAccessor)(Object)enchantment.value()).modifyValueEntityContext(AAERComponents.BLOCKING_DISABLED_SECONDS, serverLevel, enchantmentLevel, stack, entity, value);
        });
        return value.floatValue();
    }

    public static float modifyProjectileUncertainty(ServerLevel serverLevel, ItemStack stack, Entity entity, float amount) {
        MutableFloat value = new MutableFloat(amount);
        runIterationOnItem(stack, (enchantment, enchantmentLevel) -> {
            ((EnchantmentAccessor)(Object)enchantment.value()).modifyValueEntityContext(AAERComponents.PROJECTILE_UNCERTAINTY, serverLevel, enchantmentLevel, stack, entity, value);
        });
        return value.floatValue();
    }

    public static float modifyKnockback(ServerLevel serverLevel, ItemStack stack, LivingEntity entity, DamageSource damage, double amount) {
        MutableFloat value = new MutableFloat(amount);
        runIterationOnEquipment(entity, (enchantment, enchantmentLevel, itemInUse) -> {
            ((EnchantmentAccessor)(Object)enchantment.value()).modifyValueDamageContext(AAERComponents.KNOCKBACK, serverLevel, enchantmentLevel, stack, entity, damage, value);
        });
        return Math.max(0, value.floatValue());
    }

    private static void runIterationOnItem(ItemStack stack, EnchantmentVisitor visitor) {
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for(Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            visitor.accept(entry.getKey(), entry.getIntValue());
        }
    }

    private static void runIterationOnEquipment(LivingEntity entity, EnchantmentInSlotVisitor visitor) {
        for(EquipmentSlot slot : EquipmentSlot.VALUES) {
            runIterationOnItem(entity.getItemBySlot(slot), slot, entity, visitor);
        }
    }

    private static void runIterationOnItem(ItemStack stack, EquipmentSlot slot, LivingEntity entity, EnchantmentInSlotVisitor visitor) {
        if (!stack.isEmpty()) {
            ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
            if (enchantments != null && !enchantments.isEmpty()) {
                EnchantedItemInUse itemInUse = new EnchantedItemInUse(stack, slot, entity);

                for(Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
                    Holder<Enchantment> holder = entry.getKey();
                    if ((holder.value()).matchingSlot(slot)) {
                        visitor.accept(holder, entry.getIntValue(), itemInUse);
                    }
                }

            }
        }
    }

    @FunctionalInterface
    interface EnchantmentInSlotVisitor {
        void accept(Holder<Enchantment> enchantment, int level, EnchantedItemInUse itemInUse);
    }

    @FunctionalInterface
    interface EnchantmentVisitor {
        void accept(Holder<Enchantment> enchantment, int level);
    }
}
