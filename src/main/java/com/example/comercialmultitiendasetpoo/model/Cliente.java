package com.example.comercialmultitiendasetpoo.model;

import java.util.ArrayList;
import java.util.List;

public class Cliente {

    //region ATRIBUTOS
    private int rut;
    private String rutdv;
    private String primerNombre;
    private String segundoNombre;
    private String primerApellido;
    private String segundoApellido;
    private int fono;
    private String email;

    private final List<Pedido> listaPedidos = new ArrayList<>();//endregion


    //region CONSTANTES
    public static final int NOMBREAPELLIDO_MIN = 3;
    public static final int NOMBREAPELLIDO_MAX = 80;
    //endregion


    //region CONSTRUCT
    public Cliente(String email, int fono, String primerApellido, String primerNombre, int rut, String rutdv, String segundoApellido, String segundoNombre) {
        setEmail(email);
        setFono(fono);
        setPrimerApellido(primerApellido);
        setPrimerNombre(primerNombre);
        setRut(rut);
        setRutdv(rutdv);
        setSegundoApellido(segundoApellido);
        setSegundoNombre(segundoNombre);
    }//endregion


    //region GET&SET
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.trim().matches("^[A-Za-z0-9]+(?:[._+-][A-Za-z0-9]+)*" +
                "@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("El formato del correo electrónico no es válido.");
        }this.email = email.trim().toLowerCase();
    }

    public int getFono() {
        return fono;
    }

    public void setFono(int fono) {
        if ((fono < 100000000) || (fono > 999999999)){
            throw new IllegalArgumentException("El numero debe tener 9 digitos.");
        }
        this.fono = fono;
    }

    public String getPrimerApellido() {
        return primerApellido;
    }

    public void setPrimerApellido(String primerApellido) {
        this.primerApellido = Pedido.validarLargo(primerApellido, NOMBREAPELLIDO_MIN, NOMBREAPELLIDO_MAX);
    }

    public String getPrimerNombre() {
        return primerNombre;
    }

    public void setPrimerNombre(String primerNombre) {
        this.primerNombre = Pedido.validarLargo(primerNombre, NOMBREAPELLIDO_MIN, NOMBREAPELLIDO_MAX);
    }

    public int getRut() {
        return rut;
    }

    public void setRut(int rut) {
        if (rut < 1000000 || rut > 99999999){
            throw new IllegalArgumentException("No es un rut valido");
        }this.rut = rut;
    }

    public String getRutdv() {
        return rutdv;
    }

    public void setRutdv(String rutdv) {
        if (rutdv == null || rutdv.isBlank()){
            throw new IllegalArgumentException("Este campo no puede ser nulo o vacío.");
        }
        String dvLimpio = rutdv.trim().toUpperCase();
        if (!dvLimpio.equals(calcularDv())) {
            throw new IllegalArgumentException("El dígito verificador no corresponde al RUT ingresado.");
        }
        this.rutdv = dvLimpio;
    }

    public String getSegundoApellido() {
        return segundoApellido;
    }

    public void setSegundoApellido(String segundoApellido) {
        if (segundoApellido == null || segundoApellido.isBlank()){
            this.segundoApellido = null; return;
        }
        this.segundoApellido = Pedido.validarLargo(segundoApellido, NOMBREAPELLIDO_MIN, NOMBREAPELLIDO_MAX);
    }

    public String getSegundoNombre() {
        return segundoNombre;
    }

    public void setSegundoNombre(String segundoNombre) {
        if (segundoNombre == null || segundoNombre.isBlank()) {
            this.segundoNombre = null; return;
        }
        this.segundoNombre = Pedido.validarLargo(segundoNombre, NOMBREAPELLIDO_MIN, NOMBREAPELLIDO_MAX);
    }//endregion


    //region METODOS
    public String obtenerNombreCompleto(){
        if (getSegundoNombre() == null){
            if (getSegundoApellido() == null){
                return getPrimerNombre() + " " + getPrimerApellido();
            }
            return getPrimerNombre() + " " + getPrimerApellido() + " " + getSegundoApellido();
        }
        if (getSegundoApellido() == null){
            return getPrimerNombre() + " " + getSegundoNombre() + " " + getPrimerApellido();
        }
        return getPrimerNombre() + " " + getSegundoNombre() + " " + getPrimerApellido() + " " + getSegundoApellido();
    }

    /**
     * Copia los datos editables de otro cliente sobre este objeto, conservando su lista de pedidos.
     * El RUT es la clave, por lo que ambos deben tenerlo igual. Los datos de origen ya vienen
     * validados por su propio constructor, así que los setters no fallan a medio camino.
     */
    public void actualizarDatos(Cliente datos) {
        if (datos == null || datos.getRut() != this.rut) {
            throw new IllegalArgumentException("Los datos deben corresponder al mismo RUT del cliente.");
        }
        setEmail(datos.getEmail());
        setFono(datos.getFono());
        setPrimerNombre(datos.getPrimerNombre());
        setSegundoNombre(datos.getSegundoNombre());
        setPrimerApellido(datos.getPrimerApellido());
        setSegundoApellido(datos.getSegundoApellido());
    }

    public void agregarPedido(Pedido pedido){
        if (pedido == null || listaPedidos.contains(pedido)) {
            throw new IllegalArgumentException("No puedes añadir un pedido ya existente o nulo");
        }
        listaPedidos.add(pedido);
    }

    public void quitarPedido(Pedido pedido){
        listaPedidos.remove(pedido);
    }

    /** Incluye los pedidos ya entregados; la BD no permite borrar un cliente que aún tenga pedidos. */
    public boolean tienePedidos() {
        return !listaPedidos.isEmpty();
    }

    /** Cuenta solo los pedidos activos (no entregados). */
    public int contarPedidos() {
        int cantidad_pedidos = 0;
        for (Pedido pedido : listaPedidos) {
            if (!pedido.getEstado().equals(Pedido.ESTADO_ENTREGADO)) {
                cantidad_pedidos = cantidad_pedidos + 1;
            }
        }
        return cantidad_pedidos;
    }

    public String calcularDv() {
        int aux = getRut();
        int suma = 0;
        int multiplicador = 2;

        while (aux > 0) {
            int digito = aux % 10;
            suma += digito * multiplicador;
            aux /= 10;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return "0";
        }
        if (resto == 10) {
            return "K";
        }
        return String.valueOf(resto);
    }//endregion

}