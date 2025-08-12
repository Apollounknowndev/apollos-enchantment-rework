package dev.worldgen.aer.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.worldgen.aer.enchantment.AEREnchantmentHelper;
import dev.worldgen.aer.registry.AERAttributes;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow public abstract double getAttributeValue(Holder<Attribute> $$0);
    @Shadow protected int autoSpinAttackTicks;

    // DEPTH STRIDER

    @ModifyReturnValue(method = "createLivingAttributes", at = @At("RETURN"))
    private static AttributeSupplier.Builder addAERAttributes(AttributeSupplier.Builder original) {
        return original.add(AERAttributes.VERTICAL_FLUID_MOVEMENT_SPEED).add(AERAttributes.FIRE_OPACITY);
    }

    @WrapOperation(method = "goDownInWater", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 descendAtAERSpeed(Vec3 instance, double x, double y, double z, Operation<Vec3> original) {
        return original.call(instance, x, -this.getAttributeValue(AERAttributes.VERTICAL_FLUID_MOVEMENT_SPEED), z);
    }

    @WrapOperation(method = "jumpInLiquid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 ascendAtAERSpeed(Vec3 instance, double x, double y, double z, Operation<Vec3> original) {
        return original.call(instance, x, this.getAttributeValue(AERAttributes.VERTICAL_FLUID_MOVEMENT_SPEED), z);
    }


    // AQUA AFFINITY


    @ModifyConstant(method = "increaseAirSupply", constant = @Constant(intValue = 4))
    private int useOxygenBonus(int value) {
        return value + (int) this.getAttributeValue(Attributes.OXYGEN_BONUS) * 2;
    }


    // PROJECTILE PLATING


    @WrapOperation(
        method = "hurtServer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;knockback(DDD)V"
        )
    )
    private void applyKnockbackResistance(LivingEntity victim, double knockback, double x, double z, Operation<Void> operation, ServerLevel level, DamageSource source, float damage) {
        double modifiedKnockback = AEREnchantmentHelper.modifyKnockback(level, source.getWeaponItem(), victim, source, knockback);
        operation.call(victim, modifiedKnockback, x, z);
    }


    // RIPTIDE


    @ModifyVariable(
        method = "travelInFluid",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getSpeed()F"),
        ordinal = 0
    )
    protected float fixRiptideDrag(float speed, @Local(ordinal = 2) float waterMovementEfficiency) {
        if (this.autoSpinAttackTicks != 0 && (1 - waterMovementEfficiency) != 0) {
            return (speed - 0.54600006F * waterMovementEfficiency) / (1 - waterMovementEfficiency);
        }
        return speed;
    }
}
