# Dev Status & Technical Context

## Project Objective
Compatibility mod for Minecraft 26.x enabling the **Fresh Moves** resource pack (eye animations via **EMF**) to work correctly on the **Vivecraft** VR client.

## Technical Problem (The "Why")
1. **EMF Behavior**: EMF injects animated eye sub-parts as children (*children*) of the `ModelPart head` of the player. It does this by iterating the standard `EntityRenderDispatcher.playerRenderers` map.
2. **Vivecraft Isolation**: Vivecraft registers its own VR renderers in internal separate maps (e.g., `vivecraft$getSkinMapVRVanilla`, `vivecraft$getSkinMapVRArms`, `vivecraft$getSkinMapVRLegs`).
3. **Consequence**: EMF does not "see" these maps and therefore does not apply the eye animations to the VR models. VR players appear with a "naked" model.

## Solution Strategy (The "How")
*   **Critical Constraint**: We cannot replace the entire `ModelPart head` instance of the VR renderer with the vanilla renderer's instance. If we did, both renderers would share the same object, causing transformation conflicts (e.g., the head moving in two different directions or experiencing incorrect scaling).
*   **Solution**: The mod performs a **children synchronization**. It identifies the `head` model of the vanilla renderer (already patched by EMF) and copies only the child nodes added by EMF into the VR renderer's `head` model. This allows the VR head to keep its own independent geometry/position, while acquiring only the animated eye component.

## Implementation Details
*   **JVM Reflection**: Since the `head` field in the `HumanoidModel` class is `final`, it cannot be overwritten via standard Mixin bytecode. The mod uses reflection to access and modify the `children` field (a `Map<String, ModelPart>`).
*   **Sync Triggers**:
    *   On the first game tick (initial load).
    *   After every resource reload (e.g., `F3+T` or resource pack change).

---

## Version History

### 0.1.1 (1.21.11)
- Implemented children synchronization system via reflection.
- Fix: Animated eyes now visible correctly on the VR body.
- Support for `VRVanilla`, `VRArms`, and `VRLegs` maps.
- Translated all documentation and log messages to English.
- Standardized versioning to specific target versions to ensure stability across Minecraft micro-updates.

### 0.1.1 (26.x)
- Updated target version to Minecraft 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and potentially 26.4 when released
- Updated JDK requirement to 25.
- Updated dependencies and build configuration.
