package com.freshmoves_vr_compat;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.player.PlayerModelType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.freshmoves_vr_compat.mixin.MixinEntityRenderDispatcher;
import com.freshmoves_vr_compat.mixin.MixinHumanoidModel;

import java.lang.reflect.Method;
import java.util.Map;

public class FreshMovesVRCompat implements ClientModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("freshmoves_vr_compat");

    @Override
    public void onInitializeClient() {
        LOGGER.info("[FreshMovesVRCompat] Mod loaded.");
    }

    public static void syncHeadModelToVRRenderers() {
        Minecraft mc = Minecraft.getInstance();
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();

        // Access Vivecraft VR maps via reflection (zero compile-time dependency)
        Map<?, ?> vrVanillaMap, vrArmsMap, vrLegsMap;
        try {
            Class<?> extClass = Class.forName(
                "org.vivecraft.client.extensions.EntityRenderDispatcherExtension");
            vrVanillaMap = (Map<?, ?>) extClass.getMethod("vivecraft$getSkinMapVRVanilla").invoke(dispatcher);
            vrArmsMap    = (Map<?, ?>) extClass.getMethod("vivecraft$getSkinMapVRArms").invoke(dispatcher);
            vrLegsMap    = (Map<?, ?>) extClass.getMethod("vivecraft$getSkinMapVRLegs").invoke(dispatcher);
        } catch (Exception e) {
            LOGGER.warn("[FreshMovesVRCompat] Vivecraft not found: {}", e.getMessage());
            return;
        }

        if (vrVanillaMap.isEmpty()) {
            LOGGER.warn("[FreshMovesVRCompat] VRPlayerRenderer not yet initialized.");
            return;
        }

        // Vanilla Skinmap (already patched by EMF) via Accessor Mixin
        Map<PlayerModelType, AvatarRenderer<?>> vanillaSkinMap =
            ((MixinEntityRenderDispatcher) dispatcher).getSkinMap();

        for (PlayerModelType modelType : PlayerModelType.values()) {
            AvatarRenderer<?> vanillaRenderer = vanillaSkinMap.get(modelType);
            if (vanillaRenderer == null) continue;

            // getModel() is a public method of LivingEntityRenderer
            Object vanillaModel = vanillaRenderer.getModel();

            // Use the Accessor Mixin: Loom has already remapped "head" → intermediary name
            if (!(vanillaModel instanceof MixinHumanoidModel emfModel)) {
                LOGGER.warn("[FreshMovesVRCompat] Vanilla model is not HumanoidModel for {}.", modelType);
                continue;
            }

            ModelPart emfHead = emfModel.freshmovesVR_getHead();
            if (emfHead == null) {
                LOGGER.warn("[FreshMovesVRCompat] Head is null for {}.", modelType);
                continue;
            }

            applyHead(vrVanillaMap.get(modelType), emfHead, modelType);
            applyHead(vrArmsMap.get(modelType),    emfHead, modelType);
            applyHead(vrLegsMap.get(modelType),    emfHead, modelType);
        }

        LOGGER.info("[FreshMovesVRCompat] Eye sync complete.");
    }

    private static void applyHead(Object vrRenderer, ModelPart emfHead, PlayerModelType type) {
        if (vrRenderer == null) return;
        try {
            if (!(vrRenderer instanceof LivingEntityRenderer<?, ?, ?> lr)) return;
            Object vrModel = lr.getModel();
            if (!(vrModel instanceof MixinHumanoidModel vrHumanoid)) return;

            ModelPart vrHead = vrHumanoid.freshmovesVR_getHead();
            if (vrHead == null || vrHead == emfHead) return; // already synchronized or null

            /* We do NOT replace the 'head' instance — the VR renderer and the vanilla renderer would end up sharing the same object, and their transformations would
            "pollute" each other (resulting in a giant head or the inside of the skin becoming visible).
            
            The correct strategy: copy only the children of the EMF 'head' into the VR 'head'. The children from 'Fresh Moves' (sub-parts like animated eyes) are the only new
            nodes added by EMF; the base geometry of the head (hat, face) remains that of the VR renderer. */
            java.lang.reflect.Field childrenField = null;
            for (java.lang.reflect.Field f : ModelPart.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object val = f.get(emfHead);
                    // The 'children' field contains ModelPart as values
                    if (val instanceof Map<?, ?> m && !m.isEmpty()
                            && m.values().iterator().next() instanceof ModelPart) {
                        childrenField = f;
                        break;
                    }
                }
            }
            if (childrenField == null) {
                LOGGER.warn("[FreshMovesVRCompat] Children field not found for {}.", type);
                return;
            }

            @SuppressWarnings("unchecked")
            Map<String, ModelPart> emfChildren = (Map<String, ModelPart>) childrenField.get(emfHead);
            @SuppressWarnings("unchecked")
            Map<String, ModelPart> vrChildren  = (Map<String, ModelPart>) childrenField.get(vrHead);

            // It adds/overwrites only the children added by EMF (e.g., animated eyes) within the VR head; it does not touch the vanilla children (hat, face, etc.).
            vrChildren.putAll(emfChildren);

        } catch (Exception e) {
            LOGGER.error("[FreshMovesVRCompat] Sync error for {} : {}", type, e.getMessage());
        }
    }
}
