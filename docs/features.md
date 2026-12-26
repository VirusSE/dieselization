# Treibstoff-Architektur & Fluid-System (NeoForge 1.21.1)

## 1. Design-Prinzipien
- **Datengetrieben (NeoForge DataMaps):** Treibstoffwerte werden nicht hart im Java-Code verdrahtet, sondern über eine eigene `DataMapType<Fluid, DieselFuelData>` unter `data/<modid>/data_maps/fluid/diesel_fuels.json` definiert. So können Modpacks und Datapacks eigene Treibstoffe ergänzen oder Werte anpassen.
- **Cross-Mod-Kompatibilität (Common Tags):** Registriere und prüfe Treibstoffe zusätzlich über NeoForge Common Tags (`c:fuels/diesel`, `c:fuels/biodiesel`, `c:fuels/heavy_oil`, `c:crude_oil`), damit Treibstoffe aus Mods wie *Immersive Engineering*, *Mekanism*, *Create* oder *PneumaticCraft* direkt funktionieren.
- **Standardisierte Fluid-API:** Alle Lokomotiven und Tankwagen nutzen ausschließlich NeoForges `Capabilities.FluidHandler.ENTITY` (`IFluidHandler`) für das Betanken an Railcraft Liquid Loadern/Unloaders.

---

## 2. Geplante Features

Es sollen verschiedene Lokomotivchassis implementiert werden, welche sich in Form, Aufrüstmöglichkeiten, sowie grundlegenden Eigenschaften wie Gewicht und Effizienz unterscheiden. 

Dazu kommen verschiedene Motorvarianten, welche auf einem "Werkstattgleis" ausgetauscht werden können. Die Motoren können verschiedene Treibstoffe verbrennen und liefern eine Leistung und ein Drehmoment, welche durch die Lokomotive in Anzugsmoment umgesetzt wird. Ein Motor erhitzt sich unter Last und führt die Wärme an einen in der Lokomotive verbauten Kühler. Jeder Motor hat ein spezifisches Überhitzungslimit. Überhalb dieser Grenze nimmt er langsam aber stetig Schaden.

Spezifische Motoren können getuned und mit Extras versehen werden, welche Verbrauch, Drehmoment, Leistung und Rußbildung beeinflussen. 

---

### 2.1 Treibstoff-Kategorien & Parameter

Jeder Eintrag in der `DieselFuelData`-DataMap (serialisiert per `Codec`) definiert vier Kernwerte:

| Treibstoff-Typ | Tag (`c:fuels/...`) | Brennwert (`burnTicksPerMb`) | Leistungsfaktor (`powerMultiplier`) | Ruß / Verschleiß (`sootFactor`) | Besonderheit |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Rohöl (Crude Oil)** | `c:crude_oil` | Niedrig (z. B. `4` Ticks/mB) | `0.65x` (langsam) | Hoch (`2.5`) | Nur für schwere Industrie-/Rangierloks; erhöht Wartungsbedarf. |
| **Schweröl (Heavy Fuel Oil)** | `c:fuels/heavy_oil` | Hoch (z. B. `16` Ticks/mB) | `0.85x` (hohes Drehmoment) | Mittel (`1.5`) | Ideal für schwere Güterzüge mit vielen Waggons. |
|** Ethanol** | `c:fuels/ethanol` | Mittel (z.B. `9` Ticks/mB) | `0.90x` | Sehr niedrig (`0.3`) | Saubere Verbrennung, keine Partikeleffekte, nachhaltig herstellbar. |
| **Biodiesel** | `c:fuels/biodiesel` | Mittel (z. B. `10` Ticks/mB) | `0.95x` | Sehr niedrig (`0.4`) | Saubere Verbrennung, kaum Partikeleffekte, nachhaltig herstellbar. |
| **Raffinierter Diesel** | `c:fuels/diesel` | Hoch (z. B. `14` Ticks/mB) | `1.15x` (volle Geschwindigkeit) | Niedrig (`0.6`) | Standard-Treibstoff für Strecken- und Schnellzuglokomotiven. |
---

### 2.2 Lokomotivvarianten

