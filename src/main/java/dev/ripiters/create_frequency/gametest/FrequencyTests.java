package dev.ripiters.create_frequency.gametest;

import dev.ripiters.create_frequency.CreateFrequency;
import dev.ripiters.create_frequency.common.CFDataComponents;
import dev.ripiters.create_frequency.common.CFItems;
import dev.ripiters.create_frequency.common.link.IFrequencyLinkable;
import dev.ripiters.create_frequency.common.network.FrequencyNetworkData;
import dev.ripiters.create_frequency.common.network.FrequencyNetworkHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(CreateFrequency.MODID)
@PrefixGameTestTemplate(false)
public class FrequencyTests {
    @GameTest(template = "empty")
    public static void creativeTabsRebuildWithoutDuplicates(GameTestHelper helper) throws ReflectiveOperationException {
    var tab = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.get(
        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("create", "base"));
    var parameters = new net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters(
        helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess());
    var frequencyTab = dev.ripiters.create_frequency.common.CFCreativeTabs.MAIN.get();
    frequencyTab.buildContents(parameters);
    frequencyTab.buildContents(parameters);
    var parentEntries = new net.neoforged.neoforge.common.util.InsertableLinkedOpenCustomHashSet<ItemStack>(
        net.minecraft.world.item.ItemStackLinkedSet.TYPE_AND_TAG);
    var searchEntries = new net.neoforged.neoforge.common.util.InsertableLinkedOpenCustomHashSet<ItemStack>(
        net.minecraft.world.item.ItemStackLinkedSet.TYPE_AND_TAG);
    var event = new net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent(
        frequencyTab, dev.ripiters.create_frequency.common.CFCreativeTabs.MAIN.getKey(),
        parameters, parentEntries, searchEntries);
    var populate = com.tterrag.registrate.AbstractRegistrate.class.getDeclaredMethod(
        "onBuildCreativeModeTabContents", net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent.class);
    populate.setAccessible(true);
    populate.invoke(CreateFrequency.getRegistrate(), event);
    helper.assertTrue(parentEntries.stream().filter(stack -> stack.is(CFItems.FREQUENCY_CONTROLLER.get())).count() == 1,
        "Registrate must populate Frequency's tab without duplicating generated items");
    var searchTab = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.get(
        net.minecraft.world.item.CreativeModeTabs.SEARCH);
    var searchEvent = new net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent(
        searchTab, net.minecraft.world.item.CreativeModeTabs.SEARCH, parameters, parentEntries, searchEntries);
    populate.invoke(CreateFrequency.getRegistrate(), searchEvent);
    helper.assertTrue(parentEntries.stream().filter(stack -> stack.is(CFItems.FREQUENCY_CONTROLLER.get())).count() == 1,
        "Registrate must not insert Frequency items into the already populated search tab");
    tab.buildContents(parameters);
    tab.buildContents(parameters);
    long transmitters = tab.getDisplayItems().stream().filter(stack -> stack.is(
        dev.ripiters.create_frequency.common.CFBlocks.FREQUENCY_TRANSMITTER.asItem())).count();
    long controllers = tab.getDisplayItems().stream().filter(stack -> stack.is(
        CFItems.FREQUENCY_CONTROLLER.get())).count();
    helper.assertTrue(transmitters == 1 && controllers == 1,
        "Repeated Create tab builds must retain exactly one transmitter and controller");
    helper.succeed();
    }

    @GameTest(template = "empty")
    public static void controllerComponentsAndNetworkData(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var controller = CFItems.FREQUENCY_CONTROLLER.asStack();
        CFDataComponents.setBinds(controller, List.of(5.5f, 42f, 0f, 100f, 1f, 2f));
        var restored = ItemStack.parse(registries, controller.saveOptional(registries)).orElseThrow();
        helper.assertTrue(CFDataComponents.getBinds(restored).equals(CFDataComponents.getBinds(controller)),
            "Controller bindings must survive item data-component serialization");
        var codec = CFDataComponents.CONTROLLER_BINDS.get().codec();
        helper.assertTrue(codec.parse(com.mojang.serialization.JsonOps.INSTANCE,
            com.google.gson.JsonParser.parseString("[-1]")).result().isEmpty(),
            "Persisted controller components must reject invalid frequencies");
        helper.assertTrue(codec.parse(com.mojang.serialization.JsonOps.INSTANCE,
            com.google.gson.JsonParser.parseString("[0,0,0,0,0,0,0]")).result().isEmpty(),
            "Persisted controller components must reject more than six bindings");
        var data = new FrequencyNetworkData();
        data.names.put(5.5f, "Test network");
        var loaded = FrequencyNetworkData.load(data.save(new CompoundTag(), registries), registries);
        helper.assertTrue("Test network".equals(loaded.names.get(5.5f)), "Network names must persist");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void wirelessSignalAndRemoval(GameTestHelper helper) {
        var handler = new FrequencyNetworkHandler();
        var level = helper.getLevel();
        var transmitter = new Actor(false, 12);
        var receiver = new Actor(true, 0);
        handler.addToNetwork(level, transmitter);
        handler.addToNetwork(level, receiver);
        helper.assertTrue(receiver.received == 12, "Wireless receivers must receive the strongest signal");
        handler.removeFromNetwork(level, transmitter, false);
        helper.assertTrue(receiver.received == 0, "Removing a transmitter must clear the receiver signal");
        handler.removeFromNetwork(level, receiver, false);
        helper.succeed();
    }

    private static class Actor implements IFrequencyLinkable {
        private final boolean listening;
        private final int signal;
        private int received;

        Actor(boolean listening, int signal) {
            this.listening = listening;
            this.signal = signal;
        }

        public boolean isListening() { return listening; }
        public int getTransmittedStrength() { return signal; }
        public void setReceivedStrength(int strength) { received = strength; }
        public float getNetworkKey() { return 125.5f; }
        public boolean isAlive() { return true; }
        public BlockPos getLocation() { return BlockPos.ZERO; }
    }
}
