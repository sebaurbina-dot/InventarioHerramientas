package cl.duoc.herramientas.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {

    private ConexionBD() {
    }

    public static Connection conectar() throws SQLException {
        String url = System.getenv("INVENTARIO_DB_URL");
        String clave = System.getenv("INVENTARIO_DB_CLAVE");

        if (url == null || url.isBlank() || clave == null || clave.isBlank()) {
            throw new SQLException(
                    "Configura INVENTARIO_DB_URL e INVENTARIO_DB_CLAVE en IntelliJ."
            );
        }

        return DriverManager.getConnection(url, "HERRAMIENTAS", clave);
    }
}