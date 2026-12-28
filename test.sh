#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d "$tmp" app/src/main/java/app/sonu/orbit/Site.java tests/SiteTest.java
java -cp "$tmp" app.sonu.orbit.SiteTest
