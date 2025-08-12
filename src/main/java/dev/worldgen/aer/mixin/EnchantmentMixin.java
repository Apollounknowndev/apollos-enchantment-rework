package dev.worldgen.aer.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.worldgen.aer.registry.AERTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.*;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Enchantment.class)
public class EnchantmentMixin {
    @ModifyReturnValue(method = "getFullname", at = @At("RETURN"))
    private static Component goldTreasureName(Component text, Holder<Enchantment> enchantment, int level) {
        if (enchantment.is(AERTags.TREASURE)) {
            return ((MutableComponent) text).withStyle(ChatFormatting.GOLD);
        }
        return text;
    }
}
