package com.example.comercialmultitiendasetpoo.model;


import java.time.LocalDate;
import java.util.List;

public class DespachoDomicilio extends Pedido implements Enviable{

    //region ATRIBUTOS
    private String region;
    private String comuna;
    private String direccion;
    private double pesoKg;
    private double volumenM3;//endregion


    //region CONSTANTES
    private static final String PREFIJO = "DM-";

    public static final int COMUNA_MIN = 3;
    public static final int COMUNA_MAX = 40;
    public static final int DIRECCION_MIN = 5;
    public static final int DIRECCION_MAX = 100;

    public static final List<String> REGIONES = List.of(
            "Arica y Parinacota", "Tarapacá", "Antofagasta", "Atacama", "Coquimbo", "Valparaíso",
            "Metropolitana de Santiago", "Libertador General Bernardo O'Higgins", "Maule", "Ñuble", "Biobío",
            "La Araucanía", "Los Ríos", "Los Lagos", "Aysén del General Carlos Ibáñez del Campo",
            "Magallanes y de la Antártica Chilena");//endregion


    //region CONSTRUCT
    public DespachoDomicilio(Cliente cliente, int codigoPedido, String estado, LocalDate fechaPago, double montoCompra, String comuna, String direccion, double pesoKg, String region, double volumenM3) {
        super(cliente, codigoPedido, estado, fechaPago, montoCompra);
        setComuna(comuna);
        setDireccion(direccion);
        setPesoKg(pesoKg);
        setRegion(region);
        setVolumenM3(volumenM3);
    }//endregion


    //region GET&SET
    public String getComuna() {
        return comuna;
    }

    public void setComuna(String comuna) {
        this.comuna = validarLargo(comuna, COMUNA_MIN, COMUNA_MAX);
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = validarLargo(direccion, DIRECCION_MIN, DIRECCION_MAX);
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if ((pesoKg < 0.1) || (pesoKg > 300)){
            throw new IllegalArgumentException("El peso solo debe estar entre 0,1 y 300 kilogramos.");
        }this.pesoKg = pesoKg;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        if (region == null || region.isBlank()){
            throw new IllegalArgumentException("Este campo no puede ser nulo o vacío.");
        }if (!REGIONES.contains(region)) {
            throw new IllegalArgumentException("Debes ingresar una región existente.");
        }this.region = region;
    }

    public double getVolumenM3() {
        return volumenM3;
    }

    public void setVolumenM3(double volumenM3) {
        if ((volumenM3 < 0.01) || (volumenM3 > 2)){
            throw new IllegalArgumentException("El pedido solo puede medir entre 0,01 y 2 metros cubicos.");
        }this.volumenM3 = volumenM3;
    }//endregion


    //region METODOS
    @Override
    public String getPrefijo() {
        return PREFIJO;
    }

    @Override
    public String obtenerDescripcionEstado() {
        return switch (getEstado()) {
            case ESTADO_PAGADO -> "El pedido se encentra pagado y pronto empezará a prepararse.";
            case ESTADO_EN_PREPARACION -> "El pedido se ha empezado a preparar para el posterior envío a " + getDireccion();
            case ESTADO_LISTO -> "El envío del pedido empezó y espera a entregarse en " + getDireccion();
            case null, default -> "El envío se entregó al cliente sin problemas.";
        };

    }

    @Override
    protected void copiarDatosEspecificos(Pedido datos) {
        DespachoDomicilio otro = (DespachoDomicilio) datos;
        setRegion(otro.getRegion());
        setComuna(otro.getComuna());
        setDireccion(otro.getDireccion());
        setPesoKg(otro.getPesoKg());
        setVolumenM3(otro.getVolumenM3());
    }

    @Override
    public double calcularCostoEnvio() {
        if (pesoKg > 5){
            return 5000 + (450 * Math.ceil(pesoKg - 5));
        }else {
            return 5000;
        }
    }//endregion
}