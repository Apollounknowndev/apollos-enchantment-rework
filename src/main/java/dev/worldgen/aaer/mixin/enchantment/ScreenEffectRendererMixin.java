package dev.worldgen.aaer.mixin.enchantment;

import dev.worldgen.aaer.registry.AAERAttributes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
    @Shadow @Final
    private Minecraft minecraft;

    @Unique
    private static float fireOpacity = 0.9f;

    @Inject(
        method = "renderScreenEffect",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;renderFire(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;)V"
        )
    )
    private void setFireOpacity(boolean bl, float f, CallbackInfo ci) {
        fireOpacity = this.minecraft.player == null ? 0.9f : (float) this.minecraft.player.getAttributeValue(AAERAttributes.FIRE_OPACITY);
    }

    @ModifyConstant(
            method = "renderFire",
            constant = @Constant(floatValue = -0.3f)
    )
    private static float adjustFireHeight(float value) {
        return 0.225f * fireOpacity - 0.5f;
    }

    @ModifyConstant(
        method = "renderFire",
        constant = @Constant(floatValue = 0.9f)
    )
    private static float adjustFireOpacity(float value) {
        return fireOpacity;
    }
}