| Lokomotiv-Typ   | Tag (`c:locomotives/...`) | Default Transmission | Heat-Modifier | Weight            | Gears                        | Special                                                                                                                                           |
|:----------------|:--------------------------|:---------------------|:--------------|:------------------|:-----------------------------|:--------------------------------------------------------------------------------------------------------------------------------------------------|
| Shunter         | `diesel_shunter`          | Mechanic             | 1.0           | 0.5 x loaded Cart | 3x Reverse, Stop, 3x Forward | Generates more heat under high Load. Has a Malus when towing more then 5 carts.                                                                   |
| Light Road Loco | `diesel_hydraulic`        | Hydraulic            | 1.1           | 1.0 x loaded Cart | 1x Reverse, Stop, 5x Forward | Can be used in double traction. Player controls one Locomotive and the other get's the commands from the player controlled unit.                  |
| Heavy Road Loco | `diesel_electric`         | Electric             | 0.9           | 2.0 x loaded Cart | 1x Reverse, Stop, 4x Forward | Has a Bonus when towing more the 5 carts. Can be coupled with up to 3 booster units, which were controled by the heavy locomotive                 |
| Booster Unit    | `diesel_electric`         | Electric             | 0.9           | 1.2 x loaded Cart | 1x Reverse, Stop, 4x Forward | When coupled directly to a heavy unit, it works like a secondary locomotive. Has only gauges for fuel tank and thermal behaviour, but no controls |
---

### 2.2.1 Motorvarianten

* Hot-Bulb Engine (each Loco)
* 2-stroke Diesel Engine 
  * 4-cylinder (Shunter)
  * 6-cylinder (Light Road, Shunter)
  * 12-cylinder (Light & Heavy Road, Booster Unit)
* 4-stroke Diesel Engine
  * 8-cylinder (Light & Heavy Road, Booster)
  * 12-cylinder (Light & Heavy Road, Booster)
  * 16-cylinder (Heavy Road, Booster)
* Gas-Turbine (Heavy Road, Booster)

#### 2.2.1.1 Hot-Bulb Engine

The hot bulb engine ist simple and doesn't need any high Tech. It's the first Power plant and can burn all sorts of fuel. The engine produces only a Low amount of power. 

##### Recipe

| | IP| |
|IB|IP| II|
| |IP| |

* IB ... Iron Block
* II ... Iron Ingot
* IP ... Iron Platte

#### 2.2.1.2 2-stroke Engines

The 2-stroke Engine is a major step forward. Ist produces way more Torque and Power with less fuel consumption the its predecessor. 

##### Recipe



### 2.2.2 Tuningkomponenten

* Fuel-Filter
  * Paper
  * Copper-Paper
  * Iron-Paper
  * Gold-Paper
  * Diamond-Paper
* Transmission
  * Mechanic (only for Hot-Bulb, 4-cylinder, 6-cylinder (with Heat-Malus) engines)
  * Hydraulic (only for 6-12 Cylinder engines)
  * Electric (only for 12-16 cylinder engines, Gasturbine)
* Radiator
  * Copper
  * Iron
  * Gold
  * Diamond
* Engine-Tuning
  * Roots-Blower (2-Stroke)
  * Intercooler (x-Stroke, Gasturbine)
  * Turbocharger (4-Stroke)
  * Injection
    * Intake manifold injection
    * Pump-Nozzle injection (x-Stroke)
    * Common-Rail injection (4-Stroke)
  * Rekuperator (Gasturbine)
  * Variable Stator Vanes (Gasturbine)

#### 2.2.2.0 Einbauort

* **Am Motor (wandert mit dem Motor-Item):** Transmission, Roots-Blower/Turbocharger, Intercooler, Injection, Rekuperator, Variable Stator Vanes. Dadurch sind immer nur zum Motor kompatible Teile verbaut. Beim Einsetzen prüft `mayPlace` gegen Motorfamilie, Zylinderzahl und Abhängigkeiten (Intercooler braucht Charger oder Gasturbine).
* **In der Lok (bleibt beim Motortausch):** Fuel-Filter und Radiator.
* Die Hot-Bulb-Engine hat kein Engine-Tuning (nur Transmission Mechanic, Filter und Radiator).
* Alle Komponentenwerte sind per DataMap definiert und datapack-änderbar.

#### 2.2.2.1 Fuel-Filter

