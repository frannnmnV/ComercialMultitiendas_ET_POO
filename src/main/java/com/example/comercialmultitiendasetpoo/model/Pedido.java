package com.example.comercialmultitiendasetpoo.model;

import java.time.LocalDate;
import java.util.List;

public abstract class Pedido {

    //region ATRIBUTOS
    private int codigoPedido;
    private LocalDate fechaPago;
    private double montoCompra;
    private Cliente cliente;
    private String estado;//endregion


    //region CONSTANTES
    public static final String ESTADO_PAGADO = "Pagado";
    public static final String ESTADO_EN_PREPARACION = "En preparación";
    public static final String ESTADO_LISTO = "Listo";
    public static final String ESTADO_ENTREGADO = "Entregado";

    //lista para ayudar al flujo de estados
    public static final List<String> ESTADOS = List.of(
            ESTADO_PAGADO, ESTADO_EN_PREPARACION, ESTADO_LISTO, ESTADO_ENTREGADO
    );//endregion


    //region CONSTRUCT
    public Pedido(Cliente cliente, int codigoPedido, String estado, LocalDate fechaPago, double montoCompra) {
        setCliente(cliente);
        setCodigoPedido(codigoPedido);
        setEstado(estado);
        setFechaPago(fechaPago);
        setMontoCompra(montoCompra);
    }//endregion


    //region GET&SET
    public abstract String getPrefijo();

    public double getMontoCompra() {
        return montoCompra;
    }

    public void setMontoCompra(double montoCompra) {
        if (montoCompra < 1000) {
            throw new IllegalArgumentException("El monto de compra no puede menor que $1.000");
        }this.montoCompra = montoCompra;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        if (fechaPago == null || fechaPago.isAfter(LocalDate.now())){
            throw new IllegalArgumentException("La fecha de pago es obligatoria no puede ser posterior a hoy.");
        }this.fechaPago = fechaPago;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()){
            throw new IllegalArgumentException("Este campo no puede ser nulo o vacío.");
        }if (!ESTADOS.contains(estado)) {
            throw new IllegalArgumentException("Estado inválido. Valores permitidos");
        }this.estado = estado;
    }

    public int getCodigoPedido() {
        return codigoPedido;
    }

    public void setCodigoPedido(int codigoPedido) {
        if((codigoPedido < 0) || (codigoPedido > 999999)){
            throw new IllegalArgumentException("El código del pedido debe tener exactamente 6 dígitos numéricos.");
        }this.codigoPedido = codigoPedido;
    }

    public void setCodigoPedido(String codigoPedido){
        if (codigoPedido == null || !codigoPedido.trim().matches("\\d{6}")) {
            throw new IllegalArgumentException("El código del pedido debe tener exactamente 6 dígitos numéricos.");
        }setCodigoPedido(Integer.parseInt(codigoPedido.trim()));
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente){
        if (cliente == null){
            throw new IllegalArgumentException("Este campo no puede ser nulo.");
        }this.cliente = cliente;
    }//endregion


    //region METODOS
    /**
     * Copia los datos editables de otro pedido del mismo tipo y código sobre este objeto.
     * El cliente no se toca aquí: lo reasigna el repositorio para mantener las listas de los clientes.
     */
    public void actualizarDatos(Pedido datos) {
        if (datos == null || datos.getClass() != getClass() || datos.getCodigoPedido() != codigoPedido) {
            throw new IllegalArgumentException("Los datos deben corresponder al mismo tipo y código de pedido.");
        }
        setFechaPago(datos.getFechaPago());
        setMontoCompra(datos.getMontoCompra());
        setEstado(datos.getEstado());
        copiarDatosEspecificos(datos);
    }

    /** Cada tipo copia sus propios campos; {@code datos} siempre es de la misma clase que this. */
    protected abstract void copiarDatosEspecificos(Pedido datos);

    public boolean avanzarEstado() {
        int indice = ESTADOS.indexOf(estado);
        if (indice == -1 || indice == ESTADOS.size() - 1) {
            return false;
        }
        estado = ESTADOS.get(indice + 1);
        return true;
    }

    public String generarCodigoCompleto(){
        return (String.format("%s%06d", getPrefijo(), getCodigoPedido()));
    }

    public abstract String obtenerDescripcionEstado();

    ///Creado para las variables cuyas restricciones son unicamente un limite de caracteres y notnull
    protected static String validarLargo(String valor, int min, int max) {
        if (valor == null || valor.isBlank()){
            throw new IllegalArgumentException("Este campo no puede ser nulo o vacío.");
        }String limpio = valor.trim();
        if (limpio.length() < min || limpio.length() > max){
            throw new IllegalArgumentException("Este campo debe tener entre " + min + " y " + max + " caracteres.");
        }return limpio;
    }//endregion
}