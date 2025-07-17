package dev.worldgen.aaer.mixin.armor;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.worldgen.aaer.AAER;
import dev.worldgen.aaer.registry.AAERAttributes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ArmorMaterial.class)
public class ArmorMaterialMixin {
    @Shadow @Final private ResourceKey<EquipmentAsset> assetId;

    @WrapOperation(
        method = "createAttributes",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/ItemAttributeModifiers$Builder;build()Lnet/minecraft/world/item/component/ItemAttributeModifiers;"
        )
    )
    private ItemAttributeModifiers modifyAttributes(ItemAttributeModifiers.Builder builder, Operation<ItemAttributeModifiers> operation, ArmorType armorType) {
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.bySlot(armorType.getSlot());
        ResourceLocation id = AAER.id("armor." + armorType.getName());

        return operation.call(builder);
    }
}
