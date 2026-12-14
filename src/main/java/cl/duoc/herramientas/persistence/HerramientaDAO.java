package cl.duoc.herramientas.persistence;

import cl.duoc.herramientas.model.Herramienta;

import java.sql.SQLException;
import java.util.List;

public interface HerramientaDAO {

    long guardar(Herramienta herramienta) throws SQLException;

    List<Herramienta> listar() throws SQLException;

    boolean actualizar(Herramienta herramienta) throws SQLException;

    boolean eliminar(long id) throws SQLException;
}