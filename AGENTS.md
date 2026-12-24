# Genelle Festlegungen

## Langzeitgedächtnis
Nutze deine `memory_*`-Tools aktiv. Wenn wir Architektur-Entscheidungen treffen,
wichtige Projekt-Befehle klären oder wiederkehrende Fehler lösen, speichere diese
kompakt im Block `project` (oder `human` für persönliche Präferenzen), bevor die Session endet.

# Projekt-Kontext: Railcraft Diesel Addon

## Tech-Stack & Versionen
- **Minecraft:** 1.21.1
- **Modloader:** NeoForge (`21.1.x`)
- **Java:** Java 21
- **Parent-Mod:** Railcraft Reborn (`1.21.1`) [1.2.1]

## Pflicht-Regeln für alle Agents
1. **Keine alten Forge-APIs:** Nutze `DataComponents` statt Item-NBT, `CustomPacketPayload` für Networking und `DeferredRegister` für alle Registrierungen.
2. **DataGen zuerst:** Rezepte, BlockStates, Item-Modelle, Tags (`c:fuels/diesel`, `c:fuels/biodiesel`) und Sprachdateien (`en_us.json`, `de_de.json`) werden ausschließlich über NeoForge Data-Provider generiert, nicht manuell geschrieben.
3. **Wissensspeicher nutzen & pflegen:**
   - Lies vor jeder Änderung an Lokomotiven `docs/railcraft-api.md`.
   - Lies vor Änderungen an Treibstoffen `docs/features.md`.
   - Wenn du neue Railcraft-Klassen im Gradle-Cache entdeckst, ergänze die Erkenntnisse in `docs/railcraft-api.md`.

4. **Tests:** Jede behobene Regression bekommt einen JUnit- oder GameTest unter `src/test` (siehe `docs/testing.md`). Verifikation: `sh ./gradlew build`, `sh ./gradlew test runGameTestServer`, danach `./scripts/dev-client.sh restart` und der `tester`-Subagent.

## Referenz-Dokumente
- @docs/railcraft-api.md
- @docs/features.md
- @docs/decisions.md
- @docs/testing.md

