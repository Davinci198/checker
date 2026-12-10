# Plan 006: UI mai ușor de folosit — după preview-ul HTML aprobat

> **Executor instructions**: Follow this plan step by step. Run every
> verification command and confirm the expected result before moving to the
> next step. If anything in the "STOP conditions" section occurs, stop and
> report — do not improvise. When done, update the status row for this plan
> in `plans/README.md` — unless a reviewer dispatched you and told you they
> maintain the index.
>
> **Drift check (run first)**: `git diff --stat 2b09858..HEAD -- app/src/main/java/ro/davinci/checker/ui plans/preview-ui.html`
> If any in-scope file changed since this plan was written, compare the
> "Current state" excerpts against the live code before proceeding; on a
> mismatch, treat it as a STOP condition.

## Status

- **Priority**: P2
- **Effort**: M
- **Risk**: MED (schimbări vizuale; riscul e de regresie UX, nu de logică)
- **Depends on**: plans/004, plans/005 (implementarea parțială de mai jos a fost cerută explicit înaintea lor, la 2026-12-09)
- **Category**: direction / UX
- **Planned at**: commit `2b09858`, 2026-12-09
- **Status**: IN PROGRESS — direcția J aprobată de utilizator la 2026-12-09

## Decizie înregistrată (2026-12-09)

Utilizatorul a respins pe rând preview-ul inițial (tema actuală) și iterațiile
v2–v4, apoi a ales **J · Clay Pop** din `plans/preview-ui-v5.html`, cu
**panou lateral deschis prin glisare spre dreapta** (plus buton în topbar).
Implementarea a început imediat, înainte de planurile 004/005, la cererea
explicită a utilizatorului: temă Clay Pop în `Theme.kt`/`PremiumUI.kt`,
`ModalNavigationDrawer` cu `DrawerPanel` în `CheckerScreen.kt`, ecusoane de
siguranță cu iconiță + text complet. Rămân de făcut din preview, ca pași
următori ai acestui plan: acțiuni fixate jos în fișa aplicației și restul
detaliilor (pasul 4), după spargerea UI-ului (004) și i18n (005).
La cererea utilizatorului (2026-12-09, după prima verificare pe dispozitiv)
s-au adăugat în același val: **fundal negru** ca variantă de temă și
**reglaj fin de culori în panoul lateral** (preseturi accent+fundal pe
părțile deschis/negru, model copiat din antigem:
`ui/ClayPalette.kt` + `ui/ClayThemePrefs.kt`) și **buton de oprire rapidă
pe rândul aplicației** din listă (fără intrarea în fișă; protejat de lista
albă în ViewModel, ascuns în selecția multiplă). Reglajul fin a fost apoi
aliniat la antigem după captura utilizatorului (2026-12-09): cele trei
pickere HSV complete din antigem (`ui/ColorPicker.kt`, copiat identic +
helperii `Hsv`/`toHsv`/`hsvToColor` din `CustomPalette.kt`) pentru Accent /
Fundal / A doua culoare, cu segmentul Întunecat/Deschis și scriere prin
`ClayThemePrefs.setThemeForSide` (echivalentul `ThemePrefs.setThemeForSide`).
La cererea utilizatorului, preseturile inventate local (Clay Roz etc.) au fost
înlocuite cu **temele prestabilite din antigem** (`theme/ThemePresets.kt`):
cele 44 de teme (15 deschise, 29 întunecate — Amber Night, Dracula, Nord,
Mocha, Porcelain, Sakura…), copiate identic ca accent/fundal/a doua culoare
în `ui/ClayPalette.kt`; `artId`-ul antigem (pictura cardului) nu se copiază.
Tot la cererea utilizatorului (2026-12-09): direcțiile **A (Noir Electric) și
C (Terminal Pro) din v2** și **F (Mono Industrial) din v3** au fost adăugate
ca preseturi în aplicație (paleta lor din CSS-ul mockupurilor, în
`blackClayPresets`) **și** ca direcții comutabile `d/e/f` în pagina HTML v5
(7774), cu paletele grupate pe cardurile lor; în panou, toate culorile sunt
acum grupate într-un singur card compact (selector de parte + preseturi +
reglaj fin pliat implicit), în loc să ocupe tot panoul. Traducerea EN a fost
continuată cu tranșa 1 din planul 005. Ulterior (2026-12-10), la cererea
utilizatorului, panoul lateral a fost ordonat cu submeniu: „Culori” e un
rând în panoul principal (arată tema curentă) care se deschide într-un
submeniu dedicat — înapoi cu săgeata, segment Întunecat/Deschis, teme
prestabilite ca grid de previzualizări 2 coloane (fond = fundalul temei,
pilulă = accentul, bifă pe tema activă), reglaj fin pliat sub ele.

## Why this matters

Utilizatorul a cerut o interfață „mai ușor de folosit" și a impus ordinea:
întâi un fișier HTML de preview, aprobarea lui, abia apoi cod Android.
Preview-ul (`plans/preview-ui.html`) arată direcția: ținte tactile mari,
siguranță exprimată în cuvinte + iconiță (nu doar culoare), monitor compact
lizibil, categorii pe un rând, banner explicit de conexiune și acțiuni
fixate jos în fișa aplicației. Acest plan aplică exact ce e aprobat în
preview — nimic în plus.

## Current state

- Preview aprobat (referința): `plans/preview-ui.html` — 3 ecrane (listă,
  fișa aplicației, conexiune), comutator RO/EN, interactiv (file, „Detalii",
  comutatoare, cipuri). Paleta preview-ului păstrează tema existentă:
  fundal `#0B1020`, accent verde `#4ADE80`, carduri, Material 3.
