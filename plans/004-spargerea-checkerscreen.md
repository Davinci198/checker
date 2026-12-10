# Plan 004: Spargerea ui/CheckerScreen.kt în fișiere pe responsabilități

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving to the
> next step. If anything in the "STOP conditions" section occurs, stop and
> report — do not improvise. When done, update the status row for this plan
> in `plans/README.md` — unless a reviewer dispatched you and told you they
> maintain the index.
>
> **Drift check (run first)**: `git diff --stat 2b09858..HEAD -- app/src/main/java/ro/davinci/checker/ui/CheckerScreen.kt`
> If any in-scope file changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

## Status

- **Priority**: P2
- **Effort**: M
- **Risk**: LOW (mutări mecanice; risc real = importuri/vizibilitate)
- **Depends on**: plans/001
- **Category**: tech-debt
- **Planned at**: commit `2b09858`, 2026-12-09
- **Status**: TODO

## Why this matters

`ui/CheckerScreen.kt` are 1.719 linii și 19 composable-uri + ajutoare într-un
singur fișier. Orice modificare UI (inclusiv planul 005 i18n și planul 006
redesign) devine navigare oarbă. Composable-urile primesc deja parametri
curați (`UiState` + callback-uri, fără ViewModel — excepție `CheckerApp`
însuși), deci spargerea e mecanică: aceeași semnătură, alt fișier.

## Current state

- `CheckerScreen.kt` — hartă (la `2b09858`; liniile se pot fi deplasat după planul 002, o linie):
  - `CheckerApp` 121–531 (Scaffold, topbar, căutare, listă, dialoguri inline)
  - `CategoryBar` 539–605, `SortRow` 1215–1252, `SortChip` 1253–1265, `SelectionBar` 1155–1214
  - `OverviewBar` 606–668, `CompactMetric` 669–696, `StatsCard` 697–900, `BatteryCard` 901–1022
  - ajutoare: `lastChargeLine` 991, `needsNotificationPermission` 1008, `socLabel` 1014, `SparkBlock` 1023–1066, `connectionLine` 1059
  - `ConnectionCard` 1067–1103, `ConnectionDialog` 1104–1154
  - `safetyColor` 1266–1272, `bloatColor` 1273–1281
  - `AppRow` 1283–1393
  - `AppDetailSheet` 1394–1597, `BloatCard` 1598–1646, `SafetyCard` 1647–1683, `ListToggle` 1684–1693, `ActionButton` 1695–1715, `copyToClipboard` 1716–1719
  - dialogul de dezinstalare e inline în `CheckerApp` la 453–515 (nu e funcție separată)
- Exemplare de fișiere UI separate, deja în repo și de imitat ca stil
  (pachet, importuri, `private` intern fișierului): `ui/BackupsScreen.kt`
  (176 linii), `ui/Components.kt` (AppIcon/Badge/MonoText/KeyValueRow),
  `ui/Graph.kt`, `ui/PremiumUI.kt`, `ui/Theme.kt`.
- Capcană Kotlin: funcțiile `private` top-level au vizibilitate **per
  fișier**. După mutare, cele folosite între fișiere trebuie fără modificator
  sau `internal` — în același pachet `ro.davinci.checker.ui`.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Build debug (CI) | `./gradlew :app:assembleDebug --no-daemon --console=plain` | exit 0 după **fiecare** pas |
| Tests | `./gradlew :app:testDebugUnitTest --no-daemon --console=plain` | exit 0 |

## Scope

**In scope** (create în `app/src/main/java/ro/davinci/checker/ui/`):
- `MonitorCards.kt` — OverviewBar, CompactMetric, StatsCard, BatteryCard, SparkBlock + lastChargeLine/needsNotificationPermission/socLabel
- `ConnectionUi.kt` — ConnectionCard, ConnectionDialog, connectionLine
- `CategoryBar.kt` — CategoryBar, SortRow, SortChip, SelectionBar
- `AppRow.kt` — AppRow (+ safetyColor/bloatColor aici sau în Components.kt)
- `AppDetailSheet.kt` — AppDetailSheet, BloatCard, SafetyCard, ListToggle, ActionButton, copyToClipboard
- `UninstallDialog.kt` — dialogul inline extras
- `CheckerScreen.kt` — rămâne doar `CheckerApp` (wiring)

