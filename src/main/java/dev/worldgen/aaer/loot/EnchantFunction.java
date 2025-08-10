package dev.worldgen.aaer.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.worldgen.aaer.registry.AAERItemModifiers;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public final class EnchantFunction extends LootItemConditionalFunction {
    public static final Codec<HolderSet<Enchantment>> ENCHANTMENT_SET_CODEC = RegistryCodecs.homogeneousList(Registries.ENCHANTMENT);
    public static final MapCodec<EnchantFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> commonFields(instance).and(instance.group(
        IntProvider.CODEC.fieldOf("rolls").forGetter(function -> function.rolls),
        IntProvider.CODEC.fieldOf("levels").forGetter(function -> function.levels),
        WeightedList.nonEmptyCodec(ENCHANTMENT_SET_CODEC).fieldOf("options").forGetter(function -> function.options)
    )).apply(instance, EnchantFunction::new));
    private final IntProvider rolls;
    private final IntProvider levels;
    private final WeightedList<HolderSet<Enchantment>> options;

    public EnchantFunction(List<LootItemCondition> conditions, IntProvider rolls, IntProvider levels, WeightedList<HolderSet<Enchantment>> options) {
        super(conditions);
        this.rolls = rolls;
        this.levels = levels;
        this.options = options;
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        RandomSource random = context.getRandom();
        ItemEnchantments.Mutable builder = new ItemEnchantments.Mutable(
            stack.getOrDefault(getComponentType(stack), ItemEnchantments.EMPTY)
        );

        for (int i = 0; i < this.rolls.sample(random); i++) {
            var enchantment = this.options.getRandom(random).get().getRandomElement(random);
            if (enchantment.isPresent()) {
                int level = Math.min(enchantment.get().value().getMaxLevel(), this.levels.sample(random));
                if (EnchantmentHelper.isEnchantmentCompatible(builder.keySet(), enchantment.get())) {
                    builder.upgrade(enchantment.get(), level);
                }
            }
        }

        ItemEnchantments enchantments = builder.toImmutable();

        if (enchantments.isEmpty()) return stack;
        if (stack.is(Items.BOOK)) {
            stack = stack.transmuteCopy(Items.ENCHANTED_BOOK);
        }
        stack.set(getComponentType(stack), enchantments);

        return stack;
    }

    private static DataComponentType<ItemEnchantments> getComponentType(ItemStack stack) {
        return stack.is(Items.ENCHANTED_BOOK) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
    }

    @Override
    public LootItemFunctionType<EnchantFunction> getType() {
        return AAERItemModifiers.ENCHANT;
    }
}
