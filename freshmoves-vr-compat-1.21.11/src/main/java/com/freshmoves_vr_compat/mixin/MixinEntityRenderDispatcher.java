package com.freshmoves_vr_compat.mixin;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.player.PlayerModelType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/**
* Mixin accessor for EntityRenderDispatcher.
 *
 * In MC 1.21.11, the `skinMap` field (which maps `PlayerModelType` to `AvatarRenderer`) is private.
 * This accessor exposes it safely without requiring runtime reflection,
 * ensuring compatibility with any potential future changes to the field.
 *
 * Used by FreshMovesVRCompat to retrieve the vanilla renderer, as already processed by EMF.
 */
@Mixin(EntityRenderDispatcher.class)
public interface MixinEntityRenderDispatcher {

    /**
     * Accesses the map of vanilla player renderers.
     * Mojmap field name: "playerRenderers"
     * (if the build fails with "field not found", try "skinMap")
     */
    @Accessor("playerRenderers")
    Map<PlayerModelType, AvatarRenderer<?>> getSkinMap();
}