**Out of scope**:
- Orice schimbare de semnătură, comportament, text sau ordine vizuală.
- Planul 005 (i18n) și 006 (redesign) — vin după, pe fișierele mici.
- `CheckerViewModel.kt` (839 linii) — spargerea lui e un plan separat, nu acum.

## Git workflow

- Branch: `refactor/split-checker-screen` (din `main` actualizat, după fuzionarea planurilor 001–003)
- Un commit per fișier extras: `refactor(ui): muta AppRow in fisierul propriu`
- Nu push/PR decât la instrucțiunea operatorului.

## Steps

Faceți pașii în ordine; după fiecare pas, build-ul CI trebuie să fie verde pe commitul acela (deci commit după fiecare pas, nu la final).

### Step 1: Extrage `UninstallDialog`

Din `CheckerApp`, extrage blocul 453–515 într-o funcție nouă:

```kotlin
@Composable
fun UninstallDialog(
    app: AppEntry,
    bloat: BloatInfo?,
    backupBeforeUninstall: Boolean,
    onBackupChange: (Boolean) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
)
```

`CheckerApp` păstrează starea `backupBeforeUninstall`. Textul și verdictul de
debloat (`bloatColor`) rămân identice.

**Verify**: build exit 0; manual pe dispozitiv: dialogul arată la fel și checkboxul comută.

### Step 2: Extrage `MonitorCards.kt`, `ConnectionUi.kt`, `CategoryBar.kt`

Mutări verbatim (semnături neschimbate); renunță la `private` pentru funcțiile
folosite din `CheckerScreen`. Importurile rămân doar cele folosite în fiecare
fișier nou; importurile nefolosite din `CheckerScreen.kt` se șterg (warnings,
nu erori — curăță-le oricum).

**Verify**: build exit 0 după fiecare fișier.

### Step 3: Extrage `AppRow.kt` și `AppDetailSheet.kt`

Idem. `safetyColor`/`bloatColor` merg în `AppRow.kt` dacă sunt folosite doar
acolo și în dialog — verifică cu grep înainte să decizi; dacă `Components.kt`
e locul natural (lângă `Badge`), pune-le acolo.

**Verify**: build exit 0; check pe dispozitiv: ecusoane de siguranță identice, fișa se deschide, acțiunile din fișă funcționează.

### Step 4: Curățenie finală

`wc -l app/src/main/java/ro/davinci/checker/ui/*.kt` — niciun fișier UI peste
~450 de linii. `grep -rn "private fun" ui/CheckerScreen.kt` → doar `CheckerApp` (public) și eventual ajutoare rămase intenționat.

**Verify**: build + teste verzi; captură vizuală identică cu înainte (același telefon, același ecran).

## Test plan

- Fără teste noi (mutare mecanică); suita existentă din planurile 001–003 trebuie să rămână verde — ea acoperă logica, nu UI-ul.
- Probă manuală: listă, selecție multiplă, fișă, uninstall dialog, dialog conexiune, paznic CPU.

## Done criteria

- [ ] `./gradlew :app:assembleDebug` exits 0 pe fiecare commit intermediar
- [ ] `./gradlew :app:testDebugUnitTest` exits 0
- [ ] `wc -l ui/CheckerScreen.kt` < 600
- [ ] Zero schimbări de comportament (PR-ul nu conține diffs funcționale, doar mutări — verificabil cu `git diff -w` aproximativ)
- [ ] `plans/README.md` status row actualizat

## STOP conditions

Stop and report back (do not improvise) if:

- O mutare cere schimbarea unei semnături (înseamnă că ai găsit cuplare ascunsă — raportează perechea exactă în loc să improvizezi un nou API).
- Build-ul pică de două ori pe același pas fără cauză evidentă de import/vizibilitate.
- Observi în treacăt un bug UI — notează-l în raport, nu-l repara în acest branch (amesteci PR-urile).

## Maintenance notes

- După acest plan, planul 005 (i18n) se execută fișier cu fișier, câte un commit per fișier.
- `CheckerViewModel.kt` rămâne următorul candidate de spargere (plan separat, cu teste întâi).
