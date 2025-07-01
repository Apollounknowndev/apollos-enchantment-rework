package dev.worldgen.aaer.mixin.anvil;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.*;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
    public AnvilMenuMixin() {
        super(null, 0, null, null, null);
    }

    @Shadow @Final private DataSlot cost;
    @Shadow private String itemName;
    @Shadow private int repairItemCountCost;
    @Shadow private boolean onlyRenaming;

    /**
     * @author Apollo
     * @reason Full rewrite of anvil repair xp costs. Let's fix this.
     */
    @Overwrite
    public void createResult() {
        ItemStack stackA = this.inputSlots.getItem(0);
        this.onlyRenaming = false;
        this.cost.set(1);
        int additionalCost = 0;
        long baseCost = 0L;
        int nameCost = 0;
        if (!stackA.isEmpty() && EnchantmentHelper.canStoreEnchantments(stackA)) {
            ItemStack output = stackA.copy();
            ItemStack stackB = this.inputSlots.getItem(1);
            ItemEnchantments.Mutable outputEnchantments = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(output));
            baseCost += (long) stackA.getOrDefault(DataComponents.REPAIR_COST, 0) + (long) stackB.getOrDefault(DataComponents.REPAIR_COST, 0);
            this.repairItemCountCost = 0;
            if (!stackB.isEmpty()) {
                boolean storedEnchantmentsToApply = stackB.has(DataComponents.STORED_ENCHANTMENTS);
                if (output.isDamageableItem() && stackA.isValidRepairItem(stackB)) {
                    int outputCurrentDamage = Math.min(output.getDamageValue(), output.getMaxDamage() / 4);
                    if (outputCurrentDamage <= 0) {
                        this.resultSlots.setItem(0, ItemStack.EMPTY);
                        this.cost.set(0);
                        return;
                    }

                    int repairItemCount;
                    for(repairItemCount = 0; outputCurrentDamage > 0 && repairItemCount < stackB.getCount(); ++repairItemCount) {
                        output.setDamageValue(output.getDamageValue() - outputCurrentDamage);
                        ++additionalCost;
                        outputCurrentDamage = Math.min(output.getDamageValue(), output.getMaxDamage() / 4);
                    }

                    this.repairItemCountCost = repairItemCount;
                } else {
                    if (!storedEnchantmentsToApply && (!output.is(stackB.getItem()) || !output.isDamageableItem())) {
                        this.resultSlots.setItem(0, ItemStack.EMPTY);
                        this.cost.set(0);
                        return;
                    }

                    if (output.isDamageableItem() && !storedEnchantmentsToApply) {
                        int modifiedDamage = getModifiedDamage(stackA, stackB, output);

                        if (modifiedDamage < output.getDamageValue()) {
                            output.setDamageValue(modifiedDamage);
                            additionalCost += 2;
                        }
                    }

                    ItemEnchantments bEnchantments = EnchantmentHelper.getEnchantmentsForCrafting(stackB);
                    boolean anyCompatibilities = false;
                    boolean anyIncompatibilities = false;

                    for(Object2IntMap.Entry<Holder<Enchantment>> enchantmentEntry : bEnchantments.entrySet()) {
                        Holder<Enchantment> bHolder = enchantmentEntry.getKey();
                        int aLevel = outputEnchantments.getLevel(bHolder);
                        int bLevel = enchantmentEntry.getIntValue();
                        bLevel = aLevel == bLevel ? bLevel + 1 : Math.max(bLevel, aLevel);
                        Enchantment enchantment = bHolder.value();
                        boolean enchantmentsCompatible = enchantment.canEnchant(stackA);
                        if (this.player.hasInfiniteMaterials() || stackA.is(Items.ENCHANTED_BOOK)) {
                            enchantmentsCompatible = true;
                        }

                        for(Holder<Enchantment> aHolder : outputEnchantments.keySet()) {
                            if (!aHolder.equals(bHolder) && !Enchantment.areCompatible(bHolder, aHolder)) {
                                enchantmentsCompatible = false;
                                ++additionalCost;
                            }
                        }

                        if (!enchantmentsCompatible) {
                            anyIncompatibilities = true;
                        } else {
                            anyCompatibilities = true;
                            if (bLevel > enchantment.getMaxLevel()) {
                                bLevel = enchantment.getMaxLevel();
                            }

                            outputEnchantments.set(bHolder, bLevel);
                            int anvilCost = enchantment.getAnvilCost();
                            if (storedEnchantmentsToApply) {
                                anvilCost = Math.max(1, anvilCost / 2);
                            }

                            additionalCost += anvilCost * bLevel;
                            if (stackA.getCount() > 1) {
                                additionalCost = 40;
                            }
                        }
                    }

                    if (anyIncompatibilities && !anyCompatibilities) {
                        this.resultSlots.setItem(0, ItemStack.EMPTY);
                        this.cost.set(0);
                        return;
                    }
                }
            }

            if (this.itemName != null && !StringUtil.isBlank(this.itemName)) {
                if (!this.itemName.equals(stackA.getHoverName().getString())) {
                    nameCost = 1;
                    additionalCost += nameCost;
                    output.set(DataComponents.CUSTOM_NAME, Component.literal(this.itemName));
                }
            } else if (stackA.has(DataComponents.CUSTOM_NAME)) {
                nameCost = 1;
                additionalCost += nameCost;
                output.remove(DataComponents.CUSTOM_NAME);
            }

            int totalCost = additionalCost <= 0 ? 0 : (int) Mth.clamp(baseCost + (long)additionalCost, 0L, 2147483647L);
            this.cost.set(totalCost);
            if (additionalCost <= 0) {
                output = ItemStack.EMPTY;
            }

            if (nameCost == additionalCost && nameCost > 0) {
                if (this.cost.get() >= 40) {
                    this.cost.set(39);
                }

                this.onlyRenaming = true;
            }

            if (this.cost.get() >= 40 && !this.player.hasInfiniteMaterials()) {
                output = ItemStack.EMPTY;
            }

            if (!output.isEmpty()) {
                int outputRepairCost = output.getOrDefault(DataComponents.REPAIR_COST, 0);
                if (outputRepairCost < stackB.getOrDefault(DataComponents.REPAIR_COST, 0)) {
                    outputRepairCost = stackB.getOrDefault(DataComponents.REPAIR_COST, 0);
                }

                if (nameCost != additionalCost || nameCost == 0) {
                    outputRepairCost = AnvilMenu.calculateIncreasedRepairCost(outputRepairCost);
                }

                output.set(DataComponents.REPAIR_COST, outputRepairCost);
                EnchantmentHelper.setEnchantments(output, outputEnchantments.toImmutable());
            }

            this.resultSlots.setItem(0, output);
            this.broadcastChanges();
        } else {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.cost.set(0);
        }
    }

    @Unique
    private static int getModifiedDamage(ItemStack stackA, ItemStack stackB, ItemStack output) {
        int aRemainingDamage = stackA.getMaxDamage() - stackA.getDamageValue();
        int bRemainingDamage = stackB.getMaxDamage() - stackB.getDamageValue();
        int repairBonus = bRemainingDamage + output.getMaxDamage() * 12 / 100;
        int totalRemainingDamage = aRemainingDamage + repairBonus;
        int modifiedDamage = output.getMaxDamage() - totalRemainingDamage;
        if (modifiedDamage < 0) {
            modifiedDamage = 0;
        }
        return modifiedDamage;
    }
}
