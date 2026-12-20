# R1.1 „Mockup-Treue“ Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Bring the R1 JavaFX app visually in line with `design/Stadtbericht-Mockup.html` (screens 1, 2, 5, 6) without adding R2 features, plus Olha's changes: cover in Wagner-Grün (Task 10), clickable wordmark (Task 11), no yellow focus frame (Task 12) and the Vienna map on the start cover pulled forward from R2 (Task 13).

## Stages (whole roadmap; this file is stage A)

| Stage | What | How |
|---|---|---|
| A — R1.1 „Mockup-Treue“ | Tasks 1–14 below, in order: footer → start page → step indicator → sliders → tiles → result cover → heading block → bars → why band → green cover → wordmark link → focus frames → cover map → final pass | this plan, `superpowers:executing-plans`, branch `mockup-treue`, merged into local `main` at the end |
| B — R2 | per-stop district, percentile, mini-map with 500 m circle, Plakat, 2–3-word descriptor, compare screen | separate brainstorming → plan after stage A; reuses `LatLon`, `MapProjection` and `CoverMap` from Task 13 |
| C — R3 | Score-Duell, Sammlung | separate plan after stage B |

**Architecture:** Same MVC + `Navigator` + pages + `ui/` components as R1. Changes are mostly layout and CSS. Small model additions (footer parts, rating word, result overline) are TDD'd; layout changes are checked with FX unit tests where cheap and with screenshots against the mockup.

**Tech Stack:** Java 25, Gradle 9.0 wrapper, JavaFX 27.0.1.1, AtlantaFX 3.0.0 PrimerLight, JUnit 5.

**Spec:** `../design/Stadtbericht-Mockup.html` (visual truth; CSS values are in its `<style>` block) and `../design/Council-Design-Document-EN.md`. The R1 plan `docs/superpowers/plans/2026-12-20-stadtbericht-r1.md` stays valid for everything not changed here.

## Global Constraints

