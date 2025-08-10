package dev.worldgen.aaer.mixin.armor;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(ArmorMaterial.class)
public class ArmorMaterialMixin {
    @Unique
    private final Map<ResourceKey<EquipmentAsset>, Float> ARMOR_TOUGHNESSES = Map.of(
        EquipmentAssets.LEATHER, 0.25f,
        EquipmentAssets.GOLD, 0.25f,
        EquipmentAssets.CHAINMAIL, 0.5f,
        EquipmentAssets.TURTLE_SCUTE, 1.5f,
        EquipmentAssets.IRON, 0.5f,
        EquipmentAssets.DIAMOND, 1f,
        EquipmentAssets.NETHERITE, 2f
    );

    @Shadow @Final @Mutable
    private float toughness;

    @Inject(
        method = "<init>",
        at = @At("TAIL")
    )
    private void modifyArmorToughness(int durability, Map<ArmorType, Integer> defense, int enchantmentValue, Holder<SoundEvent> equipSound, float toughness, float knockbackResistance, TagKey<Item> repairIngredient, ResourceKey<EquipmentAsset> assetId, CallbackInfo ci) {
        if (ARMOR_TOUGHNESSES.containsKey(assetId)) {
            this.toughness = ARMOR_TOUGHNESSES.get(assetId);
        }
    }
}