* Stufen: Paper, Copper-Paper, Iron-Paper, Gold-Paper, Diamond-Paper.
* Werte pro Stufe: `filtration`, `capacity`, `flowRestriction`, `maxWashes`.
* Verschmutzung steigt pro durchgesetztem mB mit dem `sootFactor` des Treibstoffs. Ab etwa 80 % Verschmutzung steigt die Durchflussbeschränkung.
* Rohöl und Schweröl brauchen mindestens Iron (`minFilterGrade` in `DieselFuelData`).
* **Waschen:** Rechtsklick auf einen kochenden Wasserkessel. Eine Wäsche verbraucht eine Kesselstufe (1/3 voll) und entfernt 33 % Verschmutzung. Wäscht man den Filter an einer beliebigen Wasserquelle oder einem nicht kochenden Wasserkessel kann er auf maximal 66 % Verschmutzungsgrad gereinigt werden, verliert dadurch aber 1.0 vom Wäschebudget.
* **Wäsche-Budget:** `maxWashes` zählt in vollen Reinigungen (0 % bis 100 % Sauberkeit). Eine Wäsche zieht so viel Budget ab, wie sie Verschmutzung entfernt, drei volle Wäschen kosten also 1,0. Ist das Budget aufgebraucht, ist der Filter Verbrauchsgut und wird ersetzt.
* Der Locomotive Wrench repariert keine Filter.

| Filtertyp | ungefähre Fahrstrecke mit 5 Carts | Brennzeit | Rezept | 
| :--- | :--- | :--- | :--- |
 | Papier | 300| 30 s|  |
  | Copper-Paper | 400 | 45 s | |
| Iron-Paper | 480 | 60 s| |
| Gold-Paper | 560 | 90 s||
| Diamond-Paper | 700 | 120 s||
---
#### 2.2.2.2 Transmission

* Mechanic, Hydraulic, Electric mit den Zylindergrenzen aus 2.2.2. Werte: `efficiency`, `torqueFactor`, `heatFactor`.
* Die Gänge stammen vom Chassis (2.2), nicht von der Transmission.

#### 2.2.2.3 Radiator

* Copper, Iron, Gold, Diamond. Werte: `coolingCapacity`, `thermalMass`. Wird in der Lok zur `HeatSinkComponent` im Thermonetz.

#### 2.2.2.4 Engine-Tuning

* Werte pro Teil als Modifier auf Leistung, Drehmoment, Verbrauch, Ruß und Wärme.
* Exklusiver Slot: Injection (nur eine Variante). Intercooler nur mit Charger oder Gasturbine.
* Berechnungsreihenfolge: Motor, Tuning, Transmission, Chassis, Treibstoff, Filter, Thermonetz. Erst Zusätze addieren, dann Multiplikatoren anwenden.

### 2.3 Additional Rolling Stock 

#### 2.3.1 Steam Locomotive Tender

A new type of cart which provides Water and burning fuel for steam locomotives. It can hold up to 1/2 coal like a chest minecart and 1/2 water of a tank minecart. It works only, when it is coupled directly behind the steam locomotive. 

Additionally, the player can sit inside this minecart to.

It has the length of a steam locomotive and shares the bottom (axels) texture of the steam locomotive. At the rear there is a "little" fuel bunker, which shows in a minimalistic way, what sort of fuel entity is loaded. On the left and the right side, there is a gauge, where you can see the current water level of the tank. The behaviour shall be similar to the tankcart.

At least the steam tender cart shall be paintable like a normal steam locomotive from Railcraft.

**Umsetzung (Stand 2026-12-22):**

* Entity `SteamTenderMinecart` (`steam_tender`), Item `steam_tender` (`CartItem`).
* 12 Brennstoff-Slots (4×3, nur Items mit Brennzeit, keine Behälter-Items wie Lavaeimer) und ein Wassertank mit der halben Kapazität des Railcraft-Tankwagens (`tankCartFluidCapacity / 2`).
* GUI: Brennstoff links, Wasserstandsanzeige in der Mitte, rechts drei Eimer-Slots (Eingang, Verarbeitung, Ausgang). Volle Wasserbehälter entleeren sich in den Tank, leere werden daraus gefüllt (`FluidTools.processContainer`, `DRAIN_THEN_FILL`, alle 8 Ticks). Die Eimer-Slots liegen in einem eigenen GUI-Container (`liquidInv`), nicht in `getContainerSize()`.
* Versorgt nur eine Dampflok (`BaseSteamLocomotive`), die den Tender direkt an ihrer `Side.BACK`-Kopplung hat. Der Tender blockiert Item-/Fluid-Anfragen nach hinten.
* Rechtsklick: sitzen, Sneak + Rechtsklick: GUI. Eimer/Fluid-Container füllen den Tank per Rechtsklick.
* Synchronisiert für den Renderer: Wasserstand in Prozent und ein Anzeige-Item des Brennstoffs.
* Lackierbar wie eine Railcraft-Dampflok: Das Item ist ein `LocomotiveItem` (Railcrafts Lackier-Rezept greift), das Entity implementiert `Paintable`. Standardfarben LIGHT_GRAY/GRAY. Ghost-Train und Polar-Express-Schnee wie bei Railcraft-Loks.
* Rezept, Lang-Einträge (en_us) und Item-Modell kommen per DataGen.
* Offen: Endgültiges Modell (`SteamTenderModel` ist Platzhaltergeometrie, UVs anpassen), Brennstoff-Bunker- und Wasserstands-Anzeige im Renderer (Daten `getFuelDisplay()`/`getWaterPercent()` sind vorhanden).

