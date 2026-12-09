module com.mycompany.nuevafarmacia {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.nuevafarmacia to javafx.fxml;
    exports com.mycompany.nuevafarmacia;
}
