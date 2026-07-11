package util;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import pos.POS;

/**
 * Shared helper for switching the primary stage to another FXML view.
 * Centralises the load/scene/show boilerplate that was duplicated across
 * every controller.
 */
public final class SceneNavigator {

    private SceneNavigator() {
    }

    public static void navigate(String fxmlPath) throws IOException {
        Parent root = FXMLLoader.load(SceneNavigator.class.getResource(fxmlPath));
        Stage stage = POS.stage;
        stage.setScene(new Scene(root));
        stage.show();
    }
}
