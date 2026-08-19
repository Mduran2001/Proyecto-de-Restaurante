package proyectojava;

import javax.swing.JOptionPane;

// Clase principal del sistema de restaurante con interfaz basada en JOptionPane.
public class Main {
    private static final String ERROR_OPCION = "ERROR";
    // Nodo simple para enlazar pedidos registrados durante la ejecucion.
    private static class NodoOrden {

        private final Producto dato;
        private NodoOrden siguiente;
        private NodoOrden(Producto dato) {
            this.dato = dato;
        }
    }
    // Registro enlazado de pedidos sin usar colecciones de Java.
    private static class RegistroOrdenes {
        private NodoOrden cabeza;
        private NodoOrden cola;
        // Inserta un pedido al final de la lista.
        private void agregar(Producto orden) {
            NodoOrden nuevo = new NodoOrden(orden);
            if (cabeza == null) {
                cabeza = nuevo;
                cola = nuevo;
                return;
            }
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        // Busca un pedido por su numero de orden.
        private Producto buscarPorNumero(int numeroOrden) {
            NodoOrden actual = cabeza;
            while (actual != null) {
                if (actual.dato.getNumeroOrden() == numeroOrden) {
                    return actual.dato;
                }
                actual = actual.siguiente;
            }
            return null;
        }
        // Genera un texto con todos los pedidos registrados.
        private String mostrar() {
            if (cabeza == null) {
                return "No hay pedidos registrados.";
            }
            StringBuilder texto = new StringBuilder();
            NodoOrden actual = cabeza;
            while (actual != null) {
                texto.append(actual.dato).append("\n\n");
                actual = actual.siguiente;
            }
            return texto.toString();
        }
    }
    // Punto de entrada de la aplicacion.
    public static void main(String[] args) {
        Reserva reserva = new Reserva();
        reserva.inicializarMesasPorDefecto();
        Clientes clientes = new Clientes();
        Empleado empleado = new Empleado();
        DetallePedido detallePedido = new DetallePedido();
        RegistroOrdenes ordenes = new RegistroOrdenes();
        int siguienteNumeroOrden = 1;
        int siguienteNumeroFactura = 1;
        // Bucle principal del menu.
        boolean continuar = true;
        while (continuar) {
            // Menu principal mostrado al usuario.
            String menu = """
					===== SISTEMA RESTAURANTE =====
					1. Registrar empleado
					2. Ver mesas
					3. Reservar mesa
					4. Ocupar mesa
					5. Ver menu
					6. Ver reservas
					7. Registrar devolucion/cancelacion
					8. Ver incidencias
					9. Liberar mesa
					0. Salir

					Seleccione una opcion:
					""";

            // Captura de opcion del usuario.
            String entrada = JOptionPane.showInputDialog(null, menu, "Menu principal", JOptionPane.QUESTION_MESSAGE);
            if (entrada == null) {
                mostrarTexto("Error", ERROR_OPCION);
                continue;
            }
            if (entrada.trim().isEmpty()) {
                mostrarTexto("Error", ERROR_OPCION);
                continue;
            }
            try {
                int opcion = Integer.parseInt(entrada.trim());
                // Despacha la accion segun opcion del menu.
                switch (opcion) {
                    case 1 ->
                        registrarEmpleado(empleado);
                    case 2 ->
                        mostrarTexto(
                                "Mesas registradas",
                                reserva.mostrarMesasEnOrden() + "\n" + reserva.resumenEstadoMesas());
                    case 3 -> {
                        Reserva.ReservaRegistro registro = registrarReserva(reserva);
                        Producto orden = registrarPedidoParaMesa(reserva, siguienteNumeroOrden, registro.getNombreCliente(), registro.getNumeroMesa());
                        siguienteNumeroOrden++;
                        ordenes.agregar(orden);
                        mostrarTexto("Pedido", "Pedido registrado correctamente.\n" + orden);
                    }
                    case 4 -> {
                        Producto orden = ocuparMesa(reserva);
                        siguienteNumeroOrden++;
                        ordenes.agregar(orden);
                        mostrarTexto("Pedido", "Pedido registrado correctamente.\n" + orden);
                    }
                    case 5 ->
                        mostrarTexto("Menu", Producto.mostrarMenu());
                    case 6 ->
                        mostrarTexto(
                                "Reservas",
                                "Inicio a fin:\n" + reserva.mostrarReservasDesdeInicio()
                                + "\nFin a inicio:\n" + reserva.mostrarReservasDesdeFinal());
                    case 7 ->
                        registrarIncidencia(detallePedido, empleado);
                    case 8 ->
                        mostrarTexto("Incidencias", detallePedido.mostrarIncidencias());
                    case 9 ->
                        liberarMesa(reserva);
                    case 0 ->
                        continuar = false;
                    default ->
                        throw new IllegalArgumentException(ERROR_OPCION);
                }
            } catch (RuntimeException e) {
                // Manejo unificado de errores para entradas invalidas o reglas de negocio.
                mostrarTexto("Error", e.getMessage());
            }
        }
    }
    // Registra el empleado que atiende en turno.
    private static void registrarEmpleado(Empleado empleado) {
        String nombre = pedirTexto("Ingrese el nombre del empleado que va a trabajar:");
        empleado.setNombre(nombre);
        mostrarTexto("Empleado", "Empleado registrado: " + empleado.getNombre());
    }
    // Registra una reserva validando mesa disponible y formato de fecha.
    private static Reserva.ReservaRegistro registrarReserva(Reserva reserva) {
        String nombreCliente = pedirTexto("Ingrese nombre del cliente:");
        if (reserva.existeReservaCliente(nombreCliente)) {
            throw new IllegalArgumentException("El cliente ya tiene una reserva registrada.");
        }
        String fechaTexto = pedirTexto("Ingrese fecha y hora de reserva (puede ser cualquier formato):");
        String mesasDisponibles = reserva.mostrarMesasLibres();
        String mensajeMesa = mesasDisponibles + "\n\nElija la mesa que desea reservar:";
        String entradaMesa = JOptionPane.showInputDialog(null, mensajeMesa, "Reservar mesa", JOptionPane.QUESTION_MESSAGE);
        if (entradaMesa == null) {
            throw new IllegalArgumentException("Operacion cancelada por el usuario.");
        }
        int numeroMesa = Integer.parseInt(entradaMesa.trim());
        Reserva.ReservaRegistro registro = reserva.registrarReserva(nombreCliente, fechaTexto, numeroMesa);
        mostrarTexto("Reserva", "Reserva registrada:\n" + registro);
        return registro;
    }
    // Marca una mesa como ocupada cuando un cliente llega y toma la mesa.
    private static Producto ocuparMesa(Reserva reserva) {
        String mesasDisponibles = reserva.mostrarMesasLibres();
        String nombreCliente = pedirTexto("Ingrese nombre del cliente para ocupar la mesa:");
        String mensajeMesa = mesasDisponibles + "\n\nElija la mesa que desea ocupar:";
        String entradaMesa = JOptionPane.showInputDialog(null, mensajeMesa, "Ocupar mesa", JOptionPane.QUESTION_MESSAGE);
        if (entradaMesa == null) {
            throw new IllegalArgumentException("Operacion cancelada por el usuario.");
        }
        int numeroMesa = Integer.parseInt(entradaMesa.trim());
        Mesa mesa = reserva.buscarMesa(numeroMesa);
        if (mesa == null) {
            throw new IllegalArgumentException("No existe la mesa numero " + numeroMesa + ".");
        }
        if (!Mesa.ESTADO_LIBRE.equals(mesa.getEstado())) {
            throw new IllegalArgumentException("La mesa " + numeroMesa + " no esta libre en este momento.");
        }
        mesa.setPedidoActual("Sin pedido");
        mesa.setEstado(Mesa.ESTADO_OCUPADA);
        mostrarTexto("Mesa", "La mesa " + numeroMesa + " ahora esta ocupada para " + nombreCliente + " y sin pedido.");
        return registrarPedidoParaMesa(reserva, 0, nombreCliente, numeroMesa);
    }
    // Libera una mesa cuando la atencion termina.
    private static void liberarMesa(Reserva reserva) {
        String mesasOcupadas = reserva.mostrarMesasOcupadas();
        if (mesasOcupadas.equals("No hay mesas ocupadas en este momento.")) {
            mostrarTexto("Liberar mesa", mesasOcupadas);
            return;
        }
        String entradaMesa = JOptionPane.showInputDialog(null,
                mesasOcupadas + "\n\nElija la mesa que desea liberar:",
                "Liberar mesa", JOptionPane.QUESTION_MESSAGE);
        if (entradaMesa == null) {
            throw new IllegalArgumentException("Operacion cancelada por el usuario.");
        }
        int numeroMesa = Integer.parseInt(entradaMesa.trim());
        Mesa mesa = reserva.buscarMesa(numeroMesa);
        if (mesa == null) {
            throw new IllegalArgumentException("No existe la mesa numero " + numeroMesa + ".");
        }
        if (!Mesa.ESTADO_OCUPADA.equals(mesa.getEstado())) {
            throw new IllegalArgumentException("La mesa " + numeroMesa + " no esta ocupada.");
        }
        mesa.setPedidoActual("Sin pedido");
        mesa.setEstado(Mesa.ESTADO_LIBRE);
        mostrarTexto("Mesa", "La mesa " + numeroMesa + " ahora esta libre.");
    }
    // Registra un pedido para la mesa asociada a la reserva del cliente.
    private static Producto registrarPedido(Reserva reserva, int numeroOrden) {
        String nombreCliente = pedirTexto("Ingrese nombre del cliente:");
        int numeroMesa;
        try {
            numeroMesa = reserva.buscarNumeroMesaPorCliente(nombreCliente);
            mostrarTexto("Reserva encontrada", "Se usara la mesa " + numeroMesa + " para el cliente " + nombreCliente + ".");
        } catch (IllegalArgumentException e) {
            numeroMesa = pedirEntero("No existe reserva para ese cliente. Ingrese numero de mesa manualmente:");
        }
        return registrarPedidoParaMesa(reserva, numeroOrden, nombreCliente, numeroMesa);
    }
    // Crea un pedido a partir de una mesa ya determinada, mostrando el menu en la misma pantalla.
    private static Producto registrarPedidoParaMesa(Reserva reserva, int numeroOrden, String nombreCliente, int numeroMesa) {
        Mesa mesa = reserva.buscarMesa(numeroMesa);
        if (mesa == null) {
            throw new IllegalArgumentException("No existe la mesa indicada.");
        }
        if (Mesa.ESTADO_RESERVADA.equals(mesa.getEstado())) {
            mesa.setEstado(Mesa.ESTADO_OCUPADA);
        }
        int ordenFinal = numeroOrden <= 0 ? 1 : numeroOrden;
        Producto orden = new Producto(ordenFinal, numeroMesa, Producto.ESTADO_PENDIENTE);
        String menuCompleto = "MENU RESTAURANTE\n\n" + Producto.mostrarMenuNumerado() + "\nCliente: " + nombreCliente + "\nMesa: " + numeroMesa + "\n\nIngrese los numeros de los platillos separados por coma.\nEscriba 0 para terminar.";
        String entrada = JOptionPane.showInputDialog(null, menuCompleto, "Seleccion de menu", JOptionPane.QUESTION_MESSAGE);
        if (entrada == null) {
            throw new IllegalArgumentException(ERROR_OPCION);
        }
        String[] selecciones = entrada.split(",");
        for (String seleccion : selecciones) {
            String valor = seleccion.trim();
            if (valor.isEmpty()) {
                continue;
            }
            if (valor.equals("0")) {
                break;
            }
            int opcion;
            try {
                opcion = Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(ERROR_OPCION);
            }
            Producto.ItemMenu item;
            try {
                item = Producto.buscarItemPorNumero(opcion);
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(ERROR_OPCION);
            }
            orden.agregarItemAlPedido(item.getNombre());
        }
        if (!orden.tieneItems()) {
            throw new IllegalArgumentException(ERROR_OPCION);
        }
        mesa.setPedidoActual("Orden #" + orden.getNumeroOrden());
        return orden;
    }
    // Registra una incidencia en la pila de detalle de pedidos.
    private static void registrarIncidencia(DetallePedido detallePedido, Empleado empleado) {
        String pedido = pedirTexto("Ingrese pedido afectado:");
        String motivo = pedirTexto("Ingrese motivo (devolucion o cancelacion):");
        String responsable;
        if (empleado.getNombre() == null || empleado.getNombre().isBlank()) {
            responsable = pedirTexto("Ingrese responsable:");
        } else {
            responsable = empleado.getNombre();
        }
        detallePedido.ingresarIncidencia(pedido, motivo, "", responsable);
        mostrarTexto("Incidencia", "Incidencia registrada correctamente.");
    }
    // Solicita un numero entero desde un cuadro de texto.
    private static int pedirEntero(String mensaje) {
        String valor = pedirTexto(mensaje);
        return Integer.parseInt(valor.trim());
    }
    // Solicita texto general al usuario.
    private static String pedirTexto(String mensaje) {
        String valor = JOptionPane.showInputDialog(null, mensaje, "Sistema restaurante", JOptionPane.QUESTION_MESSAGE);
        if (valor == null) {
            throw new IllegalArgumentException("Operacion cancelada por el usuario.");
        }
        return valor.trim();
    }
    // Muestra mensajes informativos en cuadro de dialogo.
    private static void mostrarTexto(String titulo, String contenido) {
        JOptionPane.showMessageDialog(null, contenido, titulo, JOptionPane.INFORMATION_MESSAGE);
    }
}
