package com.neighborsbear.forgedtofit.item;

import com.neighborsbear.forgedtofit.combat.Blades;
import java.util.List;
import java.util.Optional;

import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.ModTags;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;

/** Holds up to 64 daggers and knives. Used like a bundle; the mouse wheel chooses the kind that comes out. */
public class SheathItem extends Item {
    public SheathItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack sheath, Slot slot, ClickAction action, Player player) {
        if (sheath.getCount() != 1 || action != ClickAction.SECONDARY) {
            return false;
        }
        SheathContents contents = SheathContents.of(sheath);
        if (slot.getItem().isEmpty()) {
            if (!contents.isEmpty() && slot.mayPlace(contents.chosen())) {
                slot.safeInsert(contents.chosen());
                sheath.set(ModContent.SHEATH_CONTENTS.get(), contents.withoutOne());
                player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 1.0F);
            }
        } else if (fits(contents, slot.getItem()) && slot.mayPickup(player)) {
            sheath.set(ModContent.SHEATH_CONTENTS.get(), contents.with(slot.safeTake(1, 1, player)));
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 1.0F);
        }
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack sheath, ItemStack carried, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (sheath.getCount() != 1 || action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }
        SheathContents contents = SheathContents.of(sheath);
        if (carried.isEmpty()) {
            if (!contents.isEmpty()) {
                access.set(contents.chosen());
                sheath.set(ModContent.SHEATH_CONTENTS.get(), contents.withoutOne());
                player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 1.0F);
            }
        } else if (fits(contents, carried)) {
            sheath.set(ModContent.SHEATH_CONTENTS.get(), contents.with(carried.split(1)));
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 1.0F);
        }
        return true;
    }

    private static boolean fits(SheathContents contents, ItemStack stack) {
        return Blades.isBlade(stack) && contents.room() > 0;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !SheathContents.of(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.min(1 + 12 * SheathContents.of(stack).size() / SheathContents.CAPACITY, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.color(0.4F, 0.4F, 1.0F);
    }

    @Override
    public boolean canFitInsideContainerItems(ItemStack stack) {
        return SheathContents.of(stack).isEmpty();
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        SheathContents contents = SheathContents.of(stack);
        return contents.isEmpty() || stack.has(DataComponents.HIDE_ADDITIONAL_TOOLTIP) ? Optional.empty() : Optional.of(contents);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        SheathContents contents = SheathContents.of(stack);
        Tips.add(lines, contents.entries().size() > 1 ? "dagger_sheath.wheel" : "dagger_sheath");
        lines.add(Component.translatable("item.minecraft.bundle.fullness", contents.size(), SheathContents.CAPACITY).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void onDestroyed(ItemEntity entity) {
        SheathContents contents = SheathContents.of(entity.getItem());
        entity.getItem().set(ModContent.SHEATH_CONTENTS.get(), SheathContents.EMPTY);
        ItemUtils.onContainerDestroyed(entity, contents.entries().stream()
                .flatMap(e -> java.util.stream.IntStream.range(0, e.count()).mapToObj(i -> e.item().copy())).toList());
    }
}
