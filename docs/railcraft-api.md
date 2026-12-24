# Railcraft Reborn – API-Referenz

Quelle: javap-verifiziert gegen `railcraft-reborn-901491-7393678`.
Neue Erkenntnisse aus dem Gradle-Cache hier ergänzen (siehe `AGENTS.md`).

## Inhalt

- [Locomotive](#locomotive)
- [BaseSteamLocomotive](#basesteamlocomotive)
- [Fuel & Tanks](#fuel--tanks)
- [Items & DataComponents](#items--datacomponents)
- [Enums](#enums)

---

## Locomotive

`mods.railcraft.world.entity.vehicle.locomotive.Locomotive`

- `abstract`, extends `RailcraftMinecart`
- Implementiert: `Linkable`, `Directional`, `Lockable`, `Paintable`, `Routable`, `NeedsFuel`

| Hook | Sichtbarkeit | Semantik (Bytecode-verifiziert) |
| :--- | :--- | :--- |
| `getWhistleSound()` | abstract | Rückgabe `null` = NPE-Gefahr in `whistle()` (final) |
| `applyNaturalSlowdown()` | protected | Siehe [Details](#applynaturalslowdown) |
| `updateFuel()` | protected | Siehe [Details](#updatefuel) |
| `retrieveFuel()` | abstract protected | „Refill-Brücke“: interner Speicher → Buffer |
| `getIdleFuelUse()` | protected | Idle-Verbrauch, überschreibbar |
| `getFuelUse()` | **private** | Konsumrate **nicht** überschreibbar |
| `isAllowedMode(Mode)` | public | Mode-Gate (`SHUTDOWN`/`IDLE`/`RUNNING`) |
| `needsFuel()` | via `NeedsFuel` | UI-/Jade-Feld, **kein** Drive-Gate |
| `hasFuel()` | public | Boolean-Flag (UI), **kein** Drive-Gate |
| `getMaxReverseSpeed()` | public | Reverse-Clamp |

### applyNaturalSlowdown

1. Drag
2. Reverse-Clamp
3. Wenn `isRunning()`:
   - `force = RailcraftConfig.SERVER.locomotiveHorsepower * 0.01`
   - Vorzeichen bei Reverse umkehren
   - `* 3.5`, wenn `Speed.MAX && isHighSpeed()`
   - danach `setDeltaMovement(cos(yaw) * force, …, sin(yaw) * force)`

### updateFuel

- Läuft alle 8 Ticks: `fuel -= getFuelUse()`
  - `SLOWEST` = 2, `SLOWER` = 4, `NORMAL` = 6, `MAX` = 8
  - Im Idle: `getIdleFuelUse()`
- Solange `fuel <= 8 && !isShutdown`: `retrieveFuel()` füllt den Buffer.

### Fallstricke

- `getFuelUse()` ist privat → variable Burnrates nur über eigene Tick-Logik möglich.
- `getWhistleSound()` darf nie `null` liefern.
- `needsFuel()` / `hasFuel()` steuern nur die UI, nicht den Antrieb.

---

## BaseSteamLocomotive

Muster für fluidgetriebene Loks:

- `StandardTank waterTank` / `steamTank` (`protected final`)
- `TankManager getTankManager()`
- `isSafeToFill()`
- `retrieveFuel()` liest `steamTank`
- `serverTick` tickt Boiler und Venting

---

## Fuel & Tanks

### FuelUtil

`mods.railcraft.util.FuelUtil`

- `getFuelValue(FluidStack)` liest `RailcraftDataMaps.FLUID_HEAT` (`DataMapType<Fluid, FluidHeat>`, Feld `heatValuePerBucket`) × Config `fuelMultiplier`.
- `getFuelValueForSize` = Wert × `amount / 1000`.
- Railcraft nutzt also bereits DataMaps für Fluid-Treibstoffwerte.

### StandardTank

| Methode | Zweck |
| :--- | :--- |
| `ofBuckets(int)` | Fabrik, Kapazität in Buckets |
| `.filter(TagKey \| Fluid \| Supplier)` | Fluid-Filter |
| `.setValidator(Predicate<FluidStack>)` | Eigene Validierung |
| `.fillProcessor(Function \| BiFunction)` | Verarbeitet Fills |
| `.disableDrain()` / `.disableFill()` | Richtung sperren |
| `.changeCallback(Runnable)` | Änderungs-Callback |
| `internalFill` / `internalDrain` | Interner Zugriff |

> **Achtung:** Ein leeres Ergebnis des `fillProcessor` blockiert das Fill.

### TankManager

- Implementiert `IFluidHandler`, `INBTSerializable`.
- `isFluidValid(int, FluidStack)`
- `pull` / `push` / `transfer(Collection<IFluidHandler>)` (Kartentransfer via `RollingStock.pushFluid` / `pullFluid`)

### FluidTransferHandler

API-Interface:

- `canPassFluidRequests(FluidStack)`
- `canAcceptPushedFluid(RollingStock, FluidStack)`
- `canProvidePulledFluid(RollingStock, FluidStack)`
- `default setFilling(boolean)`

---

## Items & DataComponents

- `RailcraftDataComponents`: `LOCOMOTIVE_COLOR`, `LOCOMOTIVE_WHISTLE_PITCH`, `LOCOMOTIVE_OWNER`, `LOCOMOTIVE_ENERGY`, `TICKET` u. a. Unsere Item-Nutzung ist korrekt.
- `LocomotiveItem` (statische Helper): `setItemColorData`, `setItemWhistleData`, `setOwnerData`, `getColor`.

---

## Enums

| Enum | Werte | Hilfsmethoden |
| :--- | :--- | :--- |
| `Mode` | `SHUTDOWN`, `IDLE`, `RUNNING` | – |
| `Speed` | `SLOWEST`, `SLOWER`, `NORMAL`, `MAX` | `getLevel`, `shiftUp`, `shiftDown` |
