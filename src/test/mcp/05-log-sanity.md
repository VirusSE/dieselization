# 05 Log-Sanity

`runs/client/logs/latest.log` nach allen Szenarien lesen:

* Keine `Exception`/`ERROR` mit `dieselization` im Text.
* Bekannte Warnungen (nicht melden): Sodium-Mixin, Narrator, Railcraft-`ritual`-Blockstate.
* Bekannte offene Befunde (nur melden, wenn sich etwas aendert):
  * `Unable to load model: 'dieselization:item/fuel_filter'`
  * `Unable to load model: 'dieselization:item/steam_powered_locomotive'`
  * `Texture dieselization:item/locomotive_wrench with size 1254x1254 limits mip level`
