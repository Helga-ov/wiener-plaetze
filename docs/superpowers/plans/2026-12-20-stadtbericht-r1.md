# Stadtbericht R1 (Muss) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Restyle screens 0–6 of the JavaFX desktop app "Adress-Score Wien" into the approved "Stadtbericht" design, German only but with every text in a message bundle so English can be added later without code changes, runnable from a fresh repo clone on any team laptop, without changing scoring.

**Architecture:**
- A pure-Java presenter (`ResultPresentation`) turns a `ScoreResult` plus a `Texts` bundle into everything the result screen shows, so copy, ordering and points are unit-tested.
- The 273-line `View` is replaced by a `Navigator` that swaps one page class per screen. Reusable widgets live in `at.ac.hcw.ui`.
- All visual values live in `app.css` on top of AtlantaFX 3.0.0 PrimerLight. Java only sets style classes and pseudo-classes.

**Tech Stack:** Java 25 toolchain, Gradle 9.0 wrapper, JavaFX 27.0.1.1 (`javafx.controls` only), AtlantaFX 3.0.0, Gson 2.13.2, JUnit 5.10.

**Spec (paths relative to `wp/`):**
- `../design/Council-Design-Document-EN.md` — full spec, including the section "User decisions 2026-12-20".
- `../design/ИТОГОВЫЙ_ДИЗАЙН.md` — Russian summary, including the section "Решения от 20.12.2026". Both are approved by the user.
- Visual reference: `../design/Stadtbericht-Mockup.html`.

## Global Constraints

- **Where to work:** only in this local clone `wp/`, on the local branch `stadtbericht-r1`.
  - Push to `origin` (the team repo LenzBu/wienerPlaetze) is disabled and stays disabled: no commits, no branches, no pull requests there. Mixing this work with the team's work is a no-go.
  - A separate private repo in the user's own GitHub may be added later as a second remote, only after the user approves it.
  - Never touch SharePoint.
- **No comments** in production or test code. Every explanation goes into `../ERKLAERUNG.md` (Russian), Task 11.
- **No inline styles:** no `setStyle(...)` in `src/main`. Check: `grep -rn "setStyle" src/main` prints nothing.
- **No extra platform pieces:** no `javafx.web`, no WebView, no runtime HTTP, no Ikonli, no extra animation library. Motion uses JavaFX `Timeline`/`Transition` and JavaFX CSS transitions.
- **Window:** default 1024×720, minimum 640×520. Phone and tablet layouts are out of scope; they come with the later web version.
- **Languages (user decision 2026-12-20, revised):**
  - R1 ships **German only**. There is no `messages_en.properties` and no language switch yet.
  - Every user-visible string still comes from `messages_de.properties` via `Texts`; none is hard-coded in Java. Adding English later = add `messages_en.properties` + a switch in `TopBar` + `Controller.setLocale`; no other code changes.
  - Wherever this plan shows "German / English", the English half is reference copy for that later step. Do not implement it now.
  - Stop and place names from the data are never translated.
  - These German methods keep their current behaviour so the existing tests stay valid: `Category.label()`, `Template.label()`, `Controller.weightsLabel()`, `Controller.sourceInfo()`.
- **Footer copy:**
  - DE `Datenquelle: Stadt Wien – data.wien.gv.at, Wiener Linien · Lizenz CC BY 4.0 · Datenstand: {0} · Kein offizielles Angebot der Stadt Wien`
  - EN `Data: City of Vienna – data.wien.gv.at, Wiener Linien · Licence CC BY 4.0 · Data as of: {0} · Not an official service of the City of Vienna`
- **Banned:** Wien Rot `#FF0000`, the coat of arms, Stadt Wien / Wiener Linien logos and line colours, the "Wiener Melange" typeface.
- **Scoring is frozen:** `ScoreCalculator`, `Weights` and the targets do not change. All 46 existing tests stay green; run `./gradlew.bat test` after every task.
- **Glyphs** use a 16×16 viewBox with round caps and joins.
  - Outline glyphs, stroke 1.6, no fill:
    - GRUEN `M8 1C4 5 3 9 5 12c1 1 2 2 3 2s2-1 3-2c2-3 1-7-3-11zM8 6v9`
    - KULTUR `M2 3h5c1 0 1 1 1 1v10s0-1-1-1H2zM14 3H9c-1 0-1 1-1 1v10s0-1 1-1h5z`
    - OEFFI `M4 2h8c1 0 2 1 2 2v7c0 1-1 2-2 2H4c-1 0-2-1-2-2V4c0-1 1-2 2-2zM2 8h12M5 13l-2 2M11 13l2 2`
    - CHECK `M3 8.5l3 3 7-7` · CROSS `M4 4l8 8M12 4l-8 8` · SEARCH `M7 2a5 5 0 1 0 0 10a5 5 0 1 0 0-10zM10.5 10.5L14 14`
  - SPIELEN (user decision), a group of four shapes:
    - torso `M7.9 5.3L6.9 9.4`, stroke 3.0;
    - limbs `M7.7 6.1L9.8 7.0L11.6 7.8M7.6 6.3L5.9 7.5L4.1 8.5M6.9 9.4L5.0 12.3L2.1 12.6M6.9 9.4L9.1 11.8L9.3 14.5`, stroke 2.1;
    - filled head, circle (8.4, 2.6) r 1.85;
    - filled ball, circle (13.2, 13.8) r 1.75.
- **Interaction colours** (all via 150 ms CSS transitions, none when reduced motion is on):
  - primary button `#1F4D3F` → hover `#173B30` → pressed `#10291F`;
  - secondary button hover fill `#E9F0EC`;
  - tile hover border `#1F4D3F`.
- **Commit messages** end with `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`.

## Review Focus

