package dev.ripiters.create_frequency;

import dev.ripiters.create_frequency.client.FrequencyLinkClientHandler;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import dev.ripiters.create_frequency.common.CFItems;
import dev.ripiters.create_frequency.common.link.controller.FrequencyControllerClientHandler;
import dev.ripiters.create_frequency.common.link.controller.FrequencyControllerItemRenderer;
import dev.ripiters.create_frequency.config.FrequencyConfig;
import net.createmod.catnip.config.ui.BaseConfigScreen;
import net.minecraft.client.player.Input;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;

@EventBusSubscriber(modid = CreateFrequency.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class CreateFrequencyClient {
    public static void registerConfigScreen(net.neoforged.fml.ModContainer container) {
        container.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
            (mod, parent) -> new BaseConfigScreen(parent, CreateFrequency.MODID)
                .withSpecs(null, FrequencyConfig.CLIENT.specification, null));
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (FrequencyControllerClientHandler.MODE != FrequencyControllerClientHandler.Mode.IDLE) {
            Input input = event.getInput();
            input.up = false;
            input.down = false;
            input.left = false;
            input.right = false;
            input.forwardImpulse = 0;
            input.leftImpulse = 0;
            input.jumping = false;
            input.shiftKeyDown = false;
        }
    }

    @SubscribeEvent
    public static void onClientInteract(InputEvent.InteractionKeyMappingTriggered event) {
        if (FrequencyControllerClientHandler.MODE == FrequencyControllerClientHandler.Mode.ACTIVE && FrequencyControllerClientHandler.inLectern()) {
            if (event.isUseItem()) {
                FrequencyControllerClientHandler.deactivateInLectern();
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        FrequencyControllerClientHandler.tick();
        FrequencyLinkClientHandler.tick();
    }

    @EventBusSubscriber(modid = CreateFrequency.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ModEvents {
        @SubscribeEvent
        public static void registerItemExtensions(RegisterClientExtensionsEvent event) {
            event.registerItem(SimpleCustomRenderer.create(CFItems.FREQUENCY_CONTROLLER.get(),
                new FrequencyControllerItemRenderer()), CFItems.FREQUENCY_CONTROLLER.get());
        }

        @SuppressWarnings("removal")
        @SubscribeEvent
        public static void onLoadComplete(FMLLoadCompleteEvent event) {
            CreateFrequency.LOGGER.info("Create Frequency: Config Screen Factory registered successfully.");
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            CreateFrequency.LOGGER.info("Create Frequency Client Setup complete.");
            if (FrequencyConfig.CLIENT.enableExtendedLogging.get()) {
                CreateFrequency.LOGGER.info("Extended logging enabled.");
            }
        }

        @SubscribeEvent
        public static void registerGuiOverlays(RegisterGuiLayersEvent event) {
            event.registerAbove(VanillaGuiLayers.HOTBAR,
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(CreateFrequency.MODID, "frequency_controller"),
                    FrequencyControllerClientHandler.OVERLAY);
        }
    }
}