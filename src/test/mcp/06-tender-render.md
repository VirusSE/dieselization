# 06 · Tender-Rendering (Tankfenster, Bunker-Items, Sitz)

Nur Sichtbares. Stand der Erstpruefung: 2026-12-23 (siehe Befunde unten).

## Aufbau

1. `fill_blocks` Schienen `minecraft:rail` von (-2,-60,0) bis (12,-60,0).
2. `run_command("summon dieselization:steam_tender 1.5 -60 0.5")`, UUID per `query_entities` merken.
   Der Tender ist entlang **Z** ausgerichtet (Rotation 0): Seitenfenster liegen auf der x- und x+-Seite,
   Bunker am -Z-Ende, Sitzbank am +Z-Ende.
3. Kamera: `set_gamemode(Dev, spectator)` erlaubt Positionen unter der Oberflaeche (Augenhoehe = Y + 1.62).
   Fensteransicht: `tp @p 0.0 -61.3 0.478`, `look_at(1.0, -59.6, 0.478)` (West) bzw.
   `tp @p 3.0 -61.3 0.522`, `look_at(1.0,-59.6,0.522)` (Ost). **Nie in die Hitbox (x 1.0-2.0) teleportieren**
   (schiebt den Wagen). Danach 20-25x `get_status` abwarten, erst dann `screenshot`
   (Screenshot/Tooltip hinken sonst 1 Frame bis mehrere Ticks hinterher).

## Tank setzen (Kapazitaet 16 B = 16000 mB)

`data modify entity <uuid> WaterTank set value {Fluid:{id:"minecraft:water",amount:N}}` mit N = 0, 4000 (25 %),
8000 (50 %), 16000 (100 %).

Erwartet pro Stufe:
* Wasser blau/texturiert (nicht weiss), steigt von unten im 2-px-breiten Fenster, anthrazitgraue Saeule darueber.
* Kein Spalt (kein Durchblick auf Himmel/Gegenseite) und kein Z-Fighting-Muster (diagonale Streifen).
* Beide Seiten gleiche Wasserhoehe.

## Bunker-Items

Slots per `item replace entity <uuid> container.<n> with minecraft:coal 8` fuellen (`data modify ... Items`
funktioniert auch, ist aber unpraktischer):
* leer: keine Items.
* 1 Slot Kohle: 1 Stueck.
* 11 Slots Kohle/Holzkohle/Blazerod: 6 Stueck, 3 Typen.
Kamera: von oben (`tp @p 1.5 -58.7 -0.1`, `look_at(1.5,-59.7,0.1)`) und schraeg (`tp @p 1.5 -60.9 -0.25`, `look_at(1.5,-59.7,0.1)`).
Erwartet: Items liegen im Hohlraum auf dem Boden, flach/richtig herum, in sinnvoller Groesse (gut erkennbar).

## Sitz

`use_entity(<uuid>)` mit leerer Hand (Creative, nicht sneaken): `get_self` Y des Spielers mit Wagen-Y
(-59.9375) vergleichen, Screenshot der Bank (Bambus-Mosaik).

## Hinweis zur Ausrichtung

Ein frisch gesummonter Tender richtet sich nach der Schiene aus: Schiene entlang X => Tender entlang X
(Fenster dann auf der z-/z+-Seite, Bunker am +X-Ende... Seiten per Screenshot pruefen). Nach `tp <uuid>` bleibt
die alte Ausrichtung. Fensteransicht dann: `tp @p 1.52 -61.0 1.6`, `look_at(1.52,-59.4,0.5)` (Sued) bzw.
`tp @p 1.52 -61.0 -0.6` (Nord). Bunker von oben: `tp @p 1.5 -58.4 0.5`, `look_at(1.5,-59.7,0.5)`.

## Befunde Rerun 2 (Saeule 2 px laenger, kleinerer Streuradius)

| Pruefpunkt | Ergebnis | Details |
| :--- | :--- | :--- |
| Fensteroberkante geschlossen | teilweise | Aus 2,6 Block Abstand ohne Himmel-Streifen. Aus 1,6 Block mit Auge unter dem Fenster (steiler Blick nach oben, `tp @p 1.52 -61.0 1.6`) bei 0/25/50 % noch ca. 0,8 px Himmel am Fensteroberrand. Bei 100 % geschlossen |
| Saeule ragt oben heraus | FEHLER | auf beiden Seiten ein ca. 0,8-1 px hoher dunkler Nub ueber der Dachkante, nur ueber dem aeusseren 1-px-Streifen der Saeule (x -1..0, ausserhalb des Fensters) |
| Wasserspiegel | OK | 25 % ca. 24 %, 50 % ca. 49 % der Fensterhoehe, Grau/Wasser-Grenze korrekt |
| Blazerod | teilweise | ein Stab ragt weiterhin ca. 1 px ueber den Hohlraumrand (Wandoberkante zur Sitzseite bzw. Vorderkante) |

## Befunde Rerun (nach Korrektur Saeulen 3 px / Items Scale 0,7)

| Pruefpunkt | Ergebnis | Details |
| :--- | :--- | :--- |
| Seitliche Luecke im Fenster | OK | beide Seiten ohne Durchblick in der Breite |
| Z-Fighting | OK | keine Streifen mehr bei 0/25/50/100 % |
| Saeule oben | FEHLER (klein) | bei 0/25/50 % bleibt oben ein offener Streifen (Sicht auf Himmel), ca. 1,3 px hoch (ca. 22 % der Fensterhoehe); nur bei 100 % (Wasser) ist das Fenster voll. Saeule reicht ca. 1,3 px zu kurz nach oben |
| Herausragen an Tankseiten | OK | nichts ragt aussen oder oben aus dem Wagen |
| Bunker-Items | OK | gross genug, flach, im Hohlraum auf dem Boden; Blazerod (lang) ragt in der Draufsicht ca. 1 px ueber den Hohlraumrand/auf die Wandoberkante |

## Befunde Erstpruefung

| Pruefpunkt | Ergebnis | Details |
| :--- | :--- | :--- |
| Wasserfarbe | OK | blau/texturiert (dunkles Blau durch Schattierung, nicht weiss) |
| Wasserstand gleich links/rechts | OK | 25/50/100 % auf beiden Seiten gleich hoch |
| Fenster ohne Luecke | FEHLER | Saeule/Wasser decken nur ca. 2/3 der 2-px-Fensterbreite; ca. 0.6-0.7 px breiter Streifen auf der +Z-Seite beider Fenster zeigt Himmel/Gegenseite |
| Z-Fighting | FEHLER | diagonale Streifen zwischen Wasser und grauer Saeule (Oberteil des Fensters, bei 0/25/50/100 %) |
| Bunker-Items | FEHLER (Optik) | Items vorhanden, im Hohlraum, Anzahl/Typen stimmen, aber nur ca. 1.5-2 px gross und hochkant (Kante zur Kamera, aus der Draufsicht nur Striche) |
| Sitzbank-Textur | OK | Bambus-Mosaik sichtbar, ohne Streckung |
| Sitzhoehe | pruefen | Spieler-Fuesse Y = -60.24, also 0.30 Block (ca. 5 Modellpixel) unter Wagenursprung |
| Lackierung | pruefen | Wagen erscheint im Standardzustand fast weiss (Standardfarbe sollte hellgrau/grau sein) |
