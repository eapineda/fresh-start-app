#!/bin/bash

# Exit on error
set -e

# Check if version and title are provided
if [ -z "$1" ] || [ -z "$2" ]; then
    echo "Usage: ./release.sh <version> <title> [notes]"
    echo "Example: ./release.sh 1.2.3 \"Bug fixes\" \"Fixed logging issues\""
    exit 1
fi

VERSION=$1
TITLE=$2
NOTES=${3:-""}

echo "========================================="
echo "Creating Release v${VERSION}"
echo "========================================="

# Update version in build.gradle
echo "Updating version in build.gradle..."
CURRENT_VERSION_CODE=$(grep "versionCode" android/app/build.gradle | awk '{print $2}')
NEW_VERSION_CODE=$((CURRENT_VERSION_CODE + 1))

# Update both versionCode and versionName
sed -i '' "s/versionCode ${CURRENT_VERSION_CODE}/versionCode ${NEW_VERSION_CODE}/" android/app/build.gradle
sed -i '' "s/versionName \".*\"/versionName \"${VERSION}\"/" android/app/build.gradle

echo "✓ Updated version to ${VERSION} (code: ${NEW_VERSION_CODE})"

# Run build
echo ""
echo "Running build..."
./build.sh

# Create GitHub release
echo ""
echo "Creating GitHub release..."
APK_PATH="android/app/build/outputs/apk/debug/chainway-uhf-${VERSION}-debug.apk"

if [ -z "$NOTES" ]; then
    gh release create "v${VERSION}" "${APK_PATH}" --title "v${VERSION} - ${TITLE}"
else
    gh release create "v${VERSION}" "${APK_PATH}" --title "v${VERSION} - ${TITLE}" --notes "${NOTES}"
fi

echo ""
echo "========================================="
echo "Release v${VERSION} created successfully!"
echo "========================================="
gh release view "v${VERSION}"