1. **Total 0 although places exist** (e.g. Spielen 100 % at a stop without playgrounds): the rating must read "Kaum" / "Hardly any", never "Keine Einrichtungen im Umkreis" / "No facilities within 500 m". Test in Task 3.
2. **A category weighted 0 % that has places:** its bar stays, the label ends "Gewicht 0 % · zählt nicht" / "weight 0 % · not counted", its points are 0, and all rows still sum to the total. Test in Task 3.
3. **A text key missing from `messages_de.properties`:** the build must fail; a raw key must never appear on screen. Test in Task 2.
4. **Fresh clone on a laptop that has only Java 17 and no data of its own:** `gradlew run` downloads JDK 25 and starts with the committed data. Manual check in Task 10.
5. **Long stop names** (longest: "Triester Straße/Anton-Baumgartner-Straße") at 640×520: the name wraps, with no ellipsis and no horizontal scrollbar. Manual check in Task 8.

---

### Task 0: Baseline branch

- [ ] **Step 1:** `git switch -c stadtbericht-r1`
- [ ] **Step 2:** `./gradlew.bat test` → `BUILD SUCCESSFUL`.
- [ ] **Step 3:** Commit the current uncommitted work:
```bash
git add -A -- . ':!data' ':!logs'
git commit -m "Baseline: MVC-Grundgerüst, Tests, JavaFX 27.0.1.1"
```
Expected: `git status --short` is empty apart from the ignored folders.

---

### Task 1: Template "Ausgewogen" and active-tile logic

**Files:**
- Modify: `src/main/java/at/ac/hcw/Template.java`, `Controller.java`
- Test: `src/test/java/at/ac/hcw/TemplateTest.java`; add tests to `ControllerTest.java`

**Interfaces:**
- `Template.AUSGEWOGEN`, declared first: label "Ausgewogen", description "je 25 %", weights `Weights.equal()`.
- `Template Controller.activeTemplate()` (nullable) returns:
  - the chosen template if it has not been adjusted;
  - `AUSGEWOGEN` when no template is chosen and `isDefaultWeights()`;
  - otherwise `null`.

- [ ] **Step 1: failing tests**
```java
@Test void ausgewogenIsFirstAndEqual() {
    assertEquals(Template.AUSGEWOGEN, Template.values()[0]);
    assertEquals(Weights.equal(), Template.AUSGEWOGEN.weights());
}
@Test void defaultWeightsActivateAusgewogen() {
    assertEquals(Template.AUSGEWOGEN, controller.activeTemplate());
    assertEquals("Eigene Gewichtung", controller.weightsLabel());
}
@Test void manualChangeClearsActiveTile() {
    controller.chooseTemplate(Template.STUDENT);
    assertEquals(Template.STUDENT, controller.activeTemplate());
    controller.changeWeight(Category.GRUEN, 50);
    assertNull(controller.activeTemplate());
}
```
- [ ] **Step 2:** run → FAIL.
- [ ] **Step 3:** implement.
- [ ] **Step 4:** `./gradlew.bat test` → green.
- [ ] **Step 5:** commit `Vorlage Ausgewogen und aktive Kachel`.

---

### Task 2: Texts — German message bundle, ready for more languages

**Files:**
- Create: `src/main/java/at/ac/hcw/Texts.java`
- Create: `src/main/resources/at/ac/hcw/i18n/messages_de.properties` (UTF-8; Java reads property bundles as UTF-8). No English file in R1.
- Modify: `Controller.java`
- Test: `src/test/java/at/ac/hcw/TextsTest.java`

**Interfaces:**
- `static Texts Texts.of(Locale locale)`: loads the bundle for that locale; any locale without a bundle (in R1: everything except German) falls back to German.
- `String get(String key, Object... args)` formats via `MessageFormat` in the bundle's locale.
- `Locale locale()`.
- `String category(Category c)` reads key `category.<NAME>`.
- `String count(Category c, int n)` reads `count.<NAME>.one` when n == 1, otherwise `count.<NAME>.many`; both contain `{0}`.
- `String template(Template t)`, `templateDescription(Template t)`, `audience(Template t)` (the audience may be empty).
- `static Set<String> keys(Locale l)`.
- Controller additions:
  - `Texts texts()`, always German in R1 (field `Locale locale = Locale.GERMAN`; no setter yet).
  - `String weightsChip()`: the active template's label in the current language. When no template is active, `weights.own` ("Eigene Gewichtung" / "Custom weighting"); when a template was adjusted, its label plus `weights.adjusted`. Then `" · "` and g/k/o/s joined by `/`.
  - `String footer()`: key `footer`, filled with `model.dataVersion()`.

Bundle contents. Only the DE column goes into `messages_de.properties`; the EN column is kept as reference for the later English step. Every UI string written in Tasks 6–9 is added to the DE bundle under its page prefix.

