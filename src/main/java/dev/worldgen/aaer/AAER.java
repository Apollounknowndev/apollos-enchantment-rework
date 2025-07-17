package dev.worldgen.aaer;

import dev.worldgen.aaer.registry.AAERAttributes;
import dev.worldgen.aaer.registry.AAERComponents;
import dev.worldgen.aaer.registry.AAERItemModifications;
import dev.worldgen.aaer.registry.AAERLootModifications;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AAER implements ModInitializer {
    public static final String MOD_ID = "aaer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        AAERAttributes.init();
        AAERComponents.init();

        AAERItemModifications.init();
        AAERLootModifications.init();
    }

    public static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
    }

    public static ResourceLocation idVanilla(String name) {
        return ResourceLocation.withDefaultNamespace(name);
    }
}
