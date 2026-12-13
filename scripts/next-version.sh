#!/usr/bin/env bash
set -euo pipefail

message="${1:-$(git log -1 --pretty=%B)}"
base="${2:-$(git describe --tags --abbrev=0 2>/dev/null || printf 'v0.0.4')}"
base="${base#v}"
if [[ ! "$base" =~ ^([0-9]+)\.([0-9]+)\.([0-9]+)$ ]]; then
  echo "Invalid base SemVer: $base" >&2
  exit 2
fi
major="${BASH_REMATCH[1]}"
minor="${BASH_REMATCH[2]}"
patch="${BASH_REMATCH[3]}"
if grep -qiE 'BREAKING CHANGE|BREAKING-CHANGE|^[[:space:]]*[^[:space:]]+!:' <<< "$message"; then
  major=$((major + 1)); minor=0; patch=0; change_type="MAJOR"
elif grep -qiE '^[[:space:]]*feat(\([^)]*\))?:' <<< "$message"; then
  minor=$((minor + 1)); patch=0; change_type="MINOR"
else
  patch=$((patch + 1)); change_type="PATCH"
fi
next="v${major}.${minor}.${patch}"
if [[ -n "${GITHUB_OUTPUT:-}" ]]; then
  printf 'next_version=%s\nchange_type=%s\n' "$next" "$change_type" >> "$GITHUB_OUTPUT"
fi
printf '%s %s\n' "$change_type" "$next"
