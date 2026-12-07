package com.example.comercialmultitiendasetpoo.repository;

import com.example.comercialmultitiendasetpoo.dao.ClienteDAO;
import com.example.comercialmultitiendasetpoo.exception.NegocioException;
import com.example.comercialmultitiendasetpoo.exception.PersistenciaException;
import com.example.comercialmultitiendasetpoo.model.Cliente;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ClienteRepository {

    //region ATRIBUTOS
    private final ClienteDAO clienteDAO;
    /** Clientes indexados por RUT; LinkedHashMap conserva el orden de carga. */
    private final Map<Integer, Cliente> clientes = new LinkedHashMap<>();
    //endregion

    //region CONSTRUCT
    public ClienteRepository(ClienteDAO clienteDAO, List<Cliente> clientesIniciales) {
        this.clienteDAO = clienteDAO;
        for (Cliente cliente : clientesIniciales) {
            clientes.put(cliente.getRut(), cliente);
        }
    }//endregion

    //region METODOS
    public List<Cliente> obtenerTodos() {
        return List.copyOf(clientes.values());
    }

    public Cliente buscarPorRut(int rut) {
        return clientes.get(rut);
    }

    public void registrar(Cliente cliente) throws NegocioException, PersistenciaException {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (clientes.containsKey(cliente.getRut())) {
            throw new NegocioException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }

        clienteDAO.insertar(cliente);
        clientes.put(cliente.getRut(), cliente);
    }

    /**
     * Recibe un cliente con los datos nuevos y los copia sobre el objeto que ya está registrado.
     * Así se conserva la misma instancia (y su lista de pedidos) que usan los pedidos.
     */
    public void actualizar(Cliente datos) throws NegocioException, PersistenciaException {
        if (datos == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }

        Cliente existente = clientes.get(datos.getRut());
        if (existente == null) {
            throw new NegocioException("No existe un cliente con el RUT " + datos.getRut() + " para actualizar.");
        }

        clienteDAO.actualizar(datos);
        existente.actualizarDatos(datos);
    }

    public void eliminar(int rut) throws NegocioException, PersistenciaException {
        Cliente existente = clientes.get(rut);
        if (existente == null) {
            throw new NegocioException("No existe un cliente con el RUT " + rut + " para eliminar.");
        }
        if (existente.tienePedidos()) {
            throw new NegocioException("No se puede eliminar un cliente con pedidos asociados.");
        }

        clienteDAO.eliminar(rut);
        clientes.remove(rut);
    }//endregion
}