package brou.djire.tou.projet_clinique.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public final class NavigationUtil {

    private NavigationUtil() {}

    public static void changerScene(Stage stage, String fxml, String titre) throws IOException {
        // Vérifier l'authentification pour les pages protégées (seul login.fxml est public)
        if (!fxml.equals("login.fxml")) {
            if (!SessionManager.estConnecte()) {
                changerScene(stage, "login.fxml", "MIAGE Health - Connexion");
                return;
            }
        }

        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(NavigationUtil.class.getResource("/fxml/" + fxml))
        );
        Parent root = loader.load();
        stage.setScene(new Scene(root));
        stage.setTitle(titre);
        stage.centerOnScreen();
    }
}
