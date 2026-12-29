package net.occasions.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.occasions.OccasionsMain;
import net.occasions.init.ConfigInit;

public class ModifierLayer<S extends EntityRenderState, M extends EntityModel<S>> extends EnergySwirlLayer<S, M> {

    private static final Identifier OVERLAY_LOCATION = OccasionsMain.identifierOf("textures/misc/modifier_overlay.png");

    public ModifierLayer(RenderLayerParent<S, M> renderer) {
        super(renderer);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        if (this.isPowered(state)) {
            float t = state.ageInTicks * ConfigInit.CONFIG.overlaySpeed;
            int color = ModifierVisuals.overlayColor(((ModifierRenderState) state).occasions$getColor());
            submitNodeCollector.order(1).submitModel(this.model(), state, poseStack, RenderTypes.breezeWind(this.getTextureLocation(), this.xOffset(t) % 1.0F, t * 0.01F % 1.0F), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, color, null, state.outlineColor);
        }
    }

    @Override
    protected boolean isPowered(S state) {
        return ConfigInit.CONFIG.overlayStrength > 0.0F && !state.isInvisible && ((ModifierRenderState) state).occasions$isModified();
    }

    @Override
    protected float xOffset(float t) {
        return t * 0.01F;
    }

    @Override
    protected Identifier getTextureLocation() {
        return OVERLAY_LOCATION;
    }

    @Override
    protected M model() {
        return this.getParentModel();
    }
}
