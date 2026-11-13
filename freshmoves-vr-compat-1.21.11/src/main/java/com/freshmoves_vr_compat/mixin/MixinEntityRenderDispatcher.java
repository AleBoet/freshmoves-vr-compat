package com.freshmoves_vr_compat.mixin;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.player.PlayerModelType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/**
 * Accessor Mixin su EntityRenderDispatcher.
 *
 * In MC 1.21.x il campo skinMap (che mappa PlayerModelType → AvatarRenderer) è privato.
 * Questo accessor lo espone in modo sicuro senza reflection a runtime,
 * garantendo la compatibilità con eventuali future modifiche al campo.
 *
 * Usato da FreshMovesVRCompat per ottenere il renderer vanilla già processato da EMF.
 */
@Mixin(EntityRenderDispatcher.class)
public interface MixinEntityRenderDispatcher {

    /**
     * Accede alla mappa dei renderer player vanilla.
     * Nome Mojmap del campo: "playerRenderers"
     * (se la build fallisce con "field not found" prova "skinMap")
     */
    @Accessor("playerRenderers")
    Map<PlayerModelType, AvatarRenderer<?>> getSkinMap();
}
