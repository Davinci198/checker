# Plan 003: Fixuri LiveProbe — PID reutilizat, curent baterie, sortare, sincronizare

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving to the
> next step. If anything in the "STOP conditions" section occurs, stop and
> report — do not improvise. When done, update the status row for this plan
> in `plans/README.md` — unless a reviewer dispatched you and told you they
> maintain the index.
>
> **Drift check (run first)**: `git diff --stat 2b09858..HEAD -- app/src/main/java/ro/davinci/checker/data/LiveProbe.kt app/src/test/java/ro/davinci/checker/data/LiveProbeTest.kt`
> If any in-scope file changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

## Status

- **Priority**: P1
- **Effort**: M
- **Risk**: MED (schimbă comanda shell și doi algoritmi de parsare)
- **Depends on**: plans/001
- **Category**: bug
- **Planned at**: commit `2b09858`, 2026-12-09
- **Status**: DONE pe branch `fix/safety-liveprobe-tests` (pending rulare CI + probă pe dispozitiv)

## Why this matters

Patru defecte în bucla de măsurare, toate tăcute: (1) după reutilizarea unui
PID, consumul procesului vechi e atribuit noului — la fereastra de 45 s a
paznicului CPU devine plauzibil și trimite notificări pe aplicații greșite;
(2) conversia curentului bateriei folosește un prag unic, așa că un consum
de standby de −30 mA (−30.000 µA) se afișează ca −30.000 mA; (3) sortarea
clusterelor e lexicografică; (4) starea din `sample()` nu e protejată la
apeluri concurente (scanare + tick live pe același IO).

## Current state

- `LiveProbe.kt:46-48` — `previousAt`, `previousJiffies`, `previousCpu` mutabile, fără gardă. Două instanțe există (`AppScanner.kt:28`, `CpuWatchService.kt:48`) — separarea e corectă; problema e intra-instanta: `CheckerViewModel` lansează `scan()` și tick-ul live, ambele ajungând la același `probe` prin `AppScanner.sample()`.
- `LiveProbe.kt:120-127` — diferența de jiffies indexată doar după PID.
- `LiveProbe.kt:423-424` — awk emite `pid, b[12]+b[13], b[18]` (utime+stime, fire). Câmpul 22 din `/proc/<pid>/stat` (`starttime`) devine `b[20]` după tăierea `(comm)`.
- `LiveProbe.kt:313-316` — `milli()` unic: `abs > 100_000` → `/1000`, folosit pentru capacități (µAh) și curent (µA) deopotrivă.
- `LiveProbe.kt:250` — `current.keys.sorted()` pe nume de policy (`policy0`, `policy10`, `policy2`...).
- Teste: `LiveProbeTest` din planul 001 (FakeShell + ceas fals) — plasa există înaintea fixurilor.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Tests | `./gradlew :app:testDebugUnitTest --no-daemon --console=plain` | exit 0 |
| Build debug (CI) | `./gradlew :app:assembleDebug --no-daemon --console=plain` | exit 0 |
| Probă dispozitiv | `python3 tools/checker_probe.py packages --running` | lista rulează fără eroare (comanda shell schimbată nu rupe formatul) |

## Scope

**In scope**:
- `app/src/main/java/ro/davinci/checker/data/LiveProbe.kt`
- `app/src/test/java/ro/davinci/checker/data/LiveProbeTest.kt` (cazuri noi)

**Out of scope**:
- Euristica termică, `HZ = 100`, unitățile RSS din `ps` toybox — fără probă pe dispozitiv nu se schimbă (vezi rejected în `plans/README.md`).
- `COMMAND` în restul blocurilor (STAT/MEM/LOAD/PROC/THE​RM/FREQ/GPU/BATT) — doar linia awk JIFF.
- Orice schimbare în `AppScanner`/`CpuWatchService` (instanțele separate rămân).

## Git workflow

- Branch: `fix/safety-liveprobe-tests`
- Commit: `fix(liveprobe): PID reutilizat, curent baterie si gard concurent`
- Nu push/PR decât la instrucțiunea operatorului.

## Steps

### Step 1: Identifică procesul după (PID, starttime)

