package com.vintagerpg.client;

import com.vintagerpg.VintageRpg;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = VintageRpg.ID, value = Dist.CLIENT)
public final class CameraKick {

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float r = ClientFx.recoil(mc.player, (float) event.getPartialTick());
        event.setPitch(event.getPitch() - 4.0F * r);
    }
}
