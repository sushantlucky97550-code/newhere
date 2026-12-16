#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

PORT="${PORT:-8080}"
JAR_PATH="target/bikerent-1.0.0.jar"

if ! command -v java >/dev/null 2>&1; then
  echo "[ERROR] Java 17+ is required but not found in PATH."
  exit 1
fi

if [[ "${1:-}" == "--rebuild" || ! -f "$JAR_PATH" ]]; then
  echo "[INFO] Building application with Maven Wrapper..."
  chmod +x mvnw
  ./mvnw clean package -DskipTests
fi

echo "[INFO] Starting BIKERENT on http://localhost:${PORT} ..."
exec java -jar "$JAR_PATH"
