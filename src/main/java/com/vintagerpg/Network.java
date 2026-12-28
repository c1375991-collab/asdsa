package com.vintagerpg;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** Пакет «выстрелить» от клиента к серверу. */
public final class Network {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(VintageRpg.ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public static final class Fire {
    }

    public static void register() {
        CHANNEL.registerMessage(0, Fire.class, (message, buffer) -> { }, buffer -> new Fire(), (message, context) -> {
            context.get().enqueueWork(() -> {
                ServerPlayer player = context.get().getSender();
                if (player != null && player.getMainHandItem().getItem() instanceof LauncherItem launcher) {
                    launcher.tryFire(player);
                }
            });
            context.get().setPacketHandled(true);
        });
    }
}
