# Implementation Plans — Checker

Generate la 2026-12-09 pe SHA `2b09858` (branch de bază `feat/clean-adb-shizuku`).
Execută în ordinea de mai jos, respectând dependențele. Fiecare executor
citește planul ales integral înainte să înceapă și actualizează rândul lui
de status la final.

## Execution order & status

| Plan | Titlu | Prioritate | Efort | Depinde de | Status |
|------|-------|-----------|-------|------------|--------|
| 001 | Teste de bază + injecție de ceas în LiveProbe | P1 | S | — | DONE (branch `fix/safety-liveprobe-tests`, pending rulare CI) |
| 002 | AppSafety fail-safe + logică pură testabilă | P1 | S | 001 | DONE (idem) |
| 003 | Fixuri LiveProbe: PID reutilizat, curent baterie, sortare clustere, sincronizare | P1 | M | 001 | DONE (idem) |
| 004 | Spargerea `ui/CheckerScreen.kt` în fișiere pe responsabilități | P2 | M | 001 | TODO |
| 005 | i18n completă RO + EN (`strings.xml`, `values-en`) | P2 | L | 004 | TODO |
| 006 | UI mai ușor de folosit, după preview-ul HTML aprobat | P2 | M | 004, 005, aprobare preview | TODO — BLOCAT pe aprobarea utilizatorului pe `plans/preview-ui.html` |

Status values: TODO | IN PROGRESS | DONE | BLOCKED (motiv pe o linie) | REJECTED (motiv pe o linie)

## Dependency notes

- 002 și 003 au nevoie de 001 pentru că testele de regresie trebuie să existe
  înaintea modificării; altfel „fix" înseamnă doar speranță.
- 005 (i18n) vine după 004 (spargerea UI): extragerea șirurilor în fișiere de
  ~300 de linii e verificabilă; în fișierul de 1.719 linii e loterie.
- 006 nu se execută înainte ca utilizatorul să aprobe `plans/preview-ui.html`
  (decizia explicită din sesiunea 2026-12-09). Mockupul e spike-ul de aprobare.

## Convenții ale repo-ului (valabile pentru toate planurile)

- Limbaj: Kotlin + Jetpack Compose. UI integral în română **până la planul 005**;
  după 005, niciun șir hardcodat în Compose/ViewModel — totul în resurse.
- Branch-uri: prefix obligatoriu `fix/` `feat/` `refactor/` + PR spre `main`.
  **Niciodată push direct pe `main`.**
- Build-ul de verificare e pe GitHub Actions (workflow-ul `build.yml` compilează
  debug la push pe `feat/**`/`fix/**`). **Nu** se rulează Gradle pe telefon
  (Termux aarch64) decât la cerere explicită.
- Semnarea release: doar prin `workflow_dispatch`, secrete `RELEASE_*`;
  `release.jks` local e gitignored și nu se comite niciodată.
- `versionCode` = numărul de commituri (`git rev-list --count HEAD`) — CI are
  deja `fetch-depth: 0`; nu schimba asta.
- **Orice modificare a `.github/workflows/*` cere aprobarea explicită
  prealabilă a utilizatorului** (regulă pin). Planurile 001–003 nu ating
  workflow-ul; rularea testelor în CI necesită un pas separat aprobat:
  job care rulează `./gradlew :app:testDebugUnitTest`.
- Acțiunile destructive (uninstall, freeze) rămân protejate de verdictul de
  siguranță și de lista albă — niciun plan nu slăbește aceste gărzi.

## Findings considered and rejected

- Euristica de normalizare termică din `LiveProbe.parseThermal`: ABI-ul
  thermal_zone e miligrade; euristica acoperă driverele ciudate. Nu se schimbă
  fără probă pe un dispozitiv concret.
- `USER_HZ = 100` hardcodat: corect pe Android aarch64 actual. Se revizuiește
  doar dacă apare un dispozitiv cu altă valoare.
- Thread-safety pe `LiveProbe` prin Mutex coroutine: `@Synchronized` e suficient
  și mai simplu (planul 003); apelurile sunt scurte și rare.
