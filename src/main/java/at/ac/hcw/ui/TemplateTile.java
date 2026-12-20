package at.ac.hcw.ui;

import java.util.List;
import java.util.Map;

import at.ac.hcw.Category;
import at.ac.hcw.Template;
import at.ac.hcw.Texts;
import javafx.css.PseudoClass;
import javafx.scene.AccessibleAttribute;
import javafx.scene.AccessibleRole;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public final class TemplateTile extends VBox {

    static final Map<Template, List<Category>> LEADING = Map.of(
            Template.AUSGEWOGEN, List.of(Category.values()),
            Template.STUDENT, List.of(Category.KULTUR, Category.OEFFI),
            Template.FAMILIE, List.of(Category.GRUEN, Category.SPIELEN),
            Template.RUHESUCHENDE, List.of(Category.GRUEN));

    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");

    private final Template template;
    private boolean selected;

    public TemplateTile(Template template, Texts texts, Runnable onChoose) {
        super(6);
        this.template = template;
        getStyleClass().add("tile");
        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);
        setFocusTraversable(true);
        setAccessibleRole(AccessibleRole.TOGGLE_BUTTON);
        setAccessibleText(texts.template(template) + ", " + texts.templateDescription(template));

        HBox icons = new HBox(4);
        LEADING.get(template).forEach(c -> icons.getChildren().add(Glyphs.of(c)));
        Node check = new HBox(Glyphs.check());
        check.getStyleClass().add("tile-check");
        getChildren().addAll(
                Ui.row(4, icons, Ui.spacer(), check),
                Ui.text(texts.template(template), "tile-title"),
                Ui.text(texts.templateDescription(template), "type-caption"));

        setOnMouseClicked(e -> {
            requestFocus();
            onChoose.run();
        });
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER) {
                onChoose.run();
                e.consume();
            }
        });
    }

    public static int neighbour(int index, int size, KeyCode key) {
        return switch (key) {
            case RIGHT, DOWN -> (index + 1) % size;
            case LEFT, UP -> (index - 1 + size) % size;
            default -> -1;
        };
    }

    public static void linkArrowKeys(List<TemplateTile> tiles) {
        for (int i = 0; i < tiles.size(); i++) {
            int index = i;
            tiles.get(i).addEventHandler(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {
                int next = neighbour(index, tiles.size(), e.getCode());
                if (next >= 0) {
                    tiles.get(next).requestFocus();
                    e.consume();
                }
            });
        }
    }

    public Template template() {
        return template;
    }

    public void setSelected(boolean value) {
        selected = value;
        pseudoClassStateChanged(SELECTED, value);
        notifyAccessibleAttributeChanged(AccessibleAttribute.SELECTED);
    }

    @Override
    public Object queryAccessibleAttribute(AccessibleAttribute attribute, Object... parameters) {
        if (attribute == AccessibleAttribute.SELECTED) {
            return selected;
        }
        return super.queryAccessibleAttribute(attribute, parameters);
    }
}
