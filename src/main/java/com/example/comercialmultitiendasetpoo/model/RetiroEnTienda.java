package com.example.comercialmultitiendasetpoo.model;

import java.time.LocalDate;
import java.util.List;

public class RetiroEnTienda extends Pedido implements Notificable{

    //region ATRIBUTOS
    private String sucursal;
    private String codigoRetiro;
    private int plazoRetiro;//endregion

    //region CONSTANTES
    public static final List<String> SUCURSALES = List.of(
            "Santiago", "Maipú", "Viña", "Coquimbo", "Concepción");

    private static final int CODIGO_RETIRO_LIM = 9;

    private static final String PREFIJO = "RT-";//endregion


    //region CONSTRUCT
    public RetiroEnTienda(Cliente cliente, int codigoPedido, String estado, LocalDate fechaPago, double montoCompra, String codigoRetiro, int plazoRetiro, String sucursal) {
        super(cliente, codigoPedido, estado, fechaPago, montoCompra);
        setCodigoRetiro(codigoRetiro);
        setPlazoRetiro(plazoRetiro);
        setSucursal(sucursal);
    }//endregion


    //region GET&SET
    public String getCodigoRetiro() {
        return codigoRetiro;
    }

    public void setCodigoRetiro(String codigoRetiro){
        if (codigoRetiro == null || codigoRetiro.isBlank()){
            throw new IllegalArgumentException("El código del pedido debe tener exactamente 9 dígitos numéricos.");
        }
        if(!codigoRetiro.matches("\\d{9}")){
            throw new IllegalArgumentException("El código del pedido debe tener exactamente 9 dígitos numéricos.");
        }
        this.codigoRetiro = validarLargo(codigoRetiro, CODIGO_RETIRO_LIM, CODIGO_RETIRO_LIM);
    }

    public int getPlazoRetiro(){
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
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    protected void copiarDatosEspecificos(Pedido datos) {
        RetiroEnTienda otro = (RetiroEnTienda) datos;
        setSucursal(otro.getSucursal());
        setCodigoRetiro(otro.getCodigoRetiro());
        setPlazoRetiro(otro.getPlazoRetiro());
    }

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
    }

    @Override
    public String obtenerDescripcionEstado() {
        return switch (getEstado()) {
            case ESTADO_PAGADO -> "El pedido se encentra pagado y pronto empezará a prepararse.";
            case ESTADO_EN_PREPARACION -> "El pedido se empezó a preparar para disponerse en el area de pickup.";
            case ESTADO_LISTO -> "El pedido está listo para ser recogido en la sucursal " + getSucursal();
            default -> "El cliente retiró el pedido en la sucursal " + getSucursal() + "sin problemas.";
        };
    }//endregion
}