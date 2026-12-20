package at.ac.hcw;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Set;

import org.junit.jupiter.api.Test;

class TextsTest {

    private final Texts de = Texts.of(Locale.GERMAN);

    @Test
    void barMiddleKeepsLeadingSpace() {
        assertEquals(" · 8 Parks · Gewicht 25 % → ", de.get("bar.middle", "8 Parks", 25));
    }

    @Test
    void stepIndicatorText() {
        assertEquals("Schritt 1 von 3", de.get("topbar.step", 1));
    }

    @Test
    void everyCategoryAndTemplateHasItsTexts() {
        Set<String> keys = Texts.keys(Locale.GERMAN);
        for (Category c : Category.values()) {
            assertTrue(keys.containsAll(List.of("category." + c, "category." + c + ".short", "count." + c + ".one", "count." + c + ".many")), c.name());
        }
        for (Template t : Template.values()) {
            assertTrue(keys.containsAll(List.of("template." + t, "template." + t + ".description", "audience." + t)), t.name());
        }
    }

    @Test
    void countsAndCategories() {
        assertEquals("1 Spielplatz", de.count(Category.SPIELEN, 1));
        assertEquals("4 Spielplätze", de.count(Category.SPIELEN, 4));
        assertEquals("14 Haltestellenpunkte", de.count(Category.OEFFI, 14));
        assertEquals("0 Orte", de.count(Category.KULTUR, 0));
        assertEquals("Kultur & Lernen", de.category(Category.KULTUR));
    }

    @Test
    void templatesAndAudiences() {
        assertEquals("Student:in", de.template(Template.STUDENT));
        assertEquals("je 25 %", de.templateDescription(Template.AUSGEWOGEN));
        assertEquals("Student:innen", de.audience(Template.STUDENT));
        assertEquals("", de.audience(Template.AUSGEWOGEN));
    }

    @Test
    void formatsArguments() {
        assertEquals("Sehr gut für Familien", de.get("rating.for", "Sehr gut", "Familien"));
    }

    @Test
    void localeWithoutBundleFallsBackToGerman() {
        assertEquals("Grün", Texts.of(Locale.ENGLISH).category(Category.GRUEN));
        assertEquals(Locale.GERMAN, Texts.of(Locale.ENGLISH).locale());
    }

    @Test
    void missingKeyThrows() {
        assertThrows(MissingResourceException.class, () -> de.get("nope"));
    }
}
