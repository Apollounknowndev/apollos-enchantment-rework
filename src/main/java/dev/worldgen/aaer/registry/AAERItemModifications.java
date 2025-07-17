package dev.worldgen.aaer.registry;


import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;

public interface AAERItemModifications {
    static void init() {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            context.modify(Items.TRIDENT, builder -> builder.set(DataComponents.MAX_DAMAGE, 500));
        });
    }
}
