<div align="center">
  <img src="src/main/resources/icon.png" width="128" height="128" alt="Create: Frequency Icon">

# **Create: Frequency**

**A powerful wireless utility for the Create mod.**
</div>

---

### **Overview**
**Create: Frequency** is an addon for [Create](https://github.com/Creators-of-Create/Create) that adds a wireless communication system based on frequencies. It allows for seamless remote interaction and organized network management across your entire world.

This source migrates Itsjustrey's Forge 1.20.1 backport of [ripiters](https://github.com/ripiters)' original [Create: Frequency](https://github.com/ripiters/Create-Frequency-1.21.1) to NeoForge 1.21.1/Create 6.0.10. Both authors' original attribution is retained.

### **Requirements**
To ensure compatibility, please use the following versions:

* **Minecraft:** `1.21.1`
* **NeoForge:** `21.1.265`
* **Create:** `6.0.10`
* **Java:** `21`

### Development
Build this project independently with `.\gradlew.bat build` (Gradle 8.14.3).
`.\gradlew.bat runGameTestServer` checks controller component persistence,
saved network names and wireless signal propagation/removal. The distributable
is `build\libs\create_frequency-0.6.5.1+1.21.1.jar`; the existing LocalAppData
build-directory workaround is retained.

The canonical source is `src\main`. Extracted historical `src\0.6.5.1`
classes and the unused `com.example.examplemod` template are not packaged.
Controller bindings now use a registered, persistent/synchronized item data
component; networking uses direction-specific NeoForge payload registration.
Minecraft's bundled dependency platform takes precedence over the retained
security-version preferences. Back up worlds before migration; this is not
a converter for 1.20.1 item NBT/world saves.
`.\gradlew.bat runData` regenerates Registrate data; hand-authored resources
take precedence over duplicate generated paths to preserve custom models and
translations. The shared pack supports resource format 34 and data format 48.

---

### **Resources**
* 📦 **Modrinth:** [Project Page](https://modrinth.com/project/create-frequency)
* 🔥 **Curseforge:** [Project Page](https://legacy.curseforge.com/minecraft/mc-mods/create-frequency)
* 🛠️ **Issue Tracker:** [Report a Bug](https://github.com/ripiters/Create-Frequency-1.21.1/issues)
* 📜 **License:** [MIT](./LICENSE)

---

### **License**

Original work Copyright (c) 2026 [ripiters](https://github.com/ripiters)  
Forge 1.20.1 port Copyright (c) 2026 Itsjustrey

This project is licensed under the **MIT License** — you are free to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of this software, provided that the original copyright notice and this permission notice are included in all copies or substantial portions of the software.

See the [LICENSE](./LICENSE) file for the full license text.

---
<div align="center">
  <sub>Built with passion for the Create Mod community.</sub>
</div>
