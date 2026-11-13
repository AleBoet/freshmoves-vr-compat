package com.freshmoves_vr_compat.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Accessor per il campo 'head' di HumanoidModel.
 * Loom gestisce la traduzione Mojang → intermediary nel refmap,
 * quindi funziona correttamente a runtime senza reflection manuale.
 * Questo Mixin viene applicato a HumanoidModel e a tutte le sue sottoclassi,
 * inclusi i VRPlayerModel di Vivecraft.
 */
@Mixin(HumanoidModel.class)
public interface MixinHumanoidModel {

    /**
     * Legge il campo 'head' (final) da HumanoidModel.
     * La lettura via @Accessor funziona; la scrittura via @Accessor NO
     * perché genera PUTFIELD su un campo final (illegale fuori dal costruttore).
     * Per scrivere usiamo reflection in FreshMovesVRCompat.applyHead().
     */
    @Accessor("head")
    ModelPart freshmovesVR_getHead();
}
