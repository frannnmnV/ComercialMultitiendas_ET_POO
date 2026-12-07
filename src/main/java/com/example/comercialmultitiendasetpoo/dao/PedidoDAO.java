package com.example.comercialmultitiendasetpoo.dao;

import com.example.comercialmultitiendasetpoo.exception.PersistenciaException;
import com.example.comercialmultitiendasetpoo.model.Pedido;

import java.util.List;

public interface PedidoDAO {

    List<Pedido> obtenerTodos() throws PersistenciaException;

    Pedido buscarPorCodigo(String prefijo, int codigoPedido) throws PersistenciaException;

    void insertar(Pedido pedido) throws PersistenciaException;

    void actualizar(Pedido pedido) throws PersistenciaException;

    void eliminar(String prefijo, int id) throws PersistenciaException;
}