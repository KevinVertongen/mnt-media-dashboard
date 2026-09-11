package be.mnt.mediadashboard.desktop;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

@Component
public final class DashboardStage {

    private final FXMLLoader fxmlLoader;
    private final URL fxmlDashboard = DashboardStage.class.getResource ("/fxml/dashboard.fxml");

    private Stage dashboardStage;

    public DashboardStage(final FXMLLoader fxmlLoader) {
        this.fxmlLoader = fxmlLoader;
    }

    public void show(final Stage stage) throws IOException {
        fxmlLoader.setLocation(fxmlDashboard);
        final Parent root = fxmlLoader.load();

        this.dashboardStage = Objects.requireNonNull(stage);
        dashboardStage.setScene(new Scene(root));
        dashboardStage.setTitle("Media Dashboard");
        dashboardStage.show();
    }

    public void close() {
        dashboardStage.close();
    }
}
