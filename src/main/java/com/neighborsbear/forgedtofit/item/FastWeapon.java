package com.neighborsbear.forgedtofit.item;

/** A weapon that hits faster than the half second in which a mob cannot be hurt again. */
public interface FastWeapon {
    /** How long the target cannot be hurt again, in ticks. */
    int hurtPause();
}
