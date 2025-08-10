package dev.worldgen.aaer;

import dev.worldgen.aaer.registry.*;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AAER implements ModInitializer {
    public static final String MOD_ID = "aaer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        AAERAttachments.init();
        AAERAttributes.init();
        AAERComponents.init();
        AAEREnchantmentEntityEffects.init();
        AAERItemModifiers.init();
        AAERPredicates.init();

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
