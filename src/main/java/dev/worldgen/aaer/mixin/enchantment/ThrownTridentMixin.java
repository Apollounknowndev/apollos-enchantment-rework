package dev.worldgen.aaer.mixin.enchantment;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin extends AbstractArrow {
    @Shadow private boolean dealtDamage;

    @Shadow public abstract ItemStack getWeaponItem();

    @Unique private List<Entity> alreadyHit = new ArrayList<>();
    @Unique private List<Entity> killed = new ArrayList<>();

    protected ThrownTridentMixin() {
        super(null, null);
    }

    @Inject(
        method = "onHitEntity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/ThrownTrident;deflect(Lnet/minecraft/world/entity/projectile/ProjectileDeflection;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Z)Z"
        ),
        cancellable = true
    )
    private void tridentPiercing(EntityHitResult result, CallbackInfo ci) {
        this.dealtDamage = false;
        this.alreadyHit.add(result.getEntity());
        this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);

        if (!result.getEntity().isAlive() && !this.level().isClientSide && this.getOwner() instanceof ServerPlayer player) {
            this.killed.add(result.getEntity());
            CriteriaTriggers.KILLED_BY_ARROW.trigger(player, this.killed, this.getWeaponItem());
        }
        ci.cancel();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return !this.alreadyHit.contains(entity) && super.canHitEntity(entity);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        this.alreadyHit.clear();
        this.killed.clear();
        super.onHitBlock(result);
    }



    @ModifyConstant(method = "tick", constant = @Constant(intValue = 4))
    private int fasterLoyaltyReturn(int value) {
        return 1;
    }
}
