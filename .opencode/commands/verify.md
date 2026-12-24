---
description: Build, Unit-/GameTests, Client starten und Tester uebergeben
agent: core-forge
model: claude-agent/sonnet
---

Fuehre die Verifikations-Pipeline aus (siehe docs/testing.md). Stoppe bei jedem Fehler,
behebe ihn oder melde ihn, und fahre erst danach fort:

1. `sh ./gradlew build` (Compilerfehler beheben)
2. `sh ./gradlew test runGameTestServer` (fehlgeschlagene Tests analysieren und beheben)
3. `./scripts/dev-client.sh restart` (endet erst, wenn der Spieler in der Testwelt ist)
4. Starte den Subagent `tester` mit dem Auftrag, die Szenarien aus src/test/mcp
   abzuarbeiten: $ARGUMENTS
   (ohne Argument: alle Szenarien). Gib ihm die Namen der in dieser Session geaenderten
   Bereiche, damit er diese zuerst prueft.
5. Fasse die Ergebnisse zusammen. Fuer jeden vom Tester gefundenen Fehler: Regressionstest
   (JUnit oder GameTest) unter src/test anlegen, wenn er sich ohne Rendering pruefen laesst.
