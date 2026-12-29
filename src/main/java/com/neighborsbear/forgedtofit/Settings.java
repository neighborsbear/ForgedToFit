package com.neighborsbear.forgedtofit;

import java.util.EnumMap;
import java.util.Map;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** One switch for each feature. The server's switches count for everyone who joins it. */
public final class Settings {
    private static final Map<Feature, ModConfigSpec.BooleanValue> VALUES = new EnumMap<>(Feature.class);
    static final ModConfigSpec SPEC;
    /** The switches of the server this client is connected to, or null. */
    private static volatile Long remote;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Each feature can be switched off. Restart the game or the server afterwards.",
                "In multiplayer the server's file is the one that counts.").push("features");
        for (Feature feature : Feature.values()) {
            VALUES.put(feature, builder.comment(feature.comment).gameRestart().define(feature.key(), true));
        }
        SPEC = builder.pop().build();
    }

    private Settings() {
    }

    public static boolean on(Feature feature) {
        Long server = remote;
        return server != null ? (server >> feature.ordinal() & 1L) != 0L : local(feature);
    }

    public static boolean local(Feature feature) {
        return !SPEC.isLoaded() || VALUES.get(feature).get();
    }

    public static void forget() {
        remote = null;
    }

    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            long bits = 0L;
            for (Feature feature : Feature.values()) {
                if (local(feature)) {
                    bits |= 1L << feature.ordinal();
                }
            }
            PacketDistributor.sendToPlayer(player, new Sync(bits));
        }
    }

    public record Sync(long bits) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(ForgedToFit.id("settings"));
        public static final StreamCodec<ByteBuf, Sync> CODEC = ByteBufCodecs.VAR_LONG.map(Sync::new, Sync::bits);

        @Override
        public Type<Sync> type() {
            return TYPE;
        }

        void accept() {
            remote = this.bits;
        }
    }
}