- Local git only. Work on a new branch `mockup-treue` from `main`. **Never push** to any remote (`origin` = team repo, push disabled; `personal` remote also not without Olha's explicit request).
- No comments in code. Explanations go to `../ERKLAERUNG.md` (Russian), new section 11.
- No `setStyle` for visual values; all sizes and colours in `src/main/resources/at/ac/hcw/app.css`.
- All UI text in `src/main/resources/at/ac/hcw/i18n/messages_de.properties`, read via `Texts`. German only.
- TDD for model logic; the 77 existing tests stay green (update assertions only where this plan changes a format on purpose).
- Default window 1024×720, minimum 640×520; `:compact` (w < 760 or h < 600) and `:wide` keep working.
- Out of scope (R2/R3): „Am nächsten“ list of nearest places, district in the overline, percentile line, 2–3-word chip, mini-map, compare button, duel button, English.
- Mockup CSS values to copy: content column max 928 px with 48 px side padding; start cover 400 px high, h1 52 px Source Serif 700 (max 720 px wide), lead 18 px (max 600 px); step card title 20 px serif 600, text 14 px; tile padding 16, title 18 px serif 600, text 13 px; slider rail 6 px, thumb 20 px with 2 px white ring and 1 px muted outline; slider grid 170 px | 1fr | 60 px, value bold right-aligned; bar row 170 px | 1fr | 330 px, gap 14, track 28 px; why band background `paper1` (#F3F1EF), title 22 px serif; footer 12 px, two parts left/right.

## Review Focus

1. Very long stop names (e.g. „Wien Floridsdorf Bahnhof/Franz-Jonas-Platz“) in the 48/52 px cover at 1024 and at 640 px — must wrap, never cut.
2. Compact window 640×520 — the bar row must not squeeze the value text into „…“; value moves under the bar.
3. Own weighting (no template) — result overline must read „EIGENE GEWICHTUNG · …“, not „VORLAGE …“.
4. Score 0 stop (Bohattaweg) — rating line has no bold word, the cover text stays white, no empty gold fragment.
5. Reduced motion on — slider fill must follow the thumb instantly, also during template morph.

---

### Task 1: Footer in two parts, German date

**Files:**
- Modify: `src/main/java/at/ac/hcw/Controller.java`, `src/main/java/at/ac/hcw/ui/SourceFooter.java`, `messages_de.properties`, `app.css`
- Test: `src/test/java/at/ac/hcw/ControllerTest.java`

**Interfaces:**
- Produces: `String Controller.footerSource()`, `String Controller.footerDisclaimer()`. `footer()` is removed (update every caller: `SourceFooter`, `ResultPage`).

- [ ] **Step 1: Replace test `footerContainsSourceDateAndDisclaimer`**

```java
@Test
void footerIsSplitIntoSourceAndDisclaimer() {
    assertEquals("Datenquelle: Stadt Wien – data.wien.gv.at, Wiener Linien · CC BY 4.0 · Stand 07.12.2026",
            controller.footerSource());
    assertEquals("Kein offizielles Angebot der Stadt Wien", controller.footerDisclaimer());
}
```

- [ ] **Step 2: Run** `.\gradlew.bat test --tests at.ac.hcw.ControllerTest` — Expected: FAIL (methods missing).
- [ ] **Step 3: Implement.** Keys `footer.source=Datenquelle: Stadt Wien – data.wien.gv.at, Wiener Linien · CC BY 4.0 · Stand {0}` and `footer.disclaimer=Kein offizielles Angebot der Stadt Wien`; delete key `footer`. Format `model.dataVersion()` (ISO `2026-12-07`) as `dd.MM.yyyy` with `DateTimeFormatter`; if it does not parse, show it unchanged.
- [ ] **Step 4: `SourceFooter`** becomes a VBox of: HBox(source caption, spacer, disclaimer caption) and below it the existing reduce-motion checkbox. Same class `footer`.
- [ ] **Step 5: Run full suite** `.\gradlew.bat test` — Expected: all green (TextKeysTest catches leftover `footer` key use).
- [ ] **Step 6: Commit** `git commit -m "Fußzeile zweiteilig, Datum deutsch"`

### Task 2: Wider column and start page as in mockup screen 1

**Files:**
- Modify: `app.css`, `src/main/java/at/ac/hcw/ui/page/WelcomePage.java`, `src/main/java/at/ac/hcw/ui/StepCard.java` (only style classes if needed)

**Interfaces:**
- Consumes: Task 1 `SourceFooter`.

- [ ] **Step 1: CSS.** `.column` max width 928 px (padding unchanged 0 48 / compact 0 24). `.cover-start`: pref/min height 400 px, content vertically centred; `.cover-start .type-cover` 52 px (compact stays 32 px) with label max width 720 px; `.cover-start .lead` max width 600 px. Step card title 20 px serif 600 (new class `step-title`), text 14 px.
- [ ] **Step 2: `WelcomePage`.** Remove the `TopBar` (mockup screen 1 starts with the cover). CTA row = `Ui.row(16, start, Ui.spacer(), handbookLink)`; the handbook link toggles the manual card below the row as today. Step grid stays 3 equal columns, gap 24, now spanning the 928 px column.
- [ ] **Step 3: Run** `.\gradlew.bat test` — Expected: all green.
- [ ] **Step 4: Visual check.** Start with `.\gradlew.bat run -Dprism.order=sw` (screenshots need software rendering), compare with mockup screen 1 at 1024×720 and 640×520: cover height, h1 on two lines, cards fill the width, Handbuch at the right of the button row.
- [ ] **Step 5: Commit** `git commit -m "Startseite wie Mockup 1"`

### Task 3: Step indicator in the top bar

**Files:**
- Modify: `TopBar.java`, `WeightsPage.java`, `SearchPage.java`, `messages_de.properties`
- Test: `src/test/java/at/ac/hcw/TextsTest.java`

**Interfaces:**
- Produces: `TopBar TopBar.withStep(String text)` — muted caption on the right (class `step-indicator`), before any actions.

- [ ] **Step 1: Test** `stepIndicatorText`: `assertEquals("Schritt 1 von 3", texts.get("topbar.step", 1))`.
- [ ] **Step 2: Run** `.\gradlew.bat test --tests at.ac.hcw.TextsTest` — Expected: FAIL (missing key).
- [ ] **Step 3: Implement** key `topbar.step=Schritt {0} von 3`, `withStep`, weights page step 1, search page step 2. Result page has no top bar (Task 6).
- [ ] **Step 4: Run full suite** — Expected: green.
- [ ] **Step 5: Commit** `git commit -m "Schrittanzeige in der Kopfzeile"`

### Task 4: Sliders with coloured fill

**Files:**
- Create: `src/main/java/at/ac/hcw/ui/FilledSlider.java`
- Modify: `WeightPanel.java`, `app.css`
- Test: `src/test/java/at/ac/hcw/ui/FilledSliderTest.java`

**Interfaces:**
- Produces: `final class FilledSlider extends StackPane` with `FilledSlider(Category category, double value)`, `Slider slider()`, package-private `double fillFraction()`. Children: rail `Region` (class `slider-rail`), fill `Region` (classes `slider-fill`, `cat-<name>`), the `Slider` on top with transparent track. Fill width = rail width × value / 100, recomputed in `layoutChildren`, so it follows the thumb also during the morph timeline.

- [ ] **Step 1: Test**

```java
@Test
void fillFollowsValue() {
    FilledSlider s = FxTestSupport.onFx(() -> new FilledSlider(Category.GRUEN, 20));
    assertEquals(0.20, s.fillFraction(), 1e-9);
    FxTestSupport.onFx(() -> { s.slider().setValue(65); return null; });
    assertEquals(0.65, s.fillFraction(), 1e-9);
}
```
(Use the existing helper in `FxTestSupport`; add an `onFx` callable helper there if it has none.)

- [ ] **Step 2: Run** `.\gradlew.bat test --tests at.ac.hcw.ui.FilledSliderTest` — Expected: FAIL (class missing).
- [ ] **Step 3: Implement** `FilledSlider`; `WeightPanel` uses `filled.slider()` wherever it used the `Slider` (map type stays `Slider`), puts `FilledSlider` in the grid. Value column 60 px, label bold (`type-label` + new class `value-strong`), right-aligned.
- [ ] **Step 4: CSS** rail 6 px high, radius 3, colour `track`; fill same height and radius in category colour; `.filled-slider .slider .track` transparent; thumb 20 px, category colour, effect/border as mockup (`2 px white ring, 1 px muted outline`). Row vgap so rows are ~38 px apart (mockup padding 9 px).
- [ ] **Step 5: Run full suite** — Expected: green. Visual check of weights page vs mockup screen 2, including drag and template switch with „Animationen reduzieren“ on and off.
- [ ] **Step 6: Commit** `git commit -m "Regler mit farbiger Füllung wie im Mockup"`

### Task 5: Template tiles as in mockup

**Files:**
- Modify: `app.css` (only)

- [ ] **Step 1:** `.tile` padding 16; `.tile .tile-title` 18 px serif 600; description 13 px, colour `sec`; gap between icons 4 px. Keep wrapping on (no ellipsis).
- [ ] **Step 2: Visual check** at 1024×720 and 640×520: „Ruhesuchende:r“ and „Viel Grün, wenig Trubel“ fully visible; if the title would cut at compact width, set compact title to 16 px.
- [ ] **Step 3: Run full suite**, commit `git commit -m "Vorlagen-Kacheln wie im Mockup"`

### Task 6: Result cover — no top bar, rating word bold gold

**Files:**
- Modify: `ResultPresentation.java`, `ScoreHero.java`, `ResultPage.java`, `app.css`
- Test: `src/test/java/at/ac/hcw/ResultPresentationTest.java`

**Interfaces:**
- Produces: `ResultPresentation` gets component `String ratingWord` (second, after `ratingText`); `ratingText` keeps the full sentence for accessibility. Empty result: `ratingWord = ""`. `ScoreHero(int total, String ratingWord, String ratingText, Texts texts)` and `update(int, String, String)`.

- [ ] **Step 1: Tests**

```java
@Test
void ratingWordIsSeparate() {
    ResultPresentation p = ResultPresentation.of(karlsplatz(STUDENT_WEIGHTS), STUDENT_WEIGHTS, Template.STUDENT, DE);
    assertEquals("Sehr gut", p.ratingWord());
    assertEquals("Sehr gut für Student:innen", p.ratingText());
}

@Test
void emptyResultHasNoRatingWord() {
    ResultPresentation p = ResultPresentation.of(emptyResult(), Weights.balanced(), Template.AUSGEWOGEN, DE);
    assertEquals("", p.ratingWord());
    assertEquals("Keine Einrichtungen im Umkreis", p.ratingText());
}
```
(Reuse the fixtures/helpers already in the test class; names above may need adapting to them.)

- [ ] **Step 2: Run** `.\gradlew.bat test --tests at.ac.hcw.ResultPresentationTest` — Expected: FAIL (no `ratingWord`).
- [ ] **Step 3: Implement.** `ScoreHero` shows a `TextFlow`: bold gold `Text(ratingWord)` + white `Text(rest)` where rest = `ratingText` minus the leading `ratingWord`; for an empty word only the white text. 18 px (`type-lead`).
- [ ] **Step 4: `ResultPage`:** remove `TopBar`. Cover overline stays „HALTESTELLE“. Name 48 px (cover-result), zero cover name 40 px (`.score-zero .type-cover`).
- [ ] **Step 5: Run full suite**, visual check Karlsplatz and Bohattaweg vs mockup screens 5 and 6.
- [ ] **Step 6: Commit** `git commit -m "Score-Kopf wie im Mockup"`

### Task 7: Centred heading block with „Vorlage …“ overline

**Files:**
- Modify: `Controller.java`, `ResultPage.java`, `messages_de.properties`, `app.css`
- Test: `ControllerTest.java`

**Interfaces:**
- Produces: `String Controller.resultOverline()`. `weightsChip()` changes its number format to spaced slashes.

- [ ] **Step 1: Tests** (update `chipShowsActiveTemplateAndWeights` / `chipForOwnWeighting` to the new format and add):

```java
@Test
void resultOverlineNamesTemplate() {
    controller.applyTemplate(Template.STUDENT);
    assertEquals("Vorlage Student:in · 20 / 40 / 30 / 10", controller.resultOverline());
}

@Test
void resultOverlineForOwnWeighting() {
    controller.changeWeight(Category.GRUEN, 40);
    assertTrue(controller.resultOverline().startsWith("Eigene Gewichtung · 40 / "));
}
```
(Use the controller's actual method names for applying a template / changing a weight.)

- [ ] **Step 2: Run** `ControllerTest` — Expected: FAIL.
- [ ] **Step 3: Implement** key `result.overlineTemplate=Vorlage {0}`; numbers joined with `" / "`; adjusted template keeps „(angepasst)“.
- [ ] **Step 4: `ResultPage`:** quadratl ornament, overline (upper-case) and `result.title` (h1 32 px) centred in the column; bars stay left-aligned. Today both labels sit left inside `Page.column` (Olha saw „AUSGEWOGEN · 25/25/25/25“ shifted left). Put quadratl, overline and title into their own `VBox` (class `result-heading`, `Pos.TOP_CENTER`, spacing 8); each label `setMaxWidth(Double.MAX_VALUE)` with CSS `-fx-alignment: center; -fx-text-alignment: center`, so long titles wrap centred too. Also keep the live update of the overline text when sliders move (today `weighting.setText(...)`, now `resultOverline()`).
- [ ] **Step 4a: Test** in a new `src/test/java/at/ac/hcw/ui/page/ResultHeadingTest.java` or by screenshot if building `ResultPage` in a test needs the full controller: at 1024×720 the overline's centre x equals the column's centre x ± 2 px.
- [ ] **Step 5: Run full suite**, commit `git commit -m "Überschriftenblock zentriert mit Vorlage"`

### Task 8: Bar rows in one line

**Files:**
- Modify: `CategoryBar.java`, `RankedBars.java`, `ResultPage.java`, `messages_de.properties`, `app.css`
- Test: `src/test/java/at/ac/hcw/ui/RankedBarsTest.java` (or new `CategoryBarTest.java`)

**Interfaces:**
- Produces: `void CategoryBar.setCompact(boolean)`, `void RankedBars.setCompact(boolean)`. Wide: grid columns 170 | grow | 330, value in row 0 col 2. Compact: value in row 1 col 1 (today's layout).
- Value is a `TextFlow`: bold `"{score} %"`, normal `" · {count} · Gewicht {weight} % → "`, bold `"{points} Pkt"`. New keys `bar.middle= · {0} · Gewicht {1} % → ` and `bar.points={0} Pkt`; `bar.label` stays for the accessible text and the not-counted case.

- [ ] **Step 1: Test**

```java
@Test
void valueMovesUnderBarWhenCompact() {
    CategoryBar bar = FxTestSupport.onFx(() -> new CategoryBar(row(Category.GRUEN, 75, 6, 55, 41), DE_TEXTS));
    assertEquals(2, GridPane.getColumnIndex(bar.valueNode()));
    FxTestSupport.onFx(() -> { bar.setCompact(true); return null; });
    assertEquals(1, GridPane.getColumnIndex(bar.valueNode()));
    assertEquals(1, GridPane.getRowIndex(bar.valueNode()));
}
```
(`valueNode()` package-private accessor.)

- [ ] **Step 2: Run** — Expected: FAIL.
- [ ] **Step 3: Implement**; `ResultPage` calls `bars.setCompact(...)` from the existing `Breakpoints` compact state and its listener.
- [ ] **Step 4: Run full suite**; visual check at 1024 and 640 px.
- [ ] **Step 5: Commit** `git commit -m "Balkenzeilen einzeilig wie im Mockup"`

### Task 9: Open „Warum“ band, collapsed weight panel, actions row

**Files:**
- Modify: `WhySidecar.java`, `ZeroGroup.java` (callback only), `ResultPage.java`, `app.css`

**Interfaces:**
- Produces: `WhySidecar extends VBox` (no longer `TitledPane`): title (22 px serif, class `title`), sentences, radius caption. `setExpanded` is removed; the „Warum 0?“ links only scroll to the band.

- [ ] **Step 1: Implement** `WhySidecar` as open block; band (`sidecar-box`) full width, background `paper1`, padding 24 48 (compact 16 24).
- [ ] **Step 2: Weight panel** goes into a `TitledPane` „Gewichtung anpassen“ (class `slider-disclosure`), collapsed by default. Page order: bars + zero group → why band → disclosure → source block (double gold rule) → actions row.
- [ ] **Step 3: Actions row**: `Zurücksetzen` text link left, spacer, primary „Andere Haltestelle wählen“ right. Zero result: only the primary button (mockup 6).
- [ ] **Step 4: Run full suite**; keyboard path check: Tab reaches „Warum 0?“, the disclosure and both buttons; Enter on „Warum 0?“ scrolls.
- [ ] **Step 5: Commit** `git commit -m "Warum-Block offen, Gewichtung einklappbar"`

### Task 10: Cover in Wagner-Grün (Olha's decision 2026-12-20)

Deliberate deviation from the mockup: the dark cover is Wagner-Grün `#1F4D3F` instead of Nacht `#14211C` (Olha found Nacht too close to black). Nacht stays as a token for the R3 Duell.

**Files:**
- Modify: `app.css`
- Test: `src/test/java/at/ac/hcw/ui/ThemeTest.java` (or a new `CoverColourTest` if ThemeTest has no CSS helper)

- [ ] **Step 1: Test.** Load a `Region` with style class `cover` into a scene with `app.css` applied (use `FxTestSupport`), call `applyCss()`, assert its background fill equals `Color.web("#1F4D3F")`.
- [ ] **Step 2: Run** the test — Expected: FAIL (fill is `#14211C`).
- [ ] **Step 3: Implement** new token `cover-bg: wagner-700;` in `.root`; `.cover` uses `cover-bg`. Do not change `night-950` itself.
- [ ] **Step 4: Moser band.** The band under the cover alternates `wagner-700` / paper, so its green squares now touch a green cover and the top edge disappears. Fix: give `.moser-band` a 2 px `gold-500` top line (`-fx-border-color: gold-500 transparent transparent transparent; -fx-border-width: 2 0 0 0`). Visually check start page and result cover.
- [ ] **Step 5: Contrast check** (write the numbers into the ledger): white text on `#1F4D3F` ≈ 9.6 : 1, gold-400 `#E6C828` overline on `#1F4D3F` ≈ 5.8 : 1 (gold-500 only as ornament, 4.0 : 1) — both pass WCAG AA. The primary button on the cover (if any) is `wagner-700` on `wagner-700`: give buttons placed inside `.cover` a 2 px white border so they stay visible.
- [ ] **Step 6: Run full suite**, screenshots of start, result (Karlsplatz) and score 0 (Bohattaweg) at 1024×720; pixel at the cover centre must read `#1F4D3F`.
- [ ] **Step 7: Commit** `git commit -m "Cover in Wagner-Grün"`

### Task 11: Wordmark „ADRESS-SCORE WIEN“ in the top bar leads home

**Files:**
- Modify: `TopBar.java`, `WeightsPage.java`, `SearchPage.java`, `ErrorPage.java` (stays non-clickable), `messages_de.properties`, `app.css`
- Test: `src/test/java/at/ac/hcw/ui/TopBarTest.java` (new)

**Interfaces:**
- Produces: `TopBar.withHome(Runnable onHome)` — turns the wordmark into a focusable link (`Hyperlink` or focusable Label with class `wordmark-link`); mouse click and Enter/Space call `onHome`. Accessible text from key `topbar.home=Zur Startseite`. Package-private `Node wordmarkNode()` for the test.
- Without `withHome` (ErrorPage, loading) the wordmark stays plain text.

- [ ] **Step 1: Test**

```java
@Test
void wordmarkCallsHome() {
    AtomicInteger calls = new AtomicInteger();
    TopBar bar = FxTestSupport.onFx(() -> new TopBar("ADRESS-SCORE WIEN").withHome(calls::incrementAndGet));
    FxTestSupport.onFx(() -> { ((javafx.scene.control.ButtonBase) bar.wordmarkNode()).fire(); return null; });
    assertEquals(1, calls.get());
    assertTrue(bar.wordmarkNode().isFocusTraversable());
}
```
(If a Label is used instead of a `ButtonBase`, fire a `MouseEvent.MOUSE_CLICKED` instead and adapt the cast.)

- [ ] **Step 2: Run** `.\gradlew.bat test --tests at.ac.hcw.ui.TopBarTest` — Expected: FAIL.
- [ ] **Step 3: Implement.** `WeightsPage` and `SearchPage` call `.withHome(navigator::showWelcome)`. Going home keeps the current weights and selected stop in the controller (no reset). Same look as today (`wordmark` font, colour `ink-900`), hand cursor, underline on hover and focus ring on keyboard focus; no blue default `Hyperlink` colour, no visited state.
- [ ] **Step 4: Run full suite**; manual check: click on the wordmark on weights and search page opens the start page; Tab reaches it first, Enter works.
- [ ] **Step 5: Commit** `git commit -m "Wortmarke führt zur Startseite"`

### Task 12: No yellow frame around the score

Cause: `ScoreHero` is focus-traversable, gets the initial focus when the result page opens, and `.cover .score-hero:focused` draws a 3 px gold-400 border. Olha does not want it. Decision: the score is not a focus stop; keyboard rings elsewhere show only for keyboard focus.

**Files:**
- Modify: `src/main/java/at/ac/hcw/ui/ScoreHero.java`, `app.css`
- Test: `src/test/java/at/ac/hcw/ui/ScoreHeroTest.java` (new)

- [ ] **Step 1: Test** `scoreIsNotAFocusStop`: build `ScoreHero` on the FX thread, `new ScoreHero(49, "Mittel", texts)` → `assertFalse(hero.isFocusTraversable())` and `assertEquals("Score 49 von 100, Mittel", hero.getAccessibleText())` (key `a11y.score`). After Task 6 the constructor also takes `ratingWord`; pass `"Mittel"` for both.
- [ ] **Step 2: Run** — Expected: FAIL.
- [ ] **Step 3: Implement.** Remove `setFocusTraversable(true)`; keep `setAccessibleText`, add `setAccessibleRole(AccessibleRole.TEXT)`. Delete the CSS rules `.score-hero:focused` and `.cover .score-hero:focused`.
- [ ] **Step 4: Mouse vs keyboard rings.** In `app.css` change the custom focus rules for `.category-bar`, `.tile`, `.btn-primary`, `.btn-secondary`, `.btn-text`, `.wordmark-link` from `:focused` to `:focus-visible` (JavaFX ≥ 19), so opening a page or clicking draws no frame, while Tab still shows one.
- [ ] **Step 5: Run full suite**; manual check: open Karlsplatz by mouse → no frame anywhere on the cover or first bar; press Tab → ring appears on the first focusable control.
- [ ] **Step 6: Commit** `git commit -m "Kein Fokusrahmen um den Score"`

### Task 13: Vienna map on the start cover (from mockup screen 1, pulled forward from R2)

Mockup screen 1 has a background map in the cover: the 23 district outlines and one dot per stop, the whole city fitted to 88 % of the cover height and centred at 72 % of its width. It was cut from R1 as "R2". This task builds only that picture; per-stop districts, mini-map and Plakat stay in stage B and will reuse the pieces below.

**Files:**
- Create: `src/main/java/at/ac/hcw/LatLon.java`, `src/main/java/at/ac/hcw/MapProjection.java`, `src/main/java/at/ac/hcw/ui/CoverMap.java`
- Modify: `DataLoader.java`, `Model.java`, `Controller.java`, `ui/CoverBand.java`, `ui/page/WelcomePage.java`, `app.css`
- Test: `src/test/java/at/ac/hcw/MapProjectionTest.java` (new), `DataLoaderTest.java`, `RealDataTest.java`

**Interfaces:**
- Produces: `record LatLon(double lat, double lon)`.
- `List<List<LatLon>> DataLoader.loadOutlines(Path geoJson)` — outer ring of every `Polygon` (and of every part of a `MultiPolygon`); GeoJSON order is `[lon, lat]`.
- `Model`: file suffix `_BEZIRKSGRENZEOGD.json`, loaded in `load`; `List<List<LatLon>> districtOutlines()`. File missing → empty list and one WARNING; the app still starts.
- `Controller.districtOutlines()` and `List<Stop> Controller.stops()` (delegate to `Model`).
- `final class MapProjection` (no JavaFX): `static MapProjection fit(List<List<LatLon>> outlines, double width, double height)`; `double x(LatLon p)`, `double y(LatLon p)`. Rule copied from the mockup generator: `k = cos(48.2°)`; `scale = min(0.5·width / (lonSpan·k), 0.88·height / latSpan)`; `x = 0.72·width + (lon − lonCentre)·k·scale`; `y = height/2 − (lat − latCentre)·scale`.
- `final class CoverMap extends Pane`: `CoverMap(List<List<LatLon>> outlines, List<Stop> stops)`; on every size change it rebuilds its children: one `SVGPath` per district (class `map-district`, points closer than 1 px to the previous kept point are dropped) and one `Circle` r 1.3 per stop (class `map-stop`). Style class `cover-map`, `setMouseTransparent(true)`, not focus-traversable, no accessible text. Empty outlines → draws nothing.
- `CoverBand withBackground(Node background)`: adds `background` as an unmanaged first child, sized to the band's full bounds in `layoutChildren`, band clipped to its bounds.

- [ ] **Step 1: Tests** in `MapProjectionTest`, with a square outline `(48.1,16.2)…(48.3,16.5)`: the centre of the bounds maps to `(0.72·1024, 200)` for `fit(…, 1024, 400)`; a point with higher lat has a smaller y (north up); every corner lies inside `0…1024 × 0…400`.
- [ ] **Step 2: Test** in `DataLoaderTest` with a two-feature GeoJSON string (one `Polygon`, one `MultiPolygon` with two parts) → 3 outlines, first point of the first outline equals `new LatLon(lat, lon)` with lat/lon swapped from the JSON. In `RealDataTest`: the real file gives 23 outlines, each with ≥ 3 points.
- [ ] **Step 3: Run** these tests — Expected: FAIL (classes/methods missing).
- [ ] **Step 4: Implement** `LatLon`, `MapProjection`, `DataLoader.loadOutlines`, `Model`/`Controller` accessors.
- [ ] **Step 5: Run** — Expected: PASS, full suite green.
- [ ] **Step 6: Implement** `CoverMap`, `CoverBand.withBackground`, and in `WelcomePage` `new CoverBand(...).withBackground(new CoverMap(controller.districtOutlines(), controller.stops()))`. CSS (on the green cover from Task 10): `.map-district { -fx-fill: rgba(20,33,28,0.30); -fx-stroke: rgba(201,162,39,0.55); -fx-stroke-width: 1; }` (night-950 at 30 %, gold-500 at 55 %), `.map-stop { -fx-fill: rgba(230,200,40,0.55); }` (gold-400 at 55 %). `.root:compact .cover-map { visibility: hidden; }` so text never sits on the map in a narrow window.
- [ ] **Step 7: Visual check** at 1024×720 against mockup screen 1: city on the right, text on the left stays readable, no lag when resizing the window; at 640×520 no map. Window resize 20× quickly: no exception in the log.
- [ ] **Step 8: Commit** `git commit -m "Wien-Karte im Titelband der Startseite"`

### Task 14: Final visual pass and docs

- [ ] **Step 1:** Screenshots (`-Dprism.order=sw`) of start, weights, search, Karlsplatz (Student:in), Bohattaweg, at 1024×720 and 640×520; compare side by side with mockup screens 1, 2, 5, 6; fix CSS deviations found (the green cover from Task 10 and the missing duel button are intended, not deviations).
- [ ] **Step 2:** Review Focus items 1–5 checked by hand; note results in the ledger.
- [ ] **Step 3:** `../ERKLAERUNG.md` section 11 (Russian): what changed vs R1 and why (mockup fidelity), what stays R2.
- [ ] **Step 4:** `.\gradlew.bat test` — Expected: all green; commit `git commit -m "R1.1 Mockup-Treue: Abschluss"`.
