package dev.worldgen.aaer.tooltip;

import dev.worldgen.aaer.AAER;
import dev.worldgen.aaer.mixin.enchantment.book.ItemEnchantmentsAccessor;
import dev.worldgen.aaer.mixin.enchantment.book.MinecraftAccessor;
import dev.worldgen.aaer.registry.AAERComponents;
import dev.worldgen.aaer.registry.AAERTags;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.*;
import java.util.function.BiConsumer;

public class StoredEnchantmentClientTooltip implements ClientTooltipComponent {
    private final List<Map.Entry<Holder<Enchantment>, Integer>> entries;
    private final Map<Holder<Enchantment>, Data> data;

    public StoredEnchantmentClientTooltip(ItemEnchantments enchantments) {
        this.entries = sort(((ItemEnchantmentsAccessor)enchantments).getEnchantmentMap());
        this.data = new HashMap<>();
        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            this.data.put(enchantment, new Data(enchantment));
        }
    }

    @Override
    public int getHeight(Font font) {
        return this.entries.size() * 10;
    }

    @Override
    public int getWidth(Font font) {
        int maxWidth = 0;
        for (Map.Entry<Holder<Enchantment>, Integer> entry : this.entries) {
            int width = font.width(Enchantment.getFullname(entry.getKey(), entry.getValue()));
            if (width <= maxWidth) continue;
            maxWidth = width;
        }
        return maxWidth + 11;
    }

    @Override
    public void renderText(GuiGraphics guiGraphics, Font font, int x, int y) {
        forEachEnchantment((entry, i) -> {
            guiGraphics.drawString(font, Enchantment.getFullname(entry.getKey(), entry.getValue()), x + 11, y + i * 10, -1, true);
        });
    }

    @Override
    public void renderImage(Font font, int x, int y, int $$3, int $$4, GuiGraphics guiGraphics) {
        long tickCount = ((MinecraftAccessor)Minecraft.getInstance()).getClientTickCount();
        forEachEnchantment((entry, i) -> this.data.get(entry.getKey()).render(guiGraphics, x, y, i, tickCount));
    }

    private static List<Map.Entry<Holder<Enchantment>, Integer>> sort(Object2IntMap<Holder<Enchantment>> entries) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return entries.object2IntEntrySet().stream().map(entry -> Map.entry(entry.getKey(), entry.getIntValue())).toList();
        }

        var tooltipOrder = level.holderLookup(Registries.ENCHANTMENT).get(EnchantmentTags.TOOLTIP_ORDER);
        if (tooltipOrder.isEmpty()) {
            return entries.object2IntEntrySet().stream().map(entry -> Map.entry(entry.getKey(), entry.getIntValue())).toList();
        }

        Set<Holder<Enchantment>> enchantments = new HashSet<>(entries.keySet());
        List<Map.Entry<Holder<Enchantment>, Integer>> orderedList = new ArrayList<>();
        for (var holder : tooltipOrder.get()) {
            if (enchantments.contains(holder)) {
                orderedList.add(Map.entry(holder, entries.getInt(holder)));
                enchantments.remove(holder);
            }
        }
        for (Holder<Enchantment> holder : enchantments) {
            orderedList.add(Map.entry(holder, entries.getInt(holder)));
        }
        return orderedList;
    }

    private void forEachEnchantment(BiConsumer<Map.Entry<Holder<Enchantment>, Integer>, Integer> consumer) {
        for (int i = 0; i < this.entries.size(); i++) {
            consumer.accept(this.entries.get(i), i);
        }
    }

    private static final class Data {
        final List<ResourceLocation> icon;
        final boolean single;
        final int iconCount;
        final int color;

        private Data(Holder<Enchantment> enchantment) {
            DataComponentMap effects = enchantment.value().effects();
            if (!effects.getOrDefault(AAERComponents.STORED_ICONS, List.of()).isEmpty()) {
                this.icon = effects.get(AAERComponents.STORED_ICONS);
            } else {
                this.icon = List.of(AAER.id("unknown"));
            }

            this.single = this.icon.size() == 1;
            this.iconCount = this.icon.size();

            if (enchantment.is(AAERTags.TREASURE)) {
                this.color = ARGB.color(255, 170, 0);
            } else if (enchantment.is(EnchantmentTags.CURSE)) {
                this.color = ARGB.color(255, 85, 85);
            } else {
                this.color = ARGB.color(170, 170, 170);
            }
        }

        public void render(GuiGraphics guiGraphics, int x, int y, int index, long tickCount) {
            int modulo = (int) (tickCount % 30);
            int iconIndex = (int) (tickCount / 30);
            if (!this.single && modulo < 3) {
                float nextVisibility = (modulo + 1) * 0.25f;
                blit(guiGraphics, this.icon.get(iconIndex % iconCount), x, y, index, ARGB.color(nextVisibility, this.color));
                blit(guiGraphics, this.icon.get((iconIndex - 1) % iconCount), x, y, index, ARGB.color(1f - nextVisibility, this.color));
            } else {
                blit(guiGraphics, this.icon.get(iconIndex % iconCount), x, y, index, ARGB.color(1f, this.color));
            }
        }

        public void blit(GuiGraphics guiGraphics, ResourceLocation sprite, int x, int y, int index, int color) {
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y + index * 10, 9, 8, color);
        }
    }
}
