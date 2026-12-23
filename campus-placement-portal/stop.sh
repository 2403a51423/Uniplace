#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
PID_FILE="server.pid"

if [ -f "${PID_FILE}" ]; then
  PID="$(cat "${PID_FILE}")"
  if kill -0 "${PID}" 2>/dev/null; then
    echo "[INFO] Stopping UniPlace server (PID ${PID})..."
    kill "${PID}" || true
    for i in $(seq 1 10); do
      kill -0 "${PID}" 2>/dev/null || break
      sleep 1
    done
    kill -9 "${PID}" 2>/dev/null || true
    echo "[OK] Server stopped."
  else
    echo "[INFO] No running process found for PID ${PID}."
  fi
  rm -f "${PID_FILE}"
else
  echo "[INFO] No server.pid file found."
fi
