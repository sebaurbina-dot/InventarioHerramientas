module cl.duoc.herramientas {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.herramientas to javafx.fxml;
    exports cl.duoc.herramientas;
}