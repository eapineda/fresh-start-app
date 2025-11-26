#!/bin/bash

# Exit on error
set -e

echo "========================================="
echo "Building Chainway UHF Android App"
echo "========================================="

# Set Java 21
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-21.jdk/Contents/Home
echo "✓ Java 21 set"

# Build React app
echo ""
echo "Building React app..."
npm run build
echo "✓ React app built"

# Sync to Android
echo ""
echo "Syncing to Android..."
npx cap sync android
echo "✓ Synced to Android"

# Build Android APK
echo ""
echo "Building Android APK..."
./android/gradlew -p ./android assembleDebug
echo "✓ Android APK built"

# Show output
echo ""
echo "========================================="
echo "Build complete!"
echo "========================================="
echo ""
echo "APK location:"
ls -lh android/app/build/outputs/apk/debug/*.apk
echo ""
echo "Version info:"
grep -A 1 "versionCode" android/app/build.gradle | head -2
