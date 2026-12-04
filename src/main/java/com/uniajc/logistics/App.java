
package com.uniajc.logistics;

import com.uniajc.logistics.chain.ResultadoValidacion;
import com.uniajc.logistics.chain.ValidadorCobertura;
import com.uniajc.logistics.chain.ValidadorFraude;
import com.uniajc.logistics.chain.ValidadorPedido;
import com.uniajc.logistics.chain.ValidadorStock;
import com.uniajc.logistics.model.Pedido;
import com.uniajc.logistics.observer.AuditoriaLogger;
import com.uniajc.logistics.observer.BodegaListener;
import com.uniajc.logistics.observer.ClienteNotificador;
import com.uniajc.logistics.strategy.DatosEnvio;
import com.uniajc.logistics.strategy.EstrategiaEnvio;
import com.uniajc.logistics.strategy.EnvioEstandar;
import com.uniajc.logistics.strategy.EnvioExpress;
import com.uniajc.logistics.strategy.EnvioInternacional;
import com.uniajc.logistics.strategy.EnvioEconomico;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.function.Supplier;

public class App {

    private static final Scanner SCANNER = new Scanner(System.in);

    private static final Map<String, Integer> INVENTARIO = Map.of(
            "Laptop", 10,
            "Mouse",  20,
            "Teclado", 15,
            "Monitor", 8,
            "Celular", 12
    );

    private static final Set<String> DESTINOS_CUBIERTOS = Set.of(
            "Cali",
            "Bogota",
            "Medellin",
            "Barranquilla",
            "Cartagena"
    );

    private static final Map<String, Supplier<EstrategiaEnvio>> ESTRATEGIAS =
            Map.of(
                    "1", EnvioEstandar::new,
                    "2", EnvioExpress::new,
                    "3", EnvioInternacional::new,
                    "4", EnvioEconomico::new
            );

    public static void main(String[] args) {

        System.out.println("==========================================");
        System.out.println("          UNIAJC LOGISTICS CORE");
        System.out.println("       SISTEMA DE GESTION DE PEDIDOS");
        System.out.println("==========================================");

        mostrarInventario();

        System.out.println("\n--- DATOS DEL CLIENTE Y PEDIDO ---");

        String nombreCliente = leerTexto("Nombre del cliente: ");

        Map<String, Integer> productos = leerProductos();

        BigDecimal montoBase = leerDecimal(
                "Valor total de los productos: $"
        );

        BigDecimal peso = leerDecimal(
                "Peso total del pedido en kilogramos: "
        );

        String destino = leerTexto(
                "Destino (Cali, Bogota, Medellin, Barranquilla o Cartagena): "
        );

        boolean tieneHistorial = leerHistorial();

        String idPedido = "PED-" + System.currentTimeMillis();

        Pedido pedido = new Pedido(
                idPedido,
                productos,
                montoBase,
                tieneHistorial,
                destino
        );

        pedido.registrarObservador(new ClienteNotificador());
        pedido.registrarObservador(new AuditoriaLogger());
        pedido.registrarObservadorPago(new BodegaListener());

        System.out.println("\n==========================================");
        System.out.println("             RESUMEN DEL PEDIDO");
        System.out.println("==========================================");

        System.out.println("Cliente: " + nombreCliente);
        System.out.println("Pedido: " + pedido.id());
        System.out.println("Productos: " + pedido.productos());
        System.out.println("Valor de productos: $" + montoBase);
        System.out.println("Destino: " + pedido.destino());
        System.out.println("Estado: " + pedido.estado());

        // PATRON CHAIN OF RESPONSIBILITY

        ValidadorPedido stock =
                new ValidadorStock(INVENTARIO);

        ValidadorPedido fraude =
                new ValidadorFraude(new BigDecimal("5000.00"));

        ValidadorPedido cobertura =
                new ValidadorCobertura(DESTINOS_CUBIERTOS);

        stock.establecerSiguiente(fraude)
                .establecerSiguiente(cobertura);

        System.out.println("\n--- VALIDACION DEL PEDIDO ---");

        ResultadoValidacion resultado = stock.validar(pedido);

        if (!resultado.aprobado()) {

            System.out.println("\nPEDIDO RECHAZADO");
            System.out.println("Motivo: " + resultado.motivo());

            return;
        }

        System.out.println("Resultado: " + resultado.motivo());
        System.out.println("Pedido aprobado.");

        // PATRON STRATEGY

        System.out.println("\n--- MODALIDADES DE ENVIO ---");
        System.out.println("1. Envio estandar");
        System.out.println("2. Envio express");
        System.out.println("3. Envio internacional");
        System.out.println("4. Envio economico");

        EstrategiaEnvio estrategia = seleccionarEstrategia();

        DatosEnvio datos = new DatosEnvio(
                peso,
                new BigDecimal("10.00"),
                new BigDecimal("3.00"),
                new BigDecimal("15.00"),
                "Nacional",
                new BigDecimal("30.00"),
                new BigDecimal("5.00")
        );

        pedido.seleccionarEstrategiaEnvio(
                estrategia,
                datos
        );

        System.out.println("\n--- COTIZACION DEL ENVIO ---");

        System.out.println("Modalidad: " + estrategia.getClass().getSimpleName());
        System.out.println("Peso: " + peso + " kg");
        System.out.println("Costo de envio: $" + pedido.costoEnvio());
        System.out.println("Valor de productos: $" + montoBase);
        System.out.println("TOTAL A PAGAR: $" + pedido.montoTotal());

        // CONFIRMACION DEL CLIENTE

        System.out.println("\n--- CONFIRMACION DEL PEDIDO ---");

        System.out.println("1. Confirmar y pagar pedido");
        System.out.println("2. Cancelar pedido");

        String confirmacion = leerOpcion(List.of("1", "2"));

        if (confirmacion.equals("2")) {

            pedido.cancelar();

            System.out.println("\nEl cliente cancelo el pedido.");
            System.out.println("Estado final: " + pedido.estado());

            return;
        }

        // PATRON STATE

        System.out.println("\n--- PROCESAMIENTO DEL PEDIDO ---");

        pedido.pagar();

        System.out.println("Estado: " + pedido.estado());

        pedido.iniciarPreparacion();

        System.out.println("Estado: " + pedido.estado());

        pedido.enviar();

        System.out.println("Estado: " + pedido.estado());

        pedido.entregar();

        System.out.println("Estado: " + pedido.estado());

        System.out.println("\n==========================================");
        System.out.println("          RESUMEN FINAL DEL PEDIDO");
        System.out.println("==========================================");

        System.out.println("Cliente: " + nombreCliente);
        System.out.println("Identificador: " + pedido.id());
        System.out.println("Productos: " + pedido.productos());
        System.out.println("Destino: " + pedido.destino());
        System.out.println("Costo de envio: $" + pedido.costoEnvio());
        System.out.println("Total pagado: $" + pedido.montoTotal());
        System.out.println("Estado final: " + pedido.estado());

        System.out.println("\nPEDIDO COMPLETADO CORRECTAMENTE.");
        System.out.println("Gracias por utilizar UNIAJC Logistics Core.");
    }

