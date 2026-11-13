# FreshMoves VR Compat

> **Lingua / Language**: [Italiano](#italiano) | [English](#english)

---

## Italiano

### Cos'è

**FreshMoves VR Compat** è un piccolo mod Fabric per Minecraft 1.21.11 che risolve un problema di compatibilità tra il resource pack **Fresh Moves** (animazioni occhi CEM/EMF) e il client VR **Vivecraft**.

Senza questo mod, gli occhi animati di Fresh Moves funzionano sul player in terza persona vanilla e nelle replay di Flashback, ma **non appaiono mai sul body VR** di Vivecraft.

Con questo mod, le animazioni degli occhi sono visibili anche sul corpo in VR, muovendosi nella direzione del controller dominante (comportamento atteso in Vivecraft).

---

### Il problema tecnico

Fresh Moves sfrutta **EMF (Entity Model Features)** per iniettare sub-part animati degli occhi come *children* del `ModelPart head` del player. EMF lo fa iterando `EntityRenderDispatcher.playerRenderers` — la skinmap vanilla standard.

**Vivecraft registra i suoi renderer VR in mappe separate**, accessibili tramite l'interfaccia interna `EntityRenderDispatcherExtension`:
- `vivecraft$getSkinMapVRVanilla`
- `vivecraft$getSkinMapVRArms`
- `vivecraft$getSkinMapVRLegs`

EMF non conosce queste mappe e non le itera mai. I `VRPlayerRenderer` usano quindi il modello "nudo" senza gli occhi animati.

---

### La soluzione

Il mod esegue una **sincronizzazione dei children** del `head` tra il renderer vanilla (già patchato da EMF) e i renderer VR di Vivecraft, dopo ogni reload delle risorse.

La chiave tecnica: invece di sostituire l'intera istanza `ModelPart head` (che causerebbe la condivisione dell'oggetto tra due renderer, con conseguenti bug di trasformazioni incrociate), il mod copia solo i **nodi figli** — cioè i sub-part degli occhi animati aggiunti da Fresh Moves/EMF. Il VR head mantiene la sua istanza indipendente con la sua geometria e posizione, acquisendo solo la parte animata.

La scrittura avviene tramite reflection JVM su `ModelPart.children` (campo `Map<String, ModelPart>`), poiché il campo `head` di `HumanoidModel` è `final` e non scrivibile via bytecode Mixin standard.

La sincronizzazione si attiva:
- Al primo tick di gioco dopo l'avvio
- Dopo ogni `F3+T` o cambio resource pack

---

### Dipendenze richieste

| Mod | Motivo |
|-----|--------|
| Fabric Loader ≥ 0.16.0 | Runtime Fabric |
| Fabric API | Entrypoint client |
| EMF (Entity Model Features) | Processa Fresh Moves e anima gli occhi |
| ETF (Entity Texture Features) | Dipendenza di EMF |
| Vivecraft 1.21.11 | Target del compat |
| Fresh Moves resource pack | Il resource pack che aggiunge gli occhi |

---

### Installazione

1. Assicurarsi di avere tutte le dipendenze sopra installate e funzionanti.
2. Copiare `freshmoves-vr-compat-1.0.0.jar` nella cartella `mods/` dell'istanza Vivecraft.
3. Avviare il gioco. Nel log si dovrebbe vedere:
   ```
   [FreshMovesVRCompat] Mod caricato.
   ```
   e dopo aver caricato un mondo:
   ```
   [FreshMovesVRCompat] Sync occhi completato.
   ```

---

### Messaggi di log

| Messaggio | Significato |
|-----------|-------------|
| `Mod caricato.` | Inizializzazione ok |
| `VRPlayerRenderer non ancora inizializzati.` | Normale al primo caricamento risorse (prima che Vivecraft si connetta a OpenVR) |
| `Sync occhi completato.` | Tutto ok, gli occhi sono sincronizzati |
| `Campo children non trovato per X.` | Il campo interno di `ModelPart` è cambiato; aggiornamento del mod necessario |
| `Vivecraft non trovato: ...` | Vivecraft non è caricato o l'API interna è cambiata |

---

### Compilazione dal sorgente

Prerequisiti: JDK 21, connessione internet.

```bat
gradlew.bat build
```

Il jar si trova in `build\libs\freshmoves-vr-compat-1.0.0.jar`.

---

### Perché non è una fix in Vivecraft?

La soluzione "corretta" a lungo termine sarebbe che Vivecraft registrasse i `VRPlayerRenderer` nella `playerRenderers` standard di `EntityRenderDispatcher`, rendendoli visibili a EMF automaticamente. Questo è però un cambiamento architetturale non banale nel codice di Vivecraft.

Questo mod è un **compatibility shim** che risolve il problema lato esterno senza toccare né Vivecraft né EMF, e può essere proposto alla community Vivecraft come soluzione temporanea in attesa di una fix upstream.

