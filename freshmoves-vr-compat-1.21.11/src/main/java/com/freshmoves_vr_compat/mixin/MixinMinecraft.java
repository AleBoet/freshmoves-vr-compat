package com.freshmoves_vr_compat.mixin;

import com.freshmoves_vr_compat.FreshMovesVRCompat;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

@Mixin(Minecraft.class)
public class MixinMinecraft {

    @Unique
    private boolean freshmovesVR_synced = false;

    /**
     * Gira sul primo tick di gioco, che è sempre DOPO che tutte le risorse
     * (inclusi i modelli EMF) sono state caricate. Questo copre l'avvio.
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void freshmovesVR_onFirstTick(CallbackInfo ci) {
        if (!freshmovesVR_synced) {
            freshmovesVR_synced = true;
            FreshMovesVRCompat.syncHeadModelToVRRenderers();
        }
    }

    /**
     * Gira dopo F3+T o cambio resource pack, per mantenere il sync
     * anche dopo un reload manuale.
     */
    @Inject(
        method = "reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;",
        at = @At("RETURN")
    )
    private void freshmovesVR_onReloadReturn(
        CallbackInfoReturnable<CompletableFuture<Void>> cir)
    {
        freshmovesVR_synced = false; // resetta così il primo tick dopo reload lo ri-trigghera
        cir.getReturnValue().thenAcceptAsync(
            v -> {
                freshmovesVR_synced = true;
                FreshMovesVRCompat.syncHeadModelToVRRenderers();
            },
            (Minecraft) (Object) this
        );
    }
}
