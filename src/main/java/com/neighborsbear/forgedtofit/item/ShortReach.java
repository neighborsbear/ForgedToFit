package com.neighborsbear.forgedtofit.item;

/** A weapon that hits less far than others. Only attacks are shorter: blocks, animals and villagers are used from as far as ever. */
public interface ShortReach {
    double USUAL = 3.0;

    /** In blocks, from the eyes. The usual reach is 3. */
    double attackReach();
}