---

### Crediti

- Sviluppato come esperimento di vibe coding / modding assistito da AI da **XelaExio**
- Testato su: Minecraft 1.21.11, Vivecraft 1.21.11-1.3.9-fabric, EMF 3.2.4, Fresh Moves v3.1.1
- Ispirato dalla domanda nella community Discord di Vivecraft: *"è possibile far funzionare Fresh Moves sul body VR?"*

---
---

## English

### What is it

**FreshMoves VR Compat** is a small Fabric mod for Minecraft 1.21.11 that fixes a compatibility issue between the **Fresh Moves** resource pack (CEM/EMF eye animations) and the VR client **Vivecraft**.

Without this mod, Fresh Moves' animated eyes work on the player in vanilla third person and in Flashback replays, but **never appear on Vivecraft's VR body**.

With this mod, eye animations are visible on the VR body as well, moving in the direction of the dominant controller (expected behavior in Vivecraft).

---

### The technical problem

Fresh Moves uses **EMF (Entity Model Features)** to inject animated eye sub-parts as *children* of the player's `ModelPart head`. EMF does this by iterating `EntityRenderDispatcher.playerRenderers` — the standard vanilla skinmap.

**Vivecraft registers its VR renderers in separate maps**, accessible through the internal interface `EntityRenderDispatcherExtension`:
- `vivecraft$getSkinMapVRVanilla`
- `vivecraft$getSkinMapVRArms`
- `vivecraft$getSkinMapVRLegs`

EMF has no knowledge of these maps and never iterates them. The `VRPlayerRenderer` instances therefore use the "bare" model without animated eyes.

---

### The solution

The mod performs a **children sync** on the `head` ModelPart between the vanilla renderer (already patched by EMF) and Vivecraft's VR renderers, after every resource reload.

The technical key: instead of replacing the entire `ModelPart head` instance (which would cause the object to be shared between two renderers, resulting in cross-contaminated transform bugs), the mod copies only the **child nodes** — i.e. the animated eye sub-parts added by Fresh Moves/EMF. The VR head retains its own independent instance with its own geometry and position, gaining only the animated part.

The write is performed via JVM reflection on `ModelPart.children` (a `Map<String, ModelPart>` field), since `HumanoidModel`'s `head` field is `final` and cannot be written via standard Mixin bytecode (`PUTFIELD` on final fields is rejected by the JVM verifier outside constructors; `Field.set()` via reflection bypasses this).

The sync fires:
- On the first game tick after startup
- After every `F3+T` or resource pack change

---

### Required dependencies

| Mod | Reason |
|-----|--------|
| Fabric Loader ≥ 0.16.0 | Fabric runtime |
| Fabric API | Client entrypoint |
| EMF (Entity Model Features) | Processes Fresh Moves and animates eyes |
| ETF (Entity Texture Features) | EMF dependency |
| Vivecraft 1.21.11 | Compat target |
| Fresh Moves resource pack | The resource pack that adds the eyes |

---

### Installation

1. Make sure all dependencies above are installed and working.
2. Copy `freshmoves-vr-compat-1.0.0.jar` into the `mods/` folder of your Vivecraft instance.
3. Start the game. The log should show:
   ```
   [FreshMovesVRCompat] Mod caricato.
   ```
   and after loading a world:
   ```
   [FreshMovesVRCompat] Sync occhi completato.
   ```

---

### Log messages

| Message | Meaning |
|---------|---------|
| `Mod caricato.` | Initialization successful |
| `VRPlayerRenderer non ancora inizializzati.` | Normal on first resource load (before Vivecraft connects to OpenVR) |
| `Sync occhi completato.` | All good, eyes are synced |
| `Campo children non trovato per X.` | Internal `ModelPart` field changed; mod update required |
| `Vivecraft non trovato: ...` | Vivecraft not loaded or internal API changed |

---

### Building from source

Requirements: JDK 21, internet connection.

```bat
gradlew.bat build
```

Output jar is at `build\libs\freshmoves-vr-compat-1.0.0.jar`.

---

### Why isn't this fixed in Vivecraft?

The correct long-term solution would be for Vivecraft to register `VRPlayerRenderer` instances in the standard `playerRenderers` map of `EntityRenderDispatcher`, making them visible to EMF automatically. However, this is a non-trivial architectural change in Vivecraft's codebase.

This mod is a **compatibility shim** that solves the problem externally without touching either Vivecraft or EMF, and can be proposed to the Vivecraft community as a temporary solution while awaiting an upstream fix.

---

### Credits

- Developed as a vibe coding / AI-assisted modding experiment by **XelaExio**
- Tested on: Minecraft 1.21.11, Vivecraft 1.21.11-1.3.9-fabric, EMF 3.2.4, Fresh Moves v3.1.1
- Inspired by the question in the Vivecraft Discord community: *"is it possible to get Fresh Moves working on the VR body?"*
