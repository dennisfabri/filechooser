# The coordinates do not say whose library this is

## Finding

The library lives in the `dennisfabri` GitHub account but is published as `org.lisasp` with the package root
`org.lisasp.swing.filechooser`; it has no tags (`JAuswertung-Project/docs/chores/reproducible-release-build.md`).
Coordinates carry history, not ownership, which costs reading time whenever the workspace's dependencies are sorted out.

Found by the overall architecture review of 2026-12-19 (S9); see `JAuswertung-Project/docs/architecture/README.md`.

## Decide

Keep the coordinates (four consumers would change their POMs and imports) or align them with the owner on the next
release that touches the consumers anyway; record the decision in the README.
