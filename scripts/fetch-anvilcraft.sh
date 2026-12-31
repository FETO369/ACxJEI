#!/usr/bin/env sh
set -eu

root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
destination=${1:-"$root/libs"}
file_name=anvilcraft-neoforge-1.21.1-1.6.0.jar
expected=7df88eba7f21f83ee692c982525995f1c3575b787d65590d067c00ef3e93d770
url="https://github.com/Anvil-Dev/AnvilCraft/releases/download/1.6.0/$file_name"
target="$destination/$file_name"

mkdir -p "$destination"

if command -v sha256sum >/dev/null 2>&1; then
    hash_file() { sha256sum "$1" | awk '{print $1}'; }
elif command -v shasum >/dev/null 2>&1; then
    hash_file() { shasum -a 256 "$1" | awk '{print $1}'; }
else
    echo "A SHA-256 tool (sha256sum or shasum) is required." >&2
    exit 1
fi

if [ -f "$target" ]; then
    actual=$(hash_file "$target")
    if [ "$actual" = "$expected" ]; then
        echo "AnvilCraft 1.6.0 is already present and verified: $target"
        exit 0
    fi
    echo "Existing file has an unexpected SHA-256. Remove it explicitly before retrying: $target" >&2
    exit 1
fi

temporary="$target.download.$$"
trap 'rm -f "$temporary"' EXIT HUP INT TERM

echo "Downloading the official AnvilCraft 1.6.0 compile-only dependency..."
if command -v curl >/dev/null 2>&1; then
    curl -fL --retry 3 --proto '=https' -o "$temporary" "$url"
elif command -v wget >/dev/null 2>&1; then
    wget -O "$temporary" "$url"
else
    echo "curl or wget is required." >&2
    exit 1
fi

actual=$(hash_file "$temporary")
if [ "$actual" != "$expected" ]; then
    echo "SHA-256 mismatch for $url" >&2
    echo "Expected: $expected" >&2
    echo "Actual:   $actual" >&2
    exit 1
fi

mv -f "$temporary" "$target"
trap - EXIT HUP INT TERM
echo "Downloaded and verified: $target"
echo "SHA-256: $expected"
