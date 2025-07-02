package dev.worldgen.aaer.mixin.enchantment.grindstone;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {
    @Shadow @Final private Container resultSlots;
    @Shadow @Final Container repairSlots;

    @WrapOperation(
        method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/GrindstoneMenu;addSlot(Lnet/minecraft/world/inventory/Slot;)Lnet/minecraft/world/inventory/Slot;",
            ordinal = 2
        )
    )
    private Slot overhaulOutputSlot(GrindstoneMenu menu, Slot slot, Operation<Slot> operation, int i, Inventory inventory, final ContainerLevelAccess access) {
        return operation.call(menu, new Slot(this.resultSlots, 2, 129, 34) {
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            public void onTake(Player player, ItemStack stack) {
                access.execute((level, pos) -> {
                    if (level instanceof ServerLevel serverLevel) {
                        ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), this.getExperienceAmount(level));
                    }

                    level.levelEvent(1042, pos, 0);
                });
                repairSlots.setItem(0, ItemStack.EMPTY);
                repairSlots.setItem(1, ItemStack.EMPTY);
            }

            private int getExperienceAmount(Level level) {
                int xp = 0;
                xp += this.getExperienceFromItem(repairSlots.getItem(0));
                xp += this.getExperienceFromItem(repairSlots.getItem(1));
                if (xp > 0) {
                    return xp + level.random.nextInt(xp / 2);
                } else {
                    return 0;
                }
            }

            private int getExperienceFromItem(ItemStack stack) {
                int xp = 0;
                ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);

                for(Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
                    Holder<Enchantment> enchantment = entry.getKey();
                    int level = entry.getIntValue();
                    if (!enchantment.is(EnchantmentTags.CURSE)) {
                        if (enchantment.is(EnchantmentTags.TREASURE)) level = 12;
                        xp += level * 8;
                    }
                }

                return xp;
            }
        });
    }
}
