module cl.duoc.herramientas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.oracle.database.jdbc;


    opens cl.duoc.herramientas to javafx.fxml;
    exports cl.duoc.herramientas;
}