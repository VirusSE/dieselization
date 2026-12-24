# Teststrategie

Stand: 2026-12-23. Entscheidung siehe [`decisions.md`](decisions.md) D18.

## Drei Schichten

| Schicht | Ort | Befehl | Zweck |
| :--- | :--- | :--- | :--- |
| JUnit 5 | `src/test/java/mods/dieselization/*Test.java` | `sh ./gradlew test` | Reine Logik und Datei-Checks (Texturgroessen, Thermos-Netz), ohne Minecraft-Bootstrap |
| GameTests | `src/test/java/mods/dieselization/gametest/` | `sh ./gradlew runGameTestServer` | Serverlogik im echten Spiel, headless (Kessel, Tender, NBT, Slots) |
| MCP-Szenarien | `src/test/mcp/*.md` | `tester`-Subagent | Nur Sichtbares: GUI-Layout, Rendering, Partikel, Interaktion |

Regel: Was sich ohne Rendering pruefen laesst, wird ein JUnit- oder GameTest. **Jede behobene Regression bekommt
einen Test.** Bekannte, noch offene Fehler stehen als `@Disabled("Known issue: ...")` im Test und werden
aktiviert, sobald der Fehler behoben ist.

## GameTests

* Klassen mit `@GameTestHolder("dieselization")` und `@PrefixGameTestTemplate(false)`, Tests mit
  `@GameTest(template = "empty")`. Die Struktur `data/dieselization/structure/empty.nbt` (9x6x9 Luft) liegt in
  `src/test/resources`, `build.gradle` gibt dem Run `gameTestServer` den Test-Source-Set per `modSource`.
* Position im Test: `new BlockPos(2, 2, 2)` (relativ zur Struktur). Entities mit `setNoGravity(true)`, damit sie
  nicht aus der Struktur fallen.
* Ticks laufen ohne Echtzeit-Wartezeit: lange Tests (Kessel, 600+ Ticks) kosten nur Sekunden. `timeoutTicks` setzen.
* Beispiel fuer einen echten Fund: Der Eimer-Test deckte auf, dass ohne `processState` ein geleerter Eimer sofort
  wieder gefuellt wird.

## Pipeline fuer Agents (`/verify`, `core-forge`)

1. `sh ./gradlew build`
2. `sh ./gradlew test runGameTestServer`
3. `./scripts/dev-client.sh restart`: startet `runClient -PquickPlayWorld=DieselizationTest` im Hintergrund und
   endet erst, wenn `Dev joined the game` im Log steht und die MCP-Bridge (Port 25599) antwortet.
   Weitere Befehle: `start`, `stop`, `status`. Log: `runs/dev-client.log`. Timeout: `DEV_CLIENT_TIMEOUT` (420 s).
4. `tester`-Subagent starten: arbeitet `src/test/mcp/*.md` ab, baut und startet nichts.

Vor einem Gradle-Build den Client stoppen (`dev-client.sh stop`), sonst blockieren sich Gradle-Prozesse.
Neue Klassen werden nicht per Hot-Reload geladen: nach Code-Aenderungen immer `restart`.

## Testwelt

`src/test/world-template/DieselizationTest` (Superflat, Creative, Peaceful, kein Tageszeit-/Wetterwechsel) wird vor
jedem Start frisch nach `runs/client/saves/` kopiert. Anleitung zum Anlegen: `src/test/world-template/README.md`.

## Bekannte offene Befunde

* `locomotive_wrench.png` ist 1254x1254 (`ResourceSanityTest.itemTexturesAreNotOversized`, `@Disabled`).
* Item-Modelle `fuel_filter` und `steam_powered_locomotive` fehlen (siehe `decisions.md` D8/D9).
* Diesel-Lok-Tank nimmt keinen Brennstoff an (`BaseFuelLocomotive`: Diesel-Tag-Filter auskommentiert, `canAcceptPushedFluid` konstant `false`, nur Wasser-Platzhalter). Offen bis D1/D4; ein Test folgt mit dem Fix, da es noch kein Diesel-Fluid gibt.
* Tester-Hinweis: `link()` haengt Wagen am naechsten Ende ein. Im GameTest `tenderSuppliesOnlyCoupledSteamLocomotive` wird deshalb mit `swapLinks(Side.FRONT)` auf `Side.BACK` gedreht.
