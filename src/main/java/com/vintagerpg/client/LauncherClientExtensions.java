package com.vintagerpg.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.vintagerpg.LauncherItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public class LauncherClientExtensions implements IClientItemExtensions {
    private static final HumanoidModel.ArmPose POSE =
            HumanoidModel.ArmPose.create("VINTAGERPG_SHOULDER", true, LauncherClientExtensions::pose);

    @Override
    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        return POSE;
    }

    /** Третье лицо: труба на плече; при перезарядке вторая рука досылает ракету. */
    private static void pose(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        boolean right = arm == HumanoidArm.RIGHT;
        float side = right ? 1 : -1;
        ModelPart main = right ? model.rightArm : model.leftArm;
        ModelPart off = right ? model.leftArm : model.rightArm;
        main.xRot = -Mth.HALF_PI + model.head.xRot;
        main.yRot = model.head.yRot;
        off.xRot = -Mth.HALF_PI + model.head.xRot + 0.1F;
        off.yRot = model.head.yRot + side * 0.65F;
        if (entity.isUsingItem() && !LauncherItem.isLoaded(entity.getUseItem())) {
            float p = Math.min(1.0F, entity.getTicksUsingItem() / (float) LauncherItem.RELOAD_TICKS);
            main.xRot = -0.9F;
            off.xRot = -1.1F + Mth.sin(p * Mth.PI * 3) * 0.35F;
            off.yRot = side * (0.8F - 0.3F * p);
        }
    }

    /** Первое лицо: положение в руке, отдача и перезарядка. */
    @Override
    public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                           float partialTick, float equipProcess, float swingProcess) {
        float side = arm == HumanoidArm.RIGHT ? 1 : -1;
        pose.translate(side * 0.56F, -0.52F - equipProcess * 0.6F, -0.72F);

        InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (player.isUsingItem() && player.getUsedItemHand() == hand && !LauncherItem.isLoaded(stack)) {
            float p = Math.min(1.0F, (player.getTicksUsingItem() + partialTick) / LauncherItem.RELOAD_TICKS);
            // плавный вход в позу и возврат
            float s = Mth.clamp(Math.min(p, 1 - p) * 5.0F, 0.0F, 1.0F);
            s = s * s * (3 - 2 * s);
            // толчок в момент досылания ракеты
            float push = Math.max(0.0F, 1 - Math.abs(p - 0.55F) * 10.0F);
            pose.translate(-side * 0.25F * s, -0.1F * s - 0.04F * push, 0.1F * push);
            pose.mulPose(Axis.YP.rotationDegrees(side * 35.0F * s));
            pose.mulPose(Axis.XP.rotationDegrees(20.0F * s));
            pose.mulPose(Axis.ZP.rotationDegrees(side * 20.0F * s));
        }

        float r = ClientFx.recoil(player, partialTick);
        pose.translate(0, 0.07F * r, 0.3F * r);
        pose.mulPose(Axis.XP.rotationDegrees(14.0F * r));
        return true;
    }
}
