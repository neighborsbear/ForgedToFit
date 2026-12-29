package com.neighborsbear.forgedtofit.spear;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

// 책무 창을 던진 플레이어의 지금 상태. 저장하지 않는다
public final class ObligeState {
    // 던진 창과 그림자가 있던 인벤토리 칸
    final Map<UUID, Integer> slots = new HashMap<>();
    // 지금 날아가고 있는 창
    UUID target;
    int flightTicks;
    int stuckTicks;
    // 책무와 급류가 함께 붙은 창으로 솟구친 뒤, 처음 땅에 닿을 때까지 낙하 피해가 없다
    boolean noFall;
    int noFallTicks;
}
