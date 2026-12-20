package dev.ripiters.create_frequency.common;

import com.mojang.serialization.Codec;
import dev.ripiters.create_frequency.CreateFrequency;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public class CFDataComponents {
    private static final DeferredRegister<DataComponentType<?>> TYPES =
        DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, CreateFrequency.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<Float>>> CONTROLLER_BINDS =
        TYPES.register("controller_binds", () -> DataComponentType.<List<Float>>builder()
            .persistent(Codec.FLOAT.listOf().validate(binds ->
                binds.size() <= 6 && binds.stream().allMatch(value -> Float.isFinite(value) && value >= 0)
                    ? com.mojang.serialization.DataResult.success(List.copyOf(binds))
                    : com.mojang.serialization.DataResult.error(() -> "Controller bindings require up to six finite, nonnegative frequencies")))
            .networkSynchronized(ByteBufCodecs.FLOAT.apply(ByteBufCodecs.list(6)))
            .build());

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }

    public static List<Float> getBinds(ItemStack stack) {
        return stack.getOrDefault(CONTROLLER_BINDS.get(), List.of());
    }

    public static void setBinds(ItemStack stack, List<Float> binds) {
        stack.set(CONTROLLER_BINDS.get(), binds.stream().limit(6)
            .map(value -> Float.isFinite(value) && value >= 0 ? value : 0f).toList());
    }
}
