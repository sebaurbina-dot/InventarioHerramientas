package cl.duoc.herramientas.persistence;

import cl.duoc.herramientas.model.Electrica;
import cl.duoc.herramientas.model.Herramienta;
import cl.duoc.herramientas.model.Manual;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class HerramientaDAOImpl implements HerramientaDAO {

    private static final String INSERTAR = """
            INSERT INTO herramienta
                (codigo, nombre, tipo, garantia_fija, valor_reposicion)
            VALUES (?, ?, ?, ?, ?)
            """;

    private static final String LISTAR = """
            SELECT id, codigo, nombre, tipo, garantia_fija, valor_reposicion
            FROM herramienta
            ORDER BY id
            """;

    private static final String ACTUALIZAR = """
            UPDATE herramienta
            SET codigo = ?, nombre = ?, tipo = ?, garantia_fija = ?,
                valor_reposicion = ?
            WHERE id = ?
            """;

    private static final String ELIMINAR = """
            DELETE FROM herramienta
            WHERE id = ?
            """;

    @Override
    public long guardar(Herramienta herramienta) throws SQLException {
        try (Connection conexion = ConexionBD.conectar()) {
            conexion.setAutoCommit(false);

            try {
                long id;

                try (PreparedStatement sentencia =
                             conexion.prepareStatement(INSERTAR, new String[]{"ID"})) {
                    asignarParametros(sentencia, herramienta);

                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException("Se esperaba insertar una herramienta.");
                    }

                    try (ResultSet claves = sentencia.getGeneratedKeys()) {
                        if (!claves.next()) {
                            throw new SQLException("Oracle no devolvió el ID de la herramienta.");
                        }

                        id = claves.getLong(1);
                    }
                }

                conexion.commit();
                return id;
            } catch (SQLException error) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    error.addSuppressed(errorRollback);
                }
                throw error;
            }
        }
    }

    @Override
    public List<Herramienta> listar() throws SQLException {
        List<Herramienta> herramientas = new ArrayList<>();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                herramientas.add(leerHerramienta(resultado));
            }
        }

        return herramientas;
    }

    @Override
    public boolean actualizar(Herramienta herramienta) throws SQLException {
        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(ACTUALIZAR)) {

            asignarParametros(sentencia, herramienta);
            sentencia.setLong(6, herramienta.getId());

            return sentencia.executeUpdate() == 1;
        }
    }

    @Override
    public boolean eliminar(long id) throws SQLException {
        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(ELIMINAR)) {

            sentencia.setLong(1, id);
            return sentencia.executeUpdate() == 1;
        }
    }

    private void asignarParametros(PreparedStatement sentencia, Herramienta herramienta)
            throws SQLException {
        sentencia.setString(1, herramienta.getCodigo());
        sentencia.setString(2, herramienta.getNombre());

        if (herramienta instanceof Manual manual) {
            sentencia.setString(3, "Manual");
            sentencia.setBigDecimal(4, manual.getGarantiaFija());
            sentencia.setNull(5, Types.NUMERIC);
        } else if (herramienta instanceof Electrica electrica) {
            sentencia.setString(3, "Electrica");
            sentencia.setNull(4, Types.NUMERIC);
            sentencia.setBigDecimal(5, electrica.getValorReposicion());
        } else {
            throw new SQLException("Tipo de herramienta desconocido.");
        }
    }

    private Herramienta leerHerramienta(ResultSet resultado) throws SQLException {
        long id = resultado.getLong("id");
        String codigo = resultado.getString("codigo");
        String nombre = resultado.getString("nombre");
        String tipo = resultado.getString("tipo");

        return switch (tipo) {
            case "Manual" -> new Manual(
                    id, codigo, nombre, resultado.getBigDecimal("garantia_fija"));
            case "Electrica" -> new Electrica(
                    id, codigo, nombre, resultado.getBigDecimal("valor_reposicion"));
            default -> throw new SQLException("Tipo guardado en Oracle desconocido: " + tipo);
        };
    }
}