# 01 Tender-GUI (Layout)

Regression: GUI-Textur war 242 px hoch, Slots versetzt, Eimer-Slots fehlten (docs/decisions.md D16).

1. Tender auf Schiene spawnen, ohne Lok. Mit leerer Hand Sneak + Rechtsklick (ggf. zweimal, siehe README).
2. `get_screen`: `screen: container`. Screenshot machen.
3. Erwartet im Screenshot:
   * links 12 Brennstoff-Slots als 4x3-Raster,
   * in der Mitte der Wasserstands-Anzeiger (Skala links im Rahmen),
   * rechts drei Eimer-Slots untereinander (oben Eimer-Symbol, Mitte leer, unten Eimer-Symbol), Pfeil dazwischen,
   * darunter Spielerinventar (3 Reihen) und Hotbar vollstaendig, deckungsgleich mit der Textur, nichts abgeschnitten.
4. Tank per `/data modify entity <uuid> WaterTank.Fluid.amount set value 8000` o. ae. fuellen, GUI neu oeffnen:
   Anzeiger zeigt halbe Fuellung (Tank fasst 16000 mB).
5. Kohle (`give_item`) per Shift-Klick einlegen: landet im Brennstoff-Raster, nicht in den Eimer-Slots.
6. Wassereimer per Shift-Klick einlegen: landet im oberen Eimer-Slot, nach einigen Sekunden steigt der
   Anzeiger und der leere Eimer liegt im unteren Slot.
7. Lavaeimer per Shift-Klick: bleibt im Spielerinventar.