| key | DE | EN |
|---|---|---|
| category.GRUEN / KULTUR / OEFFI / SPIELEN | Grün / Kultur & Lernen / Öffi / Spielen | Green / Culture & learning / Transit / Play |
| count.GRUEN.one / .many | {0} Park / {0} Parks | {0} park / {0} parks |
| count.KULTUR.one / .many | {0} Ort / {0} Orte | {0} place / {0} places |
| count.OEFFI.one / .many | {0} Haltestellenpunkt / {0} Haltestellenpunkte | {0} stop point / {0} stop points |
| count.SPIELEN.one / .many | {0} Spielplatz / {0} Spielplätze | {0} playground / {0} playgrounds |
| template.AUSGEWOGEN / STUDENT / FAMILIE / RUHESUCHENDE | Ausgewogen / Student:in / Familie / Ruhesuchende:r | Balanced / Student / Family / Quiet seeker |
| template.*.description | je 25 % / Kultur, Lernen, Öffis / Parks, Spielplätze / Viel Grün, wenig Trubel | 25 % each / Culture, learning, transit / Parks, playgrounds / Lots of green, little bustle |
| audience.STUDENT / FAMILIE / RUHESUCHENDE | Student:innen / Familien / Ruhesuchende | students / families / quiet seekers |
| rating.SEHR_GUT / GUT / MITTEL / WENIG / KAUM | Sehr gut / Gut / Mittel / Wenig / Kaum | Very good / Good / Fair / Little / Hardly any |
| rating.for | {0} für {1} | {0} for {1} |
| rating.empty | Keine Einrichtungen im Umkreis | No facilities within 500 m |
| bar.label | {0} % · {1} · Gewicht {2} % → {3} Pkt | {0} % · {1} · weight {2} % → {3} pts |
| bar.notCounted | {0} % · {1} · Gewicht 0 % · zählt nicht | {0} % · {1} · weight 0 % · not counted |
| zero.title | NICHT IM UMKREIS | NOT NEARBY |
| zero.row | {0} · 0 – keine Einrichtung im 500-m-Umkreis | {0} · 0 – nothing within 500 m |
| zero.spielenNote | · Spielplatzdaten sind lückenhaft | · playground data is incomplete |
| why.strong / why.noStrong | Stark: {0}. / Keine Kategorie erreicht 80 %. | Strong: {0}. / No category reaches 80 %. |
| why.weak / why.noWeak | Schwächer: {0}. / Keine Kategorie liegt unter 40 %. | Weaker: {0}. / No category is below 40 %. |
| why.weight | Für {0} zählt {1} mit {2} % am stärksten. | For {0}, {1} counts most at {2} %. |
| why.ownWeighting | deine Gewichtung | your weighting |
| why.empty1 | Im Umkreis von 500 m liegen laut den Daten der Stadt Wien keine Parks, Kultur- und Lernorte, Spielplätze oder weiteren Haltestellen. | According to the City of Vienna's data, there are no parks, culture or learning places, playgrounds or other stops within 500 m. |
| why.empty2 | Das ist kein Fehler der Anwendung, sondern eine Eigenschaft des Ortes – oft am Stadtrand. | This is not an error in the app but a property of the place – often at the edge of the city. |
| weights.own / weights.adjusted | Eigene Gewichtung / (angepasst) | Custom weighting / (adjusted) |
| footer | see Global Constraints | see Global Constraints |

- [ ] **Step 1: failing tests**
```java
@Test void everyEnumHasItsTexts() {
    Set<String> keys = Texts.keys(Locale.GERMAN);
    for (Category c : Category.values()) assertTrue(keys.containsAll(List.of("category." + c, "count." + c + ".one", "count." + c + ".many")));
    for (Template t : Template.values()) assertTrue(keys.containsAll(List.of("template." + t, "template." + t + ".description")));
    for (Rating r : Rating.values()) assertTrue(keys.contains("rating." + r));
}
@Test void countsAndCategories() {
    Texts de = Texts.of(Locale.GERMAN);
    assertEquals("1 Spielplatz", de.count(Category.SPIELEN, 1));
    assertEquals("4 Spielplätze", de.count(Category.SPIELEN, 4));
    assertEquals("14 Haltestellenpunkte", de.count(Category.OEFFI, 14));
    assertEquals("Kultur & Lernen", de.category(Category.KULTUR));
}
@Test void localeWithoutBundleFallsBackToGerman() { assertEquals("Grün", Texts.of(Locale.ENGLISH).category(Category.GRUEN)); }
@Test void missingKeyThrows() { assertThrows(MissingResourceException.class, () -> Texts.of(Locale.GERMAN).get("nope")); }
@Test void chip() {
    assertEquals("Ausgewogen · 25/25/25/25", controller.weightsChip());
    controller.chooseTemplate(Template.STUDENT); controller.changeWeight(Category.GRUEN, 50);
    assertTrue(controller.weightsChip().startsWith("Student:in (angepasst) · "));
}
```
- [ ] **Step 2:** run → FAIL.
- [ ] **Step 3:** implement.
- [ ] **Step 4:** green.
- [ ] **Step 5:** commit `Texte als Ressourcen (Deutsch), vorbereitet für weitere Sprachen`.

Note: `everyEnumHasItsTexts` references `Rating` from Task 3; add that assertion in Task 3 if Task 2 runs first.

---

### Task 3: ResultPresentation (rating, ranked rows, zero group, points, "Warum" text)

**Files:**
- Create: `src/main/java/at/ac/hcw/Rating.java`, `ResultPresentation.java`
- Modify: `Controller.java`
- Test: `src/test/java/at/ac/hcw/ResultPresentationTest.java`

**Interfaces:**
- `enum Rating { SEHR_GUT, GUT, MITTEL, WENIG, KAUM; static Rating of(int total); }` with thresholds ≥80, ≥60, ≥40, ≥20, else KAUM. The word comes from `rating.<NAME>`.
- `record ResultPresentation(String ratingText, List<Row> rows, List<Category> zeros, List<String> why)` with `static ResultPresentation of(ScoreResult r, Weights w, Template active, Texts t)`.
- Nested `record Row(Category category, int score, int count, int weight, int points, String label)`.
- `ResultPresentation Controller.present(ScoreResult r)` = `of(r, weights, activeTemplate(), texts())`.

**Rules:**
- **ratingText:**
  - if `r.isEmpty()`: `rating.empty`;
  - otherwise the rating word, wrapped in `rating.for` with the audience when `active != null` and its audience is not empty.
