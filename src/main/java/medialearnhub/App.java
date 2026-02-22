package medialearnhub;

import medialearnhub.config.Database;
import medialearnhub.controller.MainController;
import medialearnhub.view.ConsoleView;

public class App {

    public static void main(String[] args) {
        try {
            Database.initialize();
            MainController controller = new MainController(new ConsoleView());
            controller.start();
        } catch (Exception ex) {
            System.err.println("Application startup failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
