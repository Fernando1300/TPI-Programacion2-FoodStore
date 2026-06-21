package integrado.prog2.service;

import integrado.prog2.dao.UsuarioDAO;
import integrado.prog2.entities.Usuario;
import integrado.prog2.enums.Rol;
import integrado.prog2.exception.EntityNotFoundException;
import java.util.List;

public class UsuarioService {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public List<Usuario> obtenerTodos() throws Exception {
        return usuarioDAO.listarTodo();
    }

    public void crearUsuario(String nombre, String apellido, String mail, String celular, String clave, Rol rol) throws Exception {
        if (mail == null || mail.trim().isEmpty()) {
            throw new IllegalArgumentException("El email es un campo obligatorio.");
        }
        // Validamos la regla de negocio: Mail único
        if (usuarioDAO.buscarPorMail(mail) != null) {
            throw new IllegalArgumentException("Error: Ya existe un usuario registrado con el email " + mail);
        }

        Usuario usr = new Usuario();
        usr.setNombre(nombre);
        usr.setApellido(apellido);
        usr.setMail(mail);
        usr.setCellular(celular);
        usr.setContrasenia(clave);
        usr.setRol(rol != null ? rol : Rol.USUARIO); // Por defecto si viene nulo asignamos USUARIO

        usuarioDAO.guardar(usr);
        System.out.println("Usuario registrado con éxito. ID generado: " + usr.getId());
    }

    public void modificarUsuario(Long id, String nombre, String apellido, String mail, String celular, String clave, Rol rol) throws Exception {
        Usuario usr = usuarioDAO.buscarPorId(id);
        if (usr == null) throw new EntityNotFoundException("El usuario solicitado no existe.");

        if (nombre != null && !nombre.trim().isEmpty()) usr.setNombre(nombre);
        if (apellido != null && !apellido.trim().isEmpty()) usr.setApellido(apellido);

        if (mail != null && !mail.trim().isEmpty() && !mail.equals(usr.getMail())) {
            if (usuarioDAO.buscarPorMail(mail) != null) {
                throw new IllegalArgumentException("Error: El email nuevo ya está en uso por otro operador.");
            }
            usr.setMail(mail);
        }

        if (celular != null) usr.setCellular(celular);
        if (clave != null && !clave.trim().isEmpty()) usr.setContrasenia(clave);
        if (rol != null) usr.setRol(rol);

        usuarioDAO.actualizar(usr);
    }

    public void darDeBajaUsuario(Long id) throws Exception {
        Usuario usr = usuarioDAO.buscarPorId(id);
        if (usr == null) throw new EntityNotFoundException("Usuario no encontrado para eliminar.");
        usuarioDAO.eliminarLogico(id);
    }
}