- **rows:** categories with count > 0, sorted by score desc, then weight desc, then `ordinal()`.
- **zeros:** categories with count 0, in `Category` order.
- **points:** largest-remainder split of the exact values `weight × score / 100`, so the four values sum to `r.total()`. Remainder ties go to the lower ordinal; zero-count categories get 0.
- **label:** `bar.label` with (score, count text, weight, points), or `bar.notCounted` when the weight is 0.
- **why:**
  - empty result: `why.empty1`, `why.empty2`;
  - otherwise three sentences:
    1. `why.strong` with the names of categories with score ≥ 80, joined by ", "; if there are none, `why.noStrong`;
    2. `why.weak` with the names of categories with score < 40; if there are none, `why.noWeak`;
    3. `why.weight` with (the audience, or `why.ownWeighting`; the name of the category with the highest weight, lowest ordinal on a tie; that weight).

- [ ] **Step 1: failing tests.** Build each `ScoreResult` by hand with `ScoreCalculator.categoryScore` / `totalScore`, so it matches real scoring. Karlsplatz counts: Grün 8, Kultur 46, Öffi 12, Spielen 4 → scores 100/100/100/67, Student total 97.
```java
@Test void karlsplatzStudentDe() {
    ResultPresentation p = ResultPresentation.of(karlsplatz(STUDENT), Template.STUDENT.weights(), Template.STUDENT, DE);
    assertEquals("Sehr gut für Student:innen", p.ratingText());
    assertEquals(List.of(KULTUR, OEFFI, GRUEN, SPIELEN), p.rows().stream().map(ResultPresentation.Row::category).toList());
    assertEquals(97, p.rows().stream().mapToInt(ResultPresentation.Row::points).sum());
    assertEquals("100 % · 46 Orte · Gewicht 40 % → 40 Pkt", p.rows().get(0).label());
    assertEquals("Für Student:innen zählt Kultur & Lernen mit 40 % am stärksten.", p.why().get(2));
}
@Test void emptyStopExplainsZero() {
    ResultPresentation p = ResultPresentation.of(empty(), Template.FAMILIE.weights(), Template.FAMILIE, DE);
    assertEquals("Keine Einrichtungen im Umkreis", p.ratingText());
    assertTrue(p.rows().isEmpty());
    assertEquals(List.of(Category.values()), p.zeros());
    assertEquals(2, p.why().size());
}
@Test void totalZeroWithPlacesIsKaumNotEmpty() {
    Weights w = Weights.of(0, 0, 0, 100);
    ScoreResult r = result(Map.of(GRUEN, 3, KULTUR, 0, OEFFI, 2, SPIELEN, 0), w);
    assertEquals(0, r.total());
    assertEquals("Kaum", ResultPresentation.of(r, w, null, DE).ratingText());
}
@Test void zeroWeightRowStaysAndPointsStillSum() {
    Weights w = Weights.of(0, 50, 50, 0);
    ResultPresentation p = ResultPresentation.of(karlsplatz(w), w, null, DE);
    assertEquals(4, p.rows().size());
    assertTrue(p.rows().stream().filter(x -> x.weight() == 0)
        .allMatch(x -> x.points() == 0 && x.label().endsWith("Gewicht 0 % · zählt nicht")));
    assertEquals(karlsplatz(w).total(), p.rows().stream().mapToInt(ResultPresentation.Row::points).sum());
}
@Test void pointsAlwaysSumToTotal() {
    for (int g = 0; g <= 100; g += 7) {
        Weights w = Weights.of(g, 100 - g, 0, 0);
        ScoreResult r = result(Map.of(GRUEN, 5, KULTUR, 3, OEFFI, 0, SPIELEN, 1), w);
        assertEquals(r.total(), ResultPresentation.of(r, w, null, DE).rows().stream().mapToInt(ResultPresentation.Row::points).sum());
    }
}
@Test void ratingThresholds() {
    assertEquals(Rating.SEHR_GUT, Rating.of(80)); assertEquals(Rating.GUT, Rating.of(79));
    assertEquals(Rating.MITTEL, Rating.of(40)); assertEquals(Rating.WENIG, Rating.of(20));
    assertEquals(Rating.KAUM, Rating.of(19)); assertEquals(Rating.KAUM, Rating.of(0));
}
```
- [ ] **Step 2:** run → FAIL.
- [ ] **Step 3:** implement.
- [ ] **Step 4:** green.
- [ ] **Step 5:** commit `ResultPresentation: Bewertung, Balken, Nullgruppe, Warum-Text`.

---

### Task 4: Theme bootstrap — AtlantaFX, fonts, tokens, hover, breakpoints, motion switch

**Files:**
- Modify `build.gradle`: add `implementation 'io.github.mkpaz:atlantafx-base:3.0.0'`.
- Create `src/main/resources/at/ac/hcw/app.css`.
- Create `src/main/resources/fonts/`:
  - static TTFs from the github.com/adobe-fonts/source-serif releases: `SourceSerif4-Semibold.ttf`, `SourceSerif4-Bold.ttf`;
  - static TTFs from the github.com/IBM/plex releases: `IBMPlexSans-Regular.ttf`, `IBMPlexSans-Medium.ttf`, `IBMPlexSans-Bold.ttf`;
  - licences: `OFL-SourceSerif4.txt`, `OFL-IBMPlexSans.txt`.
- Create `src/main/java/at/ac/hcw/ui/Theme.java`, `ui/Breakpoints.java`, `ui/Motion.java`.
- Test: `src/test/java/at/ac/hcw/ui/ThemeTest.java`, `BreakpointsTest.java`, `MotionTest.java`.

**Interfaces:**
- `Theme`:
  - `static final List<String> Theme.FONTS` holds the five TTF paths.
  - `static List<String> Theme.loadFonts(List<String> paths)` returns the loaded family names. It skips missing resources, logs one WARNING listing the failures and never throws.
  - `static void Theme.apply(Scene scene)` calls `Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet())` and adds `app.css`. Rolling back the theme means changing these two lines.
