package com.example.comercialmultitiendasetpoo.model;

import java.time.LocalDate;
import java.util.List;

public class RetiroEnTienda extends Pedido implements Notificable{

    //region ATRIBUTOS
    public static final List<String> SUCURSALES = List.of(
            "Santiago", "Maipú", "Viña", "La Serena", "Concepción");

    private String sucursal;
    private int codigoRetiro;
    private int plazoRetiro;//endregion


    //region CONSTRUCT
    public RetiroEnTienda(Cliente cliente, int codigoPedido, String estado, LocalDate fechaPago, double montoCompra, int codigoRetiro, int plazoRetiro, String sucursal) {
        super(cliente, codigoPedido, estado, fechaPago, montoCompra);
        setCodigoRetiro(codigoRetiro);
        setPlazoRetiro(plazoRetiro);
        setSucursal(sucursal);
    }//endregion


    //region GET&SET
    public int getCodigoRetiro() {
        return codigoRetiro;
    }

    public void setCodigoRetiro(int codigoRetiro) {
        if((codigoRetiro < 0) || (codigoRetiro > 999999999)){
            throw new IllegalArgumentException("El codigo de retiro solo puede estar entre 000000000 y 999999999");
        }this.codigoRetiro = codigoRetiro;
    }

    public int getPlazoRetiro() {
        return plazoRetiro;
    }

    public void setPlazoRetiro(int plazoRetiro) {
        if((plazoRetiro < 1) || (plazoRetiro > 7)){
            throw new IllegalArgumentException("El plazo de retiro debe estar entre 1 o 7 días");
        }this.plazoRetiro = plazoRetiro;
    }

    public String getSucursal() {
        return sucursal;
    }

    public void setSucursal(String sucursal) {
        if (sucursal == null || sucursal.isBlank()){
            throw new IllegalArgumentException("Este campo no puede ser nulo o vacío.");
        }if (!SUCURSALES.contains(sucursal)) {
            throw new IllegalArgumentException("Debes ingresar una sucursal existente.");
        }this.sucursal = sucursal;
    }//endregion


    //region METODOS
    @Override
    public String generarMensajeSMS() {
        return "Tu pedido está en estado " + getEstado()
                + ". Retira en " + getSucursal() + " con el codigo " + getCodigoRetiro()
                + " antes de " + getPlazoRetiro() + " días.";
    }

    @Override
    public String generarMensajeEmail() {
        return "Asunto: Tu pedido está en estado " + getEstado() + "\n\n"
                + "Hola " + getCliente().getPrimerNombre() + ",\n"
                + "retira tu pedido en la sucursal " + getSucursal() + " con el código de retiro "
                + getCodigoRetiro() + ". Tienes " + getPlazoRetiro() + " días para hacerlo.\n\n"
                + "Comercial Multitiendas Sur";
    }//endregion
}
