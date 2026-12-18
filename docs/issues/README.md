# Issues

Open findings from code work: defects and risks in the current code. Each issue is a self-contained file listed in the
table below; once it is fixed and verified, delete its file and its row here — the commit that fixes it is the record.
Keep this README with its table even when no issues are open.

Every row has a severity and a size; keep the table ordered by severity (High, Medium, Low), then by size (S, M, L).

- **Severity:** High = data or settings are lost, or a function cannot be used; Medium = wrong behaviour that users notice
  or that has a workaround; Low = cosmetic or only a risk for future changes.
- **Size:** S = a local change of a few lines with a test; M = several classes or a migration; L = spread over many
  modules or needs a design decision.

| Issue | Severity | Size | Summary |
| --- | --- | --- | --- |
| [The CI workflow cannot build the project](ci-workflow-broken.md) | Low | S | JDK 21 against Java 25 POMs, and `USENAME` instead of `USERNAME` |
