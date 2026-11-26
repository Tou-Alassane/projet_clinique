package brou.djire.tou.projet_clinique;

import brou.djire.tou.projet_clinique.util.NavigationUtil;
import brou.djire.tou.projet_clinique.util.StageHolder;
import javafx.application.Application;
import javafx.stage.Stage;

public class CliniqueApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        StageHolder.set(stage);
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        NavigationUtil.changerScene(stage, "login.fxml", "MIAGE Health - Connexion");
        stage.show();
    }
}
