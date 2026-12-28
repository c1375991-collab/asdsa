package com.vintagerpg.client;

import net.minecraft.world.entity.player.Player;

/** Состояние отдачи локального игрока. */
public final class ClientFx {
    private static final float DURATION = 10.0F;
    private static int start = -1000;

    public static void startRecoil(Player player) {
        start = player.tickCount;
    }

    /** 1 в момент выстрела, плавно до 0. */
    public static float recoil(Player player, float partialTick) {
        float age = player.tickCount + partialTick - start;
        if (age < 0 || age >= DURATION) return 0;
        float f = 1 - age / DURATION;
        return f * f;
    }
}
