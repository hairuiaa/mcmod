package com.hairuiaa.aeromissiles;

import com.hairuiaa.aeromissiles.content.AeroBlocks;
import com.hairuiaa.aeromissiles.content.AeroEntityTypes;
import com.hairuiaa.aeromissiles.content.AeroItems;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(AeroMissiles.MOD_ID)
public final class AeroMissiles {
    public static final String MOD_ID = "aeromissiles";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AeroMissiles(IEventBus modEventBus) {
        AeroBlocks.register(modEventBus);
        AeroItems.register(modEventBus);
        AeroEntityTypes.register(modEventBus);
        NeoForge.EVENT_BUS.register(new ServerEvents());
    }
}
