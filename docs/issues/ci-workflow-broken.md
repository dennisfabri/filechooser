# The CI workflow cannot build the project

## Problem

`.github/workflows/maven.yml` sets up JDK 21 (line 23) while the POMs need Java 25, and sets `USENAME` instead of
`USERNAME` (line 26) for the package registry. The workflow cannot build or deploy. Part of the cross-project chore
`JAuswertung-Project/docs/chores/reproducible-release-build.md`.

Found by the architecture review of 2026-12-18.

## Acceptance criteria

- The workflow builds with JDK 25 and passes the registry credentials under the right name.