- `Breakpoints`:
  - `static boolean Breakpoints.compact(double w, double h)` = `w < 760 || h < 600`.
  - `static boolean Breakpoints.wide(double w)` = `w >= 960`.
  - `static void Breakpoints.bind(Scene s, Region root)` toggles the pseudo-classes `compact` and `wide` on root.
- `Motion`:
  - `static boolean Motion.decide(boolean osReduced, boolean appToggle, String sysProp)` is true if any of them is set; `"true"` is compared case-insensitively.
  - `static BooleanProperty Motion.reducedProperty()`, `static boolean Motion.reduced()`.
  - The OS value comes from `Platform.getPreferences()` reduced motion (JavaFX ≥ 24). If that accessor does not compile on 27.0.1.1, use `false` and note it in ERKLAERUNG.
  - System property: `wp.reducedMotion`.
  - When reduced, add style class `reduced-motion` to the root; `app.css` sets `transition: none` under `.reduced-motion`.

**`app.css`:**
- **Colours** (`.root` looked-up colours, verbatim from the spec token table):
  - surfaces: `paper-50 #FAF7F2; paper-100 #F3F1EF; paper-200 #E8E2D8; night-950 #14211C`
  - text: `stone-600 #6B655E; stone-700 #4D4842; ink-900 #1C1B19`
  - primary: `wagner-50 #E9F0EC; wagner-700 #1F4D3F; wagner-800 #173B30; wagner-900 #10291F`
  - gold: `gold-400 #E6C828; gold-500 #C9A227; gold-700 #8A6A1C`
  - categories: `cat-gruen #3A7D44; cat-kultur #6B5CA5; cat-oeffi #1F6F9F; cat-spielen #9A6A0E`
  - tints: `tint-gruen #CDEDCD; tint-kultur #E6E5FE; tint-oeffi #DFF2FD; tint-spielen #F8EFBD`
  - status: `status-error #B3261E`
  - Map the AtlantaFX accent variables to wagner-700.
- **Type classes:**
  - `.type-cover` Serif 700 48 (40 when `:compact`)
  - `.type-h1` Serif 600 32
  - `.type-h2` Serif 600 24
  - `.type-score-xl` Plex 700 96 (72 when `:compact`)
  - `.type-lead` Plex 400 18
  - `.type-body` Plex 400 15
  - `.type-label` Plex 500 14
  - `.type-caption` Plex 400 12
  - `.type-overline` Plex 600 12, uppercase
  - Fallback stacks: `"Source Serif 4", Georgia, serif` and `"IBM Plex Sans", "Segoe UI", sans-serif`.
- **Spacing:** `.s-1`…`.s-8` = 4, 8, 12, 16, 24, 32, 48, 64.
- **Radius:** 4 for bars, 8 for cards, 999 for pills, 0 for the cover.
- **Buttons and tiles:**
  - `.btn-primary`: filled wagner-700, white text, pill shape, min-height 44; `:hover` wagner-800, `:pressed` wagner-900.
  - `.btn-secondary`: outlined; `:hover` fill wagner-50.
  - `.btn-text`.
  - `.tile:hover`: border wagner-700.
  - All of these use `transition: -fx-background-color 150ms ease-out, -fx-border-color 150ms ease-out;`.
- **Focus:** `:focused` ring 2 px wagner-700, never animated.

- [ ] **Step 1: failing tests**
```java
@Test void missingFontsDoNotThrow() { assertTrue(Theme.loadFonts(List.of("/fonts/nope.ttf")).isEmpty()); }
@Test void bundledFontsExist() { Theme.FONTS.forEach(p -> assertNotNull(Theme.class.getResource(p), p)); }
@Test void appCssExists() { assertNotNull(Theme.class.getResource("/at/ac/hcw/app.css")); }
@Test void breakpoints() { assertTrue(Breakpoints.compact(640, 520)); assertFalse(Breakpoints.compact(1024, 720));
    assertTrue(Breakpoints.wide(960)); assertFalse(Breakpoints.wide(959)); }
@Test void motion() { assertFalse(Motion.decide(false, false, null)); assertTrue(Motion.decide(true, false, null));
    assertTrue(Motion.decide(false, true, null)); assertTrue(Motion.decide(false, false, "TRUE")); }
```
- [ ] **Step 2:** run → FAIL.
- [ ] **Step 3:** implement.
- [ ] **Step 4:** green.
- [ ] **Step 5: check the CSS `transition` property on 27.0.1.1.** After Task 5, run the app and hover a primary button. Expected: it fades darker and the console shows no CSS warning. If there is a warning, replace the transitions with a 150 ms `Timeline` on hover in `ui/Hover.java` and note this in ERKLAERUNG.
- [ ] **Step 6:** commit `Theme: AtlantaFX 3, Schriften, Tokens, Hover, Breakpoints, Motion-Schalter`.

---

### Task 5: Navigator, component kit; View split + loading screen

**Files:**
- Create in `src/main/java/at/ac/hcw/ui/`: `Navigator.java`, `Glyphs.java`, `CoverBand.java`, `Ornaments.java` (`moserBand()`, `quadratl()`, `doubleRule(Node)`), `SourceFooter.java`, `TopBar.java`.
- Create in `ui/page/`: `LoadingPage.java`, `ErrorPage.java`, `WelcomePage.java`, `WeightsPage.java`, `SearchPage.java`, `ResultPage.java`.
- Modify: `Controller.java`, `App.java`.
- Delete: `src/main/java/at/ac/hcw/View.java`.

