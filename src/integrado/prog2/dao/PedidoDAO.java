package integrado.prog2.dao;

import integrado.prog2.config.ConexionDB;
import integrado.prog2.entities.DetallePedido;
import integrado.prog2.entities.Pedido;
import integrado.prog2.entities.Usuario;
import integrado.prog2.enums.Estado;
import integrado.prog2.enums.FormaPago;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO implements IBaseDAO<Pedido> {

    @Override
    public List<Pedido> listarTodo() throws SQLException {
        List<Pedido> pedidos = new ArrayList<>();
        String sql = "SELECT p.*, u.nombre, u.apellido FROM pedido p " +
                "INNER JOIN usuario u ON p.usuario_id = u.id WHERE p.eliminado = false";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pedido ped = new Pedido();
                ped.setId(rs.getLong("id"));
                ped.setFecha(rs.getDate("fecha").toLocalDate());
                ped.setEstado(Estado.valueOf(rs.getString("estado")));
                ped.setTotal(rs.getDouble("total"));
                ped.setFormaPago(FormaPago.valueOf(rs.getString("formaPago")));

                Usuario u = new Usuario();
                u.setId(rs.getLong("usuario_id"));
                u.setNombre(rs.getString("nombre"));
                u.setApellido(rs.getString("apellido"));
                ped.setUsuario(u);
                pedidos.add(ped);
            }
        }
        return pedidos;
    }

    @Override
    public Pedido buscarPorId(Long id) throws SQLException {
        String sql = "SELECT p.*, u.nombre, u.apellido FROM pedido p " +
                "INNER JOIN usuario u ON p.usuario_id = u.id WHERE p.id = ? AND p.eliminado = false";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pedido ped = new Pedido();
                    ped.setId(rs.getLong("id"));
                    ped.setFecha(rs.getDate("fecha").toLocalDate());
                    ped.setEstado(Estado.valueOf(rs.getString("estado")));
                    ped.setTotal(rs.getDouble("total"));
                    ped.setFormaPago(FormaPago.valueOf(rs.getString("formaPago")));

                    Usuario u = new Usuario();
                    u.setId(rs.getLong("usuario_id"));
                    u.setNombre(rs.getString("nombre"));
                    u.setApellido(rs.getString("apellido"));
                    ped.setUsuario(u);
                    return ped;
                }
            }
        }
        return null;
    }

    @Override
    public void guardar(Pedido entidad) throws SQLException {
        Connection conn = null;
        PreparedStatement psPedido = null;
        PreparedStatement psDetalle = null;

        String sqlPedido = "INSERT INTO pedido (fecha, estado, total, formaPago, usuario_id, eliminado, createdAt) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_pedido (cantidad, subtotal, producto_id, pedido_id, eliminado, createdAt) VALUES (?, ?, ?, ?, ?, ?)";

        try {
            conn = ConexionDB.getConexion();
            conn.setAutoCommit(false); // Iniciamos transacción manualmente

            // 1. Guardar la cabecera del Pedido
            psPedido = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS);
            psPedido.setDate(1, Date.valueOf(entidad.getFecha()));
            psPedido.setString(2, entidad.getEstado().name());
            psPedido.setDouble(3, entidad.getTotal());
            psPedido.setString(4, entidad.getFormaPago().name());
            psPedido.setLong(5, entidad.getUsuario().getId());
            psPedido.setBoolean(6, entidad.isEliminado());
            psPedido.setTimestamp(7, Timestamp.valueOf(entidad.getCreatedAt()));
            psPedido.executeUpdate();

            // Obtener ID generado
            try (ResultSet generatedKeys = psPedido.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entidad.setId(generatedKeys.getLong(1));
                }
            }

            // 2. Guardar cada detalle asociado
            psDetalle = conn.prepareStatement(sqlDetalle);
            for (DetallePedido det : entidad.getDetalles()) {
                psDetalle.setInt(1, det.getCantidad());
                psDetalle.setDouble(2, det.getSubtotal());
                psDetalle.setLong(3, det.getProducto().getId());
                psDetalle.setLong(4, entidad.getId());
                psDetalle.setBoolean(5, det.isEliminado());
                psDetalle.setTimestamp(6, Timestamp.valueOf(det.getCreatedAt()));
                psDetalle.addBatch(); // Procesamiento por lotes eficientes
            }
            psDetalle.executeBatch();

            conn.commit(); // Si todo anduvo joya, confirmamos en BD
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // Si algo falló, deshacemos todo de raíz
            }
            throw e;
        } finally {
            if (psPedido != null) psPedido.close();
            if (psDetalle != null) psDetalle.close();
            if (conn != null) conn.close();
        }
    }

    @Override
    public void actualizar(Pedido entidad) throws SQLException {
        String sql = "UPDATE pedido SET estado = ?, formaPago = ? WHERE id = ? AND eliminado = false";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entidad.getEstado().name());
            ps.setString(2, entidad.getFormaPago().name());
            ps.setLong(3, entidad.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminarLogico(Long id) throws SQLException {
        String sql = "UPDATE pedido SET eliminado = true WHERE id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
}
