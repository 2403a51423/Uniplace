#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

PORT="${PORT:-8080}"
URL="http://localhost:${PORT}"
JAR="target/campus-placement-portal-1.0.0.jar"
PID_FILE="server.pid"
LOG_DIR="logs"
LOG_FILE="${LOG_DIR}/server.log"

mkdir -p "${LOG_DIR}" "uploads/resumes"

if [ -f "${PID_FILE}" ] && kill -0 "$(cat "${PID_FILE}")" 2>/dev/null; then
  echo "[INFO] Portal is already running (PID $(cat "${PID_FILE}")) at ${URL}"
  exit 0
fi

if ! command -v java >/dev/null 2>&1; then
  echo "[ERROR] Java 21 is required. Please install Eclipse Temurin JDK 21."
  exit 1
fi

if [ ! -f "${JAR}" ]; then
  if command -v mvn >/dev/null 2>&1; then
    echo "[INFO] Building standalone JAR with Maven..."
    mvn package -DskipTests -B
  else
    echo "[ERROR] ${JAR} not found and Maven is not installed."
    exit 1
  fi
fi

echo "[INFO] Starting UniPlace on ${URL} ..."
nohup java -jar "${JAR}" > "${LOG_FILE}" 2>&1 &
echo $! > "${PID_FILE}"

for i in $(seq 1 45); do
  if curl -fsS "${URL}/api/public/summary" >/dev/null 2>&1; then
    echo "[SUCCESS] UniPlace is running at ${URL}"
    echo "Demo Logins:"
    echo "  Admin     : admin     / admin123"
    echo "  Student   : student   / student123"
    echo "  Recruiter : recruiter / recruiter123"
    echo "  Officer   : officer   / officer123"
    if command -v xdg-open >/dev/null 2>&1; then
      xdg-open "${URL}" >/dev/null 2>&1 || true
    elif command -v open >/dev/null 2>&1; then
      open "${URL}" >/dev/null 2>&1 || true
    fi
    exit 0
  fi
  sleep 1
done

echo "[ERROR] Server did not become ready within 45 seconds. Check ${LOG_FILE}"
tail -n 25 "${LOG_FILE}" || true
exit 1
