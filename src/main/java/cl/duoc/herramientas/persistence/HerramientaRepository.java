package cl.duoc.herramientas.persistence;

import cl.duoc.herramientas.model.Herramienta;

import java.sql.SQLException;
import java.util.List;

public class HerramientaRepository {

    private final HerramientaDAO dao;

    public HerramientaRepository(HerramientaDAO dao) {
        this.dao = dao;
    }

    public long guardar(Herramienta herramienta) throws SQLException {
        return dao.guardar(herramienta);
    }

    public List<Herramienta> listar() throws SQLException {
        return dao.listar();
    }

    public boolean actualizar(Herramienta herramienta) throws SQLException {
        return dao.actualizar(herramienta);
    }

    public boolean eliminar(long id) throws SQLException {
        return dao.eliminar(id);
    }
}