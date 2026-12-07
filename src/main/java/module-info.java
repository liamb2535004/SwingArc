module yoonchan.swingarc {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires com.google.gson;
    requires javafx.media;
    requires static lombok;

    opens swingarc to javafx.fxml;
    opens swingarc.controllers to javafx.fxml;
    opens swingarc.environment to com.google.gson;
    opens swingarc.level to com.google.gson, javafx.fxml, org.junit.platform.commons;
    opens swingarc.physics;

    exports swingarc;
    exports swingarc.environment;
    exports swingarc.physics;
    exports swingarc.controllers;
    exports swingarc.level;
}
