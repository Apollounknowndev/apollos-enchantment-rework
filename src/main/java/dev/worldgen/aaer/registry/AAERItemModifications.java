package dev.worldgen.aaer.registry;


import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.component.Weapon;

import static net.minecraft.world.item.Items.*;

public interface AAERItemModifications {
    static void init() {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            context.modify(ENCHANTED_BOOK, builder -> builder.set(DataComponents.MAX_STACK_SIZE, 16));

            context.modify(TRIDENT, builder -> maxDamage(builder, 500));

            context.modify(LEATHER_HORSE_ARMOR, builder ->  maxDamage(builder, 32));
            context.modify(GOLDEN_HORSE_ARMOR, builder ->  maxDamage(builder, 48));
            context.modify(IRON_HORSE_ARMOR, builder ->  maxDamage(builder, 48));
            context.modify(DIAMOND_HORSE_ARMOR, builder ->  maxDamage(builder, 96));

            context.modify(GOLDEN_SWORD, builder ->  maxDamage(builder, 120));
            context.modify(GOLDEN_PICKAXE, builder ->  maxDamage(builder, 120));
            context.modify(GOLDEN_AXE, builder ->  maxDamage(builder, 120));
            context.modify(GOLDEN_SHOVEL, builder ->  maxDamage(builder, 120));
            context.modify(GOLDEN_HOE, builder ->  maxDamage(builder, 120));

            context.modify(MACE, builder -> builder.set(DataComponents.WEAPON, new Weapon(2, 1.5f)));
            context.modify(item -> item instanceof AxeItem, (builder, item) -> builder.set(DataComponents.WEAPON, new Weapon(1, 1.5f)));
        });
    }

    static DataComponentMap.Builder maxDamage(DataComponentMap.Builder builder, int value) {
        return builder.set(DataComponents.MAX_DAMAGE, value).set(DataComponents.DAMAGE, 0);
    }
}
