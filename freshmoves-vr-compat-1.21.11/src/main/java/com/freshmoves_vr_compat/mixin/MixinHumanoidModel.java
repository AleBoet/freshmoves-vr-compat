package com.freshmoves_vr_compat.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
* Accessor for the 'head' field of HumanoidModel.
 * Loom handles the Mojang → intermediary translation within the refmap,
 * so it functions correctly at runtime without the need for manual reflection.
 * This Mixin is applied to HumanoidModel and all of its subclasses,
 * including Vivecraft's VRPlayerModel.
 */
@Mixin(HumanoidModel.class)
public interface MixinHumanoidModel {

    /**
    * Reads the 'head' (final) field from HumanoidModel.
     * Reading via @Accessor works; writing via @Accessor does NOT
     * because it generates a PUTFIELD instruction on a final field (which is illegal outside the constructor).
     * To perform writes, we use reflection in FreshMovesVRCompat.applyHead().
     */
    @Accessor("head")
    ModelPart freshmovesVR_getHead();
}
