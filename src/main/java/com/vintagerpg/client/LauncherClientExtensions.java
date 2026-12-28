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

    /** Third-person pose with distinct lower, insert, lock and settle phases. */
    private static void pose(HumanoidModel<?> model, LivingEntity entity, HumanoidArm arm) {
        boolean right = arm == HumanoidArm.RIGHT;
        float side = right ? 1.0F : -1.0F;
        ModelPart main = right ? model.rightArm : model.leftArm;
        ModelPart off = right ? model.leftArm : model.rightArm;

        main.xRot = -Mth.HALF_PI + model.head.xRot;
        main.yRot = model.head.yRot;
        off.xRot = -Mth.HALF_PI + model.head.xRot + 0.1F;
        off.yRot = model.head.yRot + side * 0.65F;

        if (entity.isUsingItem() && !LauncherItem.isLoaded(entity.getUseItem())) {
            float p = Mth.clamp(entity.getTicksUsingItem() / (float) LauncherItem.RELOAD_TICKS, 0.0F, 1.0F);
            float lower = range(p, 0.00F, 0.20F);
            float insert = range(p, 0.20F, 0.58F);
            float lock = range(p, 0.58F, 0.78F);
            float settle = range(p, 0.78F, 1.00F);

            main.xRot += 0.20F * lower - 0.12F * insert + 0.10F * lock - 0.20F * settle;
            main.yRot += side * (0.10F * lower - 0.08F * lock);
            off.xRot += 0.18F * lower - 0.28F * insert + 0.16F * lock - 0.06F * settle;
            off.yRot += side * (-0.22F * lower + 0.12F * insert - 0.18F * lock);
        }
    }

    /** First-person item transform: a readable multi-stage reload motion and recoil. */
    @Override
    public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                           float partialTick, float equipProcess, float swingProcess) {
        float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        pose.translate(side * 0.56F, -0.52F - equipProcess * 0.6F, -0.72F);

        InteractionHand hand = arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        if (player.isUsingItem() && player.getUsedItemHand() == hand && !LauncherItem.isLoaded(stack)) {
            float p = Mth.clamp((player.getTicksUsingItem() + partialTick) / LauncherItem.RELOAD_TICKS, 0.0F, 1.0F);
            float lower = range(p, 0.00F, 0.22F);
            float insert = range(p, 0.22F, 0.60F);
            float lock = range(p, 0.60F, 0.80F);
            float settle = range(p, 0.80F, 1.00F);

            // Lower the launcher, guide the loading hand, lock the mechanism, then return to aim.
            float dip = 0.13F * lower + 0.05F * insert + 0.03F * lock - 0.21F * settle;
            float yaw = 17.0F * lower - 8.0F * insert + 13.0F * lock - 22.0F * settle;
            float roll = side * (10.0F * lower - 7.0F * insert + 16.0F * lock - 19.0F * settle);
            float push = pulse(p, 0.43F, 0.59F);
            float latch = pulse(p, 0.62F, 0.76F);

            pose.translate(-side * (0.07F * lower + 0.13F * insert), -dip - 0.035F * push,
                    0.045F * lower + 0.12F * push - 0.035F * latch);
            pose.mulPose(Axis.YP.rotationDegrees(side * yaw));
            pose.mulPose(Axis.XP.rotationDegrees(9.0F * lower + 5.0F * insert - 8.0F * settle));
            pose.mulPose(Axis.ZP.rotationDegrees(roll));
        }

        float recoil = ClientFx.recoil(player, partialTick);
        pose.translate(0.0F, 0.07F * recoil, 0.3F * recoil);
        pose.mulPose(Axis.XP.rotationDegrees(14.0F * recoil));
        return true;
    }

    private static float range(float value, float start, float end) {
        float t = Mth.clamp((value - start) / (end - start), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    private static float pulse(float value, float start, float end) {
        float in = range(value, start, start + (end - start) * 0.25F);
        float out = 1.0F - range(value, start + (end - start) * 0.70F, end);
        return in * out;
    }
}
