package com.hairuiaa.aeromissiles.content;

import com.hairuiaa.aeromissiles.AeroMissiles;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class AeroItems {
    private AeroItems() {
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AeroMissiles.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AeroMissiles.MOD_ID);

    public static final DeferredItem<BlockItem> AVIONICS_CORE = ITEMS.registerSimpleBlockItem("avionics_core", AeroBlocks.AVIONICS_CORE);
    public static final DeferredItem<BlockItem> RADAR = ITEMS.registerSimpleBlockItem("radar", AeroBlocks.RADAR);
    public static final DeferredItem<BlockItem> HARDPOINT = ITEMS.registerSimpleBlockItem("hardpoint", AeroBlocks.HARDPOINT);
    public static final DeferredItem<Item> ACTIVE_RADAR_MISSILE = ITEMS.registerSimpleItem("active_radar_missile", new Item.Properties().stacksTo(16));
    public static final DeferredItem<Item> RADAR_HELMET = ITEMS.register("radar_helmet",
            () -> new ArmorItem(ArmorMaterials.IRON, ArmorItem.Type.HELMET, new Item.Properties().durability(275)));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.aeromissiles"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> ACTIVE_RADAR_MISSILE.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(AVIONICS_CORE.get());
                output.accept(RADAR.get());
                output.accept(HARDPOINT.get());
                output.accept(RADAR_HELMET.get());
                output.accept(ACTIVE_RADAR_MISSILE.get());
            })
            .build());

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
        TABS.register(eventBus);
    }
}
