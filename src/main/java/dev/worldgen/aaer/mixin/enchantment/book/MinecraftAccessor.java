package dev.worldgen.aaer.mixin.enchantment.book;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    @Accessor("clientTickCount")
    long getClientTickCount();
}
