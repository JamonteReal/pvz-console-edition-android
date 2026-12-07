#!/usr/bin/env bash
# Fetch the ReXGlue SDK source at the version this project pins and apply the
# Android patches from android/patches. Result: android/.sdk/rexglue-sdk
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
version="$(python3 -c 'import json,sys;print(json.load(open(sys.argv[1]))["version"])' "$here/../sdk.lock.json")"
dest="$here/.sdk/rexglue-sdk"
if [ ! -d "$dest/.git" ]; then
  mkdir -p "$here/.sdk"
  git clone --depth 1 --branch "v$version" https://github.com/rexglue/rexglue-sdk.git "$dest"
  git -C "$dest" submodule update --init --depth 1 --jobs 8
fi
# Start from a clean tree so an updated patch always applies.
git -C "$dest" reset --hard -q
git -C "$dest" clean -fdq
for p in "$here"/patches/rexglue-sdk-"$version"-*.patch; do
  git -C "$dest" apply "$p"
  echo "applied: $(basename "$p")"
done
echo "SDK ready at $dest"
