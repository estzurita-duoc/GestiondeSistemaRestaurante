package cl.duoc.restaurantepicadeyoda.dao;

import cl.duoc.restaurantepicadeyoda.conexion.ConexionBD;
import cl.duoc.restaurantepicadeyoda.modelo.Almuerzo;
import cl.duoc.restaurantepicadeyoda.modelo.Desayuno;
import cl.duoc.restaurantepicadeyoda.modelo.Menu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MenuMySQLDAO implements MenuDAO {

    private static final int TIPO_DESAYUNO = 1;
    private static final int TIPO_ALMUERZO = 2;

    @Override
    public List<Menu> obtenerTodos() throws PersistenciaException {
        List<Menu> lista = new ArrayList<>();
        String sql = "SELECT id, id_tipo, descripcion, cantidad, " +
                "agregado_desayuno, para_llevar, agregado_almuerzo " +
                "FROM menu ORDER BY id";

        Connection conn;
        try {
            conn = ConexionBD.getConnection();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos.", e);
        }

        try (conn;
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String descripcion = rs.getString("descripcion");
                int cantidad = rs.getInt("cantidad");

                if (idTipo == TIPO_DESAYUNO) {
                    boolean agregado = rs.getBoolean("agregado_desayuno");
                    boolean paraLlevar = rs.getBoolean("para_llevar");
                    Desayuno desayuno = new Desayuno(descripcion, cantidad, agregado, paraLlevar);
                    desayuno.setId(id);
                    lista.add(desayuno);
                } else if (idTipo == TIPO_ALMUERZO) {
                    boolean agregado = rs.getBoolean("agregado_almuerzo");
                    Almuerzo almuerzo = new Almuerzo(descripcion, cantidad, agregado);
                    almuerzo.setId(id);
                    lista.add(almuerzo);
                }
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible leer los menús desde la base de datos.", e);
        }
    }

    @Override
    public void insertar(Menu menu) throws PersistenciaException {
        String sql = "INSERT INTO menu (id_tipo, descripcion, cantidad, " +
                "agregado_desayuno, para_llevar, agregado_almuerzo) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn;
        try {
            conn = ConexionBD.getConnection();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos.", e);
        }

        try (conn;
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            cargarParametros(ps, menu);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas != 1) {
                throw new PersistenciaException("No fue posible confirmar la inserción del menú.");
            }

            try (ResultSet rsKeys = ps.getGeneratedKeys()) {
                if (rsKeys.next()) {
                    menu.setId(rsKeys.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el menú en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Menu menu) throws PersistenciaException {
        String sql = "UPDATE menu SET id_tipo = ?, descripcion = ?, cantidad = ?, " +
                "agregado_desayuno = ?, para_llevar = ?, agregado_almuerzo = ? " +
                "WHERE id = ?";

        Connection conn;
        try {
            conn = ConexionBD.getConnection();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos.", e);
        }

        try (conn;
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametros(ps, menu);
            ps.setInt(7, menu.getId());
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas != 1) {
                throw new PersistenciaException("No se encontró el menú a actualizar en la base de datos.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el menú en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM menu WHERE id = ?";

        Connection conn;
        try {
            conn = ConexionBD.getConnection();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos.", e);
        }
        try (conn;
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas != 1) {
                throw new PersistenciaException("No se encontró el menú a eliminar en la base de datos.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el menú de la base de datos.", e);
        }
    }

    private void cargarParametros(PreparedStatement ps, Menu menu) throws SQLException {
        ps.setString(2, menu.getDescripcion());
        ps.setInt(3, menu.getCantidad());

        if (menu instanceof Desayuno desayuno) {
            ps.setInt(1, TIPO_DESAYUNO);
            ps.setBoolean(4, desayuno.isAgregadoDesayuno());
            ps.setBoolean(5, desayuno.isParaLlevar());
            ps.setNull(6, Types.BOOLEAN);
        } else if (menu instanceof Almuerzo almuerzo) {
            ps.setInt(1, TIPO_ALMUERZO);
            ps.setNull(4, Types.BOOLEAN);
            ps.setNull(5, Types.BOOLEAN);
            ps.setBoolean(6, almuerzo.isAgregadoAlmuerzo());
        }
    }
}