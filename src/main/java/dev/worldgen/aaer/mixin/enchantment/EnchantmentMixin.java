package dev.worldgen.aaer.mixin.enchantment;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.*;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Enchantment.class)
public class EnchantmentMixin {
    @ModifyReturnValue(method = "getFullname", at = @At("RETURN"))
    private static Component goldTreasureName(Component text, Holder<Enchantment> enchantment, int level) {
        if (enchantment.is(EnchantmentTags.TREASURE) && !enchantment.is(EnchantmentTags.CURSE)) {
            return ((MutableComponent) text).withStyle(ChatFormatting.GOLD);
        }
        return text;
    }
}
