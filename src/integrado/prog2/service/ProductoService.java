package integrado.prog2.service;

import integrado.prog2.dao.CategoriaDAO;
import integrado.prog2.dao.ProductoDAO;
import integrado.prog2.entities.Categoria;
import integrado.prog2.entities.Producto;
import integrado.prog2.exception.EntityNotFoundException;
import java.util.List;

public class ProductoService {
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    public List<Producto> obtenerTodos() throws Exception {
        return productoDAO.listarTodo();
    }

    public void crearProducto(String nombre, Double precio, String desc, int stock, String img, Boolean disp, Long categoriaId) throws Exception {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        if (precio < 0 || stock < 0) {
            throw new IllegalArgumentException("El precio y el stock no pueden ser menores a 0.");
        }
        Categoria cat = categoriaDAO.buscarPorId(categoriaId);
        if (cat == null) {
            throw new EntityNotFoundException("La categoría con ID " + categoriaId + " no existe o está dada de baja.");
        }

        Producto prod = new Producto();
        prod.setNombre(nombre);
        prod.setPrecio(precio);
        prod.setDescripcion(desc);
        prod.setStock(stock);
        prod.setImagen(img);
        prod.setDisponible(disp);
        prod.setCategoria(cat);

        productoDAO.guardar(prod);
        System.out.println("Producto añadido con éxito. ID generado: " + prod.getId());
    }

    public void modificarProducto(Long id, String nombre, Double precio, String desc, Integer stock, String img, Boolean disp, Long categoriaId) throws Exception {
        Producto prod = productoDAO.buscarPorId(id);
        if (prod == null) throw new EntityNotFoundException("Producto no encontrado.");

        if (nombre != null && !nombre.trim().isEmpty()) prod.setNombre(nombre);
        if (precio != null) {
            if (precio < 0) throw new IllegalArgumentException("El precio no puede ser menor a 0.");
            prod.setPrecio(precio);
        }
        if (desc != null) prod.setDescripcion(desc);
        if (stock != null) {
            if (stock < 0) throw new IllegalArgumentException("El stock no puede ser menor a 0.");
            prod.setStock(stock);
        }
        if (img != null) prod.setImagen(img);
        if (disp != null) prod.setDisponible(disp);
        if (categoriaId != null) {
            Categoria cat = categoriaDAO.buscarPorId(categoriaId);
            if (cat == null) throw new EntityNotFoundException("La nueva categoría no existe.");
            prod.setCategoria(cat);
        }
        productoDAO.actualizar(prod);
    }

    public void darDeBajaProducto(Long id) throws Exception {
        Producto prod = productoDAO.buscarPorId(id);
        if (prod == null) throw new EntityNotFoundException("El producto no existe.");
        productoDAO.eliminarLogico(id);
    }
}