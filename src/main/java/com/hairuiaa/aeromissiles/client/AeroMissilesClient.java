package com.hairuiaa.aeromissiles.client;

import com.hairuiaa.aeromissiles.AeroMissiles;
import com.hairuiaa.aeromissiles.content.AeroItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

@EventBusSubscriber(modid = AeroMissiles.MOD_ID, value = Dist.CLIENT)
public final class AeroMissilesClient {
    private AeroMissilesClient() {
    }

    @SubscribeEvent
    public static void renderHelmetHud(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || !minecraft.player.getItemBySlot(EquipmentSlot.HEAD).is(AeroItems.RADAR_HELMET.get())) {
            return;
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int x = 8;
        int y = minecraft.getWindow().getGuiScaledHeight() - 42;
        graphics.drawString(minecraft.font, Component.translatable("hud.aeromissiles.online"), x, y, 0x55FFAA);
        graphics.drawString(minecraft.font, Component.translatable("hud.aeromissiles.server_authoritative"), x, y + 11, 0xA0D8FF);
    }
}
