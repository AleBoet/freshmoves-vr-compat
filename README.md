# freshmoves-vr-compat
A lightweight compatibility patch/addon that bridges Vivecraft VR tracking data with Fresh Moves animated player expressions (powered by Entity Model Features / EMF).

Built to bring expressive, dynamic facial animations and eye tracking/wrist-driven eye movement into VR gameplay and storytelling.

---

## ✨ Features

- **VR-Driven Eye & Facial Animations:** Maps Vivecraft controller/wrist orientation (specifically right-hand tracking controller) to drive Fresh Moves eye movement dynamically in VR.
- **Seamless EMF Integration:** Ensures custom player model animations from Fresh Moves render properly without breaking Vivecraft's VR player face model.
- **Zero Original Asset Redistribution:** Contains strictly compatibility logic—requires the official Vivecraft mod and Fresh Moves resource pack installed separately.

**BEFORE**
<img width="1496" height="1008" alt="Screenshot 2026-11-13 231734" src="https://github.com/user-attachments/assets/49a415e3-d487-43ee-99b0-a0309efeaea4" />



**AFTER**

<img width="759" height="824" alt="Screenshot 2026-06-13 150625" src="https://github.com/user-attachments/assets/5db77c58-e3f9-4fc5-ab49-b64efeef184e" />

<img width="711" height="760" alt="Screenshot 2026-06-13 151747" src="https://github.com/user-attachments/assets/aaa51a41-a123-49ab-b7cb-abc6f49ea35f" />


---

## 📦 Requirements & Dependencies

To use this compatibility patch, make sure you have the following installed:

1. **Minecraft:** `1.19.2 (TBD) / 1.20.1 (TBD) / 1.21.1 (Soon) / 1.21.11 / 26.1-26.3 / 26.4 (Soon)`
2. **Mod Loader:** `Fabric` / `NeoForge (TBD)`
3. **[Vivecraft](https://modrinth.com/mod/vivecraft)** (Official VR mod for Minecraft)
4. **[Fresh Moves](https://www.curseforge.com/minecraft/texture-packs/fresh-moves)** (Animated player expressions resource pack)
5. **Configure your Skin:** Make sure your player skin follows the official **[Fresh Moves](https://github.com/IthanMendoza/Fresh-Moves/wiki) skin format** (eye placement/template), otherwise the animated eye expressions will not align properly.
6. **[Entity Model Features (EMF)](https://modrinth.com/mod/entity-model-features)** & **[Entity Texture Features (ETF)](https://modrinth.com/mod/entitytexturefeatures)** (Required by Fresh Moves)

---

## 🛠️ Installation

1. Install **Vivecraft**, **EMF**, and **ETF** in your `mods` folder.
2. Place the official **Fresh Moves** resource pack in your `resourcepacks` folder and enable it in-game.
3. Drop the compiled `.jar` from the [Releases](../../releases) page into your `mods` folder.
4. Launch Minecraft in VR and enjoy expressive player animations!
5. Doesn't work? Ensure to toggle Fresh Moves texture pack from resource pack options and to re-enable
6. Bugs or suggestions? Feedback here!

---

## 🗺️ Roadmap

### Planned Features
- [x] Basic right wrist-orientation to eye-movement mapping for VR immersion.
- [x] Cross-version JAR 26.x (`26.1`, `26.1.1`, `26.1.2`, `26.2`, `26.3` and `26.4` when released)
- [ ] Multi-version branch maintenance (`1.19.2`, `1.20.1`, `1.21.1`, `1.21.11`, `26.x`, and future releases).
- [ ] See if it’s possible to have the Fresh Moves texture pack load automatically upon startup, rather than having to do it manually.

### Experimental / R&D Ideas for brand-new mod
- [ ] **Reactive bHaptics Armor:** Reading real-time haptic impact coordinates from bHaptics integration to dynamically highlight hit zones in red on a custom armor texture.
- [ ] **Native Eye Tracking Support:** Direct integration with eye-tracking capable VR headsets via OpenXR, decoupling eye movement from hand tracking.
  - [ ] **WIP Separate Mod from Crosshair into Eye Tracking:** VCrafter, Small mod that moves Minecraft's Crosshair with OSC Eye tracking data. 
- [ ] **VRChat-style Expression Wheel:** Radial menu triggered via VR controller to toggle preset facial expressions (happy, angry, surprised, blink) on demand.
---

## 🙏 Credits & Acknowledgments

This project is an independent compatibility addon created for personal VR content creation, made with the help of AI copilots (like Claude but mostly local LLM) and open with the community. **All credit for the core technologies and assets belongs to their respective original creators:**

- **[Vivecraft](https://github.com/Vivecraft/VivecraftMod):** Created and maintained by **jrbudda**, **Techjar**, and the Vivecraft contributors.
- **[Fresh Moves](https://www.curseforge.com/minecraft/texture-packs/fresh-moves):** Created by **Ithan** (and inspired by *Fresh Animations* by **FreshLX**).
- **[Entity Model Features (EMF)](https://github.com/Traben-0/Entity_Model_Features):** Created by **Traben**.

*Note: This repository does not include or redistribute any proprietary assets, textures, or models from Fresh Moves or Vivecraft.*

---

## 📄 License

Distributed under the **MIT License**. See `LICENSE` for more information.
