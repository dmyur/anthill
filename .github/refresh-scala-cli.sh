#!/usr/bin/env bash
set -euo pipefail

# Renovate has already updated both occurrences of the Maven version.
version=$(sed -nE 's|^ +https://repo\.maven\.apache\.org/maven2/org/virtuslab/scala-cli/cliBootstrapped/([0-9]+\.[0-9]+\.[0-9]+)/cliBootstrapped-\1\.jar .*|\1|p' Dockerfile)
[[ $version =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]]
url="https://repo.maven.apache.org/maven2/org/virtuslab/scala-cli/cliBootstrapped/$version/cliBootstrapped-$version.jar"
jar=$(mktemp)
trap 'rm -f "$jar"' EXIT
curl --fail --silent --show-error --retry 2 --max-time 180 --output "$jar" "$url"
digest=$(sha256sum "$jar" | cut -d' ' -f1)
sed -i -E "/^ADD --checksum=sha256:[0-9a-f]{64} /{N; /cliBootstrapped-/s/sha256:[0-9a-f]{64}/sha256:$digest/;}" Dockerfile
