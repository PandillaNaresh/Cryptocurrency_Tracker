#!/usr/bin/env bash
set -e

echo "==================================================="
echo " Starting Cryptocurrency Tracker (All-in-One)..."
echo " No MySQL setup or separate frontend server needed!"
echo "==================================================="

cd "$(dirname "$0")/backend"

echo "App will be available at: http://localhost:8080"

if [ -f "target/crypto-tracker-backend-1.0.0.jar" ]; then
    exec java -jar target/crypto-tracker-backend-1.0.0.jar
else
    exec mvn spring-boot:run
fi
