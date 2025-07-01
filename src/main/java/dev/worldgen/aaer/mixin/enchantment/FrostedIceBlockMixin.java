package dev.worldgen.aaer.mixin.enchantment;

import net.minecraft.world.level.block.FrostedIceBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(FrostedIceBlock.class)
public class FrostedIceBlockMixin {
    @ModifyConstant(method = "onPlace", constant = @Constant)
    private int reduceMeltStartTime(int constant) {
        return constant / 3;
    }

    @ModifyConstant(method = "tick", constant = @Constant)
    private int reduceMeltTime(int constant) {
        if (constant == 20 || constant == 40) {
            return constant / 3;
        }
        return constant;
    }
}
