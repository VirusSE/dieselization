# MCP-Szenarien (Tester-Agent)

Szenarien fuer den `tester`-Subagent, der das laufende Spiel ueber den MCP-Server
`minecraft-neoforge` (Mod mcpfabric, Bridge `127.0.0.1:25599`) prueft.

**Logik gehoert nicht hierher.** Was sich ohne Rendering pruefen laesst, steht als JUnit- oder
GameTest unter `src/test/java` (siehe `docs/testing.md`). Diese Szenarien pruefen nur, was man
sehen muss: GUI-Layout, Rendering, Partikel, Interaktion mit echtem Client.

## Voraussetzungen

* `core-forge` hat gebaut und `scripts/dev-client.sh restart` ausgefuehrt. Der Spieler `Dev` steht in der
  Welt `DieselizationTest` (Superflat, Creative, Peaceful). Der Tester baut und startet nichts.
* Zuerst `get_status`. Ist `aiPaused` true oder meldet ein Tool `no_client_player`, `get_screen` aufrufen
  (`close_screen` / `join_world`). Antwortet die Bridge gar nicht: abbrechen und melden.

## Berichtsformat

Tabelle `Szenario | Ergebnis (OK / FEHLER / nicht testbar) | Details`, bei Fehlern Reproduktionsschritte,
erwartet/tatsaechlich und Log-Auszug (`runs/client/logs/latest.log`). Keine Dateien unter `src/main` aendern.

## Bekannte Stolpersteine der Tools

* `run_command` mit `/give @s ...` meldet "No player was found": stattdessen das Tool `give_item` nutzen.
* Einzelne Container-Slots lassen sich nicht anklicken (`swap_slots` wirkt nicht auf Container-Slots).
  Shift-Klick aus dem Inventar funktioniert; Inhalte ansonsten per `/data modify entity <uuid> ...` setzen
  und die GUI nur per Screenshot pruefen.
* `set_movement(sneak)` greift erst einen Tick spaeter. Der erste `use_entity` direkt danach setzt den
  Spieler in den Tender, erst der zweite oeffnet die GUI. Mit Item in der Hand (z. B. Wassereimer) fuellt
  der Rechtsklick den Tank statt die GUI zu oeffnen: leere Hand verwenden.
* Eine gekoppelte Dampflok zieht Kohle und Wasser aus dem Tender. Fuer GUI-Tests keine Lok ankoppeln.
* Tank per NBT setzen: `WaterTank` ist `{Fluid:{id:"minecraft:water",amount:8000}}` (das Feld `WaterTank.Fluid.amount`
  einzeln zu aendern wirkt, ein falsches Format leert den Tank). `screenshot` direkt nach dem Befehl kann noch den
  alten GUI-Stand zeigen: vorher ein paar `get_status`-Aufrufe abwarten.
* Zeit vorspulen: `run_command("tick sprint 640")` (Kessel, Schnee). Anschliessend einige `get_status` abwarten.
* `read_log` der Bridge geht nicht (`dev.log` unbekannt): `runs/client/logs/latest.log` direkt lesen (grep).
* `/data modify` an Railcraft-Dampfloks (z. B. `mode`, AutoLink-Flags) wirft `min (20.0) must be <= max (0.0)`
  (Boiler-Load von Railcraft, kein Dieselization-Fehler) und aendert den Modus nicht. Kopplung per Crowbar und
  `use_entity` funktioniert nicht, AutoLink-Flags per `/data` koppeln nur unzuverlaessig: Lok-Tender-Versorgung
  ist per MCP **nicht testbar**, dafuer GameTest verwenden.
* Im Creative wandelt Rechtsklick mit leerem Eimer den Eimer nicht um (Tank sinkt trotzdem): Eimer-Umwandlung
  im Survival pruefen (`set_gamemode`). Creative-Abbau des Tenders droppt kein Item (wie Vanilla-Loren), Inhalt schon.
* Sound ist nicht pruefbar. Das Spiel muss im Vordergrund oder mit `pauseOnLostFocus:false` laufen
  (setzt `dev-client.sh` automatisch).

## Standardaufbau

Gerade Schienen (`minecraft:rail`) auf Y=-60 (Superflat-Oberflaeche) entlang X, Start bei Spieler +3.
Entities per `summon` mit Entity-ID (`dieselization:steam_tender`, `dieselization:diesel_locomotive`,
`dieselization:diesel_shunter_locomotive`) auf den Schienen; UUID per `query_entities` merken.

## Szenarien

| Datei | Inhalt |
| :--- | :--- |
| `01-tender-gui.md` | Layout, Slots, Wasseranzeige, Eimer-Slots (Screenshots) |
| `02-tender-interaction.md` | Sitzen, Sneak-GUI, Rechtsklick mit Eimer |
| `03-diesel-locomotive-gui.md` | Diesel-Lok-GUI oeffnet ohne Fehler |
| `04-boiling-cauldron-visual.md` | Partikel und Zustaende des kochenden Kessels |
| `05-log-sanity.md` | Keine Exceptions, bekannte Warnungen |
