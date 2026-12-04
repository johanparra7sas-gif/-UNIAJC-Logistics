
package com.uniajc.logistics.model;

import com.uniajc.logistics.observer.EventoEstadoPedido;
import com.uniajc.logistics.observer.ObservadorPedido;
import com.uniajc.logistics.observer.ObservadorPago;
import com.uniajc.logistics.state.EstadoPedido;
import com.uniajc.logistics.state.EstadoPendiente;
import com.uniajc.logistics.strategy.DatosEnvio;
import com.uniajc.logistics.strategy.EstrategiaEnvio;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public class Pedido {

    private final String id;
    private final Map<String, Integer> productos;
    private final BigDecimal montoBase;
    private BigDecimal montoTotal;
    private BigDecimal costoEnvio = BigDecimal.ZERO;
    private final boolean clienteConHistorial;
    private String destino;

    private EstadoPedido estado;
    private EstrategiaEnvio estrategiaEnvio;

    private final List<ObservadorPedido> observadores =
            new ArrayList<>();

    private final List<ObservadorPago> observadoresPago =
            new ArrayList<>();

    public Pedido(
            String id,
            Map<String, Integer> productos,
            BigDecimal montoTotal,
            boolean clienteConHistorial,
            String destino
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "El ID del pedido es obligatorio"
            );
        }

        if (productos == null || productos.isEmpty()) {
            throw new IllegalArgumentException(
                    "El pedido debe contener productos"
            );
        }

        if (montoTotal == null || montoTotal.signum() < 0) {
            throw new IllegalArgumentException(
                    "El monto no puede ser negativo"
            );
        }

        if (destino == null || destino.isBlank()) {
            throw new IllegalArgumentException(
                    "El destino es obligatorio"
            );
        }

        productos.forEach((producto, cantidad) -> {
            if (producto == null || producto.isBlank()
                    || cantidad == null || cantidad <= 0) {
                throw new IllegalArgumentException(
                        "Los productos y cantidades deben ser validos"
                );
            }
        });

        this.id = id;
        this.productos = Map.copyOf(productos);
        this.montoBase = montoTotal;
        this.montoTotal = montoTotal;
        this.clienteConHistorial = clienteConHistorial;
        this.destino = destino;
        this.estado = new EstadoPendiente();
    }

    public String id() {
        return id;
    }

    public Map<String, Integer> productos() {
        return productos;
    }

    public BigDecimal montoTotal() {
        return montoTotal;
    }

    public BigDecimal costoEnvio() {
        return costoEnvio;
    }

    public boolean clienteConHistorial() {
        return clienteConHistorial;
    }

    public String destino() {
        return destino;
    }

    public String estado() {
        return estado.nombre();
    }

    public EstadoPedido estadoActual() {
        return estado;
    }

    // =========================
    // PATRON OBSERVER
    // =========================

    public void registrarObservador(ObservadorPedido observador) {
        Objects.requireNonNull(
                observador,
                "El observador no puede ser nulo"
        );

        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void eliminarObservador(ObservadorPedido observador) {
        observadores.remove(observador);
    }

    public void registrarObservadorPago(ObservadorPago observador) {
        Objects.requireNonNull(
                observador,
                "El observador de pago no puede ser nulo"
        );

        if (!observadoresPago.contains(observador)) {
            observadoresPago.add(observador);
        }
    }

    private void notificarObservadores(EventoEstadoPedido evento) {
        for (ObservadorPedido observador
                : List.copyOf(observadores)) {
            observador.actualizar(evento);
        }
    }

    private void notificarPago(EventoEstadoPedido evento) {
        for (ObservadorPago observador
                : List.copyOf(observadoresPago)) {
            observador.pedidoPagado(evento);
        }
    }

    private EventoEstadoPedido cambiarEstado(
            Supplier<EstadoPedido> transicion
    ) {
        String estadoAnterior = estado.nombre();

        EstadoPedido nuevoEstado = transicion.get();

        estado = nuevoEstado;

        EventoEstadoPedido evento = new EventoEstadoPedido(
                id,
                estadoAnterior,
                nuevoEstado.nombre(),
                Instant.now()
        );

        notificarObservadores(evento);

        return evento;
    }

    // =========================
    // PATRON STRATEGY
    // =========================

    public void seleccionarEstrategiaEnvio(
            EstrategiaEnvio estrategia,
            DatosEnvio datos
    ) {
        estado.validarCambioEstrategia();

        Objects.requireNonNull(
                estrategia,
                "La estrategia de envio es obligatoria"
        );

        Objects.requireNonNull(
                datos,
                "Los datos de envio son obligatorios"
        );

        BigDecimal nuevoCosto = estrategia.calcularCosto(datos);

        if (nuevoCosto == null || nuevoCosto.signum() < 0) {
            throw new IllegalArgumentException(
                    "El costo de envio no puede ser nulo ni negativo"
            );
        }

        this.estrategiaEnvio = estrategia;
        this.costoEnvio = nuevoCosto;
        this.montoTotal = montoBase.add(costoEnvio);
    }

    public EstrategiaEnvio estrategiaEnvio() {
        return estrategiaEnvio;
    }

    // =========================
    // PATRON COMMAND
    // =========================

    private void validarModificacionAntesDeEnvio() {
        estado.validarModificacionPedido();
    }

    public void aplicarDescuento(BigDecimal descuento) {
        validarModificacionAntesDeEnvio();

        Objects.requireNonNull(
                descuento,
                "El descuento no puede ser nulo"
        );

        if (descuento.signum() <= 0) {
            throw new IllegalArgumentException(
                    "El descuento debe ser mayor que cero"
            );
        }

        if (descuento.compareTo(montoTotal) > 0) {
            throw new IllegalArgumentException(
                    "El descuento no puede superar el monto total"
            );
        }

        montoTotal = montoTotal.subtract(descuento);
    }

    public void restaurarMontoTotal(BigDecimal montoAnterior) {
        validarModificacionAntesDeEnvio();

        Objects.requireNonNull(
                montoAnterior,
                "El monto anterior no puede ser nulo"
        );

        if (montoAnterior.signum() < 0) {
            throw new IllegalArgumentException(
                    "El monto anterior no puede ser negativo"
            );
        }

        montoTotal = montoAnterior;
    }

    public void cambiarDestino(String nuevaDireccion) {
        validarModificacionAntesDeEnvio();

        if (nuevaDireccion == null || nuevaDireccion.isBlank()) {
            throw new IllegalArgumentException(
                    "La nueva direccion es obligatoria"
            );
        }

        destino = nuevaDireccion;
    }

    // =========================
    // PATRON STATE
    // =========================

    public void pagar() {
        EventoEstadoPedido evento =
                cambiarEstado(() -> estado.pagar());

        notificarPago(evento);
    }

    public void iniciarPreparacion() {
        cambiarEstado(() -> estado.iniciarPreparacion());
    }

    public void enviar() {
        cambiarEstado(() -> estado.enviar());
    }

    public void entregar() {
        cambiarEstado(() -> estado.entregar());
    }

    public void cancelar() {
        cambiarEstado(() -> estado.cancelar());
    }
}



