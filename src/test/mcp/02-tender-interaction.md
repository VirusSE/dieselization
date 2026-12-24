# 02 Tender-Interaktion

1. Rechtsklick (leere Hand, kein Sneak) auf den Tender: Spieler sitzt im Tender (`get_self` zeigt Vehicle).
2. Aussteigen, Rechtsklick mit Wassereimer: `WaterTank.Fluid.amount` steigt um 1000.
3. Rechtsklick mit leerem Eimer bei gefuelltem Tank: Eimer wird zum Wassereimer.
4. Tender mit Lok: Dampflok (`railcraft:steam_locomotive`) davor koppeln. Nach einigen Sekunden zieht die
   Lok Kohle und Wasser aus dem Tender (Mengen sinken). Ohne direkte Kopplung (Lok anderswo) sinken sie nicht.
5. Tender abbauen (Creative: Schlag): Item `dieselization:steam_tender` und Inhalt (Kohle, Eimer) droppen.
