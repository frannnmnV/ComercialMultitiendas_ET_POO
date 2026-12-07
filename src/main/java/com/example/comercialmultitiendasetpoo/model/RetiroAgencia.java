package com.example.comercialmultitiendasetpoo.model;

import java.time.LocalDate;
import java.util.List;

public class RetiroAgencia extends Pedido implements Enviable, Notificable {

    //region ATRIBUTOS
    private String agencia;
    private String sucursal;
    private double pesoKg;
    private int plazoRetiro;//endregion

    //region CONSTANTES
    public static final List<String> AGENCIAS = List.of(
            "Starken", "Chilexpress");

    private static final String PREFIJO = "AG-";

    public static final int SUCURSAL_MIN = 5;
    public static final int SUCURSAL_MAX = 100;//endregion


    //region CONSTRUCT
    public RetiroAgencia(Cliente cliente, int codigoPedido, String estado, LocalDate fechaPago, double montoCompra, String agencia, double pesoKg, int plazoRetiro, String sucursal) {
        super(cliente, codigoPedido, estado, fechaPago, montoCompra);
        setAgencia(agencia);
        setPesoKg(pesoKg);
        setPlazoRetiro(plazoRetiro);
        setSucursal(sucursal);
    }//endregion


    //region GET&SET
    public String getAgencia() {
        return agencia;
    }

    public void setAgencia(String agencia) {
        if (agencia == null || agencia.isBlank()){
            throw new IllegalArgumentException("Este campo no puede ser nulo o vacío.");
        }if (!AGENCIAS.contains(agencia)) {
            throw new IllegalArgumentException("Solos se aceptan Starken y Chilexpress como agencias.");
        }this.agencia = agencia;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if ((pesoKg < 0.1) || (pesoKg > 300)){
            throw new IllegalArgumentException("El peso solo debe estar entre 0,1 y 300 kilogramos.");
        }this.pesoKg = pesoKg;
    }

    public int getPlazoRetiro() {
        return plazoRetiro;
    }

    public void setPlazoRetiro(int plazoRetiro) {
        if((plazoRetiro < 1) || (plazoRetiro > 10)){
            throw new IllegalArgumentException("El plazo de retiro debe estar entre 1 o 10 días");
        }this.plazoRetiro = plazoRetiro;
    }

    public String getSucursal() {
        return sucursal;
    }

    public void setSucursal(String sucursal) {
        this.sucursal = validarLargo(sucursal, SUCURSAL_MIN, SUCURSAL_MAX);
    }//endregion


    //region METODOS
    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    protected void copiarDatosEspecificos(Pedido datos) {
        RetiroAgencia otro = (RetiroAgencia) datos;
        setAgencia(otro.getAgencia());
        setSucursal(otro.getSucursal());
        setPlazoRetiro(otro.getPlazoRetiro());
        setPesoKg(otro.getPesoKg());
    }

    @Override
    public double calcularCostoEnvio() {
        if (pesoKg > 5){
            return 1990 + 250 * Math.ceil(pesoKg - 5);
        }else{
            return 1990;
        }
    }


    @Override
    public String generarMensajeSMS() {
        return "Tu pedido está en estado " + getEstado()
                + ". Retira en " + getAgencia() + " en la sucursal " + getSucursal()
                + " antes de " + getPlazoRetiro() + " días.";
    }

    @Override
    public String generarMensajeEmail() {
        return "Asunto: Tu pedido está en estado " + getEstado() + "\n\n"
                + "Hola " + getCliente().getPrimerNombre() + ",\n"
                + "Retira en " + getAgencia() + " en la sucursal " + getSucursal() +
                ". Tienes " + getPlazoRetiro() + " días para hacerlo.\n\n"
                + "Comercial Multitiendas Sur";
    }
    @Override
    public String obtenerDescripcionEstado() {
        return switch (getEstado()) {
            case ESTADO_PAGADO -> "El pedido se encentra pagado y pronto empezará a prepararse.";
            case ESTADO_EN_PREPARACION -> "El pedido se empezó a preparar para entregarse a " + getAgencia();
            case ESTADO_LISTO -> "El pedido se ha dispuesto a manos de " + getAgencia()+ "y espera a ser llevado a la sucursal " + getSucursal();
            default -> "El cliente retiró el pedido en la sucursal " + getSucursal() + "sin problemas.";
        };
    }//endregion
}