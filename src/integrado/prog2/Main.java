package integrado.prog2;

import integrado.prog2.service.CategoriaService;
import integrado.prog2.service.ProductoService;
import integrado.prog2.service.UsuarioService;
import integrado.prog2.service.PedidoService;
import integrado.prog2.enums.Rol;
import integrado.prog2.enums.Estado;
import integrado.prog2.enums.FormaPago;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final CategoriaService categoriaService = new CategoriaService();
    private static final ProductoService productoService = new ProductoService();
    private static final UsuarioService usuarioService = new UsuarioService();
    private static final PedidoService pedidoService = new PedidoService();

    public static void main(String[] args) {
        int opcion;
        do {
            System.out.println("\n=== SISTEMA DE PEDIDOS (FOOD STORE) ===");
            System.out.println("1. Categorías");
            System.out.println("2. Productos");
            System.out.println("3. Usuarios");
            System.out.println("4. Pedidos");
            System.out.println("0. Salir");
            System.out.print("Seleccione: ");
            try {
                opcion = Integer.parseInt(scanner.nextLine());
                switch (opcion) {
                    case 1 -> menuCategorias();
                    case 2 -> menuProductos();
                    case 3 -> menuUsuarios();
                    case 4 -> menuPedidos();
                    case 0 -> System.out.println("Saliendo del sistema...");
                    default -> System.out.println("Opción inválida. Intente de nuevo.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Por favor, ingrese un número entero válido.");
                opcion = -1;
            }
        } while (opcion != 0);
    }

    private static void menuCategorias() {
        int opcion;
        do {
            System.out.println("\n--- MENÚ CATEGORÍAS ---");
            System.out.println("1. Listar");
            System.out.println("2. Crear");
            System.out.println("3. Editar");
            System.out.println("4. Eliminar");
            System.out.println("0. Volver");
            System.out.print("Seleccione: ");
            try {
                opcion = Integer.parseInt(scanner.nextLine());
                switch (opcion) {
                    case 1 -> {
                        var lista = categoriaService.obtenerTodas();
                        if (lista.isEmpty()) System.out.println("No hay categorías cargadas.");
                        else lista.forEach(System.out::println);
                    }
                    case 2 -> {
                        System.out.print("Nombre: "); String nom = scanner.nextLine();
                        System.out.print("Descripción: "); String desc = scanner.nextLine();
                        categoriaService.crearCategoria(nom, desc);
                    }
                    case 3 -> {
                        System.out.print("ID de categoría a editar: "); Long id = Long.parseLong(scanner.nextLine());
                        System.out.print("Nuevo Nombre (vacío para mantener): "); String nom = scanner.nextLine();
                        System.out.print("Nueva Descripción (vacío para mantener): "); String desc = scanner.nextLine();
                        categoriaService.modificarCategoria(id, nom, desc);
                        System.out.println("Categoría modificada correctamente.");
                    }
                    case 4 -> {
                        System.out.print("ID de categoría a eliminar: "); Long id = Long.parseLong(scanner.nextLine());
                        System.out.print("¿Está seguro? (S/N): ");
                        if (scanner.nextLine().equalsIgnoreCase("S")) {
                            categoriaService.darDeBaja(id);
                            System.out.println("Categoría eliminada (Baja lógica).");
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                opcion = -1;
            }
        } while (opcion != 0);
    }

    private static void menuProductos() {
        int opcion;
        do {
            System.out.println("\n=== GESTIÓN DE PRODUCTOS ===");
            System.out.println("1. Listar Productos");
            System.out.println("2. Crear Producto");
            System.out.println("3. Editar Producto");
            System.out.println("4. Eliminar Producto");
            System.out.println("0. Volver");
            System.out.print("Seleccione una opción: ");
            try {
                opcion = Integer.parseInt(scanner.nextLine());
                switch (opcion) {
                    case 1 -> {
                        var productos = productoService.obtenerTodos();
                        if (productos.isEmpty()) System.out.println("No hay productos en el catálogo.");
                        else productos.forEach(System.out::println);
                    }
                    case 2 -> {
                        System.out.print("Nombre: "); String nom = scanner.nextLine();
                        System.out.print("Precio: "); Double pre = Double.parseDouble(scanner.nextLine());
                        System.out.print("Descripción: "); String desc = scanner.nextLine();
                        System.out.print("Stock Inicial: "); int st = Integer.parseInt(scanner.nextLine());
                        System.out.print("URL Imagen: "); String img = scanner.nextLine();
                        System.out.print("Disponible? (true/false): "); Boolean disp = Boolean.parseBoolean(scanner.nextLine());
                        System.out.print("ID Categoría Asociada: "); Long catId = Long.parseLong(scanner.nextLine());
                        productoService.crearProducto(nom, pre, desc, st, img, disp, catId);
                    }
                    case 3 -> {
                        System.out.print("ID del producto a editar: "); Long id = Long.parseLong(scanner.nextLine());
                        System.out.print("Nuevo Nombre (vacío para mantener): "); String nom = scanner.nextLine();
                        System.out.print("Nuevo Precio (-1 para mantener): "); Double pre = Double.parseDouble(scanner.nextLine());
                        System.out.print("Nueva Descripción (vacío para mantener): "); String desc = scanner.nextLine();
                        System.out.print("Nuevo Stock (-1 para mantener): "); int st = Integer.parseInt(scanner.nextLine());
                        System.out.print("Nueva Imagen (vacío para mantener): "); String img = scanner.nextLine();
                        productoService.modificarProducto(
                                id,
                                nom.isEmpty() ? null : nom,
                                pre == -1 ? null : pre,
                                desc.isEmpty() ? null : desc,
                                st == -1 ? null : st,
                                img.isEmpty() ? null : img,
                                null, null
                        );
                        System.out.println("Producto modificado.");
                    }
                    case 4 -> {
                        System.out.print("ID del producto a eliminar: "); Long id = Long.parseLong(scanner.nextLine());
                        System.out.print("¿Confirmar baja lógica? (S/N): ");
                        if (scanner.nextLine().equalsIgnoreCase("S")) {
                            productoService.darDeBajaProducto(id);
                            System.out.println("Producto dado de baja.");
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                opcion = -1;
            }
        } while (opcion != 0);
    }

    private static void menuUsuarios() {
        int opcion;
        do {
            System.out.println("\n=== GESTIÓN DE USUARIOS ===");
            System.out.println("1. Listar Usuarios");
            System.out.println("2. Registrar Usuario");
            System.out.println("3. Editar Usuario");
            System.out.println("4. Eliminar Usuario");
            System.out.println("0. Volver");
            System.out.print("Seleccione: ");
            try {
                opcion = Integer.parseInt(scanner.nextLine());
                switch (opcion) {
                    case 1 -> {
                        var usuarios = usuarioService.obtenerTodos();
                        if (usuarios.isEmpty()) System.out.println("No hay usuarios registrados.");
                        else usuarios.forEach(System.out::println);
                    }
                    case 2 -> {
                        System.out.print("Nombre: "); String nom = scanner.nextLine();
                        System.out.print("Apellido: "); String ape = scanner.nextLine();
                        System.out.print("Mail: "); String mail = scanner.nextLine();
                        System.out.print("Celular: "); String cel = scanner.nextLine();
                        System.out.print("Contraseña: "); String pass = scanner.nextLine();
                        System.out.print("Seleccione Rol (1: ADMIN, 2: USUARIO): ");
                        int r = Integer.parseInt(scanner.nextLine());
                        Rol rolSeleccionado = (r == 1) ? Rol.ADMIN : Rol.USUARIO;

                        usuarioService.crearUsuario(nom, ape, mail, cel, pass, rolSeleccionado);
                    }
                    case 3 -> {
                        System.out.print("ID del usuario a editar: "); Long id = Long.parseLong(scanner.nextLine());
                        System.out.print("Nuevo Nombre (vacío para mantener): "); String nom = scanner.nextLine();
                        System.out.print("Nuevo Apellido (vacío para mantener): "); String ape = scanner.nextLine();
                        System.out.print("Nuevo Mail (vacío para mantener): "); String mail = scanner.nextLine();
                        System.out.print("Nuevo Celular (vacío para mantener): "); String cel = scanner.nextLine();
                        System.out.print("Nueva Contraseña (vacío para mantener): "); String pass = scanner.nextLine();

                        usuarioService.modificarUsuario(
                                id,
                                nom.isEmpty() ? null : nom,
                                ape.isEmpty() ? null : ape,
                                mail.isEmpty() ? null : mail,
                                cel.isEmpty() ? null : cel,
                                pass.isEmpty() ? null : pass,
                                null
                        );
                        System.out.println("Usuario actualizado.");
                    }
                    case 4 -> {
                        System.out.print("ID del usuario a dar de baja: "); Long id = Long.parseLong(scanner.nextLine());
                        System.out.print("¿Seguro que desea aplicar baja lógica? (S/N): ");
                        if (scanner.nextLine().equalsIgnoreCase("S")) {
                            usuarioService.darDeBajaUsuario(id);
                            System.out.println("Usuario dado de baja.");
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                opcion = -1;
            }
        } while (opcion != 0);
    }

    private static void menuPedidos() {
        int opcion;
        do {
            System.out.println("\n=== GESTIÓN DE PEDIDOS ===");
            System.out.println("1. Listar Pedidos");
            System.out.println("2. Registrar Pedido Completo");
            System.out.println("3. Cambiar Estado del Pedido");
            System.out.println("4. Cancelar Pedido (Baja lógica)");
            System.out.println("0. Volver");
            System.out.print("Seleccione: ");
            try {
                opcion = Integer.parseInt(scanner.nextLine());
                switch (opcion) {
                    case 1 -> {
                        var pedidos = pedidoService.obtenerTodos();
                        if (pedidos.isEmpty()) System.out.println("No hay pedidos registrados.");
                        else pedidos.forEach(System.out::println);
                    }
                    case 2 -> {
                        System.out.print("Ingrese ID del Cliente: "); Long usrId = Long.parseLong(scanner.nextLine());
                        System.out.println("Forma de Pago (1: TARJETA, 2: TRANSFERENCIA, 3: EFECTIVO): ");
                        int fp = Integer.parseInt(scanner.nextLine());
                        FormaPago pago = switch(fp) {
                            case 1 -> FormaPago.TARJETA;
                            case 2 -> FormaPago.TRANSFERENCIA;
                            default -> FormaPago.EFECTIVO;
                        };

                        Map<Long, Integer> carrito = new HashMap<>();
                        String continuar;
                        do {
                            System.out.print("ID del Producto: "); Long prodId = Long.parseLong(scanner.nextLine());
                            System.out.print("Cantidad: "); int cant = Integer.parseInt(scanner.nextLine());
                            carrito.put(prodId, cant);
                            System.out.print("¿Agregar otro producto? (S/N): ");
                            continuar = scanner.nextLine();
                        } while (continuar.equalsIgnoreCase("S"));

                        pedidoService.registrarPedido(usrId, pago, carrito);
                    }
                    case 3 -> {
                        System.out.print("ID del pedido a modificar: "); Long id = Long.parseLong(scanner.nextLine());
                        System.out.println("Nuevo Estado (1: PENDIENTE, 2: CONFIRMADO, 3: TERMINADO, 4: CANCELADO): ");
                        int estOpt = Integer.parseInt(scanner.nextLine());
                        Estado estado = switch(estOpt) {
                            case 1 -> Estado.PENDIENTE;
                            case 2 -> Estado.CONFIRMADO;
                            case 3 -> Estado.TERMINADO;
                            case 4 -> Estado.CANCELADO;
                            default -> null;
                        };
                        if (estado != null) {
                            pedidoService.actualizarEstadoPago(id, estado, null);
                            System.out.println("Estado del pedido actualizado correctamente.");
                        } else {
                            System.out.println("Opción de estado inválida.");
                        }
                    }
                    case 4 -> {
                        System.out.print("ID del pedido a eliminar: "); Long id = Long.parseLong(scanner.nextLine());
                        System.out.print("¿Confirmar baja lógica? (S/N): ");
                        if (scanner.nextLine().equalsIgnoreCase("S")) {
                            pedidoService.darDeBajaPedido(id);
                            System.out.println("Pedido dado de baja.");
                        }
                    }
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                opcion = -1;
            }
        } while (opcion != 0);
    }
}