### 2.4 Additional Tracks

This chapter contains all new trackkits or rails, which will be used by Dieselization.

#### 2.4.1 Workshop Rail

The workshop rail is necessary if the player wants to exchange components inside the locomotive. 
When a diesel locomotive is standing on this rail, the player can access the "engine hood" by sneak + right-click the engine using the locomotive wrench. The corresponding GUI opens up and components can be exchanged.

When a locomotive is not standing on a workshop rail, the player can have access by sneaking right click the locomotive with locomotive_wrench the engine-hood GUI opens, but components were shown grayed out and could not be exchanged. In this mode components roughly repaired to 25% by left-clicking.

### 2.5 Tools

#### 2.5.1 Locomotive Wrench

This special tool of Railcraft Dieselization is used to access the "engine-hood" GUI of each locomotive. By left-clicking components can be repaired to 25%, when necessary resources were in the inventory.

Additionally the Locomotive Wrench can be used as a heavy weapon. It does double the damage of an iron axe, but you can swing it half as fast as the iron axe.

#### 2.5.2 Boiling Cauldron

Sofern unter einem wasser gefüllten Kessel eine Hitzequelle wie z.B. ein Camp-Feuer, ein Lavablock oder vergleichbares befindet, soll dieser nach ca. 30sek zu Kochen anfangen. Sofern der Kessel diesen Zustand erreicht hat, sollen Luftblasentexturen im Wasser angezeigt werden und ein blubberndes Geräusch soll hörbar sein. Wenn Schnee im Kessel ist, soll dieser in 30sek zu Wasser werden und dabei den Sound für das Füllen eines Eimers abspielen.

Bei der Benutzung von Bannern soll jeweils zwei Farbschichten abgewaschen werden je Kessellevel.

**Umsetzung (Stand 2026-12-23):**

* Eigener Block `boiling_cauldron` (`BoilingCauldronBlock extends LayeredCauldronBlock`) mit Property `heat` (0–6). Bei `heat == 6` kocht das Wasser: Blasen-/Dampf-Partikel und Blubbergeräusch (Platzhalter-Sound).
* Ein Mixin (`LayeredCauldronBlockMixin`) wandelt einen Vanilla-Wasserkessel in `boiling_cauldron` um, sobald eine Hitzequelle darunter liegt (beim Platzieren und bei Änderungen des Blocks darunter). Ohne Hitzequelle kühlt der Kessel ab und wird wieder ein normaler Wasserkessel.
* Hitzequellen per DataMap `dieselization:cauldron_heat_sources` (Standard: Lagerfeuer, Seelenlagerfeuer, Feuer, Seelenfeuer, Lava, Magmablock, Öfen; Blöcke mit `lit` nur wenn sie brennen). Wert `speed` skaliert die Aufheizzeit.
* Kochzeit in der Server-Config `cauldronBoilSeconds` (Standard 30).
* Banner: im kochenden Kessel werden zwei Muster pro Kesselstufe entfernt. Kein Schaden für Entitäten.
* `BoilingCauldronBlock.isBoiling(state)` ist die Schnittstelle für das Filter-Waschen (2.2.2.1).
* Schnee: Ein Pulverschnee-Kessel über einer aktiven Hitzequelle schmilzt nach `cauldronMeltSeconds` (Standard 30, skaliert mit `speed`) zu Wasser (Sound `BUCKET_FILL`, Dampfpartikel) und beginnt danach sofort zu heizen (insgesamt ca. 60 s bis zum Kochen). Fällt die Hitzequelle vor Ablauf weg, bleibt der Schnee erhalten.
* Offen: eigene Textur `block/boiling_water_still` (bisher Vanilla-Wasser), eigenes Sound-Event. Bereits vorhandene Wasserkessel mit Hitzequelle starten erst nach einer Blockänderung.
