package at.ac.hcw.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

public final class Anim {

    public static final Interpolator ENTER = Interpolator.SPLINE(0, 0, 0.2, 1);
    private static final String COUNT_UP = "anim.countUp";

    public static final Interpolator STANDARD = Interpolator.SPLINE(0.4, 0, 0.2, 1);

    private Anim() {
    }

    public static void countUp(Label label, int from, int to, double millis, double delayMillis) {
        if (label.getProperties().get(COUNT_UP) instanceof Timeline running) {
            running.stop();
        }
        label.setText(String.valueOf(to));
        if (Motion.reduced() || from == to) {
            return;
        }
        IntegerProperty value = new SimpleIntegerProperty(from);
        value.addListener((o, old, now) -> label.setText(String.valueOf(now.intValue())));
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(value, from)),
                new KeyFrame(Duration.millis(millis), new KeyValue(value, to, ENTER)));
        timeline.setDelay(Duration.millis(delayMillis));
        label.getProperties().put(COUNT_UP, timeline);
        label.setText(String.valueOf(from));
        timeline.play();
    }

    public static void growIn(Node node, int index) {
        if (Motion.reduced()) {
            return;
        }
        Scale scale = new Scale(0, 1, 0, 0);
        node.getTransforms().add(scale);
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(scale.xProperty(), 0)),
                new KeyFrame(Duration.millis(320), new KeyValue(scale.xProperty(), 1, ENTER)));
        timeline.setDelay(Duration.millis(50.0 * Math.min(index, 3)));
        timeline.setOnFinished(e -> node.getTransforms().remove(scale));
        timeline.play();
    }

    public static void fadeIn(Node node, double millis) {
        if (Motion.reduced()) {
            node.setOpacity(1);
            return;
        }
        node.setOpacity(0);
        new Timeline(new KeyFrame(Duration.millis(millis), new KeyValue(node.opacityProperty(), 1, ENTER))).play();
    }
}
