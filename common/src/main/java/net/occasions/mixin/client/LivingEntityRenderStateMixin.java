package net.occasions.mixin.client;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.occasions.client.ModifierRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements ModifierRenderState {

    @Unique
    private boolean occasions$modified;

    @Unique
    private int occasions$color;

    @Override
    public boolean occasions$isModified() {
        return this.occasions$modified;
    }

    @Override
    public int occasions$getColor() {
        return this.occasions$color;
    }

    @Override
    public void occasions$setModifier(boolean modified, int color) {
        this.occasions$modified = modified;
        this.occasions$color = color;
    }
}
