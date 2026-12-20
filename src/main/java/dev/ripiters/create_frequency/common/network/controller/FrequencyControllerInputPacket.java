package dev.ripiters.create_frequency.common.network.controller;

import dev.ripiters.create_frequency.common.link.controller.FrequencyControllerItem;
import dev.ripiters.create_frequency.common.link.controller.FrequencyControllerServerHandler;
import dev.ripiters.create_frequency.common.link.controller.LecternFrequencyControllerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import dev.ripiters.create_frequency.CreateFrequency;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.UnknownNullability;

import java.util.*;
import java.util.stream.Collectors;

public class FrequencyControllerInputPacket extends FrequencyControllerPacketBase implements CustomPacketPayload {
    public static final Type<FrequencyControllerInputPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(CreateFrequency.MODID, "frequency_controller_input"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FrequencyControllerInputPacket> STREAM_CODEC = StreamCodec.of((buf, packet) -> packet.encode(buf), FrequencyControllerInputPacket::decode);
    @Override
    public Type<FrequencyControllerInputPacket> type() { return TYPE; }


    private final Collection<Integer> activatedButtons;
    private final boolean press;

    public FrequencyControllerInputPacket(List<Integer> activatedButtons, boolean press, Optional<BlockPos> lecternPos) {
        super(lecternPos.orElse(null));
        this.activatedButtons = activatedButtons;
        this.press = press;
    }

    public FrequencyControllerInputPacket(Collection<Integer> activatedButtons, boolean press) {
        this(new ArrayList<>(activatedButtons), press, Optional.empty());
    }

    public static FrequencyControllerInputPacket decode(FriendlyByteBuf buf) {
        List<Integer> activatedButtons = buf.readList(FriendlyByteBuf::readVarInt);
        boolean press = buf.readBoolean();
        BlockPos lecternPos = buf.readNullable(buffer -> buffer.readBlockPos());
        return new FrequencyControllerInputPacket(activatedButtons, press, Optional.ofNullable(lecternPos));
    }

    @Override
    public void encodeData(FriendlyByteBuf buf) {
        buf.writeCollection(new ArrayList<>(activatedButtons), FriendlyByteBuf::writeVarInt);
        buf.writeBoolean(press);
        buf.writeNullable(getLecternPos(), (buffer, position) -> buffer.writeBlockPos(position));
    }

    public void encode(FriendlyByteBuf buf) {
        encodeData(buf);
    }

    @Override
    protected void handleItem(ServerPlayer player, ItemStack heldItem) {
        if (player.isSpectator() && press) return;
        if (activatedButtons.size() > 6
            || activatedButtons.stream().anyMatch(index -> index < 0 || index >= 6)) return;

        List<Float> frequencies = activatedButtons.stream()
                .map(i -> FrequencyControllerItem.getBindFrequency(heldItem, i))
                .collect(Collectors.toList());

        FrequencyControllerServerHandler.receivePressed(
                player.level(),
                player.blockPosition(),
                player.getUUID(),
                frequencies,
                press
        );
    }

    @Override
    protected void handleLectern(ServerPlayer player, @UnknownNullability LecternFrequencyControllerBlockEntity lectern) {
        handleItem(player, lectern.getController());
    }
}