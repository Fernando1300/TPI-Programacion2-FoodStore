package integrado.prog2.dao;

import integrado.prog2.config.ConexionDB;
import integrado.prog2.entities.Usuario;
import integrado.prog2.enums.Rol;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO implements IBaseDAO<Usuario> {

    @Override
    public List<Usuario> listarTodo() throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT * FROM usuario WHERE eliminado = false";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                usuarios.add(mappearUsuario(rs));
            }
        }
        return usuarios;
    }

    @Override
    public Usuario buscarPorId(Long id) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE id = ? AND eliminado = false";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mappearUsuario(rs);
                }
            }
        }
        return null;
    }

    // Método extra útil para validar la unicidad del mail en el Service
    public Usuario buscarPorMail(String mail) throws SQLException {
        String sql = "SELECT * FROM usuario WHERE mail = ? AND eliminado = false";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mail);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mappearUsuario(rs);
                }
            }
        }
        return null;
    }

    @Override
    public void guardar(Usuario entidad) throws SQLException {
        String sql = "INSERT INTO usuario (nombre, apellido, mail, celular, contraseña, rol, eliminado, createdAt) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, entidad.getNombre());
            ps.setString(2, entidad.getApellido());
            ps.setString(3, entidad.getMail());
            ps.setString(4, entidad.getCelular());
            ps.setString(5, entidad.getContrasenia());
            ps.setString(6, entidad.getRol().name());
            ps.setBoolean(7, entidad.isEliminado());
            ps.setTimestamp(8, Timestamp.valueOf(entidad.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    entidad.setId(generatedKeys.getLong(1));
                }
            }
        }
    }

    @Override
    public void actualizar(Usuario entidad) throws SQLException {
        String sql = "UPDATE usuario SET nombre = ?, apellido = ?, mail = ?, celular = ?, contraseña = ?, rol = ? WHERE id = ? AND eliminado = false";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entidad.getNombre());
            ps.setString(2, entidad.getApellido());
            ps.setString(3, entidad.getMail());
            ps.setString(4, entidad.getCelular());
            ps.setString(5, entidad.getContrasenia());
            ps.setString(6, entidad.getRol().name());
            ps.setLong(7, entidad.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminarLogico(Long id) throws SQLException {
        String sql = "UPDATE usuario SET eliminado = true WHERE id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private Usuario mappearUsuario(ResultSet rs) throws SQLException {
        Usuario usr = new Usuario();
        usr.setId(rs.getLong("id"));
        usr.setNombre(rs.getString("nombre"));
        usr.setApellido(rs.getString("apellido"));
        usr.setMail(rs.getString("mail"));
        usr.setCellular(rs.getString("celular"));
        usr.setContrasenia(rs.getString("contraseña"));
        usr.setRol(Rol.valueOf(rs.getString("rol")));
        usr.setEliminado(rs.getBoolean("eliminado"));
        return usr;
    }
}
