package net.dainplay.rpgworldmod.network;

import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class ClientBottomlessStoneData {
    private static ItemStack template = ItemStack.EMPTY;
    private static long count = 0;

    public static void setData(ItemStack template, long count) {
        ClientBottomlessStoneData.template = template == null ? ItemStack.EMPTY : template;
        ClientBottomlessStoneData.count = count;
    }

    public static Optional<ItemStack> getStoredTemplate() {
        return template.isEmpty() ? Optional.empty() : Optional.of(template);
    }

    public static long getStoredCount() {
        return count;
    }

    public static void clear() {
        template = ItemStack.EMPTY;
        count = 0;
    }
}