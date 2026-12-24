# 03 Diesel-Lokomotiven-GUI

1. `diesel_locomotive` und `diesel_shunter_locomotive` auf Schienen spawnen.
2. Je Rechtsklick: GUI oeffnet ohne Fehler (`screen: container`), Screenshot zeigt Titel, Tankanzeige,
   Shutdown/Idle/Running, Gangwahl, Inventar.
3. (Stand 2026-12-23: Tank ist noch Wasser-Platzhalter, `BaseFuelLocomotive` liefert `isFluidValid` = false, kein
   Diesel-Fluid registriert: Shift-Klick von Eimern bewirkt nichts, auch nicht von Wasser. Erst nach D1/D4 pruefbar.)
   Brennstoff-Eimer (Diesel-Tag) einlegen: Tank fuellt sich. Lavaeimer wird abgelehnt.
4. Log nach Exceptions pruefen (siehe 05).
