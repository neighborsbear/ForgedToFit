package com.neighborsbear.forgedtofit.item;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.neighborsbear.forgedtofit.ModContent;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

/**
 * What is in a dagger sheath. Blades that are the same in everything, wear and enchantments too, are kept as one and a number,
 * as an item that wears out cannot be a stack of its own.
 */
public record SheathContents(List<Entry> entries, int selected) implements TooltipComponent {
    public static final int CAPACITY = 64;
    public static final SheathContents EMPTY = new SheathContents(List.of(), 0);
    public static final Codec<SheathContents> CODEC = RecordCodecBuilder.create(i -> i.group(
            Entry.CODEC.listOf().fieldOf("entries").forGetter(SheathContents::entries),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("selected", 0).forGetter(SheathContents::selected)).apply(i, SheathContents::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, SheathContents> STREAM_CODEC = StreamCodec.composite(
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list()), SheathContents::entries,
            ByteBufCodecs.VAR_INT, SheathContents::selected, SheathContents::new);

    public SheathContents {
        entries = List.copyOf(entries);
        selected = entries.isEmpty() ? 0 : Math.clamp(selected, 0, entries.size() - 1);
    }

    public static SheathContents of(ItemStack sheath) {
        return sheath.getOrDefault(ModContent.SHEATH_CONTENTS.get(), EMPTY);
    }

    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    public int size() {
        return this.entries.stream().mapToInt(Entry::count).sum();
    }

    public int room() {
        return CAPACITY - this.size();
    }

    /** One of the chosen kind. */
    public ItemStack chosen() {
        return this.isEmpty() ? ItemStack.EMPTY : this.entries.get(this.selected).item().copy();
    }

    public SheathContents choosing(int index) {
        return new SheathContents(this.entries, index);
    }

    public SheathContents with(ItemStack blade) {
        List<Entry> list = new ArrayList<>(this.entries);
        for (int i = 0; i < list.size(); i++) {
            if (ItemStack.isSameItemSameComponents(list.get(i).item(), blade)) {
                list.set(i, new Entry(list.get(i).item(), list.get(i).count() + 1));
                return new SheathContents(list, this.selected);
            }
        }
        list.add(new Entry(blade.copyWithCount(1), 1));
        return new SheathContents(list, this.selected);
    }

    public SheathContents withoutOne() {
        List<Entry> list = new ArrayList<>(this.entries);
        Entry entry = list.get(this.selected);
        if (entry.count() > 1) {
            list.set(this.selected, new Entry(entry.item(), entry.count() - 1));
        } else {
            list.remove(this.selected);
        }
        return new SheathContents(list, this.selected);
    }

    public record Entry(ItemStack item, int count) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStack.SINGLE_ITEM_CODEC.fieldOf("item").forGetter(Entry::item),
                ExtraCodecs.intRange(1, CAPACITY).fieldOf("count").forGetter(Entry::count)).apply(i, Entry::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Entry::item, ByteBufCodecs.VAR_INT, Entry::count, Entry::new);

        @Override
        public boolean equals(Object other) {
            return other instanceof Entry entry && this.count == entry.count && ItemStack.matches(this.item, entry.item);
        }

        @Override
        public int hashCode() {
            return 31 * ItemStack.hashItemAndComponents(this.item) + this.count;
        }
    }
}