- UI-ul curent (după planurile 004–005): fișiere mici în `ui/`, toate
  textele în resurse. Punctele de plecare concrete:
  - `AppRow` — rânduri dense; ecusonul de siguranță e text scurt + culoare.
  - `CheckerApp` — bannerul de conexiune lipsește; accesul la conexiune e
    prin iconița ⚙ din topbar.
  - `AppDetailSheet` — butoanele de acțiune sunt la finalul listei derulante.
  - `CategoryBar` — grilă extindabilă, ocupă înălțime când e deschisă.
- Regulă de produs (neregresat de acest plan): aceleași backend-uri
  (ADB local / Shizuku), aceeași protecție prin lista albă, aceleași verdicturi.

## Commands you will need

| Purpose | Command | Expected on success |
|---------|---------|---------------------|
| Build debug (CI) | `./gradlew :app:assembleDebug --no-daemon --console=plain` | exit 0 după fiecare pas |
| Tests | `./gradlew :app:testDebugUnitTest --no-daemon --console=plain` | exit 0 |
| Probă manuală | pe dispozitiv: listă, fișă, conexiune, backup-uri, în RO și EN | ecranele corespund preview-ului aprobat |

## Scope

**In scope**:
- `app/src/main/java/ro/davinci/checker/ui/*.kt` (doar modificările din pașii de mai jos)
- `app/src/main/res/values/strings.xml` + `values-en/strings.xml` (chei noi pentru textele noi din preview)

**Out of scope**:
- Logică, backend-uri shell, verdicturi, `CheckerViewModel` (starea UI rămâne găzduită acolo; noile elemente de UI consumă starea existentă).
- Orice element vizual care NU apare în preview-ul aprobat.
- `plans/preview-ui.html` (se actualizează doar dacă utilizatorul cere o revizie de preview — plan nou, nu acest plan).

## Git workflow

- Branch: `feat/ui-usability` (din `main` actualizat după 004+005)
- Commit per pas: `feat(ui): ...` (ex. `feat(ui): ecusoane de siguranta cu iconita si text complet`)
- Nu push/PR decât la instrucțiunea operatorului.

## Steps

### Step 0 (obligatoriu, înainte de orice cod): confirmă aprobarea

Verifică în `plans/README.md` și în conversație că preview-ul e aprobat de
utilizator („merge așa" sau echivalent explicit). Fără aprobare: **STOP**.

### Step 1: Ținte tactile și rânduri de aplicații

`AppRow`: înălțime minimă ~76dp, iconiță 50dp, nume 16–17sp, toate
elementele atinsabile ≥ 48dp. Ecuson de siguranță = iconiță + text complet
din resurse (`StopSafety` are deja `label`/`short` — folosește textul
complet din preview: „Poți opri în siguranță" / „Oprește doar temporar" /
„Nu opri"), nu doar culoare.

**Verify**: build exit 0; comparație vizuală cu preview-ul (ecran listă).

### Step 2: Monitor compact lizibil

Cardul de monitor rămâne sus; cele trei metrici (CPU/RAM/Temp.) vizibile
implicit, detaliile + bateria în spatele butonului „Detalii" (comportamentul
actual e deja aproape de asta — păstrează-l, ridică doar dimensiunile
textului metricilor la valorile din preview).

**Verify**: build exit 0; fără regresie la eșantionarea live (2 s).

### Step 3: Categorii pe un rând + banner de conexiune

- `CategoryBar`: un singur rând derulabil orizontal, cipuri cu număr de
  aplicații, cip activ verde. (Dacă preview-ul aprobat arată alt aranjament,
  ai lui câștigă — verifică fișierul, nu acest rezumat.)
- În `CheckerApp`: când `!ui.connected`, banner vizibil sub topbar cu text
  din resurse + buton care deschide dialogul de conexiune existent.

**Verify**: build exit 0; probă manuală deconectat/conectat.

### Step 4: Fișa aplicației — acțiuni fixate jos

În `AppDetailSheet`, scoate butoanele principale (Îngheață/Dezgheață,
Oprește, Backup) și „Dezinstalează" din fluxul derulant și fixează-le într-o
bară lipită jos (stilul sticky din preview), cu înălțimi ≥ 56dp și stări
 dezactivate corecte (`connected`, lista albă pentru oprire).

**Verify**: build exit 0; probă manuală: fiecare acțiune funcționează ca înainte, în ambele limbi.

## Test plan

- Suita JVM existentă rămâne verde (nu controlează UI-ul).
- Probă manuală structurată pe cele 3 ecrane din preview, RO + EN.
- Fără teste instrumentate noi (nu există infrastructură în repo).

## Done criteria

- [ ] Aprobarea preview-ului e înregistrată (status actualizat în `plans/README.md`)
- [ ] Build debug + teste verzi în CI
- [ ] Cele 3 ecrane corespund preview-ului aprobat (comparație vizuală pe dispozitiv)
- [ ] i18n completă pentru textele noi (RO + EN, grep-ul din planul 005 rămâne curat)
- [ ] Niciun fișier în afara scope-ului modificat (`git status`)
- [ ] `plans/README.md` status row actualizat

## STOP conditions

Stop and report back (do not improvise) if:

- Preview-ul nu e aprobat sau aprobarea e ambiguă.
- O modificare din preview cere logică nouă (stare nouă în ViewModel, backend nou) — preview-ul e doar vizual; cere instrucțiuni.
- Implementarea cere rescrierea unui composable dincolo de pașii de mai sus.

## Maintenance notes

- Orice schimbare UI viitoare începe tot cu preview HTML aprobat — acesta e precedentul stabilit de utilizator.
- Actualizează `plans/preview-ui.html` când UI-ul livrat diverge de mockup (mockup-ul nu devine documentație mincinoasă).
