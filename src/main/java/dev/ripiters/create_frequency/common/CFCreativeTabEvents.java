package dev.ripiters.create_frequency.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

public final class CFCreativeTabEvents {

    private CFCreativeTabEvents() {
    }

    public static void addCreativeContents(BuildCreativeModeTabContentsEvent event) {
        ResourceLocation tabId = event.getTabKey().location();
        // Only inject into the main Create tab, not Building Blocks or any other Create tab.
        if (!"create".equals(tabId.getNamespace()) || !"base".equals(tabId.getPath())) {
            return;
        }

        acceptIfMissing(event, CFBlocks.FREQUENCY_TRANSMITTER.get());
        acceptIfMissing(event, CFItems.FREQUENCY_CONTROLLER.get());
    }

    private static void acceptIfMissing(BuildCreativeModeTabContentsEvent event, ItemLike item) {
        ItemStack stack = new ItemStack(item);
        boolean inParent = event.getParentEntries().stream()
                .anyMatch(existing -> ItemStack.isSameItemSameComponents(existing, stack));
        boolean inSearch = event.getSearchEntries().stream()
                .anyMatch(existing -> ItemStack.isSameItemSameComponents(existing, stack));
        if (!inParent && !inSearch) {
            event.accept(stack);
        } else if (!inParent) {
            event.accept(stack, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
        } else if (!inSearch) {
            event.accept(stack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
        }
    }
}
