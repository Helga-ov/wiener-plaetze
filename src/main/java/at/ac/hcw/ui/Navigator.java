package at.ac.hcw.ui;

import at.ac.hcw.Controller;
import at.ac.hcw.Texts;
import at.ac.hcw.ui.page.ErrorPage;
import at.ac.hcw.ui.page.LoadingPage;
import at.ac.hcw.ui.page.ResultPage;
import at.ac.hcw.ui.page.SearchPage;
import at.ac.hcw.ui.page.WeightsPage;
import at.ac.hcw.ui.page.WelcomePage;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public final class Navigator {

    static final double WIDTH = 1024;
    static final double HEIGHT = 720;
    static final double MIN_WIDTH = 640;
    static final double MIN_HEIGHT = 520;

    private final Controller controller;
    private final Stage stage;
    private final StackPane root = new StackPane();
    private final SimpleBooleanProperty wide = new SimpleBooleanProperty();
    private final SimpleBooleanProperty compact = new SimpleBooleanProperty();

    public Navigator(Controller controller, Stage stage) {
        this.controller = controller;
        this.stage = stage;
        Scene scene = new Scene(root, WIDTH, HEIGHT);
        Theme.apply(scene);
        Breakpoints.bind(scene, root);
        wide.set(Breakpoints.wide(WIDTH));
        scene.widthProperty().addListener((o, old, w) -> wide.set(Breakpoints.wide(w.doubleValue())));
        compact.set(Breakpoints.compact(WIDTH, HEIGHT));
        scene.widthProperty().addListener((o, old, w) -> compact.set(Breakpoints.compact(w.doubleValue(), scene.getHeight())));
        scene.heightProperty().addListener((o, old, h) -> compact.set(Breakpoints.compact(scene.getWidth(), h.doubleValue())));
        Motion.reducedProperty().addListener((o, old, reduced) -> reducedStyle(reduced));
        reducedStyle(Motion.reduced());
        stage.setTitle(texts().get("app.title"));
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        stage.setScene(scene);
        stage.show();
    }

    private void reducedStyle(boolean reduced) {
        root.getStyleClass().remove("reduced-motion");
        if (reduced) {
            root.getStyleClass().add("reduced-motion");
        }
    }

    public Controller controller() {
        return controller;
    }

    public Texts texts() {
        return controller.texts();
    }

    public ReadOnlyBooleanProperty compactProperty() {
        return compact;
    }

    public ReadOnlyBooleanProperty wideProperty() {
        return wide;
    }

    public void close() {
        stage.close();
    }

    private void show(Parent page) {
        root.getChildren().setAll(page);
        Anim.fadeIn(page, 200);
    }

    public void showLoading() {
        show(LoadingPage.create(this));
    }

    public void showFatalError(String message) {
        show(ErrorPage.create(this, message));
    }

    public void showWelcome() {
        show(WelcomePage.create(this));
    }

    public void showWeights() {
        show(WeightsPage.create(this));
    }

    public void showSearch() {
        show(SearchPage.create(this));
    }

    public void showResult() {
        show(ResultPage.create(this));
    }
}
