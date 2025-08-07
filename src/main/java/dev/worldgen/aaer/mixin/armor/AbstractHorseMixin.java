package dev.worldgen.aaer.mixin.armor;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin extends Animal {
    protected AbstractHorseMixin() {
        super(null, null);
    }

    @Override
    protected void actuallyHurt(ServerLevel level, DamageSource source, float amount) {
        ItemStack stack = this.getBodyArmorItem();
        stack.hurtAndBreak(Mth.ceil(amount), this, EquipmentSlot.BODY);
        super.actuallyHurt(level, source, amount);
    }
}
