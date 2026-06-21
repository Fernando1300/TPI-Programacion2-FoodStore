package integrado.prog2.service;

import integrado.prog2.dao.CategoriaDAO;
import integrado.prog2.entities.Categoria;
import integrado.prog2.exception.EntityNotFoundException;
import java.util.List;

public class CategoriaService {
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    public List<Categoria> obtenerTodas() throws Exception {
        return categoriaDAO.listarTodo();
    }

    public Categoria obtenerPorId(Long id) throws Exception {
        Categoria cat = categoriaDAO.buscarPorId(id);
        if (cat == null) {
            throw new EntityNotFoundException("La categoría con ID " + id + " no existe.");
        }
        return cat;
    }

    public void crearCategoria(String nombre, String descripcion) throws Exception {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío.");
        }
        Categoria cat = new Categoria();
        cat.setNombre(nombre);
        cat.setDescripcion(descripcion);
        categoriaDAO.guardar(cat);
        System.out.println("Categoría creada con éxito. ID asignado: " + cat.getId());
    }

    public void modificarCategoria(Long id, String nuevoNombre, String nuevaDescripcion) throws Exception {
        Categoria cat = obtenerPorId(id);
        if (nuevoNombre != null && !nuevoNombre.trim().isEmpty()) {
            cat.setNombre(nuevoNombre);
        }
        if (nuevaDescripcion != null && !nuevaDescripcion.trim().isEmpty()) {
            cat.setDescripcion(nuevaDescripcion);
        }
        categoriaDAO.actualizar(cat);
    }

    public void darDeBaja(Long id) throws Exception {
        obtenerPorId(id);
        categoriaDAO.eliminarLogico(id);
    }
}