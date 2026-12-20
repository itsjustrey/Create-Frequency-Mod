package dev.ripiters.create_frequency.common.network;

import dev.ripiters.create_frequency.common.network.controller.FrequencyControllerBindPacket;
import dev.ripiters.create_frequency.common.network.controller.FrequencyControllerInputPacket;
import dev.ripiters.create_frequency.common.network.controller.FrequencyControllerStopLecternPacket;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public class CFPackets {
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("2");
        registrar.playToServer(ConfigureFrequencyPacket.TYPE, ConfigureFrequencyPacket.STREAM_CODEC,
            (packet, context) -> packet.handle(context));
        registrar.playToServer(FrequencyListRequestPacket.TYPE, FrequencyListRequestPacket.STREAM_CODEC,
            (packet, context) -> packet.handle(context));
        registrar.playToClient(FrequencyListResponsePacket.TYPE, FrequencyListResponsePacket.STREAM_CODEC,
            (packet, context) -> packet.handle(context));
        registrar.playToServer(FrequencyControllerBindPacket.TYPE, FrequencyControllerBindPacket.STREAM_CODEC,
            (packet, context) -> packet.handle(context));
        registrar.playToServer(FrequencyControllerInputPacket.TYPE, FrequencyControllerInputPacket.STREAM_CODEC,
            (packet, context) -> packet.handle(context));
        registrar.playToServer(FrequencyControllerStopLecternPacket.TYPE, FrequencyControllerStopLecternPacket.STREAM_CODEC,
            (packet, context) -> packet.handle(context));
    }
}
