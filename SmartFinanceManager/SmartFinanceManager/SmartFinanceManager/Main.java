import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        try {
            FinanceManager manager = new FinanceManager();
            Dashboard dashboard = new Dashboard(manager);

            Scene scene = new Scene(dashboard, 1050, 720);
            stage.setTitle("Smart Finance Manager");
            stage.setMinWidth(850);
            stage.setMinHeight(600);
            stage.setScene(scene);
            stage.show();
        } catch (FinanceException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Startup Error");
            alert.setHeaderText("The application could not start.");
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
