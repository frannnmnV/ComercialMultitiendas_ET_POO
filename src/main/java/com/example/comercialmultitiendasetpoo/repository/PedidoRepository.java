package com.example.comercialmultitiendasetpoo.repository;

import com.example.comercialmultitiendasetpoo.dao.PedidoDAO;
import com.example.comercialmultitiendasetpoo.exception.NegocioException;
import com.example.comercialmultitiendasetpoo.exception.PersistenciaException;
import com.example.comercialmultitiendasetpoo.model.Cliente;
import com.example.comercialmultitiendasetpoo.model.DespachoDomicilio;
import com.example.comercialmultitiendasetpoo.model.Pedido;
import com.example.comercialmultitiendasetpoo.model.RetiroAgencia;
import com.example.comercialmultitiendasetpoo.model.RetiroEnTienda;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PedidoRepository {

    //region CONSTANTES
    public static final int MAX_PEDIDOS_ACTIVOS_CLIENTE = 8;
    public static final int CAPACIDAD_TIENDA = 200;
    public static final int CAPACIDAD_DESPACHO = 300;
    public static final int CAPACIDAD_AGENCIA = 500;
    //endregion

    //region ATRIBUTOS
    private final PedidoDAO pedidoDAO;
    private final ClienteRepository clienteRepository;
    /** Pedidos indexados por su código completo (ej: "RT-000123"); LinkedHashMap conserva el orden de carga. */
    private final Map<String, Pedido> pedidos = new LinkedHashMap<>();
    //endregion

    //region CONSTRUCT
    public PedidoRepository(PedidoDAO pedidoDAO, ClienteRepository clienteRepository) throws PersistenciaException {
        if (pedidoDAO == null || clienteRepository == null) {
            throw new IllegalArgumentException("Las dependencias del repositorio no pueden ser nulas.");
        }
        this.pedidoDAO = pedidoDAO;
        this.clienteRepository = clienteRepository;
        cargarInicial();
    }
    //endregion

    //region METODOS
    private void cargarInicial() throws PersistenciaException {
        for (Pedido pedido : pedidoDAO.obtenerTodos()) {
            Cliente clienteGestionado = clienteRepository.buscarPorRut(pedido.getCliente().getRut());
            if (clienteGestionado != null) {
                pedido.setCliente(clienteGestionado);
                clienteGestionado.agregarPedido(pedido);
            }
            pedidos.put(pedido.generarCodigoCompleto(), pedido);
        }
    }

    public List<Pedido> obtenerTodos() {
        return List.copyOf(pedidos.values());
    }

    public Pedido buscarPorCodigo(String prefijo, int codigoPedido) {
        return pedidos.get(clave(prefijo, codigoPedido));
    }

    public void registrar(Pedido pedido) throws NegocioException, PersistenciaException {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        if (pedidos.containsKey(pedido.generarCodigoCompleto())) {
            throw new NegocioException("Ya existe el pedido " + pedido.generarCodigoCompleto() + ".");
        }

        Cliente cliente = clienteRepository.buscarPorRut(pedido.getCliente().getRut());
        if (cliente == null) {
            throw new NegocioException("El cliente asociado al pedido no está registrado.");
        }
        if (cliente.contarPedidos() >= MAX_PEDIDOS_ACTIVOS_CLIENTE) {
            throw new NegocioException("El cliente ya alcanzó el máximo de " + MAX_PEDIDOS_ACTIVOS_CLIENTE + " pedidos activos.");
        }

        validarCapacidad(pedido);

        pedido.setCliente(cliente);
        pedidoDAO.insertar(pedido);
        pedidos.put(pedido.generarCodigoCompleto(), pedido);
        cliente.agregarPedido(pedido);
    }

    /**
     * Recibe un pedido con los datos nuevos y los copia sobre el objeto ya registrado,
     * de modo que la tabla, el cliente y este repositorio sigan apuntando a la misma instancia.
     */
    public void actualizar(Pedido datos) throws NegocioException, PersistenciaException {
        if (datos == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        Pedido existente = pedidos.get(datos.generarCodigoCompleto());
        if (existente == null) {
            throw new NegocioException("No existe el pedido " + datos.generarCodigoCompleto() + " para actualizar.");
        }

        Cliente clienteAnterior = existente.getCliente();
        Cliente clienteNuevo = clienteRepository.buscarPorRut(datos.getCliente().getRut());
        if (clienteNuevo == null) {
            throw new NegocioException("El cliente asociado al pedido no está registrado.");
        }

        // El pedido ya cuenta entre los activos de su cliente actual; solo suma si pasa a otro
        // cliente o si vuelve a estar activo después de haber estado entregado.
        int activosDelCliente = clienteNuevo.contarPedidos();
        if (clienteNuevo == clienteAnterior && estaActivo(existente)) {
            activosDelCliente--;
        }
        if (estaActivo(datos) && activosDelCliente >= MAX_PEDIDOS_ACTIVOS_CLIENTE) {
            throw new NegocioException("El cliente ya alcanzó el máximo de " + MAX_PEDIDOS_ACTIVOS_CLIENTE + " pedidos activos.");
        }

        // Primero la BD: si falla, el objeto en memoria queda intacto.
        datos.setCliente(clienteNuevo);
        pedidoDAO.actualizar(datos);

        existente.actualizarDatos(datos);
        if (clienteNuevo != clienteAnterior) {
            clienteAnterior.quitarPedido(existente);
            existente.setCliente(clienteNuevo);
            clienteNuevo.agregarPedido(existente);
        }
    }

    public void avanzarEstado(Pedido pedido) throws NegocioException, PersistenciaException {
        if (pedido == null) {
            throw new IllegalArgumentException("Debe seleccionar un pedido.");
        }
        String estadoAnterior = pedido.getEstado();
        if (!pedido.avanzarEstado()) {
            throw new NegocioException("El pedido ya se encuentra en su estado final (" + estadoAnterior + ").");
        }

        try {
            pedidoDAO.actualizar(pedido);
        } catch (PersistenciaException e) {
            pedido.setEstado(estadoAnterior);
            throw e;
        }
    }

    public void eliminar(Pedido pedido) throws NegocioException, PersistenciaException {
        if (pedido == null) {
            throw new IllegalArgumentException("Debe seleccionar un pedido para eliminar.");
        }
        Pedido existente = pedidos.get(pedido.generarCodigoCompleto());
        if (existente == null) {
            throw new NegocioException("El pedido no existe en el registro.");
        }

        pedidoDAO.eliminar(existente.getPrefijo(), existente.getCodigoPedido());
        pedidos.remove(existente.generarCodigoCompleto());
        existente.getCliente().quitarPedido(existente);
    }

    public int contarPorTipo(Class<? extends Pedido> tipo) {
        int total = 0;
        for (Pedido pedido : pedidos.values()) {
            if (tipo.isInstance(pedido)) {
                total++;
            }
        }
        return total;
    }

    private void validarCapacidad(Pedido pedido) throws NegocioException {
        if (pedido instanceof RetiroEnTienda && contarPorTipo(RetiroEnTienda.class) >= CAPACIDAD_TIENDA) {
            throw new NegocioException("Se alcanzó la capacidad máxima de " + CAPACIDAD_TIENDA + " retiros en tienda.");
        }
        if (pedido instanceof DespachoDomicilio && contarPorTipo(DespachoDomicilio.class) >= CAPACIDAD_DESPACHO) {
            throw new NegocioException("Se alcanzó la capacidad máxima de " + CAPACIDAD_DESPACHO + " despachos a domicilio.");
        }
        if (pedido instanceof RetiroAgencia && contarPorTipo(RetiroAgencia.class) >= CAPACIDAD_AGENCIA) {
            throw new NegocioException("Se alcanzó la capacidad máxima de " + CAPACIDAD_AGENCIA + " retiros en agencia.");
        }
    }

    private static boolean estaActivo(Pedido pedido) {
        return !Pedido.ESTADO_ENTREGADO.equals(pedido.getEstado());
    }

    /** Misma forma que {@link Pedido#generarCodigoCompleto()}: prefijo + código de 6 dígitos. */
    private static String clave(String prefijo, int codigoPedido) {
        return String.format("%s%06d", prefijo, codigoPedido);
    }
    //endregion
}