- Awk (linia ~424): `print a[3], b[12]+b[13], b[18], b[20]`.
- `JIFFIES_REGEX` primește al patrulea grup `(\d+)`; `ProcStat` primește
  `startTime: Long`.
- În bucla de diferențe: `if (before.startTime != stat.startTime) return@forEach`
  înainte de calculul lui `used`. Firele se numără în continuare din
  eșantionul curent (bucla separată nu se schimbă).

**Verify**: testul `pidReused_nuAtribuieConsumulProcesuluiVechi` — eșantionul
cu PID reutilizat are `cpuPercent == 0`, eșantionul următor cu același
starttime calculează corect (200 jiffies / 100 Hz / 2 s = 100%).

### Step 2: Conversie baterie per câmp

Înlocuiește `milli()` cu două funcții locale în `parseBattery`:

- `milliCapacity`: pragul vechi `> 100_000` (capacitate µAh de ordinul
  milioanelor vs. mAh de ordinul miilor).
- `milliCurrent`: prag `> 10_000` — un curent direct în mA peste 10.000 ar
  însemna 10 A, imposibil la telefon; valorile µA obișnuite (−30.000 µA)
  trec acum corect.

Aplică: `charge_full_design`/`charge_full` → `milliCapacity`,
`current_now` → `milliCurrent`.

**Verify**: `baterie_curentMicInMicroAmperiEImpartitCorect` (−30000 → −30,
design 5000000 → 5000) și `baterie_curentMareInMicroAmperiEImpartitCorect`
(−1500000 → −1500).

### Step 3: Sortare numerică a clusterelor + gardă concurentă

- `parseClusters`: `sortedBy { it.removePrefix("policy").toIntOrNull() ?: Int.MAX_VALUE }`.
- `sample()`: adaugă `@Synchronized`. (Mutex de corutine ar fi mai idiomatic,
  dar apelurile sunt scurte, rare, și interfața `ShellBackend.exec` e blocantă
  oricum — sincronizarea simplă e alegerea deliberată, nu lene.)

**Verify**: `clustere_sortateNumericNuLexicografic` — `policy2` înaintea lui `policy10`, ambele `currentMhz > 0`.

### Step 4: Probă pe dispozitiv

Pe telefonul cu adb/Shizuku funcțional: pornește aplicația, verifică lista și
cardul de consum (aceeași probă ca `tools/checker_probe.py`). Noua linie awk
trebuie să producă 4 coloane pe toate procesele vizibile.

**Verify**: aplicația funcționează normal; niciun proces cu CPU absurd (> 100% × nuclee) în prima secundă după pornire.

## Test plan

- Cele 4 cazuri din `LiveProbeTest` (toate atașate fixurilor de mai sus).
- Cazurile pentru Step 2 pică pe codul de la `2b09858` (curent −30000 și sortarea) — verifică asta mental înainte de fix; dacă un caz trece și înainte de fix, e scris greșit.

## Done criteria

- [ ] `./gradlew :app:testDebugUnitTest` exits 0 (în CI)
- [ ] `./gradlew :app:assembleDebug` exits 0 (în CI)
- [ ] Probă pe dispozitiv fără regresie (Step 4) notată în PR
- [ ] Niciun fișier în afara scope-ului modificat (`git status`)
- [ ] `plans/README.md` status row actualizat

## STOP conditions

Stop and report back (do not improvise) if:

- Pe dispozitiv, awk-ul nu emite starttime (toybox awk diferit) — outputul canned din test trebuie adaptat la realitate, nu invers.
- Indexul `b[20]` nu corespunde pe un kernel concret (verifică cu `cat /proc/self/stat` pe dispozitiv).
- Sincronizarea blochează UI-ul (nu ar trebui — `sample()` rulează deja pe IO).

## Maintenance notes

- Orice câmp nou din `/proc/<pid>/stat` se adaugă în awk, regex și `ProcStat` împreună, cu caz de test.
- Pragurile `milliCapacity`/`milliCurrent` sunt decizii de plajă fizică (10 A / 100 Ah) — nu le „rotește" fără motive noi.
