---
description: Analysiert die bestehende Codebasis und gleicht sie mit der Railcraft Reborn API ab
agent: plan
subtask: false
---

Führe einen vollständigen Architektur- und API-Abgleich zwischen unserer aktuellen Mod-Codebasis und **Railcraft Reborn** durch:

### Schritt 1: Bestandsaufnahme (delegiere an `@explore`)
Beauftrage zuerst den `@explore`-Subagent (lokales Qwen 27B), folgende Dinge zusammenzutragen:
1. Alle eigenen Java-Klassen unter `src/main/java` (insbesondere Lokomotiv-, Entity-, Fluid- und Registry-Klassen) inkl. ihrer aktuellen Superklassen, Interfaces und TODOs.
2. Den aktuellen Stand von `docs/railcraft-api.md` (falls noch leer oder unvollständig, soll `@explore` zuerst die Railcraft-JAR in `~/.gradle/caches/modules-2/files-2.1` per `javap` auslesen und `docs/railcraft-api.md` aktualisieren).

### Schritt 2: Tiefenabgleich & Gap-Analyse (deine Aufgabe als Architekt)
Vergleiche unseren bisherigen Code mit `docs/railcraft-api.md` sowie `../../docs/features.md` und prüfe gezielt:
1. **Vererbung & Hooks:** Erben unsere Lokomotiven korrekt von den Railcraft-Basisklassen (z. B. `AbstractLocomotive`) und nutzen sie die vorgesehenen Antriebs-, Brems- und Cart-Linking-Hooks statt eigener Workarounds?
2. **Fluid & Capabilities:** Passt unsere `IFluidHandler`-Implementierung zu den Railcraft Liquid Loaders/Unloaders und unseren `DieselFuelData`-DataMaps?
3. **NeoForge 1.21.1 Standards:** Gibt es Stellen mit veralteten NBT-Zugriffen, fehlenden `DataComponents` oder unsauberen `DeferredRegister`-Einträgen?

### Schritt 3: Aktionsplan & Wissensspeicher
- Gib mir eine übersichtliche **Tabelle (Status / Abweichung / Empfohlene Lösung)**.
- Aktualisiere `docs/decisions.md` mit den wichtigsten Erkenntnissen, damit `build` und `core-forge` die Korrekturen direkt umsetzen können.
- Schreibe noch **keinen** Produktivcode unter `src/`.

Zusätzlicher Fokus vom Nutzer (falls angegeben): $ARGUMENTS
