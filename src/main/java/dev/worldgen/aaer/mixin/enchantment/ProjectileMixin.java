package dev.worldgen.aaer.mixin.enchantment;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import dev.worldgen.aaer.enchantment.AAEREnchantmentHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projectile.class)
public class ProjectileMixin {
    @Inject(method = "shoot", at = @At("HEAD"))
    private void modifyUncertainty(double $$0, double $$1, double $$2, float $$3, float $$4, CallbackInfo ci, @Local(ordinal = 1, argsOnly = true) LocalFloatRef uncertainty) {
        Projectile $this = (Projectile) (Object) this;
        if ($this instanceof AbstractArrow arrow && $this.level() instanceof ServerLevel level && arrow.getWeaponItem() != null) {
            uncertainty.set(AAEREnchantmentHelper.modifyProjectileUncertainty(level, arrow.getWeaponItem(), arrow, uncertainty.get()));
        }
    }
}
