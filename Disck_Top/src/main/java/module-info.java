module com.example.testing01 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;      // indispensable pour JDBC
    requires mysql.connector.j;
    opens com.example.testing01 to javafx.fxml;
    exports com.example.testing01;
}