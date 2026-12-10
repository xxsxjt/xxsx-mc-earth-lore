package com.xxsx.earth.lore.client;

import net.minecraft.world.phys.AABB;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.xxsx.earth.lore.research.ResearchTableBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Live 3D BlockEntityRenderer for Earth: Lore Research Table:
 * displays active study manuscript hovering & turning gently above the scholar desk.
 */
public final class ResearchTableBlockEntityRenderer
        implements BlockEntityRenderer<ResearchTableBlockEntity, ResearchTableBlockEntityRenderer.LoreRenderState> {

    private final ItemModelResolver itemModelResolver;

    public ResearchTableBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
        this.itemModelResolver = ctx.itemModelResolver();
    }


    @Override
    public AABB getRenderBoundingBox(ResearchTableBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(0.5D, 1.25D, 0.5D);
    }

    @Override
    public LoreRenderState createRenderState() {
        return new LoreRenderState();
    }

    @Override
    public void extractRenderState(ResearchTableBlockEntity be, LoreRenderState state, float partialTick, Vec3 cameraPos,
                                   @Nullable ModelFeatureRenderer.CrumblingOverlay crumbling) {
        BlockEntityRenderState.extractBase(be, state, crumbling);
        long gameTime = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
        state.animTime = gameTime + partialTick;
        state.item.clear();
        ItemStack disp = be.getDisplayItem();
        if (disp.isEmpty()) disp = new ItemStack(Items.BOOK);
        itemModelResolver.updateForTopItem(state.item, disp, ItemDisplayContext.FIXED, be.getLevel(), null, 0);
    }

    @Override
    public void submit(LoreRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.item.isEmpty()) return;
        poseStack.pushPose();
        float bob = Mth.sin(state.animTime * 0.08F) * 0.03F;
        poseStack.translate(0.5F, 1.06F + bob, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees((state.animTime * 1.8F) % 360.0F));
        poseStack.scale(0.42F, 0.42F, 0.42F);
        state.item.submit(poseStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    public static final class LoreRenderState extends BlockEntityRenderState {
        public float animTime;
        public final ItemStackRenderState item = new ItemStackRenderState();
    }
}
