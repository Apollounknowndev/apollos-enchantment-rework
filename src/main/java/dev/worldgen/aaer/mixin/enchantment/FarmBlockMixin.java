package dev.worldgen.aaer.mixin.enchantment;

import dev.worldgen.aaer.registry.AAERComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FarmBlock.class)
public class FarmBlockMixin {
    @Inject(method = "turnToDirt", at = @At("HEAD"), cancellable = true)
    private static void featherFallingBypass(Entity entity, BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
        if (entity instanceof LivingEntity living) {
            for(EquipmentSlot slot : EquipmentSlot.VALUES) {
                if (EnchantmentHelper.has(living.getItemBySlot(slot), AAERComponents.PREVENTS_CROP_TRAMPLING)) {
                    ci.cancel();
                }
            }
        }
    }
}
