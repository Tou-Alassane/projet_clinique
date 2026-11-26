package brou.djire.tou.projet_clinique.util;

import javafx.stage.Stage;

public final class StageHolder {

    private static Stage primaryStage;

    private StageHolder() {}

    public static void set(Stage stage) {
        primaryStage = stage;
    }

    public static Stage get() {
        return primaryStage;
    }
}
