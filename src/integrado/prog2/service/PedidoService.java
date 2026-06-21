package integrado.prog2.service;

import integrado.prog2.dao.PedidoDAO;
import integrado.prog2.dao.ProductoDAO;
import integrado.prog2.dao.UsuarioDAO;
import integrado.prog2.entities.Pedido;
import integrado.prog2.entities.Producto;
import integrado.prog2.entities.Usuario;
import integrado.prog2.enums.Estado;
import integrado.prog2.enums.FormaPago;
import integrado.prog2.exception.EntityNotFoundException;
import java.util.List;
import java.util.Map;

public class PedidoService {
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    public List<Pedido> obtenerTodos() throws Exception {
        return pedidoDAO.listarTodo();
    }

    public void registrarPedido(Long usuarioId, FormaPago formaPago, Map<Long, Integer> productosCantidades) throws Exception {
        Usuario usr = usuarioDAO.buscarPorId(usuarioId);
        if (usr == null) {
            throw new EntityNotFoundException("Regla de negocio: El pedido debe asociarse a un usuario existente.");
        }
        if (productosCantidades == null || productosCantidades.isEmpty()) {
            throw new IllegalArgumentException("No se puede crear un pedido sin ítems.");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usr);
        pedido.setEstado(Estado.PENDIENTE);
        pedido.setFormaPago(formaPago);

        for (Map.Entry<Long, Integer> entry : productosCantidades.entrySet()) {
            Producto prod = productoDAO.buscarPorId(entry.getKey());
            if (prod == null) throw new EntityNotFoundException("El producto con ID " + entry.getKey() + " no existe.");
            if (entry.getValue() <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");

            pedido.addDetallePedido(entry.getValue(), prod.getPrecio(), prod);
        }

        pedidoDAO.guardar(pedido);
        System.out.println("¡Pedido e ítems registrados con éxito! ID Pedido: " + pedido.getId());
    }

    public void actualizarEstadoPago(Long id, Estado nuevoEstado, FormaPago nuevaForma) throws Exception {
        Pedido ped = pedidoDAO.buscarPorId(id);
        if (ped == null) throw new EntityNotFoundException("Pedido no encontrado.");

        if (nuevoEstado != null) ped.setEstado(nuevoEstado);
        if (nuevaForma != null) ped.setFormaPago(nuevaForma);

        pedidoDAO.actualizar(ped);
    }

    public void darDeBajaPedido(Long id) throws Exception {
        Pedido ped = pedidoDAO.buscarPorId(id);
        if (ped == null) throw new EntityNotFoundException("El pedido no existe.");
        pedidoDAO.eliminarLogico(id);
    }
}
