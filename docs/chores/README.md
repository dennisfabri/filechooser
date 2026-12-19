# Chores

Planned clean-ups of the code that are not bugs. Each chore is a self-contained file listed in the table below; once it
is done, delete its file and its row here (same rule as `docs/issues/`).

Every row has a severity and a size; keep the table ordered by severity (High, Medium, Low), then by size (S, M, L).

- **Severity:** High = the current state loses data or user settings; Medium = it invites bugs (duplicated or
  inconsistent data); Low = only redundancy or inconsistency.
- **Size:** S = a local change of a few lines with a test; M = several classes or a migration; L = spread over many
  modules or needs a design decision.

| Chore | Severity | Size | Summary |
| --- | --- | --- | --- |
| [FileChooserUtils is a static service locator](file-chooser-utils-static.md) | Low | S | Null until initialized; holds its class monitor while a modal dialog is open |
| [The coordinates do not say whose library this is](coordinates.md) | Low | S | `org.lisasp` coordinates in a dennisfabri repository, no tags; decide whether to align |
