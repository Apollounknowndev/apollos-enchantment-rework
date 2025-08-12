package dev.worldgen.aer;

import dev.worldgen.aer.registry.*;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AER implements ModInitializer {
    public static final String MOD_ID = "aer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        AERAttachments.init();
        AERAttributes.init();
        AERComponents.init();
        AEREnchantmentEntityEffects.init();
        AERItemModifiers.init();
        AERPredicates.init();

        AERItemModifications.init();
        AERLootModifications.init();
    }

    public static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
    }

    public static ResourceLocation idVanilla(String name) {
        return ResourceLocation.withDefaultNamespace(name);
    }
}
