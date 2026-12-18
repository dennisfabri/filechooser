# FileChooserUtils is a static service locator

## Finding

`FileChooserUtils.instance` (`filechooser-core`) is `null` until `initialize` is called, so any earlier call fails
with a `NullPointerException`. Its methods are `static synchronized` and hold the class monitor while a modal dialog
is open. Library classes call the global directly (jutils-legacy `JImagePanel`, `JPrintPreview`), and AlphaServer
installs `FileChooserJFX` on every OS, bypassing the per-OS chain of `PlatformFileChooser`.

Found by the architecture review of 2026-12-18.

## Suggested approach

Default the instance lazily to the Swing chooser; AlphaServer is covered by its chore
`docs/chores/decide-future-of-alphaserver.md`.

## Done when

`FileChooserUtils` works without `initialize` and does not hold its monitor while a dialog is open.
