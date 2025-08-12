package dev.worldgen.aaer.mixin.anvil;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.item.v1.FabricItemStack;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.StringUtil;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
    public AnvilMenuMixin() {
        super(null, 0, null, null, null);
    }

    @Shadow @Final private DataSlot cost;
    @Shadow private String itemName;
    @Shadow private int repairItemCountCost;
    @Shadow private boolean onlyRenaming;

    @ModifyConstant(method = "mayPickup", constant = @Constant(intValue = 0))
    private int allow0XpPickup(int constant) {
        return -1;
    }

    /**
     * @author Apollo
     * @reason Full rewrite of anvil repair xp costs. Let's fix this.
     */
    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    public void createResult(CallbackInfo ci) {
        ItemStack stackA = this.inputSlots.getItem(0);
        ItemStack stackB = this.inputSlots.getItem(1);
        this.onlyRenaming = false;
        this.cost.set(1);

        if (stackA.isEmpty() || !EnchantmentHelper.canStoreEnchantments(stackA)) {
            this.emptyOutput();
            ci.cancel();
            return;
        }

        ItemStack output = stackA.copy();
        ItemEnchantments.Mutable outputEnchantments = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(output));
        int cost = 0;

        this.repairItemCountCost = 0;
        if (!stackB.isEmpty()) {
            boolean storedEnchantmentsToApply = stackB.has(DataComponents.STORED_ENCHANTMENTS);

            // Repair item with corresponding material items
            if (output.isDamageableItem() && stackA.isValidRepairItem(stackB)) {
                int outputCurrentDamage = Math.min(output.getDamageValue(), output.getMaxDamage() / 4);
                if (outputCurrentDamage <= 0) {
                    this.emptyOutput();
                    ci.cancel();
                    return;
                }

                int repairItemCount;
                for(repairItemCount = 0; outputCurrentDamage > 0 && repairItemCount < stackB.getCount(); ++repairItemCount) {
                    output.setDamageValue(output.getDamageValue() - outputCurrentDamage);
                    outputCurrentDamage = Math.min(output.getDamageValue(), output.getMaxDamage() / 4);
                }

                this.repairItemCountCost = repairItemCount;
            } else {
                if (!storedEnchantmentsToApply && (!output.is(stackB.getItem()) || !output.isDamageableItem())) {
                    this.emptyOutput();
                    ci.cancel();
                    return;
                }

                // Merge items
                if (output.isDamageableItem() && !storedEnchantmentsToApply) {
                    int modifiedDamage = getModifiedDamage(stackA, stackB, output);

                    if (modifiedDamage < output.getDamageValue()) {
                        output.setDamageValue(modifiedDamage);
                    }
                }

                ItemEnchantments bEnchantments = EnchantmentHelper.getEnchantmentsForCrafting(stackB);

                if (!bEnchantments.isEmpty()) {
                    boolean anyIncompatibilities = false;
                    for(Object2IntMap.Entry<Holder<Enchantment>> enchantmentEntry : bEnchantments.entrySet()) {
                        Holder<Enchantment> bHolder = enchantmentEntry.getKey();
                        int aLevel = outputEnchantments.getLevel(bHolder);
                        int bLevel = enchantmentEntry.getIntValue();
                        bLevel = aLevel == bLevel ? bLevel + 1 : Math.max(bLevel, aLevel);
                        Enchantment enchantment = bHolder.value();
                        boolean enchantmentsCompatible = ((FabricItemStack)(Object)stackA).canBeEnchantedWith(bHolder, EnchantingContext.ACCEPTABLE);
                        if (this.player.hasInfiniteMaterials() || stackA.is(Items.ENCHANTED_BOOK)) {
                            enchantmentsCompatible = true;
                        }

                        for(Holder<Enchantment> aHolder : outputEnchantments.keySet()) {
                            if (!aHolder.equals(bHolder) && !Enchantment.areCompatible(bHolder, aHolder)) {
                                enchantmentsCompatible = false;
                            }
                        }

                        if (!enchantmentsCompatible) {
                            anyIncompatibilities = true;
                        } else {
                            if (bLevel > enchantment.getMaxLevel()) {
                                bLevel = enchantment.getMaxLevel();
                            }

                            outputEnchantments.set(bHolder, bLevel);
                            if (bHolder.is(EnchantmentTags.TREASURE)) {
                                cost += (bLevel - aLevel) * 15;
                            } else {
                                cost += (bLevel - aLevel) * 3;
                            }
                        }
                    }
                    if (anyIncompatibilities) {
                        this.emptyOutput();
                        ci.cancel();
                        return;
                    }
                }
            }
        }

        boolean renaming = false;
        if (this.itemName != null && !StringUtil.isBlank(this.itemName)) {
            if (!this.itemName.equals(stackA.getHoverName().getString())) {
                renaming = true;
                output.set(DataComponents.CUSTOM_NAME, Component.literal(this.itemName));
            }
        } else if (stackA.has(DataComponents.CUSTOM_NAME)) {
            renaming = true;
            output.remove(DataComponents.CUSTOM_NAME);
        }

        this.cost.set(cost);

        if (cost == 0 && renaming) {
            this.onlyRenaming = true;
        }

        if (!output.isEmpty()) {
            EnchantmentHelper.setEnchantments(output, outputEnchantments.toImmutable());
        }

        if (ItemStack.matches(stackA, output)) {
            this.emptyOutput();
            ci.cancel();
            return;
        }

        this.resultSlots.setItem(0, output);
        this.broadcastChanges();

        ci.cancel();
    }

    @WrapOperation(
        method = "onTake",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/Container;setItem(ILnet/minecraft/world/item/ItemStack;)V",
            ordinal = 2
        )
    )
    private void fixDisappearingBooks(Container inputSlots, int index, ItemStack empty, Operation<Void> operation) {
        ItemStack stack = inputSlots.getItem(index);
        stack.shrink(1);
        operation.call(inputSlots, index, stack);
    }

    @Unique
    private void emptyOutput() {
        this.resultSlots.setItem(0, ItemStack.EMPTY);
        this.cost.set(0);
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
