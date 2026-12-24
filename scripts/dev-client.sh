#!/usr/bin/env bash
# Startet/stoppt den Dev-Client (runClient) fuer automatisierte Tests.
#
#   scripts/dev-client.sh start    [world]   Welt aus Vorlage anlegen, Client starten, warten bis Spieler in der Welt ist
#   scripts/dev-client.sh restart  [world]   stop + start
#   scripts/dev-client.sh stop               Client beenden
#   scripts/dev-client.sh status             Exit 0 = laeuft und Welt geladen, 1 = laeuft nicht
#
# Umgebungsvariablen:
#   DEV_CLIENT_TIMEOUT   Sekunden bis "Spieler in der Welt" (Standard 420)
#   DEV_CLIENT_WORLD     Weltname (Standard DieselizationTest)
#
# Der Befehl endet erst, wenn der Client bereit ist (Exit 0) oder fehlgeschlagen ist (Exit 1/2).
# Die MCP-Bridge (mcpfabric) lauscht danach auf 127.0.0.1:25599.

set -u

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RUN_DIR="$ROOT/runs/client"
PID_FILE="$ROOT/runs/dev-client.pid"
LOG_FILE="$ROOT/runs/dev-client.log"
TEMPLATE_DIR="$ROOT/src/test/world-template"
TIMEOUT="${DEV_CLIENT_TIMEOUT:-420}"
DEFAULT_WORLD="${DEV_CLIENT_WORLD:-DieselizationTest}"
READY_PATTERN='joined the game'
BRIDGE_PORT=25599

log() { echo "[dev-client] $*"; }

pid_alive() {
    [[ -f "$PID_FILE" ]] && kill -0 "$(cat "$PID_FILE")" 2>/dev/null
}

# Java-Prozesse, die im Run-Verzeichnis laufen (das eigentliche Minecraft)
client_java_pids() {
    local pid
    for pid in $(pgrep -x java 2>/dev/null); do
        if [[ "$(readlink "/proc/$pid/cwd" 2>/dev/null)" == "$RUN_DIR" ]]; then
            echo "$pid"
        fi
    done
}

bridge_up() {
    (exec 3<>"/dev/tcp/127.0.0.1/$BRIDGE_PORT") 2>/dev/null
}

world_ready() {
    [[ -f "$LOG_FILE" ]] && grep -q "$READY_PATTERN" "$LOG_FILE" && bridge_up
}

cmd_status() {
    if [[ -n "$(client_java_pids)" ]] && world_ready; then
        log "laeuft, Welt geladen, Bridge auf Port $BRIDGE_PORT"
        return 0
    fi
    log "laeuft nicht (oder Welt noch nicht geladen)"
    return 1
}

cmd_stop() {
    local pid
    if pid_alive; then
        pid="$(cat "$PID_FILE")"
        log "beende Gradle-Prozessgruppe $pid"
        kill -TERM -- "-$pid" 2>/dev/null || kill -TERM "$pid" 2>/dev/null
    fi
    local i
    for i in $(seq 1 30); do
        [[ -z "$(client_java_pids)" ]] && break
        if [[ $i -eq 1 ]]; then
            kill -TERM $(client_java_pids) 2>/dev/null
        fi
        sleep 1
    done
    if [[ -n "$(client_java_pids)" ]]; then
        log "Client reagiert nicht, sende SIGKILL"
        kill -KILL $(client_java_pids) 2>/dev/null
        sleep 1
    fi
    rm -f "$PID_FILE"
    log "gestoppt"
}

prepare_world() {
    local world="$1"
    mkdir -p "$RUN_DIR/saves"
    if [[ -d "$TEMPLATE_DIR/$world" ]]; then
        rm -rf "$RUN_DIR/saves/$world"
        cp -r "$TEMPLATE_DIR/$world" "$RUN_DIR/saves/$world"
        log "Welt '$world' aus Vorlage neu angelegt"
    elif [[ -d "$RUN_DIR/saves/$world" ]]; then
        log "WARNUNG: keine Vorlage '$TEMPLATE_DIR/$world', nutze vorhandene Welt unveraendert"
    else
        log "FEHLER: Weder Vorlage '$TEMPLATE_DIR/$world' noch Welt '$RUN_DIR/saves/$world' vorhanden."
        log "Lege die Testwelt im Spiel an (Superflat, Creative, Peaceful) und kopiere sie nach src/test/world-template/$world"
        return 1
    fi
    # Pausieren bei Fokusverlust verhindern, Onboarding ueberspringen
    local opt="$RUN_DIR/options.txt"
    touch "$opt"
    if grep -q '^pauseOnLostFocus:' "$opt"; then
        sed -i 's/^pauseOnLostFocus:.*/pauseOnLostFocus:false/' "$opt"
    else
        echo 'pauseOnLostFocus:false' >> "$opt"
    fi
    return 0
}

cmd_start() {
    local world="${1:-$DEFAULT_WORLD}"
    if [[ -n "$(client_java_pids)" ]]; then
        log "Client laeuft bereits. Nutze 'restart', um neu zu starten."
        cmd_status && return 0
        return 1
    fi
    prepare_world "$world" || return 2

    mkdir -p "$ROOT/runs"
    : > "$LOG_FILE"
    log "starte runClient mit Welt '$world' (Log: $LOG_FILE)"
    (
        cd "$ROOT" || exit 1
        exec setsid sh ./gradlew runClient "-PquickPlayWorld=$world" --console=plain >> "$LOG_FILE" 2>&1
    ) &
    echo $! > "$PID_FILE"

    local waited=0
    while [[ $waited -lt $TIMEOUT ]]; do
        if world_ready; then
            log "bereit nach ${waited}s: Spieler ist in der Welt, Bridge auf Port $BRIDGE_PORT"
            return 0
        fi
        if ! pid_alive && [[ -z "$(client_java_pids)" ]]; then
            log "FEHLER: Gradle/Client wurde beendet, bevor die Welt geladen war. Letzte Logzeilen:"
            tail -n 30 "$LOG_FILE"
            return 1
        fi
        sleep 3
        waited=$((waited + 3))
    done
    log "FEHLER: Timeout nach ${TIMEOUT}s. Letzte Logzeilen:"
    tail -n 30 "$LOG_FILE"
    return 1
}

case "${1:-}" in
    start)   shift; cmd_start "$@" ;;
    stop)    cmd_stop ;;
    restart) shift; cmd_stop; cmd_start "$@" ;;
    status)  cmd_status ;;
    *)
        echo "Aufruf: $0 {start|restart|stop|status} [weltname]"
        exit 64
        ;;
esac
