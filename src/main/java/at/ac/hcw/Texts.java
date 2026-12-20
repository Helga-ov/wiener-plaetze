package at.ac.hcw;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.Set;

public final class Texts {

    private static final String BUNDLE = "at.ac.hcw.i18n.messages";
    private static final Locale DEFAULT = Locale.GERMAN;
    private static final ResourceBundle.Control NO_FALLBACK =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private final ResourceBundle bundle;

    private Texts(ResourceBundle bundle) {
        this.bundle = bundle;
    }

    public static Texts of(Locale locale) {
        return new Texts(bundle(locale));
    }

    public static Set<String> keys(Locale locale) {
        return bundle(locale).keySet();
    }

    private static ResourceBundle bundle(Locale locale) {
        try {
            ResourceBundle found = ResourceBundle.getBundle(BUNDLE, locale, NO_FALLBACK);
            if (found.getLocale().getLanguage().equals(locale.getLanguage())) {
                return found;
            }
        } catch (MissingResourceException e) {
            if (locale.getLanguage().equals(DEFAULT.getLanguage())) {
                throw e;
            }
        }
        return ResourceBundle.getBundle(BUNDLE, DEFAULT, NO_FALLBACK);
    }

    public Locale locale() {
        return bundle.getLocale();
    }

    public String get(String key, Object... args) {
        String pattern = bundle.getString(key);
        return args.length == 0 ? pattern : new MessageFormat(pattern, locale()).format(args);
    }

    public String category(Category category) {
        return get("category." + category.name());
    }

    public String count(Category category, int n) {
        return get("count." + category.name() + (n == 1 ? ".one" : ".many"), n);
    }

    public String template(Template template) {
        return get("template." + template.name());
    }

    public String templateDescription(Template template) {
        return get("template." + template.name() + ".description");
    }

    public String audience(Template template) {
        return get("audience." + template.name());
    }
}
