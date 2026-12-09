# Plan 002: AppSafety fail-safe + logică pură testabilă

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving to the
> next step. If anything in the "STOP conditions" section occurs, stop and
> report — do not improvise. When done, update the status row for this plan
> in `plans/README.md` — unless a reviewer dispatched you and told you they
> maintain the index.
>
> **Drift check (run first)**: `git diff --stat 2b09858..HEAD -- app/src/main/java/ro/davinci/checker/data/AppSafety.kt app/src/main/java/ro/davinci/checker/data/AppScanner.kt app/src/main/java/ro/davinci/checker/data/AppEntry.kt app/src/main/java/ro/davinci/checker/ui/CheckerScreen.kt`
> If any in-scope file changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

## Status

- **Priority**: P1
- **Effort**: S
- **Risk**: LOW
- **Depends on**: plans/001
- **Category**: security (siguranța verdictului de oprire e produsul)
- **Planned at**: commit `2b09858`, 2026-12-09
- **Status**: DONE pe branch `fix/safety-liveprobe-tests` (pending rulare CI)

## Why this matters

Promisiunea centrală a aplicației (README, „Siguranța la oprire") e că
verdictul nu ghicește. Dar dacă citirea rolurilor eșuează la o scanare,
codul cădea pe roluri goale și putea declara „siguranță" chiar tastatura
implicită — fail-open pe funcția cea mai sensibilă. În plus, `evaluate()` e
lipit de `Context`, deci netestabil fără emulator.

## Current state

- `AppScanner.kt:71` (la 2b09858) —
  `runCatching { safetyAdvisor.roles() }.getOrDefault(SafetyAdvisor.Roles())`:
  fallback-ul e „niciun rol", adică optimist.
- `AppSafety.kt:58-138` — `evaluate(app, roles)` folosește `context` doar la
  linia 64 (`context.packageName`); restul e logică pură pe `AppEntry`+`Roles`.
- `AppSafety.kt:73-78` — ramura `android`/`com.android.systemui` e după
  regula `uid < 10_000`; ambele pachete au UID de sistem, deci ramura nu e
  atinsă niciodată cu motivul ei specific.
- `AppEntry.kt:62-63` — `val safeToStop` raportează `safety == SAFE` fără să
  țină cont de lista albă. Zero apelanți (verificat cu grep pe tot repo-ul).
- `CheckerScreen.kt:1357` — eticheta ecusonului vine din `app.safety.short`,
  culoarea din `safety` (parametrul, deja ajustat cu lista albă în
  `UiState.safetyOf`, `CheckerViewModel.kt:95-96`). Masca accidentală:
  garda `!inWhiteList` de la linia 1356 ascunde ecusonul pentru protejate.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Tests | `./gradlew :app:testDebugUnitTest --no-daemon --console=plain` | exit 0 |
| Build debug (CI) | `./gradlew :app:assembleDebug --no-daemon --console=plain` | exit 0 |

## Scope

**In scope**:
- `app/src/main/java/ro/davinci/checker/data/AppSafety.kt`
- `app/src/main/java/ro/davinci/checker/data/AppScanner.kt` (doar linia cu fallback-ul de roluri)
- `app/src/main/java/ro/davinci/checker/data/AppEntry.kt` (ștergerea `safeToStop`)
- `app/src/main/java/ro/davinci/checker/ui/CheckerScreen.kt` (o linie: eticheta ecusonului)
- `app/src/test/java/ro/davinci/checker/data/AppSafetyTest.kt` (create)

**Out of scope**:
- Semnificația verdictelor `SAFE/CAUTION/NEVER` și textele lor (cu excepția motivului nou pentru roluri indisponibile).
- `UiState.safetyOf` — comportamentul e corect, se testează doar.
- Roluri noi (VPN always-on, asistent implicit) — fără probă pe dispozitiv, nu se adaugă.

## Git workflow

- Branch: `fix/safety-liveprobe-tests`
- Commit: `fix(safety): verdictul nu mai e SAFE cand rolurile nu se pot citi`
- Nu push/PR decât la instrucțiunea operatorului.

## Steps

### Step 1: Adaugă `available` pe `Roles` și fail-safe în evaluare

`Roles` primește `val available: Boolean = true`. În `evaluateSafety`,
după verificările care nu depind de roluri (propriul pachet, `android`/
SystemUI, UID de sistem, persistent), înaintea blocului `when (packageName)`:

```kotlin
if (!roles.available) {
    return SafetyVerdict(
        StopSafety.CAUTION,
        "Nu am putut identifica rolurile sistemului la această scanare " +
            "(lansator, tastatură, apeluri, SMS). Oprește doar dacă știi ce este aplicația.",
    )
}
```

În `AppScanner.scan()`, fallback-ul devine
`SafetyAdvisor.Roles(available = false)`.

**Verify**: testele din Step 3, cazul `roluriIndisponibile_nuDaSafe`.

### Step 2: Extrage logica pură + repară ramura moartă și sursa dublă

- Mută corpul lui `evaluate` într-o funcție pură în companion object:
  `fun evaluateSafety(app: AppEntry, roles: Roles, selfPackage: String): SafetyVerdict`.
  `SafetyAdvisor.evaluate(app, roles)` devine delegare de o linie cu
  `context.packageName`.
- Mută verificarea `android`/`com.android.systemui` **înaintea** regulii de UID
  (același verdict NEVER, motiv specific atins efectiv).
- Șterge `AppEntry.safeToStop` (zero apelanți).
- `CheckerScreen.kt:1357`: `Badge(safety.short, safetyColor(safety))` —
  eticheta și culoarea vin din același parametru deja ajustat cu lista albă.

**Verify**: `grep -rn "app.safety" app/src` → fără rezultate în UI; `grep -rn "val safeToStop" app/src/main/java/ro/davinci/checker/data/AppEntry.kt` → niciun rezultat.

### Step 3: Scrie `AppSafetyTest`

Helper `app(pkg, uid, isSystem, isPersistent, foreground)` construiește un
`AppEntry` minimal; `roles` de test cu toate rolurile ocupate. Cazuri:
propriul pachet, UID de sistem, `android` (motiv specific), persistent,
fiecare rol critic, roluri indisponibile → `CAUTION`, serviciu foreground →
`CAUTION`, aplicație de sistem → `CAUTION`, aplicație obișnuită → `SAFE`,
și întâietatea listei albe prin `UiState` (`whiteList` → `NEVER` + motiv).

**Verify**: `./gradlew :app:testDebugUnitTest` exit 0.

## Test plan

- Toate cazurile de mai sus, în `AppSafetyTest.kt` (create nou — nu exista pattern de test în repo înainte de planul 001).
- Regresie-cheie: `roluriIndisponibile_nuDaSafe` pică pe codul de la `2b09858` și trece după Step 1.

## Done criteria

- [ ] `./gradlew :app:testDebugUnitTest` exits 0 (în CI)
- [ ] `./gradlew :app:assembleDebug` exits 0 (în CI)
- [ ] `grep -rn "app.safety" app/src/main` → niciun rezultat
- [ ] Niciun fișier în afara scope-ului modificat (`git status`)
- [ ] `plans/README.md` status row actualizat

## STOP conditions

Stop and report back (do not improvise) if:

- `UiState` nu poate fi instanțiat în testul JVM din cauza dependențelor Android la încărcarea clasei — raportează părintele exact; nu adăuga Robolectric fără aprobare.
- Un apelant ascuns al lui `AppEntry.safeToStop` apare la grep (atunci păstrează-l, dar fă-l conștient de lista albă prin parametru, și raportează).
- Texte de verdict trebuie schimbate dincolo de motivul nou — oprește-te și întreabă.

## Maintenance notes

- Verdict nou = caz nou în `AppSafetyTest` **în același commit**.
- `Roles.available=false` e singurul mod permis de a degrada; nu adăuga alte căi de „roluri goale = SAFE".
