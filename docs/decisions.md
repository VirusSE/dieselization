# Architektur-Entscheidungen — Railcraft Diesel Addon

Stand: 2026-12-22
Grundlage: [`railcraft-api.md`](railcraft-api.md) (javap-verifiziert), [`features.md`](features.md)

## Übersicht

| # | Thema | Status |
| :--- | :--- | :--- |
| [D1](#d1--treibstoff-modell) | Treibstoff-Modell | geplant |
| [D2](#d2--datamap-für-diesel-treibstoffe) | DataMap für Diesel-Treibstoffe | geplant |
| [D3](#d3--antriebskraft) | Antriebskraft | geplant |
| [D4](#d4--fluid-api-implementieren-statt-stubs) | Fluid-API implementieren | geplant |
| [D5](#d5--shadowing-auflösen) | Shadowing auflösen | geplant |
| [D6](#d6--whistle) | Whistle | geplant |
| [D7](#d7--engine-subsystem) | Engine-Subsystem | geplant |
| [D8](#d8--renderer) | Renderer | geplant |
| [D9](#d9--datagen-pflicht-regel-agentsmd) | DataGen | geplant |
| [D10](#d10--config) | Config | geplant (Generator vorerst außerhalb des Scopes) |
| [D11](#d11--hygiene) | Hygiene | geplant |

---

## D1 · Treibstoff-Modell

- Diesel-Loks nutzen den **Tank-Pfad** (`StandardTank` + `TankManager`, Muster `BaseSteamLocomotive`).
- Das RC-int-Fuel-Buffer (`updateFuel`/`retrieveFuel`) dient **nur als UI-Brücke**:
  - `retrieveFuel()` → `fuelTank.isEmpty() ? 0 : 4` (Fixwert > 0 hält `hasFuel()`/`needsFuel()` korrekt).
  - `getFuelUse()` ist **private** in RC und nicht überschreibbar. Für variable Diesel-Burnrates (DataMap) gibt es eigene Tick-Logik im Tank-Pfad (alle 2 Ticks `fuelTank.drain(1mB, SIMULATE)` + Energie-/Partikel-Abrechnung), nicht das RC-Buffer.
- **Wasser-Placeholder entfernen** (Filter `Tags.Fluids.WATER`, `canPlaceItem` → `Fluids.WATER`).

## D2 · DataMap für Diesel-Treibstoffe

- Eigene `DieselFuelData`-DataMap gemäß [`features.md`](features.md): `burnTicksPerMb`, `powerMultiplier`, `sootFactor`, `minEngineTier`.
- **Fallback** für Fluids ohne eigenen Eintrag: RC `FuelUtil.getFuelValue(stack)` (liest `RailcraftDataMaps.FLUID_HEAT`, respektiert RC-Config `fuelMultiplier`) mit `powerMultiplier = 1.0f`, `sootFactor = 1.0f`.
- Tags (DataGen): `c:fuels/diesel`, `c:fuels/biodiesel`, `c:fuels/heavy_oil`, `c:crude_oil`.
  - `CRUDE_OIL = commonTag("creosote")` korrigieren.
  - IE-/Mekanism-Fluids aus dem Eigenbau-Tag `fluid_fuels.json` entfernen.

## D3 · Antriebskraft

- `applyNaturalSlowdown()` (protected) wird pro Lok-Typ überschrieben.
- Muster (Bytecode-verifiziert gegen `Locomotive`):

  ```java
  if (isRunning()) {
      double force = RailcraftConfig.SERVER.locomotiveHorsepower.get() * 0.01 * powerMultiplier();
      if (isReverse()) force = -force;
      if (getSpeed() == Speed.MAX && RollingStock.getOrThrow(this).isHighSpeed()) force *= 3.5;
      // force entlang Yaw: cos(yaw)*force, 0, sin(yaw)*force
  }
  ```

- Statt hartem `15.0` → RC-Config `locomotiveHorsepower` (public static) lesen.
- `powerMultiplier()` stammt aus der geladenen `DieselFuelData` (Fallback `1.0`).

## D4 · Fluid-API implementieren (statt Stubs)

- `canPassFluidRequests(stack)` → `tankManager.isFluidValid(0, stack)`
- `canAcceptPushedFluid(requester, stack)` → `isSafeToFill() && canPassFluidRequests(stack)`
- `canProvidePulledFluid(...)` → `false` behalten (Lok liefert keinen Treibstoff, nur Tankwagen).
- `checkFill` (`fillProcessor`) → validiert den Stack gegen DataMap/Tag und gibt ihn zurück. Aktuell immer `EMPTY`, das blockiert jegliches Pushen in den Tank.
- `needsFuel()` → `fuelTank.getAmount() < Kapazität/3` (Muster `SteamLocomotive.needsFuel`).

## D5 · Shadowing auflösen

- `DieselLocomotive`/`DieselShunterLocomotive`: alle doppelt deklarierten Member entfernen:
  `fuelTank`, `tankManager`, `SMOKE`, `invFuelContainer`, `getTankManager()`, `isSmoking()`, `setSmoking()`, `interact()`.
- Subklassen überschreiben nur noch: `getWhistleSound`, `retrieveFuel`, `needsFuel`, `getDropItem`, `getDefaultPrimaryColor`/`getDefaultSecondaryColor`, `getMaxReverseSpeed`, `engine()` (Name), `applyNaturalSlowdown()` (Profil).
- NBT-Konflikt: Aktuell schreiben beide Ebenen unter `CompoundTagKeys.TANK_MANAGER`. Nach der Auflösung schreibt/liest nur die Base.

## D6 · Whistle

- `BaseFuelLocomotive.getWhistleSound()` → `null` ist ein NPE-Risiko (RC `whistle()` ist final).
- Base liefert einen Common-Default (eigener `DieselizationSoundEvents`-Eintrag); konkrete Loks überschreiben mit ihrem spezifischen Sound.
- `DieselShunterLocomotive` muss `getWhistleSound` implementieren (RC-abstract).

## D7 · Engine-Subsystem

- `LocomotiveEngine`-Interface vollständig definieren (`canFill`, `exhaust`, `temperature`). `serverTick` der Base nutzt es für `isSmoking`, `sootFactor`-Partikel und `isSafeToFill`.
- `HOTBULB_ENGINE`-Item: `SimpleItem` → `EngineItem` (erbt `TieredItem`) umstellen.
- `FuelFilterItem.useOn` muss `InteractionResult` zurückgeben (aktuell `null` → NPE).

## D8 · Renderer

- `EntityRenderers.register` aus `FMLClientSetupEvent` → `EntityRenderersEvent.RegisterRenderers`.
- `steam_powered_locomotive` hat keinen Renderer → Renderer registrieren oder Entity-Typ entfernen.

## D9 · DataGen (Pflicht-Regel `AGENTS.md`)

- Alle manuellen JSONs durch den NeoForge DataGenerator ersetzen:
  `RecipeProvider`, `BlockStateProvider`, `ItemModelProvider`, `TagsProvider<Fluid>`, `LanguageProvider` (`en_us` + `de_de`), `DataMapProvider` für `DieselFuelData`.
- Lang-Schlüssel vereinheitlichen: `locomotive_wrench` statt `wrench`, `hotbulb_engine` statt `hot_bulb_engine`.

## D10 · Config

- `DieselizationConfig` ("FE per Tick") → auf NeoForge `IEnergyStorage` umstellen; "FE" ist kein NeoForge-Konzept.
- Diesel-Generator erst nach [D3](#d3--antriebskraft)/[D7](#d7--engine-subsystem) (Engine + Energy) implementierbar → vorerst aus dem Scope.

## D11 · Hygiene

- Junk-Imports `javax.swing.*` / `javax.swing.text.html.HTML` entfernen.
- `engine()` → `Component.translatable("dieselization.engine.diesel")`.
- `docs/fuel-archtecture.md` → `features.md` (Tippfehler im Dateinamen).

## D12 · Einbauort der Tuningkomponenten

- Transmission, Charger (Roots/Turbo), Intercooler, Injection, Rekuperator und VSV sind Teil des **Motor-Items** und wandern beim Motortausch mit. So sind nur kompatible Teile verbaut.
- Fuel-Filter und Radiator sitzen in der **Lok** und bleiben beim Motortausch.
- Speicherung der Motorteile als `DataComponent` (`ItemContainerContents`) auf dem Motor-ItemStack. `mayPlace` prüft Motorfamilie, Zylinderzahl und Abhängigkeiten.
- Hot-Bulb: kein Engine-Tuning.

## D13 · Stat-Pipeline

- Reihenfolge: Motor → Tuning → Transmission → Chassis → Treibstoff → Filter → Thermonetz.
- Ergebnis ist ein unveränderlicher `EngineStats`-Record (`EngineStatResolver`), Neuberechnung nur bei Änderung der Ausstattung.

## D14 · Filter waschen

- Wasserkessel (`CauldronInteraction`): Eine Wäsche senkt den Füllstand um eine Stufe und entfernt 33 % Verschmutzung.
- Jeder Filter hat `maxWashes` (volle Reinigungen). Eine Wäsche zieht so viel ab, wie sie Verschmutzung entfernt (3 volle Wäschen = 1,0). Bei 0 verbleibendem Budget ist der Filter Verbrauchsgut.
- Neue DataComponents: `FILTER_DIRT`, `FILTER_WASH_BUDGET`.

## D15 · Komponentenwerte per DataMap

- `DataMapType<Item, TuningData>` und `DataMapType<Item, EngineSpecData>`, Filter-Felder `capacity`, `filtration`, `flowRestriction`, `maxWashes`.
- `DieselFuelData` bekommt zusätzlich `minFilterGrade`.

## D16 · Steam Locomotive Tender

- `SteamTenderMinecart extends RailcraftMinecart implements FluidTransferHandler`; Versorgung über Railcrafts `RollingStock.pullItem`/`pullFluid` (die Dampflok zieht selbst).
- `canProvidePulled*` nur, wenn der Anfragende eine `BaseSteamLocomotive` ist und `requester.linkAt(Side.BACK)` dieser Tender ist. `canPass*Requests` ist `false`.
- Capabilities (`ItemHandler.ENTITY`, `ENTITY_AUTOMATION`, `FluidHandler.ENTITY`) werden im `RegisterCapabilitiesEvent` registriert (`DieselizationCapabilities`). `RollingStock.CAPABILITY` registriert Railcraft für alle Entity-Typen selbst.
- Interaktion: Rechtsklick sitzen, Sneak + Rechtsklick GUI (`RailcraftMinecart.interact` öffnet sonst immer das Menü und `canBeRidden()` ist dort `false`).
- Lackierbar: `SteamTenderMinecart implements Paintable` (erbt nicht von `Locomotive`), `SteamTenderItem extends LocomotiveItem`. Farben als synchronisierte Ints, NBT `primaryColor`/`secondaryColor`, `loadFromItemStack`/`getPickResult` übertragen sie zwischen Item und Entity. Item-Tint über `RegisterColorHandlersEvent.Item` (auch für die Diesel-Loks).

- Eimer-Slots (Eingang/Verarbeitung/Ausgang) liegen in einem separaten `SimpleContainer liquidInv`, nicht im Fuel-Container: Hopper und `pullItem` der Dampflok kommen so nicht an Eimer (ein Lavaeimer wäre sonst Brennstoff). Verarbeitung wie Railcrafts `TankMinecart` (`FluidTools.processContainer`, `DRAIN_THEN_FILL`, alle 8 Ticks). Fuel-Slots: 12 (4×3). `isFuel` schließt Items mit Crafting-Remaining-Item aus.

## D17 · Kochender Wasserkessel

- Der Zustand (Aufheizstufe) liegt im eigenen Block `boiling_cauldron` (`HEAT` 0–6, Scheduled Ticks). Der Vanilla-Kessel hat keinen Speicher dafür.
- Auslöser ist ein Mixin in `LayeredCauldronBlock`, das `onPlace`, `neighborChanged` und `tick` hinzufügt (jeweils erst `super`). Die Logik steht in `CauldronHeating`, der Mixin bleibt schlank.
- Hitzequellen sind eine DataMap (`DataMapType<Block, CauldronHeatSource>`), Defaults per DataGen. Neue Infrastruktur: `dieselization.mixins.json` und `[[mixins]]` in `neoforge.mods.toml`.
- Schneeschmelze: Ein einzelner Scheduled Tick pro Position (`CauldronHeating.scheduleMelt`/`tryMelt`, Mixin-Zweig für `POWDER_SNOW_CAULDRON`), kein neuer Block. Der Timer wird nicht zurückgesetzt, wenn die Hitzequelle mitten in der Phase entfernt und wieder gesetzt wird (akzeptierter Randfall). Wasser-Kessel (Delay 1) und Schnee-Timer koexistieren nie auf derselben Position.
- Bannerwäsche im kochenden Kessel über eine eigene `CauldronInteraction.InteractionMap` (Kopie von `WATER`, Banner ersetzt).

## D18 · Teststrategie

- Drei Schichten: JUnit (`./gradlew test`), GameTests (`./gradlew runGameTestServer`, `src/test`, Struktur `empty.nbt`) und MCP-Szenarien (`src/test/mcp`) für Sichtbares. Details in [`testing.md`](testing.md).
- Jede behobene Regression bekommt einen Test; offene Fehler als `@Disabled("Known issue ...")`.
- `core-forge` baut, testet und startet den Client (`scripts/dev-client.sh`), danach übernimmt der `tester`-Subagent. Der Tester baut und startet nichts, schreibt nur nach `src/test/mcp` und `docs/`.
- Testwelt `DieselizationTest` aus `src/test/world-template`, wird vor jedem Start neu kopiert (reproduzierbar, Dev-Welt bleibt unberührt).
