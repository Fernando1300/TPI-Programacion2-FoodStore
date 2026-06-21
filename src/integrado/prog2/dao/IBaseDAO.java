package integrado.prog2.dao;

import java.util.List;

public interface IBaseDAO<T> {
    List<T> listarTodo() throws Exception;
    T buscarPorId(Long id) throws Exception;
    void guardar(T entidad) throws Exception;
    void actualizar(T entidad) throws Exception;
    void eliminarLogico(Long id) throws Exception;
}
