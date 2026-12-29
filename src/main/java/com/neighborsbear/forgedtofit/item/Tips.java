package com.neighborsbear.forgedtofit.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

final class Tips {
    private Tips() {
    }

    static void add(List<Component> lines, String key, Object... args) {
        lines.add(Component.translatable("item.forgedtofit." + key + ".tip", args).withStyle(ChatFormatting.GRAY));
    }
}