    private static void mostrarInventario() {

        System.out.println("\n--- PRODUCTOS DISPONIBLES ---");

        INVENTARIO.forEach((producto, cantidad) ->
                System.out.println(
                        producto + " | Existencias: " + cantidad
                )
        );

        System.out.println(
                "\nEscribe FIN cuando termines de agregar productos."
        );
    }

    
private static Map<String, Integer> leerProductos() {

    Map<String, Integer> productos = new LinkedHashMap<>();

    while (productos.isEmpty()
            || !productos.containsKey("FIN")) {

        String nombre = leerTexto(
                "\nNombre del producto (o FIN para terminar): "
        );

        if (nombre.equalsIgnoreCase("FIN")) {

            if (productos.isEmpty()) {
                System.out.println(
                        "Debes ingresar al menos un producto."
                );
                continue;
            }

            break;
        }

        String productoRegistrado = INVENTARIO.keySet()
                .stream()
                .filter(producto -> producto.equalsIgnoreCase(nombre))
                .findFirst()
                .orElse(null);

        if (productoRegistrado == null) {
            System.out.println(
                    "Producto no encontrado. Selecciona uno del inventario."
            );
            continue;
        }

        Integer cantidad = leerEntero(
                "Cantidad solicitada: "
        );

        productos.merge(
                productoRegistrado,
                cantidad,
                Integer::sum
        );
    }

    return productos;
}


    private static EstrategiaEnvio seleccionarEstrategia() {

        Supplier<EstrategiaEnvio> seleccion;

        do {

            String opcion = leerOpcion(
                    List.of("1", "2", "3", "4")
            );

            seleccion = ESTRATEGIAS.get(opcion);

        } while (seleccion == null);

        return seleccion.get();
    }

    private static boolean leerHistorial() {

        System.out.println("\n¿El cliente tiene historial de compras?");
        System.out.println("1. Si");
        System.out.println("2. No");

        return leerOpcion(List.of("1", "2")).equals("1");
    }

    private static String leerTexto(String mensaje) {

        String valor;

        do {

            System.out.print(mensaje);
            valor = SCANNER.nextLine().trim();

        } while (valor.isBlank());

        return valor;
    }

    private static String leerOpcion(List<String> opciones) {

        String opcion;

        do {

            System.out.print("Seleccione una opcion: ");
            opcion = SCANNER.nextLine().trim();

        } while (!opciones.contains(opcion));

        return opcion;
    }

    private static int leerEntero(String mensaje) {

        while (true) {

            try {

                System.out.print(mensaje);

                int valor = Integer.parseInt(
                        SCANNER.nextLine().trim()
                );

                if (valor > 0) {
                    return valor;
                }

                System.out.println(
                        "Ingrese una cantidad mayor que cero."
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Ingrese un numero entero valido."
                );
            }
        }
    }

    private static BigDecimal leerDecimal(String mensaje) {

        while (true) {

            try {

                System.out.print(mensaje);

                BigDecimal valor = new BigDecimal(
                        SCANNER.nextLine().trim().replace(",", ".")
                );

                if (valor.signum() > 0) {
                    return valor;
                }

                System.out.println(
                        "El valor debe ser mayor que cero."
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Ingrese un valor numerico valido."
                );
            }
        }
    }
}
