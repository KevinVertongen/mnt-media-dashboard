package be.mnt.mediadashboard.application;

import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "be.mnt.mediadashboard")
public class SpringApplication {

    static void main(String[] args) {
        Application.launch(JavaFXApplication.class, args);
    }

}
