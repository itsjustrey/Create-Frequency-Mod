package dev.ripiters.create_frequency.common.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import dev.ripiters.create_frequency.CreateFrequency;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.Supplier;

public class FrequencyListRequestPacket implements CustomPacketPayload {
    public static final Type<FrequencyListRequestPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CreateFrequency.MODID, "frequency_list_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FrequencyListRequestPacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> packet.encode(buf), FrequencyListRequestPacket::decode);
    @Override
    public Type<FrequencyListRequestPacket> type() { return TYPE; }


    private final BlockPos pos;

    public FrequencyListRequestPacket(BlockPos pos) {
        this.pos = pos;
    }

    public static FrequencyListRequestPacket decode(FriendlyByteBuf buf) {
        return new FrequencyListRequestPacket(buf.readBlockPos());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) ctx.player();
            if (player == null) {
                return;
            }

            Level level = player.level();
            if (!level.isLoaded(pos) || player.blockPosition().distSqr(pos) > 4096) {
                return;
            }

            PacketDistributor.sendToPlayer(
                    player,
                    new FrequencyListResponsePacket(pos, FrequencyNetworkHandler.getActiveFrequencies(level))
            );
        });
    }
}
