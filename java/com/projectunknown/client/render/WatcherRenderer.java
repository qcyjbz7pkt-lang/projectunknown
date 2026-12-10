package com.projectunknown.client.render;

import com.projectunknown.entity.WatcherEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;

/** Draws the Watcher with the vanilla human shape and its own texture. */
public class WatcherRenderer
        extends HumanoidMobRenderer<WatcherEntity, WatcherRenderer.State, HumanoidModel<WatcherRenderer.State>> {
    public static class State extends HumanoidRenderState {
        boolean pale;
    }

    public WatcherRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5f);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(WatcherEntity entity, State state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.pale = entity.isPale();
    }

    @Override
    public Identifier getTextureLocation(State state) {
        return Identifier.fromNamespaceAndPath("projectunknown",
                "textures/entity/" + (state.pale ? "pale" : "watcher") + ".png");
    }
}
