package com.vintagerpg.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.vintagerpg.RocketEntity;
import com.vintagerpg.VintageRpg;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class RocketRenderer extends EntityRenderer<RocketEntity> {
    private final ItemRenderer items;

    public RocketRenderer(EntityRendererProvider.Context context) {
        super(context);
        items = context.getItemRenderer();
    }

    @Override
    public void render(RocketEntity rocket, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffer, int light) {
        pose.pushPose();
        pose.translate(0, 0.2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partialTick, rocket.yRotO, rocket.getYRot()) + 180));
        pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, rocket.xRotO, rocket.getXRot())));
        items.renderStatic(new ItemStack(VintageRpg.ROCKET.get()), ItemDisplayContext.NONE, light,
                OverlayTexture.NO_OVERLAY, pose, buffer, rocket.level(), rocket.getId());
        pose.popPose();
        super.render(rocket, yaw, partialTick, pose, buffer, light);
    }

    @Override
    public ResourceLocation getTextureLocation(RocketEntity rocket) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
