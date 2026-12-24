# 04 Kochender Kessel (Visuelles)

Die Zustandslogik (Heizen, Abkuehlen, Schneeschmelze) deckt `CauldronGameTests` ab. Hier nur Sichtbares:

1. Lagerfeuer, darueber gefuellter Wasserkessel (`set_block`).
2. Nach ca. 30 s Spielzeit (`/time`-unabhaengig, ca. 600 Ticks): Screenshot mit Dampf-/Blasenpartikeln ueber dem Kessel.
3. Lagerfeuer entfernen: Partikel verschwinden, Kessel ist wieder ein normaler Wasserkessel.
4. Pulverschnee-Kessel ueber Lagerfeuer: nach ca. 30 s Wasser, danach Partikel.
5. Bekannt offen: Blubber-Sound ist Platzhalter und nicht pruefbar.
