package com.neighborsbear.forgedtofit.item;

import java.util.List;

import com.neighborsbear.forgedtofit.Feature;
import com.neighborsbear.forgedtofit.ModContent;

import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Held with the right button it spins and pushes everyone away without hurting them. Its hits shove. */
public class StaffItem extends Item {
    public static final double SPIN_RADIUS = 2.5;
    private static final int PUSH_EVERY = 5;
    private static final int WEAR_EVERY = 20;

    public StaffItem(Item.Properties properties) {
        super(properties);
    }

    public static ItemAttributeModifiers attributes(double damage) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, damage - 1.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_KNOCKBACK, new AttributeModifier(com.neighborsbear.forgedtofit.ForgedToFit.id("staff_shove"), 1.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!Feature.STAFF.on()) {
            return InteractionResultHolder.pass(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        int used = this.getUseDuration(stack, user) - remaining;
        if (!level.isClientSide) {
            spin(level, user, stack, used, LivingEntity.getSlotForHand(user.getUsedItemHand()));
        }
    }

    /** One tick of spinning, of any staff. */
    public static void spin(Level level, LivingEntity user, ItemStack stack, int used, EquipmentSlot slot) {
        if (used == 0) {
            return;
        }
        if (used % 8 == 1) {
            level.playSound(null, user, ModContent.STAFF_SPIN.get(), user.getSoundSource(), 0.6F, 0.9F + level.random.nextFloat() * 0.2F);
        }
        if (used % PUSH_EVERY == 0) {
            pushAway(user);
        }
        if (used % WEAR_EVERY == 0) {
            stack.hurtAndBreak(1, user, slot);
        }
    }

    /** Everyone close by is pushed, big mobs less so. */
    public static void pushAway(LivingEntity user) {
        for (LivingEntity other : user.level().getEntitiesOfClass(LivingEntity.class, user.getBoundingBox().inflate(SPIN_RADIUS, 0.5, SPIN_RADIUS))) {
            if (other == user || other instanceof ArmorStand || user.isPassengerOfSameVehicle(other)
                    || other.getBoundingBox().distanceToSqr(user.position().add(0, user.getBbHeight() / 2, 0)) > SPIN_RADIUS * SPIN_RADIUS) {
                continue;
            }
            Vec3 away = user.position().subtract(other.position());
            double size = Math.max(1.0, other.getBbWidth() * other.getBbHeight() / 1.2);
            other.knockback(0.6 / size, away.x, away.z);
            other.hurtMarked = true;
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return stack.is(ModContent.STAFF.get()) && (repair.is(ItemTags.PLANKS) || repair.is(Items.BAMBOO));
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return !enchantment.is(Enchantments.SWEEPING_EDGE) && super.supportsEnchantment(stack, enchantment);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Tips.add(lines, "staff");
    }
}
