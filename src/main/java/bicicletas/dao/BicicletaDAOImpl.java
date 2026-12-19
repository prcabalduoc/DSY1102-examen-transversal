package bicicletas.dao;

import bicicletas.conexion.ConexionBD;
import bicicletas.model.Bicicleta;
import bicicletas.model.Convencional;
import bicicletas.model.Electrica;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BicicletaDAOImpl implements BicicletaDAO {

    private static final String SQL_INSERT = """
            INSERT INTO bicicleta (tipo, codigo, modelo, fecha_registro, marchas, autonomia_km)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_SELECT_ALL = """
            SELECT id, tipo, codigo, modelo, fecha_registro, marchas, autonomia_km
            FROM bicicleta
            ORDER BY id ASC
            """;

    private static final String SQL_SELECT_BY_ID = """
            SELECT id, tipo, codigo, modelo, fecha_registro, marchas, autonomia_km
            FROM bicicleta
            WHERE id = ?
            """;

    private static final String SQL_UPDATE = """
            UPDATE bicicleta
            SET tipo = ?, codigo = ?, modelo = ?, fecha_registro = ?, marchas = ?, autonomia_km = ?
            WHERE id = ?
            """;

    private static final String SQL_DELETE = """
            DELETE FROM bicicleta
            WHERE id = ?
            """;

    @Override
    public long insertar(Bicicleta bicicleta) {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            rellenarParametros(ps, bicicleta);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new IllegalStateException("No se insertó ninguna bicicleta.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    long idGenerado = rs.getLong(1);
                    bicicleta.setId(idGenerado);
                    return idGenerado;
                }
            }
            return bicicleta.getId();
        } catch (SQLException e) {
            throw new IllegalStateException("Error al insertar bicicleta en BD: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Bicicleta> listarTodas() {
        List<Bicicleta> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar bicicletas: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Bicicleta> buscarPorId(long id) {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearFila(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar bicicleta por ID: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(Bicicleta bicicleta) {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            rellenarParametros(ps, bicicleta);
            ps.setLong(7, bicicleta.getId());
            int filas = ps.executeUpdate();
            return filas > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al actualizar bicicleta: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(long id) {
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setLong(1, id);
            int filas = ps.executeUpdate();
            return filas > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al eliminar bicicleta: " + e.getMessage(), e);
        }
    }

    private void rellenarParametros(PreparedStatement ps, Bicicleta bicicleta) throws SQLException {
        ps.setString(1, bicicleta.getTipo());
        ps.setString(2, bicicleta.getCodigo());
        ps.setString(3, bicicleta.getModelo());
        ps.setDate(4, Date.valueOf(bicicleta.getFechaRegistro()));

        if (bicicleta instanceof Convencional conv) {
            ps.setInt(5, conv.getMarchas());
            ps.setNull(6, Types.INTEGER);
        } else if (bicicleta instanceof Electrica elec) {
            ps.setNull(5, Types.INTEGER);
            ps.setInt(6, elec.getAutonomiaKm());
        } else {
            throw new IllegalArgumentException("Tipo de bicicleta no soportado: " + bicicleta.getTipo());
        }
    }

    private Bicicleta mapearFila(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        String tipo = rs.getString("tipo");
        String codigo = rs.getString("codigo");
        String modelo = rs.getString("modelo");
        Date fechaSql = rs.getDate("fecha_registro");
        LocalDate fechaRegistro = fechaSql != null ? fechaSql.toLocalDate() : LocalDate.now();

        if ("Convencional".equalsIgnoreCase(tipo)) {
            int marchas = rs.getInt("marchas");
            return new Convencional(id, codigo, modelo, fechaRegistro, marchas);
        } else if ("Electrica".equalsIgnoreCase(tipo)) {
            int autonomiaKm = rs.getInt("autonomia_km");
            return new Electrica(id, codigo, modelo, fechaRegistro, autonomiaKm);
        }
        throw new IllegalStateException("Tipo desconocido en fila BD: " + tipo);
    }
}
