package dev.ripiters.create_frequency;

import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import dev.ripiters.create_frequency.common.*;
import dev.ripiters.create_frequency.common.network.CFPackets;
import dev.ripiters.create_frequency.common.network.FrequencyNetworkHandler;
import dev.ripiters.create_frequency.config.FrequencyConfig;
import net.createmod.catnip.lang.FontHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(CreateFrequency.MODID)
public class CreateFrequency {
    public static final String MODID = "create_frequency";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final FrequencyNetworkHandler FREQUENCY_NETWORK_HANDLER = new FrequencyNetworkHandler();

    private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID)
            .setTooltipModifierFactory(item ->
                    new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                            .andThen(TooltipModifier.mapNull(KineticStats.create(item)))
            );

    @SuppressWarnings("removal")
    public CreateFrequency(IEventBus modEventBus, ModContainer modContainer) {

        REGISTRATE.registerEventListeners(modEventBus);
        CFCreativeTabs.register(modEventBus);
        REGISTRATE.setCreativeTab(CFCreativeTabs.MAIN);
        REGISTRATE.defaultCreativeTab(CFCreativeTabs.MAIN.getKey());

        modEventBus.addListener(CFCreativeTabEvents::addCreativeContents);
        CFBlocks.register();
        CFItems.register();
        CFBlockEntityTypes.register();
        CFMenuTypes.register();
        CFDataComponents.register(modEventBus);

        FrequencyConfig.register(modContainer);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(CFPackets::register);
        if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT)
            CreateFrequencyClient.registerConfigScreen(modContainer);

        CreateFrequency.LOGGER.debug("Create Frequency Registration complete.");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        CreateFrequency.LOGGER.debug("Create Frequency Common Setup complete.");
    }

    public static CreateRegistrate getRegistrate() {
        return REGISTRATE;
    }
}