**Interfaces:**
- `Navigator(Controller c, Stage stage)`:
  - methods `showLoading()`, `showWelcome()`, `showWeights()`, `showSearch()`, `showResult()`, `showFatalError(String message)`;
  - scene 1024×720, minimum 640×520; calls `Theme.apply` and `Breakpoints.bind`;
  - page change is a crossfade (100 ms out / 200 ms in), instant when `Motion.reduced()`.
- `Glyphs`:
  - `static Node Glyphs.of(Category c)` returns an `SVGPath` for the outline glyphs. For SPIELEN it returns a `Group`: torso `SVGPath` (stroke 3.0), limbs `SVGPath` (stroke 2.1) and two filled `Circle`s, with the values from Global Constraints.
  - `Glyphs.check()`, `Glyphs.cross()`, `Glyphs.search()`.
  - Style classes `glyph glyph-<category>`; colours come from CSS.
- `TopBar(Controller c)`: the wordmark "ADRESS-SCORE WIEN" on the left and an empty right-hand `HBox` (style class `top-actions`) where the later language switch will go. No switch in R1.
- `SourceFooter(Controller c)`: `controller.footer()` plus a `CheckBox` with key `footer.reduceMotion` ("Animationen reduzieren" / "Reduce animations"), bound to `Motion.reducedProperty()`.
- `Controller.start(Stage)`:
  1. create the `Navigator` and call `showLoading()`;
  2. run `model.load(DATA_DIR)` in a `javafx.concurrent.Task`;
  3. `setOnSucceeded` → `showWelcome()`;
  4. `setOnFailed` → log SEVERE, then `showFatalError(...)` with the existing message translated via key `error.data`.
- `App.start` calls `Theme.loadFonts(Theme.FONTS)` first.
- `LoadingPage`: paper background, wordmark, a thin gold `ProgressBar`, text key `loading.text` ("Daten der Stadt Wien werden geladen …" / "Loading City of Vienna data …").

In this task the pages keep today's content and flow:
- move the code out of `View`;
- replace every literal string with a `texts().get(...)` key;
- replace `setStyle` with style classes.

The new layouts come in Tasks 6–8.

- [ ] **Step 1:** move each `View.showX` body into its page class.
- [ ] **Step 2:** `./gradlew.bat test` → green; `grep -rn "setStyle" src/main` → nothing; `grep -rn '"[A-ZÄÖÜa-zäöü][a-zäöüß]* [a-zäöüß]' src/main/java` shows no German UI sentences left in Java.
- [ ] **Step 3: manual check** with `./gradlew.bat run`:
  - the loading screen flashes, then the old flow works end to end (Karlsplatz → result);
  - rename `data` to `data_x` and run: the error page appears and the window stays responsive. Rename it back.
- [ ] **Step 4:** commit `View aufgeteilt: Navigator, Seiten, Bausteine, Ladebildschirm`.

---

### Task 6: Startseite (Mockup 1)

**Files:** modify `ui/page/WelcomePage.java`, `app.css`; create `ui/StepCard.java`; add keys `welcome.*`.

**Layout, top to bottom:**
1. `TopBar`.
2. `CoverBand`, 400 px high (280 when `:compact`), night-950:
   - overline "ADRESS-SCORE WIEN" in gold-400;
   - `.type-cover` title "Wie gut passt die Umgebung zu dir?" / "How well does the neighbourhood suit you?";
   - lead text in white at 85 %: "Stelle zuerst ein, wie wichtig dir jede Kategorie ist, und wähle dann eine Wiener Haltestelle. Wir berechnen einen Score von 0 bis 100 für den Umkreis von 500 m." / "First set how important each category is to you, then pick a Vienna stop. We calculate a score from 0 to 100 for a 500 m radius."
3. `Ornaments.moserBand()`.
4. Three `StepCard`s, each with a 24 px wagner-700 square holding a white number:
   1. "Gewichtung einstellen" / "Set your weighting" — "Lege fest, was dir wichtig ist, oder wähle eine Vorlage." / "Decide what matters to you, or pick a template."
   2. "Haltestelle wählen" / "Choose a stop" — "Suche deinen Startpunkt unter allen Wiener Haltestellen." / "Find your starting point among all Vienna stops."
   3. "Score ansehen" / "See the score" — "Gesamtscore, Punkte je Kategorie und warum." / "Total score, points per category and why."
5. Primary button "Los geht's →" / "Let's go →", which opens `showWeights`. "Score-Duell" is not shown in R1.
6. `SourceFooter`.

- [ ] **Step 1:** implement.
- [ ] **Step 2: manual check** against `../design/Stadtbericht-Mockup.html` screen 1 (without the Vienna map, which is R2), at 1024×720 and 640×520:
  - the cards stack into one column when `:compact`;
  - hovering the primary button darkens it smoothly;
  - Tab reaches the button and shows a visible focus ring.
- [ ] **Step 3:** commit `Startseite im Stadtbericht-Stil`.

---

### Task 7: Gewichtung (Mockup 2) with live split bar

**Files:** modify `ui/page/WeightsPage.java`, `app.css`; create `ui/TemplateTile.java`, `ui/WeightPanel.java`, `ui/StackedSplitBar.java`; add keys `weights.*`.

**Interfaces:**
- `WeightPanel(Controller c, Runnable afterChange)`, shared with `ResultPage` in Task 8.
- `StackedSplitBar.update(Weights w)`:
  - animates each segment's width to its new share over 200 ms, instantly when reduced motion is on;
  - shows segment text ("Grün 20" / "Green 20") only when the segment is ≥ 12 %.

**Layout, top to bottom:**
1. Header:
   - overline "Gewichtung" / "Weighting" in gold-700;
   - h1 "Was ist dir wichtig?" / "What matters to you?";
   - hint "Eine Vorlage füllt nur die Regler vor – du kannst danach alles anpassen." / "A template only pre-fills the sliders – you can adjust everything afterwards."
