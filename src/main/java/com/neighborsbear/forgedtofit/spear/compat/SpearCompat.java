package com.neighborsbear.forgedtofit.spear.compat;

import com.neighborsbear.forgedtofit.Feature;

// 설치된 모드 중에서 창을 주는 모드를 고른다
public final class SpearCompat {
    private static SpearProvider provider;

    private SpearCompat() {
    }

    public static SpearProvider get() {
        if (provider == null) {
            provider = find();
        }
        return provider;
    }

    // 창을 주는 모드가 있고 기능이 켜져 있는지. 창 모드는 없어도 된다
    public static boolean active() {
        return SpearModMixinPlugin.selected() != null && Feature.SPEARS.on();
    }

    // 구현 클래스는 그 모드가 설치됐을 때만 로드된다
    private static SpearProvider find() {
        String selected = SpearModMixinPlugin.selected();
        if (SpearModMixinPlugin.BACKPORTED_SPEARS.equals(selected)) {
            return new BackportedSpearsProvider();
        }
        if (SpearModMixinPlugin.VANILLA_BACKPORT.equals(selected)) {
            return new VanillaBackportProvider();
        }
        throw new IllegalStateException("No supported spear mod");
    }
}
