package com.vintagerpg.client;

import com.vintagerpg.LauncherItem;
import com.vintagerpg.VintageRpg;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = VintageRpg.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        // пустое оружие показывается без боеголовки
        event.enqueueWork(() -> ItemProperties.register(VintageRpg.LAUNCHER.get(),
                new ResourceLocation(VintageRpg.ID, "loaded"),
                (stack, level, entity, seed) -> LauncherItem.isLoaded(stack) ? 1.0F : 0.0F));
    }

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(VintageRpg.ROCKET_ENTITY.get(), RocketRenderer::new);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("ammo", (gui, graphics, partialTick, width, height) -> drawAmmo(graphics, width, height));
    }

    private static void drawAmmo(GuiGraphics graphics, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.options.hideGui) return;
        ItemStack stack = player.getMainHandItem();
        if (!stack.is(VintageRpg.LAUNCHER.get())) stack = player.getOffhandItem();
        if (!stack.is(VintageRpg.LAUNCHER.get())) return;

        boolean loaded = LauncherItem.isLoaded(stack);
        String reserve = player.getAbilities().instabuild ? "∞" : String.valueOf(LauncherItem.countRockets(player));
        Component text = Component.translatable("hud.vintagerpg.ammo", loaded ? 1 : 0, reserve);
        int x = width - mc.font.width(text) - 10;
        int y = height - 30;
        graphics.drawString(mc.font, text, x, y, loaded ? 0xFFFFFF : 0xFF5555);

        if (!loaded && player.isUsingItem() && player.getUseItem().is(VintageRpg.LAUNCHER.get())) {
            float p = Math.min(1.0F, player.getTicksUsingItem() / (float) LauncherItem.RELOAD_TICKS);
            graphics.fill(width - 90, y + 12, width - 10, y + 16, 0xAA000000);
            graphics.fill(width - 90, y + 12, width - 90 + (int) (80 * p), y + 16, 0xFF9AA04A);
        }
    }
}
