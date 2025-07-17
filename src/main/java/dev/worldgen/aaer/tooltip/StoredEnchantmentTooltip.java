package dev.worldgen.aaer.tooltip;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public record StoredEnchantmentTooltip(ItemEnchantments enchantments) implements TooltipComponent {
}
