#!/bin/bash
#USER

# Always work in the script's own directory (the rm -rf calls below depend on it)
cd "$(dirname "$(readlink -f "$0")")" || exit 1

# Set the window title
export FOLDER_NAME=${PWD##*/}
echo -ne "\033]0;$FOLDER_NAME\007"

WRAPPER_PROPS="gradle/wrapper/gradle-wrapper.properties"
MOD_PROPS="gradle.properties"

fetch() { curl -fsSL --connect-timeout 10 --max-time 30 "$1"; }

# true if version $1 is strictly newer than version $2
is_newer() { [ "$1" != "$2" ] && [ "$(printf '%s\n' "$1" "$2" | sort -V | tail -n1)" = "$1" ]; }

update_gradle() {
    echo "Checking Gradle version..."
    local current latest sha
    current=$(sed -n 's|^distributionUrl=.*/gradle-\(.*\)-bin\.zip.*|\1|p' "$WRAPPER_PROPS")
    # Official "latest stable" endpoint of services.gradle.org
    latest=$(fetch "https://services.gradle.org/versions/current" |
        sed -n 's/.*"version" *: *"\([0-9][0-9.]*\)".*/\1/p' | head -n1)

    if [ -z "$current" ] || [ -z "$latest" ]; then
        echo "WARNING: Gradle check failed (current='$current', latest='$latest'), skipping."
        return
    fi
    if ! is_newer "$latest" "$current"; then
        echo "Gradle is up to date ($current)."
        return
    fi

    # Only needed if the wrapper pins a checksum: it must change with the version
    if grep -q '^distributionSha256Sum=' "$WRAPPER_PROPS"; then
        sha=$(fetch "https://services.gradle.org/distributions/gradle-$latest-bin.zip.sha256")
        if ! [[ $sha =~ ^[0-9a-f]{64}$ ]]; then
            echo "WARNING: Could not get checksum for Gradle $latest, skipping."
            return
        fi
        sed -i "s|^distributionSha256Sum=.*|distributionSha256Sum=$sha|" "$WRAPPER_PROPS"
    fi

    sed -i "/^distributionUrl=/s|gradle-[^/]*-bin\.zip|gradle-$latest-bin.zip|" "$WRAPPER_PROPS" &&
        echo "UPDATED Gradle: $current -> $latest"
}

update_loom() {
    echo "Checking Fabric Loom version..."
    local current latest
    current=$(sed -n 's/^loomVersion=\([^[:space:]]*\).*/\1/p' "$MOD_PROPS")
    # /releases/latest redirects to .../releases/tag/<version> (no API rate limit)
    latest=$(curl -fsS --connect-timeout 10 --max-time 30 -o /dev/null -w '%{redirect_url}' \
        "https://github.com/FabricMC/fabric-loom/releases/latest" |
        sed -n 's|.*/releases/tag/v\{0,1\}\([0-9]*\.[0-9]*\).*|\1|p')

    if [ -z "$current" ] || [ -z "$latest" ]; then
        echo "WARNING: Loom check failed (current='$current', latest='$latest'), skipping."
        return
    fi
    if ! is_newer "$latest" "${current%-SNAPSHOT}"; then
        echo "Fabric Loom is up to date ($current)."
        return
    fi

    sed -i "s|^loomVersion=.*|loomVersion=$latest-SNAPSHOT|" "$MOD_PROPS" &&
        echo "UPDATED Fabric Loom: $current -> $latest-SNAPSHOT"
}

# Gradle first: a new Loom release may require the new Gradle
update_gradle
update_loom

echo "Deleting .gradle folder..."
rm -rf ".gradle"

echo "Deleting build folder..."
rm -rf "build"

echo "Deleting backup_scr folder..."
rm -rf "backup_scr"

echo "Cleaning gradlew..."
./gradlew clean

echo "Updating dependencies..."
./gradlew --refresh-dependencies