2. Four `TemplateTile`s: `ToggleButton`s in one `ToggleGroup`, in `Template.values()` order.
   - Each tile shows the glyphs of its leading categories, its label and its description.
   - The selected tile has a 2 px wagner-700 border and `Glyphs.check()`; it is `controller.activeTemplate()`.
   - Clicking a tile calls `chooseTemplate`, animates the sliders over 320 ms, and never navigates.
3. `WeightPanel`: four rows of glyph, label, `Slider` (thumb in the category colour) and the value in %.
   - Every slider `valueProperty` change calls `changeWeight`, then `StackedSplitBar.update(controller.weights())`, then re-reads `activeTemplate()` for the tiles.
   - So the split bar and the tile selection follow live while dragging.
4. Below the sliders: the `StackedSplitBar` and the chip "✓ Summe 100 %" / "✓ Total 100 %".
5. When not `:wide`, the slider block sits in a `TitledPane` "Regler anpassen" / "Adjust sliders" whose title also shows `controller.weightsChip()`.
6. Buttons: text "Zurücksetzen" / "Reset" (`reset()`), and primary "Weiter →" / "Next →" (always enabled → `showSearch`).

- [ ] **Step 1:** implement.
- [ ] **Step 2: manual check:**
  - "Ausgewogen" is preselected on the first visit;
  - Student:in moves the sliders and the split bar to 20/40/30/10;
  - while dragging Grün, the split bar segments resize continuously, the other sliders follow, and the tile selection clears;
  - the arrow keys move between tiles;
  - at 640×520 the "Regler anpassen" title shows the chip;
- [ ] **Step 3:** commit `Gewichtung mit Vorlagen-Kacheln und Live-Aufteilungsbalken`.

---

### Task 8: Suche, "nicht gefunden", Score-Ansicht, Score 0 (Mockups 3–6)

**Files:** modify `ui/page/SearchPage.java`, `ui/page/ResultPage.java`, `app.css`; create `ui/RankedBars.java`, `ui/CategoryBar.java`, `ui/ZeroGroup.java`, `ui/WhySidecar.java`, `ui/ScoreHero.java`; add keys `search.*`, `result.*`.

**Interfaces:**
- `RankedBars(List<ResultPresentation.Row> rows, Texts t)`
- `ZeroGroup(List<Category> zeros, Texts t)`
- `WhySidecar(List<String> why, boolean openByDefault, Texts t)`
- `ScoreHero(String stopName, int total, String ratingText)`

**Search (Mockups 3/4):**
- A 52 px search field with `Glyphs.search()`; the suggestion popup shows at most 8 rows, with the matched part in bold.
- A chip with `controller.weightsChip()` and a text button "Ändern" / "Change" that goes back to the weights page.
- Primary button "Score berechnen" / "Calculate score": disabled until a stop is chosen, with the helper text "Wähle zuerst eine Haltestelle" / "Choose a stop first".
- When nothing matches:
  - the field gets class `error` (2 px status-error border) and `Glyphs.cross()`;
  - message "Keine Haltestelle gefunden. Prüfe die Schreibweise oder wähle einen ähnlichen Namen." / "No stop found. Check the spelling or pick a similar name.";
  - each `similar()` result becomes a button "Meintest du: {0}?" / "Did you mean: {0}?" that fills the field and selects the stop.

**Result (Mockups 5/6):** one `ScrollPane` with a 720 px column. `p = controller.present(controller.calculate())`. Top to bottom:
1. **`CoverBand`**, 280 px, night-950:
   - overline "HALTESTELLE" / "STOP" in gold-400;
   - the stop name in `.type-cover` with `setWrapText(true)`, never an ellipsis;
   - `ScoreHero`: the total in `.type-score-xl` plus "/ 100", and `p.ratingText()` with the rating word in gold-400.
2. **`Ornaments.quadratl()`.**
3. **Heading:** overline `"<template label> · g / k / o / s"`, h1 "So setzt sich dein Score zusammen" / "How your score is made up".
4. **`RankedBars(p.rows())`:**
   - rows are 28 px high;
   - the label column is 140 px (112 when `:compact`, with the counts wrapping under the bar);
   - track paper-200; fill `cat-*`, width = score %, opacity 0.4 when the weight is 0;
   - the right-hand label is `row.label()`.
5. **`ZeroGroup(p.zeros())`**, below a hairline:
   - overline `zero.title`;
   - each row is `zero.row`; for Spielen, `zero.spielenNote` is appended;
   - the link "Warum 0?" / "Why 0?" scrolls to the sidecar and opens it.
6. **`WhySidecar(p.why(), result.isEmpty())`** on paper-100:
   - title "Warum dieser Score?" / "Why this score?", or "Warum 0 Punkte?" / "Why 0 points?" when the result is empty;
   - caption "Gezählt wird im Umkreis von 500 m Luftlinie, nicht entlang von Wegen." / "Counted within 500 m as the crow flies, not along paths.";
   - open by default only when the result is empty.
7. **`WeightPanel`** for live re-weighting: every change recomputes `present(calculate())`. The bars animate over 200 ms and re-sort after a 150 ms pause.
8. **`Ornaments.doubleRule(new SourceFooter(c))`.**
9. **Actions:** text "Zurücksetzen" / "Reset"; primary "Andere Haltestelle wählen" / "Choose another stop".

No red anywhere on the zero screen; the "0" is in ink colour.

**Motion:**
- the total counts up over 400 ms, starting 100 ms after the cover;
- the bars grow with scaleX 0→1 from the left, 320 ms, 50 ms stagger, at most 4 rows;
- with reduced motion everything snaps to its final state;
- state is set before any animation starts, and no logic uses `setOnFinished`.

