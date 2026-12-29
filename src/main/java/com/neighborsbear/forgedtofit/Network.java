package com.neighborsbear.forgedtofit;

import com.neighborsbear.forgedtofit.combat.Gauntlets;
import com.neighborsbear.forgedtofit.combat.Sheaths;
import com.neighborsbear.forgedtofit.spear.ModClientNetwork;
import com.neighborsbear.forgedtofit.spear.ServerPayloadHandler;
import com.neighborsbear.forgedtofit.spear.ThrowPoseBroadcastPayload;
import com.neighborsbear.forgedtofit.spear.ThrowPosePayload;
import com.neighborsbear.forgedtofit.spear.ThrowPoseSync;
import com.neighborsbear.forgedtofit.spear.ThrowRequestPayload;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class Network {
    private Network() {
    }

    static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(Settings.Sync.TYPE, Settings.Sync.CODEC, (sync, context) -> sync.accept());
        registrar.playToServer(Strike.TYPE, Strike.CODEC, (strike, context) -> Gauntlets.setOffhandStrike(context.player(), strike.offhand()));
        registrar.playToServer(Guard.TYPE, Guard.CODEC, (guard, context) -> Gauntlets.setGuarding(context.player(), guard.on()));
        registrar.playToServer(ChooseBlade.TYPE, ChooseBlade.CODEC, (choice, context) -> Sheaths.choose(context.player(), choice.slot(), choice.chosen()));
        registrar.playToServer(ThrowRequestPayload.TYPE, ThrowRequestPayload.STREAM_CODEC, ServerPayloadHandler::handleThrowRequest);
        registrar.playToServer(ThrowPosePayload.TYPE, ThrowPosePayload.STREAM_CODEC, ThrowPoseSync::handleClientUpdate);
        registrar.playToClient(ThrowPoseBroadcastPayload.TYPE, ThrowPoseBroadcastPayload.STREAM_CODEC, (payload, context) -> ModClientNetwork.handleThrowPose(payload, context));
    }

    /** Sent just before an attack with two daggers: which one hits. */
    public record Strike(boolean offhand) implements CustomPacketPayload {
        static final Type<Strike> TYPE = new Type<>(ForgedToFit.id("strike"));
        static final StreamCodec<ByteBuf, Strike> CODEC = ByteBufCodecs.BOOL.map(Strike::new, Strike::offhand);

        @Override
        public Type<Strike> type() {
            return TYPE;
        }
    }

    /** The bare hand's right button, with a gauntlet worn. */
    public record Guard(boolean on) implements CustomPacketPayload {
        static final Type<Guard> TYPE = new Type<>(ForgedToFit.id("guard"));
        static final StreamCodec<ByteBuf, Guard> CODEC = ByteBufCodecs.BOOL.map(Guard::new, Guard::on);

        @Override
        public Type<Guard> type() {
            return TYPE;
        }
    }

    public record ChooseBlade(int slot, int chosen) implements CustomPacketPayload {
        static final Type<ChooseBlade> TYPE = new Type<>(ForgedToFit.id("choose_blade"));
        static final StreamCodec<ByteBuf, ChooseBlade> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, ChooseBlade::slot, ByteBufCodecs.VAR_INT, ChooseBlade::chosen, ChooseBlade::new);

        @Override
        public Type<ChooseBlade> type() {
            return TYPE;
        }
    }
}
