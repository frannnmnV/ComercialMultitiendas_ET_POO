package com.example.comercialmultitiendasetpoo.model;

import java.time.LocalDate;

public abstract class Pedido {

    //region ATRIBUTOS
    private String codigoPrefijo;
    private int codigoPedido;
    private LocalDate fechaPago;
    private double montoCompra;
    private Cliente cliente;
    private String estado;//endregion
}