- [ ] **Step 1:** implement.
- [ ] **Step 2: manual checks** with real data:
  - Karlsplatz + Student:in → 97, "Sehr gut für Student:innen"; bars in the order Kultur, Öffi, Grün, Spielen; points sum to 97.
  - Bohattaweg + Familie → 0, "Keine Einrichtungen im Umkreis"; all four categories in the zero group; the sidecar is open; no red.
  - A stop with Kultur 0 → the Kultur row is in the zero group.
  - Grün weight 0 → the Grün bar is dimmed and says "zählt nicht".
  - "Karlplatzz" → error state with "Meintest du: Karlsplatz?".
  - "Triester Straße/Anton-Baumgartner-Straße" at 640×520 → the name wraps, no horizontal scrollbar.
  - Dragging a slider on the result page → bars and total update live.
  - "Animationen reduzieren" on → no count-up, no grow-in, no hover fade.
- [ ] **Step 3:** `./gradlew.bat test` green; `grep -rn "setStyle" src/main` empty.
- [ ] **Step 4:** commit `Suche und Score-Ansicht im Stadtbericht-Stil`.

---

### Task 9: Keyboard and accessibility pass

**Files:** modify pages and components as needed, `app.css`; add keys `a11y.*`.

- **Focus rings:** 2 px wagner-700 on paper; 3 px gold-400 with a 2 px offset on night-950.
- **`setAccessibleText`** from translated keys:
  - each `CategoryBar`: "{0} {1} Prozent, {2}, Gewicht {3} Prozent, {4} Punkte" / "{0} {1} percent, {2}, weight {3} percent, {4} points";
  - `ScoreHero`: "Score {0} von 100, {1}" / "Score {0} of 100, {1}".
- **Sizes:** buttons at least 44 px high, body text at least 14 px.

- [ ] **Step 1:** implement.
- [ ] **Step 2: manual check:**
  - keyboard only, from the start page to a Karlsplatz result, using Tab, Enter and the arrow keys;
  - Windows scaling 200 % at 640×520: no clipped text.
- [ ] **Step 3:** commit `Tastatur und Barrierefreiheit`.

---

### Task 10: Runs from a fresh clone on any team laptop

**Files:**
- Modify: `settings.gradle`, `.gitignore`, `README.md`.
- Add to git: the data files the app reads, plus `data/QUELLEN.md`.

**Changes:**
- **`settings.gradle`:** add `plugins { id 'org.gradle.toolchains.foojay-resolver-convention' version '<latest>' }`. Take the version from plugins.gradle.org and confirm Gradle 9 compatibility there. Gradle then downloads JDK 25 automatically when it is missing.
- **`.gitignore`:** replace `/data/` with ignore rules that keep only these files tracked:
  - `2026-12-07_wienerlinien-ogd-haltestellen.csv`
  - `2026-12-07_wienerlinien-ogd-version.csv`
  - the `.json` files ending in `_PARKINFOOGD`, `_SPIELPLATZPUNKTOGD`, `_MUSEUMOGD`, `_BUECHEREIOGD`, `_SEHENSWUERDIGOGD`, `_UNIVERSITAETOGD`, `_VOLKSHOCHSCHULEOGD`, `_MUSIKSINGSCHULEOGD`
  - `_BEZIRKSGRENZEOGD.json` (for R2)
  - `QUELLEN.md`
- **`README.md`** (German):
  - requirements: any JDK 17+ to start Gradle; JDK 25 and JavaFX are downloaded automatically;
  - commands: `./gradlew run` / `gradlew.bat run`, and `./gradlew test`;
  - data source and licence: CC BY 4.0, Stadt Wien – data.wien.gv.at, Wiener Linien; plus the data date.

- [ ] **Step 1:** implement.
- [ ] **Step 2: manual check:**
  - `git clone wp %TEMP%\wp-check`;
  - in the clone, `gradlew.bat run` starts the app with data;
  - `git -C %TEMP%\wp-check ls-files data` lists exactly the files above;
  - `du -sh` of those files is under 2 MB.
- [ ] **Step 3:** commit `Start aus frischem Klon: Toolchain-Download, Daten, README`.

---

### Task 11: Documentation (Russian) and final verification

**Files:** modify `../ERKLAERUNG.md` — new section "Редизайн Stadtbericht, R1".

Explain in Russian:
- the new classes and their roles: Rating, Texts, ResultPresentation, Theme, Breakpoints, Motion, Navigator, the pages and the ui components;
- how texts work (`Texts`, `messages_de.properties`) and the exact steps to add English later;
- the bar semantics (bar length = category score, points in the label) and largest-remainder rounding;
- the zero group;
- why there is no `setStyle`, and how the hover transitions work;
- the AtlantaFX rollback;
- the font licences (OFL);
- the Spielen glyph;
- the reduced-motion source used on JavaFX 27.0.1.1;
- how to run the app from a clone;
- what belongs to R2/R3 and to the later JPro web version.

- [ ] **Step 1:** write the section.
- [ ] **Step 2:**
  - `./gradlew.bat test` → `BUILD SUCCESSFUL`, test count = 46 + the new tests;
  - `grep -rn "setStyle" src/main` is empty;
  - `grep -rnE "^\s*(//|/\*|\*)" src/main/java src/test/java` shows no comments.
- [ ] **Step 3:** run `./gradlew.bat run` and walk the demo checklist:
  - Karlsplatz / Student:in = 97;
  - Bohattaweg = 0;
  - a stop with Kultur 0;
  - Grün weight 0;
  - window at 640×520;
  - reduced motion on;
  - keyboard-only path;
  - hover fades;
  - live split bar.
- [ ] **Step 4:** commit `Dokumentation R1 (ERKLAERUNG.md)`.
