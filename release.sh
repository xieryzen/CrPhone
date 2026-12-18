#!/usr/bin/env bash
set -euo pipefail
umask 077
repo=xieryzen/CrPhone
v=$(python3 -c 'import json;print(json.load(open("resources/fabric.mod.json"))["version"])')
jar=CrPhone-$v+mc1.21.11.jar
keydir="${XDG_CONFIG_HOME:-$HOME/.config}/crphone-sign"
key="$keydir/owner.pem"
mkdir -p "$keydir" dist
if [ ! -f "$key" ]; then
  [[ "$v" == 1.0.0-beta.2 ]] || { echo "Original signing key required"; exit 1; }
  openssl genpkey -algorithm ED25519 -out "$key"
fi
openssl pkey -in "$key" -pubout -outform DER -out dist/release.der
if [ -f "build/libs/$jar" ]; then cp "build/libs/$jar" dist/; else cp "$jar" dist/; fi
cd dist
printf 'crphone 1.21.11 %s %s\n' "$v" "$(sha256sum "$jar"|cut -d' ' -f1)" >update.txt
openssl pkeyutl -sign -rawin -inkey "$key" -in update.txt -out update.sig
openssl pkeyutl -verify -rawin -pubin -inkey release.der -keyform DER -sigfile update.sig -in update.txt
sha256sum "$jar" >SHA256SUMS
if [[ "${1:-}" == --publish ]]; then
  opts=()
  [[ "$v" != *-* ]] || opts+=(--prerelease)
  gh release create "v$v" --repo "$repo" --target "$(git rev-parse HEAD)" --title "CrPhone $v" --notes-file ../CHANGELOG.md "${opts[@]}" "$jar" update.txt update.sig release.der SHA256SUMS
fi
