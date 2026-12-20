package at.ac.hcw.ui;

import at.ac.hcw.Texts;
import javafx.geometry.Pos;
import javafx.scene.AccessibleRole;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public final class ScoreHero extends VBox {

    private final Label score = Ui.text("0", "type-score-xl", "score-number");
    private final Text ratingWord = new Text();
    private final Text ratingRest = new Text();
    private final TextFlow rating = new TextFlow(ratingWord, ratingRest);
    private final Texts texts;
    private int shown;

    public ScoreHero(int total, String ratingWord, String ratingText, Texts texts) {
        super(4);
        this.texts = texts;
        getStyleClass().add("score-hero");
        HBox line = new HBox(10, score, Ui.text("/ 100", "type-lead", "lead"));
        line.setAlignment(Pos.BASELINE_LEFT);
        rating.getStyleClass().add("rating-line");
        this.ratingWord.getStyleClass().addAll("rating-word");
        ratingRest.getStyleClass().addAll("rating-rest");
        getChildren().addAll(line, rating);
        setAccessibleRole(AccessibleRole.TEXT);
        Anim.countUp(score, 0, total, 400, 100);
        set(total, ratingWord, ratingText);
    }

    public void update(int total, String ratingWord, String ratingText) {
        Anim.countUp(score, shown, total, 200, 0);
        set(total, ratingWord, ratingText);
    }

    private void set(int total, String word, String ratingText) {
        shown = total;
        ratingWord.setText(word);
        ratingRest.setText(!word.isEmpty() && ratingText.startsWith(word) ? ratingText.substring(word.length()) : ratingText);
        setAccessibleText(texts.get("a11y.score", total, ratingText));
    }
}
