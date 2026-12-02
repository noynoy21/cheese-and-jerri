module cheeseAndJerri {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires javafx.graphics;

    opens com.cmsc122.cheeseAndJerri to javafx.fxml;
    opens com.cmsc122.cheeseAndJerri.view to javafx.fxml;

    exports com.cmsc122.cheeseAndJerri;
    exports com.cmsc122.cheeseAndJerri.view;
}
