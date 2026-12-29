package com.neighborsbear.forgedtofit.item;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The bow and the crossbow that are found. Their arrows hit half again as hard. */
public final class FoundRanged {
    private static final double STRONGER = 1.0;

    private FoundRanged() {
    }

    public static class Bow extends BowItem {
        public Bow(Item.Properties properties) {
            super(properties);
        }

        @Override
        public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectile, ItemStack weapon) {
            arrow.setBaseDamage(arrow.getBaseDamage() + STRONGER);
            return arrow;
        }
    }

    public static class Crossbow extends CrossbowItem {
        public Crossbow(Item.Properties properties) {
            super(properties);
        }

        @Override
        public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectile, ItemStack weapon) {
            arrow.setBaseDamage(arrow.getBaseDamage() + STRONGER);
            return arrow;
        }
    }
}
