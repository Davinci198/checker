# Plan 001: Teste de bază pe JVM + ceas injectabil în LiveProbe

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving to the
> next step. If anything in the "STOP conditions" section occurs, stop and
> report — do not improvise. When done, update the status row for this plan
> in `plans/README.md` — unless a reviewer dispatched you and told you they
> maintain the index.
>
> **Drift check (run first)**: `git diff --stat 2b09858..HEAD -- app/build.gradle.kts app/src/main/java/ro/davinci/checker/data/LiveProbe.kt app/src/test`
> If any in-scope file changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

## Status

- **Priority**: P1
- **Effort**: S
- **Risk**: LOW
- **Depends on**: none
- **Category**: tests
- **Planned at**: commit `2b09858`, 2026-12-09
- **Status**: DONE pe branch `fix/safety-liveprobe-tests` (pending rulare CI)

## Why this matters

Repo-ul nu are niciun test (niciun director `test/`/`androidTest/`). Orice
refactorizare ulterioară (planurile 002–006) ar fi oarbă. Acest plan creează
plasa minimă: dependență JUnit, ceas injectabil în `LiveProbe` (azi
`SystemClock.elapsedRealtime()` e lipit de Android și netestabil pe JVM) și
un shell fals care întoarce output înregistrat în formatul real al comenzii.

## Current state

- `app/build.gradle.kts` — secțiunea `dependencies` nu are niciun
  `testImplementation`; AGP generează task-ul `testDebugUnitTest` automat.
- `app/src/main/java/ro/davinci/checker/data/LiveProbe.kt:44-53` —
  `class LiveProbe` fără parametri; `sample()` citește `SystemClock` direct
  la linii 51 și 110.
- Formatul ieșirii de testat e definit de `LiveProbe.COMMAND` (linii 414–453):
  blocuri delimitate de markeri `@@CHECKER_*`, câte o linie `pid uid rss` în
  blocul PROC, `pid jiffies fire starttime` în JIFF.
- Exemplar de stil: comentariile din `LiveProbe` explică *de ce*; testele
  urmează același stil (nume de test care spun scenariul, ex.
  `pidReused_nuAtribuieConsumulProcesuluiVechi`).

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Tests | `./gradlew :app:testDebugUnitTest --no-daemon --console=plain` | exit 0, toate testele trec |
| Build debug (CI) | `./gradlew :app:assembleDebug --no-daemon --console=plain` | exit 0, APK în `app/build/outputs/apk/debug/` |

Notă: comenzile se rulează în GitHub Actions, nu pe telefon (Termux aarch64).

## Scope

**In scope**:
- `app/build.gradle.kts` (doar linia `testImplementation("junit:junit:4.13.2")`)
- `app/src/main/java/ro/davinci/checker/data/LiveProbe.kt` (constructor + 2 apeluri de ceas)
- `app/src/test/java/ro/davinci/checker/data/LiveProbeTest.kt` (create)

**Out of scope**:
- `.github/workflows/build.yml` — jobul de test în CI cere aprobare separată (vezi `plans/README.md`).
- Orice schimbare de comportament a `sample()` — planul 003 o face, cu testele astea ca plasă.

## Git workflow

- Branch: `fix/safety-liveprobe-tests`
- Commit: `test: baza de teste JVM si ceas injectabil in LiveProbe`
- Nu push/PR decât la instrucțiunea operatorului.

## Steps

### Step 1: Adaugă dependența de test și ceasul injectabil

În `app/build.gradle.kts`, în `dependencies`, după dependențele Shizuku:
`testImplementation("junit:junit:4.13.2")`.

În `LiveProbe.kt` schimbă semnătura clasei în:

```kotlin
class LiveProbe(
    private val nowMs: () -> Long = { SystemClock.elapsedRealtime() },
)
```

și înlocuiește ambele citiri `SystemClock.elapsedRealtime()` din `sample()`
(timestamp de început și `now`) cu `nowMs()`. Comportamentul implicit rămâne
identic pentru apelanții existenți (`AppScanner`, `CpuWatchService`).

**Verify**: `grep -n "nowMs" app/src/main/java/ro/davinci/checker/data/LiveProbe.kt` → 3 apariții (parametru + 2 apeluri); `SystemClock` rămâne doar în lambda implicită.

### Step 2: Scrie `LiveProbeTest` cu shell fals

`FakeShell : ShellBackend` întoarce `ShellResult(out, "", 0)` cu un `out`
variabil per eșantion. Helper-ul `output(...)` construiește un răspuns
complet valid (blocurile STAT/MEM/LOAD/PROC/JIFF/THERM/FREQ/GPU/BATT).
Ceasul fals: `var now = 100_000L`, avansat manual cu `now += 2_000` între
eșantioane.

**Verify**: `./gradlew :app:testDebugUnitTest --no-daemon --console=plain` → exit 0.

## Test plan

- `pidReused_...` — scenariul e acoperit de planul 003 (aici testul documentează interfața).
- `baterie_curentMicInMicroAmperiEImpartitCorect`, `baterie_curentMare...` — planul 003.
- `clustere_sortateNumericNuLexicografic` — planul 003.
- Structura (FakeShell + output canned) e ea însăși pattern-ul pentru teste viitoare pe `AppScanner`/`BatteryHistory`.

## Done criteria

- [ ] `./gradlew :app:testDebugUnitTest` exits 0 (în CI)
- [ ] `./gradlew :app:assembleDebug` exits 0 (în CI)
- [ ] Niciun fișier în afara scope-ului modificat (`git status`)
- [ ] `plans/README.md` status row actualizat

## STOP conditions

Stop and report back (do not improvise) if:

- Testele JVM nu compilează din cauza claselor Android atinse la încărcarea clasei `LiveProbe` (înseamnă că ceasul injectat nu e suficient — raportează, nu adăuga Robolectric fără aprobare).
- Outputul canned nu e acceptat de `split()`/parsere — compară octet cu octet cu `COMMAND` înainte să presupui altceva.
- Fixul pare să ceară modificarea workflow-ului CI — cere aprobarere separată.

## Maintenance notes

- Orice parser nou în `LiveProbe` primește întâi un caz în `LiveProbeTest`.
- Dacă workflow-ul CI primește job de teste (aprobat separat), acest plan nu mai are nevoie de rulare manuală.
