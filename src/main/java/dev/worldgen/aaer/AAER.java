package dev.worldgen.aaer;

import dev.worldgen.aaer.registry.AAERAttributes;
import dev.worldgen.aaer.registry.AAERComponents;
import dev.worldgen.aaer.registry.AAERLootTables;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;

public class AAER implements ModInitializer {
    public static final String MOD_ID = "aaer";

    @Override
    public void onInitialize() {
        AAERAttributes.init();
        AAERComponents.init();

        AAERLootTables.init();
    }

    public static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
    }
}
