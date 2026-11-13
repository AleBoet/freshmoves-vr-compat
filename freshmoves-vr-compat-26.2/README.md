# FreshMoves VR Compat

Piccolo mod Fabric per la versione **Minecraft 26.2** che permette alle **animazioni degli occhi di Fresh Moves** (gestite tramite EMF) di funzionare correttamente sul **corpo VR di Vivecraft**.

---

## 📌 Il Problema
Fresh Moves utilizza **EMF (Entity Model Features)** per animare gli occhi del giocatore tramite **CEM (Custom Entity Models)**. 
EMF funziona correttamente sul renderer vanilla, poiché scansiona i renderer registrati in `EntityRenderDispatcher.playerRenderers`.

Tuttavia, **Vivecraft** registra i suoi `VRPlayerRenderer` in una mappa separata (`EntityRenderDispatcherExtension.vivecraft$getSkinMapVRVanilla/Arms/Legs`). EMF non scansiona questa mappa, causando il problema in cui gli occhi rimangono statici o invisibili sul corpo VR.

---

## 🛠 La Soluzione
Questa mod implementa una sincronizzazione dinamica dei modelli:
1. **Rilevamento Renderer:** Identifica i renderer VR di Vivecraft a runtime tramite riflessione (per evitare dipendenze dirette).
2. **Sincronizzazione Modelli:** Legge il `ModelPart` della testa dal renderer vanilla (già animato da EMF) e lo copia nei renderer VR di Vivecraft.
3. **Preservazione Geometria:** Invece di sostituire l'oggetto `head` (che causerebbe conflitti di rotazione), il mod copia solo i "children" aggiunti da EMF (gli occhi animati) all'interno del modello VR esistente.

---

## 🚀 Installazione
1. Assicurati di avere **Java 25** installato e configurato come `JAVA_HOME`.
2. Scarica il file `.jar` della mod e inseriscilo nella cartella `mods`.
3. Assicurati di avere le seguenti dipendenze installate:
   - [Fabric Loader](https://fabricmc.net/) (≥ 0.19.3)
   - [Fabric API](https://fabricmc.net/)
   - [Vivecraft](https://vivecraft.net/)
   - [EMF (Entity Model Features)](https://modrinth.com/mod/emf)
   - [ETF (Entity Texture Features)](https://modrinth.com/mod/etf)
   - [Fresh Moves Resource Pack](https://modrinth.com/resource-pack/freshmoves)

---

## 📋 Informazioni Tecniche
- **Versione Minecraft:** 26.2
- **Versione Mod:** 0.1.0
- **Compatibilità Vivecraft:** Universale (supporta qualsiasi versione che utilizzi gli stessi endpoint di rendering).
- **Prestazioni:** Il sync avviene durante il caricamento delle risorse e non ha impatto sul frame rate durante il gioco.

---

*Sviluppato per la community VR italiana.*