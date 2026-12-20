package at.ac.hcw.ui;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.util.Duration;

public final class Motion {

    public static final String PROPERTY = "wp.reducedMotion";

    private static final BooleanProperty APP_TOGGLE = new SimpleBooleanProperty(false);
    private static final BooleanProperty REDUCED =
            new SimpleBooleanProperty(decide(false, false, System.getProperty(PROPERTY)));

    private Motion() {
    }

    public static boolean decide(boolean osReduced, boolean appToggle, String systemProperty) {
        return osReduced || appToggle || Boolean.parseBoolean(systemProperty);
    }

    public static void init() {
        Platform.Preferences preferences = Platform.getPreferences();
        Runnable update = () -> REDUCED.set(
                decide(preferences.isReducedMotion(), APP_TOGGLE.get(), System.getProperty(PROPERTY)));
        preferences.reducedMotionProperty().addListener(o -> update.run());
        APP_TOGGLE.addListener(o -> update.run());
        update.run();
    }

    public static BooleanProperty appToggleProperty() {
        return APP_TOGGLE;
    }

    public static ReadOnlyBooleanProperty reducedProperty() {
        return REDUCED;
    }

    public static boolean reduced() {
        return REDUCED.get();
    }

    public static Duration duration(double millis) {
        return reduced() ? Duration.ZERO : Duration.millis(millis);
    }
}
