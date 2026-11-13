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
        LOGGER.info("[FreshMovesVRCompat] Mod caricato.");
    }

    public static void syncHeadModelToVRRenderers() {
        Minecraft mc = Minecraft.getInstance();
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();

        // Accedi alle mappe VR di Vivecraft via reflection (zero dipendenza compile-time)
        Map<?, ?> vrVanillaMap, vrArmsMap, vrLegsMap;
        try {
            Class<?> extClass = Class.forName(
                "org.vivecraft.client.extensions.EntityRenderDispatcherExtension");
            vrVanillaMap = (Map<?, ?>) extClass.getMethod("vivecraft$getSkinMapVRVanilla").invoke(dispatcher);
            vrArmsMap    = (Map<?, ?>) extClass.getMethod("vivecraft$getSkinMapVRArms").invoke(dispatcher);
            vrLegsMap    = (Map<?, ?>) extClass.getMethod("vivecraft$getSkinMapVRLegs").invoke(dispatcher);
        } catch (Exception e) {
            LOGGER.warn("[FreshMovesVRCompat] Vivecraft non trovato: {}", e.getMessage());
            return;
        }

        if (vrVanillaMap.isEmpty()) {
            LOGGER.warn("[FreshMovesVRCompat] VRPlayerRenderer non ancora inizializzati.");
            return;
        }

        // Skinmap vanilla (già patchata da EMF) tramite Accessor Mixin
        Map<PlayerModelType, AvatarRenderer<?>> vanillaSkinMap =
            ((MixinEntityRenderDispatcher) dispatcher).getSkinMap();

        for (PlayerModelType modelType : PlayerModelType.values()) {
            AvatarRenderer<?> vanillaRenderer = vanillaSkinMap.get(modelType);
            if (vanillaRenderer == null) continue;

            // getModel() è un metodo pubblico di LivingEntityRenderer
            Object vanillaModel = vanillaRenderer.getModel();

            // Usa l'Accessor Mixin: Loom ha già rimappato "head" → nome intermediary
            if (!(vanillaModel instanceof MixinHumanoidModel emfModel)) {
                LOGGER.warn("[FreshMovesVRCompat] Modello vanilla non è HumanoidModel per {}.", modelType);
                continue;
            }

            ModelPart emfHead = emfModel.freshmovesVR_getHead();
            if (emfHead == null) {
                LOGGER.warn("[FreshMovesVRCompat] Head null per {}.", modelType);
                continue;
            }

            applyHead(vrVanillaMap.get(modelType), emfHead, modelType);
            applyHead(vrArmsMap.get(modelType),    emfHead, modelType);
            applyHead(vrLegsMap.get(modelType),    emfHead, modelType);
        }

        LOGGER.info("[FreshMovesVRCompat] Sync occhi completato.");
    }

    private static void applyHead(Object vrRenderer, ModelPart emfHead, PlayerModelType type) {
        if (vrRenderer == null) return;
        try {
            if (!(vrRenderer instanceof LivingEntityRenderer<?, ?, ?> lr)) return;
            Object vrModel = lr.getModel();
            if (!(vrModel instanceof MixinHumanoidModel vrHumanoid)) return;

            ModelPart vrHead = vrHumanoid.freshmovesVR_getHead();
            if (vrHead == null || vrHead == emfHead) return; // già sincronizzato o null

            // NON sostituiamo l'istanza di 'head' — il renderer VR e quello vanilla
            // condividerebbero lo stesso oggetto e le sue trasformazioni si
            // "inquinerebbero" a vicenda (testa gigante, inside della skin visibile).
            //
            // Strategia corretta: copiare solo i children dell'EMF head nel VR head.
            // I children di Fresh Moves (sub-part occhi animati) sono gli unici nuovi
            // nodi aggiunti da EMF; la geometria base della testa (hat, face) rimane
            // quella del VR renderer.
            java.lang.reflect.Field childrenField = null;
            for (java.lang.reflect.Field f : ModelPart.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object val = f.get(emfHead);
                    // Il campo 'children' contiene ModelPart come values
                    if (val instanceof Map<?, ?> m && !m.isEmpty()
                            && m.values().iterator().next() instanceof ModelPart) {
                        childrenField = f;
                        break;
                    }
                }
            }
            if (childrenField == null) {
                LOGGER.warn("[FreshMovesVRCompat] Campo children non trovato per {}.", type);
                return;
            }

            @SuppressWarnings("unchecked")
            Map<String, ModelPart> emfChildren = (Map<String, ModelPart>) childrenField.get(emfHead);
            @SuppressWarnings("unchecked")
            Map<String, ModelPart> vrChildren  = (Map<String, ModelPart>) childrenField.get(vrHead);

            // Aggiunge/sovrascrive nel VR head solo i children che EMF ha aggiunto
            // (es. gli occhi animati); non tocca i children vanilla (hat, face...).
            vrChildren.putAll(emfChildren);

        } catch (Exception e) {
            LOGGER.error("[FreshMovesVRCompat] Errore sync {} : {}", type, e.getMessage());
        }
    }
}
