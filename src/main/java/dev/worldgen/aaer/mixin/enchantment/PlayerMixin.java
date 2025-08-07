package dev.worldgen.aaer.mixin.enchantment;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.worldgen.aaer.enchantment.AAEREnchantmentHelper;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static dev.worldgen.aaer.registry.AAERAttachments.TICKS_SINCE_IN_WATER;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity {
    protected PlayerMixin() {
        super(null, null);
    }

    @WrapOperation(
        method = "blockUsingItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/BlocksAttacks;disable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;FLnet/minecraft/world/item/ItemStack;)V"
        )
    )
    private void applyBreach(BlocksAttacks instance, ServerLevel level, LivingEntity entity, float seconds, ItemStack stack, Operation<Void> operation, ServerLevel __, LivingEntity attacker) {
        float adjustedSeconds = AAEREnchantmentHelper.modifyBlockingDisabledSeconds(level, attacker.getWeaponItem(), attacker, seconds);
        operation.call(instance, level, entity, adjustedSeconds, stack);
    }

    @Inject(
        method = "tick",
        at = @At("TAIL")
    )
    private void tickWaterAttachment(CallbackInfo ci) {
        AttachmentTarget target = (AttachmentTarget) this;
        int ticks = target.getAttachedOrCreate(TICKS_SINCE_IN_WATER);
        if (this.isInWater()) {
            target.setAttached(TICKS_SINCE_IN_WATER, 0);
        } else if (ticks < 7) {
            target.setAttached(TICKS_SINCE_IN_WATER, ticks + 1);
        }
    }
}
