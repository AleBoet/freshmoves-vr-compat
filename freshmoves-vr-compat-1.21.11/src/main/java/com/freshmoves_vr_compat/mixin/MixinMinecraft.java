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
    * It runs on the first game tick, which is always AFTER all resources
     * (including EMF models) have been loaded. This covers startup.
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void freshmovesVR_onFirstTick(CallbackInfo ci) {
        if (!freshmovesVR_synced) {
            freshmovesVR_synced = true;
            FreshMovesVRCompat.syncHeadModelToVRRenderers();
        }
    }

    /**
    * Runs after F3+T or a resource pack change, to maintain sync
     * even after a manual reload.
     */
    @Inject(
        method = "reloadResourcePacks()Ljava/util/concurrent/CompletableFuture;",
        at = @At("RETURN")
    )
    private void freshmovesVR_onReloadReturn(
        CallbackInfoReturnable<CompletableFuture<Void>> cir)
    {
        freshmovesVR_synced = false; // Reset it this way, so the first tick after a reload triggers it again.
        cir.getReturnValue().thenAcceptAsync(
            v -> {
                freshmovesVR_synced = true;
                FreshMovesVRCompat.syncHeadModelToVRRenderers();
            },
            (Minecraft) (Object) this
        );
    }
}
