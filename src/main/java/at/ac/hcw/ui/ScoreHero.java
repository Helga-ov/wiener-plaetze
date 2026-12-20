package at.ac.hcw.ui;

import at.ac.hcw.Texts;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class ScoreHero extends VBox {

    private final Label score = Ui.text("0", "type-score-xl", "score-number");
    private final Label rating = Ui.text("", "type-lead", "accent");
    private final Texts texts;
    private int shown;

    public ScoreHero(int total, String ratingText, Texts texts) {
        super(4);
        this.texts = texts;
        getStyleClass().add("score-hero");
        HBox line = new HBox(10, score, Ui.text("/ 100", "type-lead", "lead"));
        line.setAlignment(Pos.BASELINE_LEFT);
        getChildren().addAll(line, rating);
        setFocusTraversable(true);
        Anim.countUp(score, 0, total, 400, 100);
        set(total, ratingText);
    }

    public void update(int total, String ratingText) {
        Anim.countUp(score, shown, total, 200, 0);
        set(total, ratingText);
    }

    private void set(int total, String ratingText) {
        shown = total;
        rating.setText(ratingText);
        setAccessibleText(texts.get("a11y.score", total, ratingText));
    }
}
