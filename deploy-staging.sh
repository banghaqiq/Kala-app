#!/bin/bash

# Exit immediately if any command fails
set -e

echo "==============================================="
echo "   Kala - Staging Deployment Script"
echo "==============================================="

# 1. Check for .env file
if [ ! -f ".env" ]; then
    echo "[ERROR] .env file not found! Copying from .env.example..."
    cp .env.example .env
fi

# 2. Load .env environment variables
export $(grep -v '^#' .env | xargs)
echo "[INFO] Loaded environment configuration securely."

# 3. Clean and Run Unit Tests
echo "[INFO] Running JVM Unit Tests..."
gradle :app:testDebugUnitTest --no-daemon

# 4. Compile Staging APK
echo "[INFO] Compiling Debug/Staging APK..."
gradle :app:assembleDebug --no-daemon

# 5. Output Success details
APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
if [ -f "$APK_PATH" ]; then
    echo "==============================================="
    echo "   Staging compilation complete!"
    echo "   Build artifact: $APK_PATH"
    echo "==============================================="
else
    echo "[ERROR] Build completed but APK was not found at $APK_PATH"
    exit 1
fi
