package integrado.prog2.dao;

import integrado.prog2.config.ConexionDB;
import integrado.prog2.entities.Categoria;
import integrado.prog2.entities.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO implements IBaseDAO<Producto> {

    @Override
    public List<Producto> listarTodo() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        String sql = "SELECT p.*, c.nombre AS cat_nombre FROM producto p " +
                "INNER JOIN categoria c ON p.categoria_id = c.id " +
                "WHERE p.eliminado = false";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                productos.add(mappearProducto(rs));
            }
        }
        return productos;
    }

    @Override
    public Producto buscarPorId(Long id) throws SQLException {
        String sql = "SELECT p.*, c.nombre AS cat_nombre FROM producto p " +
                "INNER JOIN categoria c ON p.categoria_id = c.id " +
                "WHERE p.id = ? AND p.eliminado = false";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mappearProducto(rs);
                }
            }
        }
        return null;
    }

    @Override
    public void guardar(Producto entidad) throws SQLException {
        String sql = "INSERT INTO producto (nombre, precio, descripcion, stock, imagen, disponible, categoria_id, eliminado, createdAt) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entidad.getNombre());
            ps.setDouble(2, entidad.getPrecio());
            ps.setString(3, entidad.getDescripcion());
            ps.setInt(4, entidad.getStock());
            ps.setString(5, entidad.getImagen());
            ps.setBoolean(6, entidad.getDisponible());
            ps.setLong(7, entidad.getCategoria().getId());
            ps.setBoolean(8, entidad.isEliminado());
            ps.setTimestamp(9, Timestamp.valueOf(entidad.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entidad.setId(generatedKeys.getLong(1));
                }
            }
        }
    }

    @Override
    public void actualizar(Producto entidad) throws SQLException {
        String sql = "UPDATE producto SET nombre = ?, precio = ?, descripcion = ?, stock = ?, imagen = ?, disponible = ?, categoria_id = ? WHERE id = ? AND eliminado = false";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entidad.getNombre());
            ps.setDouble(2, entidad.getPrecio());
            ps.setString(3, entidad.getDescripcion());
            ps.setInt(4, entidad.getStock());
            ps.setString(5, entidad.getImagen());
            ps.setBoolean(6, entidad.getDisponible());
            ps.setLong(7, entidad.getCategoria().getId());
            ps.setLong(8, entidad.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminarLogico(Long id) throws SQLException {
        String sql = "UPDATE producto SET eliminado = true WHERE id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Producto mappearProducto(ResultSet rs) throws SQLException {
        Producto prod = new Producto();
        prod.setId(rs.getLong("id"));
        prod.setNombre(rs.getString("nombre"));
        prod.setPrecio(rs.getDouble("precio"));
        prod.setDescripcion(rs.getString("descripcion"));
        prod.setStock(rs.getInt("stock"));
        prod.setImagen(rs.getString("imagen"));
        prod.setDisponible(rs.getBoolean("disponible"));
        prod.setEliminado(rs.getBoolean("eliminado"));

        Categoria cat = new Categoria();
        cat.setId(rs.getLong("categoria_id"));
        cat.setNombre(rs.getString("cat_nombre"));
        prod.setCategoria(cat);
        return prod;
    }
}