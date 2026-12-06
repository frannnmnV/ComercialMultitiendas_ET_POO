package com.example.comercialmultitiendasetpoo.model;

import java.util.ArrayList;
import java.util.List;

public class Cliente {

    //region ATRIBUTOS
    public static final List<String> VERIFICADORES = List.of(
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "K");

    private int rut;
    private String rutdv;
    private String primerNombre;
    private String segundoNombre;
    private String primerApellido;
    private String segundoAPellido;
    private int fono;
    private String email;

    private ArrayList<Pedido> pedidos = new ArrayList<>();//endregion


    //region CONSTRUCT
    public Cliente(String email, int fono, String primerApellido, String primerNombre, int rut, String rutdv, String segundoAPellido, String segundoNombre) {
        setEmail(email);
        setFono(fono);
        setPrimerApellido(primerApellido);
        setPrimerNombre(primerNombre);
        setRut(rut);
        setRutdv(rutdv);
        setSegundoAPellido(segundoAPellido);
        setSegundoNombre(segundoNombre);
    }//endregion


    //region GET&SET
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()){
            throw new IllegalArgumentException("Este campo no puede ser nulo o vacío.");
        }this.email = email;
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
        if (primerApellido == null || primerApellido.isBlank()){
            throw new IllegalArgumentException("Este campo no puede ser nulo o vacío.");
        }this.primerApellido = primerApellido;
    }

    public String getPrimerNombre() {
        return primerNombre;
    }

    public void setPrimerNombre(String primerNombre) {
        if (primerNombre == null || primerNombre.isBlank()){
            throw new IllegalArgumentException("Este campo no puede ser nulo o vacío.");
        }this.primerNombre = primerNombre;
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
        }if (!VERIFICADORES.contains(rutdv)) {
            throw new IllegalArgumentException("El caracter ingresado no corresponde a un digito verificador.");
        }this.rutdv = rutdv;
    }

    public String getSegundoAPellido() {
        return segundoAPellido;
    }

    public void setSegundoAPellido(String segundoAPellido) {
        this.segundoAPellido = segundoAPellido;
    }

    public String getSegundoNombre() {
        return segundoNombre;
    }

    public void setSegundoNombre(String segundoNombre) {
        this.segundoNombre = segundoNombre;
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }//endregion

}
