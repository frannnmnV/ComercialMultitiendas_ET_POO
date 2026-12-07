package com.example.comercialmultitiendasetpoo.dao;

import com.example.comercialmultitiendasetpoo.connection.ConexionBD;
import com.example.comercialmultitiendasetpoo.exception.PersistenciaException;
import com.example.comercialmultitiendasetpoo.model.Cliente;
import com.example.comercialmultitiendasetpoo.model.DespachoDomicilio;
import com.example.comercialmultitiendasetpoo.model.Pedido;
import com.example.comercialmultitiendasetpoo.model.RetiroAgencia;
import com.example.comercialmultitiendasetpoo.model.RetiroEnTienda;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PedidoJdbcDAO implements PedidoDAO {

    //region SQL
    private static final String SQL_SELECT_BASE =
            "SELECT p.prefijo, p.codigo_pedido, p.fecha_pago, p.monto_compra, p.estado, " +
                    "c.rut, c.rutdv, c.primer_nombre, c.segundo_nombre, c.primer_apellido, c.segundo_apellido, c.fono, c.email, " +
                    "rt.sucursal AS rt_sucursal, rt.codigo_retiro, rt.plazo_retiro AS rt_plazo, " +
                    "dd.region, dd.comuna, dd.direccion, dd.peso_kg AS dd_peso, dd.volumen_m3, " +
                    "ra.agencia, ra.sucursal AS ra_sucursal, ra.peso_kg AS ra_peso, ra.plazo_retiro AS ra_plazo " +
                    "FROM pedido p " +
                    "INNER JOIN cliente c ON p.rut = c.rut " +
                    "LEFT JOIN retiro_tienda rt ON p.prefijo = rt.prefijo AND p.codigo_pedido = rt.codigo_pedido " +
                    "LEFT JOIN despacho_domicilio dd ON p.prefijo = dd.prefijo AND p.codigo_pedido = dd.codigo_pedido " +
                    "LEFT JOIN retiro_agencia ra ON p.prefijo = ra.prefijo AND p.codigo_pedido = ra.codigo_pedido";

    private static final String SQL_SELECT_ALL =
            SQL_SELECT_BASE + " ORDER BY p.fecha_pago DESC, p.prefijo, p.codigo_pedido";

    private static final String SQL_SELECT_BY_ID =
            SQL_SELECT_BASE + " WHERE p.prefijo = ? AND p.codigo_pedido = ?";

    private static final String SQL_INSERT_PEDIDO =
            "INSERT INTO pedido (prefijo, codigo_pedido, rut, fecha_pago, monto_compra, estado) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_INSERT_TIENDA =
            "INSERT INTO retiro_tienda (prefijo, codigo_pedido, sucursal, codigo_retiro, plazo_retiro) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_INSERT_DESPACHO =
            "INSERT INTO despacho_domicilio (prefijo, codigo_pedido, region, comuna, direccion, peso_kg, volumen_m3) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_INSERT_AGENCIA =
            "INSERT INTO retiro_agencia (prefijo, codigo_pedido, agencia, sucursal, peso_kg, plazo_retiro) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE_PEDIDO =
            "UPDATE pedido SET rut = ?, fecha_pago = ?, monto_compra = ?, estado = ? " +
                    "WHERE prefijo = ? AND codigo_pedido = ?";

    private static final String SQL_UPDATE_TIENDA =
            "UPDATE retiro_tienda SET sucursal = ?, codigo_retiro = ?, plazo_retiro = ? " +
                    "WHERE prefijo = ? AND codigo_pedido = ?";

    private static final String SQL_UPDATE_DESPACHO =
            "UPDATE despacho_domicilio SET region = ?, comuna = ?, direccion = ?, peso_kg = ?, volumen_m3 = ? " +
                    "WHERE prefijo = ? AND codigo_pedido = ?";

    private static final String SQL_UPDATE_AGENCIA =
            "UPDATE retiro_agencia SET agencia = ?, sucursal = ?, peso_kg = ?, plazo_retiro = ? " +
                    "WHERE prefijo = ? AND codigo_pedido = ?";

    private static final String SQL_DELETE_PEDIDO =
            "DELETE FROM pedido WHERE prefijo = ? AND codigo_pedido = ?";

    private static final String SQL_DELETE_TIENDA =
            "DELETE FROM retiro_tienda WHERE prefijo = ? AND codigo_pedido = ?";

    private static final String SQL_DELETE_DESPACHO =
            "DELETE FROM despacho_domicilio WHERE prefijo = ? AND codigo_pedido = ?";

    private static final String SQL_DELETE_AGENCIA =
            "DELETE FROM retiro_agencia WHERE prefijo = ? AND codigo_pedido = ?";
    //endregion

    //region METODOS
    @Override
    public List<Pedido> obtenerTodos() throws PersistenciaException {
        List<Pedido> pedidos = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                pedidos.add(mapearPedido(rs));
            }
            return pedidos;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los pedidos desde la base de datos.", e);
        }
    }

    @Override
    public Pedido buscarPorCodigo(String prefijo, int codigoPedido) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID)) {

            ps.setString(1, prefijo);
            ps.setInt(2, codigoPedido);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPedido(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar el pedido " + prefijo + codigoPedido + ".", e);
        }
    }

    @Override
    public void insertar(Pedido pedido) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                insertarTablaPedido(conn, pedido);
                insertarTablaHija(conn, pedido);
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                if (e instanceof PersistenciaException pe) {
                    throw pe;
                }
                throw new PersistenciaException("Error al registrar el pedido " + pedido.generarCodigoCompleto() + ".", e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión al registrar el pedido.", e);
        }
    }

    @Override
    public void actualizar(Pedido pedido) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                actualizarTablaPedido(conn, pedido);
                actualizarTablaHija(conn, pedido);
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                if (e instanceof PersistenciaException pe) {
                    throw pe;
                }
                throw new PersistenciaException("Error al actualizar el pedido " + pedido.generarCodigoCompleto() + ".", e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión al actualizar el pedido.", e);
        }
    }

    @Override
    public void eliminar(String prefijo, int codigoPedido) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);
            try {
                eliminarTablaHija(conn, prefijo, codigoPedido);
                eliminarTablaPedido(conn, prefijo, codigoPedido);
                conn.commit();
            } catch (SQLException | PersistenciaException e) {
                conn.rollback();
                if (e instanceof PersistenciaException pe) {
                    throw pe;
                }
                throw new PersistenciaException("Error al eliminar el pedido " + prefijo + codigoPedido + ".", e);
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error de conexión al eliminar el pedido.", e);
        }
    }

    private void insertarTablaPedido(Connection conn, Pedido pedido) throws SQLException, PersistenciaException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_PEDIDO)) {
            ps.setString(1, pedido.getPrefijo());
            ps.setInt(2, pedido.getCodigoPedido());
            ps.setInt(3, pedido.getCliente().getRut());
            ps.setDate(4, Date.valueOf(pedido.getFechaPago()));
            ps.setDouble(5, pedido.getMontoCompra());
            ps.setString(6, pedido.getEstado());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo insertar el registro base del pedido.");
            }
        }
    }

    private void insertarTablaHija(Connection conn, Pedido pedido) throws SQLException, PersistenciaException {
        int filas;
        if (pedido instanceof RetiroEnTienda rt) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_TIENDA)) {
                ps.setString(1, rt.getPrefijo());
                ps.setInt(2, rt.getCodigoPedido());
                ps.setString(3, rt.getSucursal());
                ps.setString(4, rt.getCodigoRetiro());
                ps.setInt(5, rt.getPlazoRetiro());
                filas = ps.executeUpdate();
            }
        } else if (pedido instanceof DespachoDomicilio dd) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_DESPACHO)) {
                ps.setString(1, dd.getPrefijo());
                ps.setInt(2, dd.getCodigoPedido());
                ps.setString(3, dd.getRegion());
                ps.setString(4, dd.getComuna());
                ps.setString(5, dd.getDireccion());
                ps.setDouble(6, dd.getPesoKg());
                ps.setDouble(7, dd.getVolumenM3());
                filas = ps.executeUpdate();
            }
        } else if (pedido instanceof RetiroAgencia ra) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_AGENCIA)) {
                ps.setString(1, ra.getPrefijo());
                ps.setInt(2, ra.getCodigoPedido());
                ps.setString(3, ra.getAgencia());
                ps.setString(4, ra.getSucursal());
                ps.setDouble(5, ra.getPesoKg());
                ps.setInt(6, ra.getPlazoRetiro());
                filas = ps.executeUpdate();
            }
        } else {
            throw new PersistenciaException("Subtipo de pedido no soportado: " + pedido.getClass().getSimpleName());
        }

        if (filas == 0) {
            throw new PersistenciaException("No se pudo insertar el detalle del pedido " + pedido.generarCodigoCompleto() + ".");
        }
    }

    private void actualizarTablaPedido(Connection conn, Pedido pedido) throws SQLException, PersistenciaException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_PEDIDO)) {
            ps.setInt(1, pedido.getCliente().getRut());
            ps.setDate(2, Date.valueOf(pedido.getFechaPago()));
            ps.setDouble(3, pedido.getMontoCompra());
            ps.setString(4, pedido.getEstado());
            ps.setString(5, pedido.getPrefijo());
            ps.setInt(6, pedido.getCodigoPedido());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el pedido " + pedido.generarCodigoCompleto() + " para actualizar.");
            }
        }
    }

    private void actualizarTablaHija(Connection conn, Pedido pedido) throws SQLException, PersistenciaException {
        int filas;
        if (pedido instanceof RetiroEnTienda rt) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_TIENDA)) {
                ps.setString(1, rt.getSucursal());
                ps.setString(2, rt.getCodigoRetiro());
                ps.setInt(3, rt.getPlazoRetiro());
                ps.setString(4, rt.getPrefijo());
                ps.setInt(5, rt.getCodigoPedido());
                filas = ps.executeUpdate();
            }
        } else if (pedido instanceof DespachoDomicilio dd) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_DESPACHO)) {
                ps.setString(1, dd.getRegion());
                ps.setString(2, dd.getComuna());
                ps.setString(3, dd.getDireccion());
                ps.setDouble(4, dd.getPesoKg());
                ps.setDouble(5, dd.getVolumenM3());
                ps.setString(6, dd.getPrefijo());
                ps.setInt(7, dd.getCodigoPedido());
                filas = ps.executeUpdate();
            }
        } else if (pedido instanceof RetiroAgencia ra) {
            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_AGENCIA)) {
                ps.setString(1, ra.getAgencia());
                ps.setString(2, ra.getSucursal());
                ps.setDouble(3, ra.getPesoKg());
                ps.setInt(4, ra.getPlazoRetiro());
                ps.setString(5, ra.getPrefijo());
                ps.setInt(6, ra.getCodigoPedido());
                filas = ps.executeUpdate();
            }
        } else {
            throw new PersistenciaException("Subtipo de pedido no soportado.");
        }

        if (filas == 0) {
            throw new PersistenciaException("No se encontró el detalle del pedido " + pedido.generarCodigoCompleto() + " para actualizar.");
        }
    }

    private void eliminarTablaHija(Connection conn, String prefijo, int codigoPedido) throws SQLException, PersistenciaException {
        String sql = switch (prefijo) {
            case "RT-" -> SQL_DELETE_TIENDA;
            case "DM-" -> SQL_DELETE_DESPACHO;
            case "AG-" -> SQL_DELETE_AGENCIA;
            default -> throw new PersistenciaException("Prefijo de pedido inválido: " + prefijo);
        };

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefijo);
            ps.setInt(2, codigoPedido);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el detalle del pedido " + prefijo + codigoPedido + " para eliminar.");
            }
        }
    }

    private void eliminarTablaPedido(Connection conn, String prefijo, int codigoPedido) throws SQLException, PersistenciaException {
        try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE_PEDIDO)) {
            ps.setString(1, prefijo);
            ps.setInt(2, codigoPedido);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el pedido " + prefijo + codigoPedido + " para eliminar.");
            }
        }
    }

    private Pedido mapearPedido(ResultSet rs) throws SQLException, PersistenciaException {
        Cliente cliente = new Cliente(
                rs.getString("email"),
                rs.getInt("fono"),
                rs.getString("primer_apellido"),
                rs.getString("primer_nombre"),
                rs.getInt("rut"),
                rs.getString("rutdv"),
                rs.getString("segundo_apellido"),
                rs.getString("segundo_nombre")
        );

        String prefijo = rs.getString("prefijo");
        int codigoPedido = rs.getInt("codigo_pedido");
        LocalDate fechaPago = rs.getDate("fecha_pago").toLocalDate();
        double montoCompra = rs.getDouble("monto_compra");
        String estado = rs.getString("estado");

        return switch (prefijo) {
            case "RT-" -> new RetiroEnTienda(
                    cliente,
                    codigoPedido,
                    estado,
                    fechaPago,
                    montoCompra,
                    rs.getString("codigo_retiro"),
                    rs.getInt("rt_plazo"),
                    rs.getString("rt_sucursal")
            );
            case "DM-" -> new DespachoDomicilio(
                    cliente,
                    codigoPedido,
                    estado,
                    fechaPago,
                    montoCompra,
                    rs.getString("comuna"),
                    rs.getString("direccion"),
                    rs.getDouble("dd_peso"),
                    rs.getString("region"),
                    rs.getDouble("volumen_m3")
            );
            case "AG-" -> new RetiroAgencia(
                    cliente,
                    codigoPedido,
                    estado,
                    fechaPago,
                    montoCompra,
                    rs.getString("agencia"),
                    rs.getDouble("ra_peso"),
                    rs.getInt("ra_plazo"),
                    rs.getString("ra_sucursal")
            );
            default -> throw new PersistenciaException("Prefijo desconocido en base de datos: " + prefijo);
        };
    }
    //endregion
}