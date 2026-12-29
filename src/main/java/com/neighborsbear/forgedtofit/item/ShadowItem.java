package com.neighborsbear.forgedtofit.item;

import java.util.List;
import java.util.UUID;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.neighborsbear.forgedtofit.ModContent;
import com.neighborsbear.forgedtofit.spear.Oblige;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** What is left in the hand of a spear thrown with Oblige. A right click flies to the spear. */
public class ShadowItem extends Item {
    public ShadowItem(Item.Properties properties) {
        super(properties);
    }

    public static Link link(ItemStack stack) {
        return stack.get(ModContent.SHADOW_LINK.get());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Link link = link(stack);
        if (link == null) {
            return InteractionResultHolder.pass(stack);
        }
        if (player instanceof ServerPlayer flier) {
            Oblige.fly(flier, link);
        }
        player.getCooldowns().addCooldown(this, 10);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Wherever it ends up on the ground, it is the spear again. */
    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        Link link = link(stack);
        if (link != null && !entity.level().isClientSide) {
            entity.setItem(Oblige.takeBack(entity.getServer(), link));
        }
        return false;
    }

    @Override
    public Component getName(ItemStack stack) {
        Link link = link(stack);
        return link == null ? super.getName(stack) : Component.translatable("item.forgedtofit.spear_shadow.of", link.spear().getHoverName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Tips.add(lines, "spear_shadow");
    }

    /** The thrown spear and what it was as an item. */
    public record Link(UUID entity, ItemStack spear) {
        public static final Codec<Link> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("entity").forGetter(Link::entity), ItemStack.CODEC.fieldOf("spear").forGetter(Link::spear)).apply(i, Link::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Link> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Link::entity, ItemStack.STREAM_CODEC, Link::spear, Link::new);

        @Override
        public boolean equals(Object other) {
            return other instanceof Link link && this.entity.equals(link.entity) && ItemStack.matches(this.spear, link.spear);
        }

        @Override
        public int hashCode() {
            return this.entity.hashCode();
        }
    }
}
