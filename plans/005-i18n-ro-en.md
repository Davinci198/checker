# Plan 005: i18n completă RO + EN

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving to the
> next step. If anything in the "STOP conditions" section occurs, stop and
> report — do not improvise. When done, update the status row for this plan
> in `plans/README.md` — unless a reviewer dispatched you and told you they
> maintain the index.
>
> **Drift check (run first)**: `git diff --stat 2b09858..HEAD -- app/src/main/res/values/strings.xml app/src/main/java/ro/davinci/checker/ui app/src/main/java/ro/davinci/checker/data`
> If any in-scope file changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

## Status

- **Priority**: P2
- **Effort**: L
- **Risk**: MED (volum mare de șiruri; riscul e regresia de text/format, nu logica)
- **Depends on**: plans/004
- **Category**: migration
- **Planned at**: commit `2b09858`, 2026-12-09
- **Status**: IN PROGRESS — tranșa 1 (2026-12-09, la cererea utilizatorului „continuă cu traducerea în engleză”, pe branch-ul PR #18 în loc de ramura separată din plan): `values/strings.xml` (RO) + `values-en/strings.xml` (EN) create; extrase în resurse panoul lateral complet (Navigare/Liste/Setări/Culori/Limbă, cu rândul de limbă care urmează setarea telefonului) și etichetele `AppFilter`/`SortMode` (acum `@StringRes labelRes`, rezolvate în UI). Rămân: restul ecranelor (listă, fișă, conexiune, backup-uri), mesajele din ViewModel și șirurile din `data/` (pașii 2–4 din plan).

## Why this matters

Azi UI-ul e integral în română, dar textele sunt hardcodate direct în
Compose/ViewModel/date (`strings.xml` conține doar `app_name`). Utilizatorul
a cerut explicit și engleza. Fără extragere în resurse, engleza înseamnă
dublarea fiecărui literal — imposibil de întreținut. După acest plan,
limba urmează setarea telefonului: `values/strings.xml` (română, implicită)
+ `values-en/strings.xml` (engleză), zero texte vizibile în cod.

## Current state

- `app/src/main/res/values/strings.xml` — o singură intrare (`app_name`).
- Texte hardcodate în trei straturi:
  - `ui/` — sute de literale în `CheckerScreen.kt` (după planul 004: în fișierele extrase), `BackupsScreen.kt`, `Components.kt`.
  - `CheckerViewModel.kt` — etichete de filtre (`AppFilter.label`, `SortMode.label`, liniile 36–56), mesaje `showMessage(...)`, `busyLabel`.
  - `data/` — motive de verdict (`AppSafety.kt`, inclusiv motivul nou din planul 002), formate din `BatteryStats` (`statusLabel`, `designLabel`...), `AppEntry` (`memoryLabel`, „partajat").
- Mockupul de referință vizuală: `plans/preview-ui.html` — comutatorul RO/EN
  arată toate șirurile UI principale traduse; folosește-l ca inventar de
  pornire (nu e exhaustiv pentru ViewModel/date).
- Convenția repo-ului: textul utilizatorului e în română, codul/comentariile
  în română (comentarii de cod rămân pe română — planul ăsta atinge doar
  șirurile *afișate*).

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Build debug (CI) | `./gradlew :app:assembleDebug --no-daemon --console=plain` | exit 0 după fiecare pas |
| Tests | `./gradlew :app:testDebugUnitTest --no-daemon --console=plain` | exit 0 |
| Inventar rămas | `grep -rn '"[^"]*[ăâîșțĂÂÎȘȚ][^"]*"' app/src/main/java --include='*.kt'` | zero rezultate la final |

## Scope

**In scope**:
- `app/src/main/res/values/strings.xml` (RO, implicit)
- `app/src/main/res/values-en/strings.xml` (create, EN)
- `app/src/main/java/ro/davinci/checker/ui/*.kt`
- `app/src/main/java/ro/davinci/checker/CheckerViewModel.kt` (doar etichete/mesaje)
- `app/src/main/java/ro/davinci/checker/data/*.kt` (doar șiruri afișate: AppSafety, BatteryStats, AppEntry, AppLists dacă afișează)

**Out of scope**:
- Comentariile de cod și numele de identificatori (rămân cum sunt).
- `assets/debloat.json` — descrierile UAD sunt date externe, în engleză; nu se traduc.
- `tools/*.py`, `README.md`, `docs/` — documentația rămâne română.
- Selectarea limbii în aplicație (switch manual RO/EN în UI) — plan separat, doar dacă utilizatorul o cere; implicit urmează sistemul.

## Git workflow

- Branch: `feat/i18n-ro-en` (din branch-ul planului 004 fuzionat)
- Un commit per fișier sursă atins: `i18n(ui): extrage textele din AppRow in strings.xml`
- Nu push/PR decât la instrucțiunea operatorului.

## Steps

### Step 1: Inventar și convenții de chei

Rulează grep-ul de inventar din tabel și listează fiecare literal vizibil.
Convenție chei: `<ecran>_<element>`, snake_case, ex. `row_safe_badge`,
`detail_freeze`, `monitor_cpu_guard`, `safety_reason_launcher`.
Textele cu parametri devin formate: ex. „%1$s selectate" →
`%1$d selected` / `%1$d selected` (RO: „%1$d selectate"). Apostrofurile în
stringuri XML se escapează (`\'`) sau se folosește limbaj fără apostrof.

**Verify**: lista de inventar salvată în commit message-ul primului pas (sau în fișierul planului, actualizat).

### Step 2: Stratul `data/` + `BatteryStats`/`AppEntry`

Motivele de verdict și etichetele din data classes devin funcții care
primesc `Context` sau (mai curat) rămân enum-uri/chei, cu textul rezolvat
în UI prin `stringResource`. Atenție: `SafetyVerdict.reason` e `String`
azi — dacă îl schimbi în `@StringRes Int`, actualizează toți consumatorii
(`UiState.safetyReasonOf`, `SafetyCard`). Nu schimba semnătura fără să
enumerezi consumatorii cu grep.

**Verify**: build exit 0; verdicturile afișate identic în română.

### Step 3: ViewModel (etichete filtre/sort, mesaje)

`AppFilter.label`/`SortMode.label` ca `String` hardcodat nu mai merge în
Compose fără context — mută rezolvarea în UI (`when (filter) -> stringResource(...)`)
sau păstrează enum-ul fără label și mapează în UI. Mesajele `showMessage`
devin chei rezolvate la apel cu `getString(resId)` în ViewModel (ViewModel-ul
e `AndroidViewModel`, are `application`).

**Verify**: build exit 0; toate filtrele afișează aceleași texte RO ca înainte.

### Step 4: UI, fișier cu fișier

Ordine: `Component` mici → `AppRow` → `AppDetailSheet` → `MonitorCards` →
`ConnectionUi` → `CategoryBar` → `BackupsScreen` → `CheckerScreen` (rădăcina).
Fiecare pas: înlocuiește literalele cu `stringResource(...)`, adaugă cheia
în ambele `strings.xml` (RO + traducere EN), commit separat.

**Verify** după fiecare fișier: build exit 0 + grep-ul de inventar pe fișierul respectiv → zero rezultate.

### Step 5: Verificare completă RO și EN

- Telefon cu limba sistemului RO → interfață identică cu înainte (comparație vizuală cu preview-ul).
- Telefon cu limba EN → toate ecranele din preview în engleză, fără română rămasă (parcurge: listă, fișă, dialog dezinstalare, conexiune, backup-uri, filtre, mesaje snackbar).
- Grep final de inventar → zero.

**Verify**: cele două parcurgeri notate în PR.

## Test plan

- Suita existentă rămâne verde. Atenție: `AppSafetyTest` verifică fragmente din motive (`reason.contains("interfața de bază")`, „lista albă") — dacă motivele devin resurse, testul se adaptează pe chei/enum, nu pe text tradus.
- Fără teste UI instrumentate (nu există infrastructură); proba e manuală, per Step 5.

## Done criteria

- [ ] `grep -rn '"[^"]*[ăâîșțĂÂÎȘȚ][^"]*"' app/src/main/java` → zero șiruri vizibile hardcodate
- [ ] `values-en/strings.xml` acoperă 100% cheile din `values/strings.xml` (același set de chei — verificabil cu `diff` pe chei)
- [ ] Build debug + teste verzi în CI
- [ ] Parcurgere manuală RO și EN fără texte rupte (formate `%1$d` etc. corecte în ambele limbi)
- [ ] `plans/README.md` status row actualizat

## STOP conditions

Stop and report back (do not improvise) if:

- Un șir e construit dinamic în prea multe locuri (ex. formatat în data layer și în UI) — nu inventa o abstracție nouă; raportează locurile.
- Traducerea EN cere schimbarea unui verdict/formă română existentă (ex. pluraluri) — întreabă, nu decide singur forma română nouă.
- `SafetyVerdict.reason` ca `@StringRes` atinge consumatori pe care nu i-ai putut enumera complet cu grep.

## Maintenance notes

- Formulă de lucru pentru viitor: text nou în UI = cheie nouă RO **și** EN, în același commit.
- `preview-ui.html` rămâne referința vizuală; dacă UI-ul se schimbă (planul 006), actualizează preview-ul înainte de cod.
