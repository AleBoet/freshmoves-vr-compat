# Dev Status & Technical Context

## Obiettivo del Progetto
Mod compatibilità per Minecraft 1.21.11 che permette al resource pack **Fresh Moves** (che usa **EMF** per animare gli occhi) di funzionare correttamente sul client VR **Vivecraft**.

## Problema Tecnico (Il "Perché")
1. **EMF Behavior**: Il mod EMF injecta sub-part animate degli occhi come figli (*children*) del `ModelPart head` del player. Lo fa iterando la mappa standard `EntityRenderDispatcher.playerRenderers`.
2. **Vivecraft Isolation**: Vivecraft registra i propri renderer VR in mappe interne separate (es. `vivecraft$getSkinMapVRVanilla`, `vivecraft$getSkinMapVRArms`, `vivecraft$getSkinMapVRLegs`).
3. **Conseguenza**: EMF non "vede" queste mappe e quindi non applica gli occhi animati ai modelli VR. I giocatori in VR appaiono con il modello "nudo".

## Strategia di Risoluzione (Il "Come")
*   **Vincolo Critico**: Non possiamo sostituire l'intera istanza `ModelPart head` del renderer VR con quella del renderer vanilla. Se lo facessimo, entrambi i renderer condividerebbero lo stesso oggetto, causando conflitti di trasformazione (es. la testa che si muove in due direzioni diverse o che subisce scale errate).
*   **Soluzione**: Il mod esegue una **sincronizzazione dei figli (children)**. Identifica il modello `head` del renderer vanilla (già patchato da EMF) e copia solo i nodi figli aggiunti da EMF nel modello `head` del renderer VR. In questo modo, il VR mantiene la propria geometria base, ma acquisisce la parte animata degli occhi.

## Dettagli Implementativi
*   **Reflection JVM**: Poiché il campo `head` della classe `HumanoidModel` è `final`, non è possibile sovrascriverlo tramite Mixin standard. Il mod usa la reflection per accedere e modificare il campo `children` (di tipo `Map<String, ModelPart>`).
*   **Trigger di Sincronizzazione**:
    *   Al primo tick di gioco (caricamento iniziale).
    *   Dopo ogni reload delle risorse (comando `F3+T` o cambio resource pack).

---

## Cronologia Versioni

### 0.1.1
- Implementazione del sistema di sincronizzazione dei figli tramite reflection.
- Fix: Occhi animati ora visibili correttamente sul corpo VR.
- Supporto per le mappe `VRVanilla`, `VRArms` e `VRLegs`.
