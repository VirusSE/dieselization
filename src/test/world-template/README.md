# Testwelt-Vorlage

`scripts/dev-client.sh` kopiert `src/test/world-template/DieselizationTest/` vor jedem Start nach
`runs/client/saves/DieselizationTest` und startet den Client direkt in dieser Welt.

## Vorlage einmalig anlegen

1. Im Dev-Client eine neue Welt `DieselizationTest` erstellen: Spielmodus Creative, Cheats an,
   Weltentyp Superflat, Schwierigkeit Peaceful.
2. Im Spiel: `/gamerule doDaylightCycle false`, `/gamerule doWeatherCycle false`, `/gamerule doMobSpawning false`,
   `/time set day`, `/weather clear`.
3. Welt speichern und verlassen, dann:
   `cp -r runs/client/saves/DieselizationTest src/test/world-template/DieselizationTest`
   (`playerdata/` und `session.lock` duerfen mitkopiert werden.)

Bis die Vorlage existiert, hilft `DEV_CLIENT_WORLD="New World" scripts/dev-client.sh restart`
(nutzt die vorhandene Welt unveraendert, nicht reproduzierbar).
