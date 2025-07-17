package dev.worldgen.aaer.mixin.enchantment.removals;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.worldgen.aaer.registry.AAERTags;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Mixin(CreativeModeTabs.class)
public class CreativeModeTabsMixin {
    @WrapOperation(
        method = {
            "generateEnchantmentBookTypesAllLevels",
            "generateEnchantmentBookTypesOnlyMaxLevel"
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/HolderLookup;listElements()Ljava/util/stream/Stream;"
        )
    )
    private static Stream<Holder.Reference<Enchantment>> hideRemovedEnchantments(HolderLookup<Enchantment> lookup, Operation<Stream<Holder.Reference<Enchantment>>> operation) {
        return operation.call(lookup).filter(holder -> !holder.is(AAERTags.REMOVED));
    }
}
