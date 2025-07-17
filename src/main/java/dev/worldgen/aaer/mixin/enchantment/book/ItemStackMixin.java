package dev.worldgen.aaer.mixin.enchantment.book;

import dev.worldgen.aaer.tooltip.StoredEnchantmentTooltip;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(
        method = "addToTooltip",
        at = @At("HEAD"),
        cancellable = true
    )
    private <T> void cancelStoredEnchantments(DataComponentType<T> type, Item.TooltipContext $$1, TooltipDisplay $$2, Consumer<Component> $$3, TooltipFlag $$4, CallbackInfo ci) {
        if (type.equals(DataComponents.STORED_ENCHANTMENTS)) {
            ci.cancel();
        }
    }

    @Inject(
        method = "getTooltipImage",
        at = @At("HEAD"),
        cancellable = true
    )
    private void cancelStoredEnchantments(CallbackInfoReturnable<Optional<TooltipComponent>> cir) {
        ItemStack $this = ((ItemStack)(Object)this);
        if ($this.has(DataComponents.STORED_ENCHANTMENTS) && $this.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT).shows(DataComponents.STORED_ENCHANTMENTS)) {
            cir.setReturnValue(Optional.of(new StoredEnchantmentTooltip($this.get(DataComponents.STORED_ENCHANTMENTS))));
        }
    }
}
