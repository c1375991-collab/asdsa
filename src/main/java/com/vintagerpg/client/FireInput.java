package com.vintagerpg.client;

import com.vintagerpg.LauncherItem;
import com.vintagerpg.Network;
import com.vintagerpg.VintageRpg;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = VintageRpg.ID, value = Dist.CLIENT)
public final class FireInput {

    @SubscribeEvent
    public static void attack(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (!event.isAttack() || player == null) return;
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof LauncherItem)) return;

        // обычный удар и ломание блоков отменяются
        event.setCanceled(true);
        event.setSwingHand(false);

        if (player.isSpectator() || !LauncherItem.isLoaded(stack)
                || player.getCooldowns().isOnCooldown(stack.getItem())) return;
        Network.CHANNEL.sendToServer(new Network.Fire());
        player.getCooldowns().addCooldown(stack.getItem(), 20);
        ClientFx.startRecoil(player);
    }
}
