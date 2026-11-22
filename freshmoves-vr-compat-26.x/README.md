# FreshMoves VR Compat

> **Language**: English

---

## Description
**FreshMoves VR Compat** is a small Fabric mod for Minecraft 26.x (26.1, 26.1.1, 26.1.2, 26.2, 26.3 and potentially 26.4 when released) designed to resolve a compatibility issue between the **Fresh Moves** resource pack (which utilizes **EMF** for animated eye animations) and the **Vivecraft** VR client.

Without this mod, Fresh Moves' animated eyes work correctly in vanilla third-person view and in Flashback replays, but they never appear on the VR body in Vivecraft. This mod ensures that these animations are visible in VR, moving correctly with the dominant controller.

---

## Technical Overview

### The Problem
Fresh Moves uses **EMF (Entity Model Features)** to inject animated eye sub-parts as children (*children*) of the `ModelPart head`. EMF performs this by iterating the standard `EntityRenderDispatcher.playerRenderers` map.

**Vivecraft**, however, registers its own VR renderers in internal separate maps:
- `vivecraft$getSkinMapVRVanilla`
- `vivecraft$getSkinMapVRArms`
- `vivecraft$getSkinMapVRLegs`

Because EMF is unaware of these specific maps, it fails to apply the eye animations to the VR models, resulting in a "naked" model appearance.

### The Solution
The mod performs a **children synchronization** between the vanilla renderer (already patched by EMF) and the Vivecraft VR renderers after every resource reload.

**Key Technical Choice**: Instead of replacing the entire `ModelPart head` instance (which would cause shared transformation bugs, like the head moving in two directions at once or experiencing incorrect scaling), the mod only copies the **child nodes**—specifically the animated eye sub-parts added by EMF/Fresh Moves. The VR head maintains its own independent instance for geometry and positioning, while acquiring the animated eye component.

**Implementation**: 
- The synchronization uses **JVM Reflection** on the `ModelPart.children` field (a `Map<String, ModelPart>`) because the `head` field in `HumanoidModel` is `final` and cannot be modified via standard Mixin bytecode.
- The sync is triggered at the first game tick and after any resource reload (e.g., `F3+T`).

---

## Dependencies
| Mod | Purpose |
|-----|--------|
| Fabric Loader ≥ 0.16.0 | Runtime Fabric |
| Fabric API | Entrypoint client |
| EMF (Entity Model Features) | Processes Fresh Moves and animates eyes |
| ETF (Entity Texture Features) | Dependency of EMF |
| Vivecraft 26.2 | Target of the compatibility mod |
| Fresh Moves resource pack | The pack providing the animated eyes |

---

## Installation
1. Ensure all dependencies are installed.
2. Copy `freshmoves-vr-compat-fab-0.1.1+mc26.2.jar` to your `mods/` folder.
3. Launch the game. You should see the following in the logs:
   ```
   [FreshMovesVRCompat] Mod loaded.
   ...
   [FreshMovesVRCompat] Eye sync complete.
   ```

---

## Log Messages
| Message | Meaning |
|-----------|-------------|
| `Mod loaded.` | Initialization success |
| `VRPlayerRenderer not yet initialized.` | Normal during initial resource load |
| `Eye sync complete.` | Success |
| `Children field not found for X.` | Internal model changed; update required |
| `Vivecraft not found: ...` | Vivecraft not loaded or API changed |

---

## Compilation from Source
Prerequisites: JDK 25, internet connection.

```bat
gradlew.bat build
```
The JAR is located in `build\libs\`.
