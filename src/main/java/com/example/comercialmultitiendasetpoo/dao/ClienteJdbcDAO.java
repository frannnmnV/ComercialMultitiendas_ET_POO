package com.example.comercialmultitiendasetpoo.dao;

import com.example.comercialmultitiendasetpoo.connection.ConexionBD;
import com.example.comercialmultitiendasetpoo.exception.PersistenciaException;
import com.example.comercialmultitiendasetpoo.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ClienteJdbcDAO implements ClienteDAO {

    //region SQL
    private static final String SQL_SELECT_ALL =
            "SELECT rut, rutdv, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, fono, email " +
                    "FROM cliente ORDER BY primer_apellido, primer_nombre";

    private static final String SQL_SELECT_BY_RUT =
            "SELECT rut, rutdv, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, fono, email " +
                    "FROM cliente WHERE rut = ?";

    private static final String SQL_INSERT =
            "INSERT INTO cliente (rut, rutdv, primer_nombre, segundo_nombre, primer_apellido, segundo_apellido, fono, email) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE cliente SET rutdv = ?, primer_nombre = ?, segundo_nombre = ?, " +
                    "primer_apellido = ?, segundo_apellido = ?, fono = ?, email = ? WHERE rut = ?";

    private static final String SQL_DELETE =
            "DELETE FROM cliente WHERE rut = ?";
    //endregion

    //region METODOS
    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
            return clientes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los clientes desde la base de datos.", e);
        }
    }

    @Override
    public Cliente buscarPorRut(int rut) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_RUT)) {

            ps.setInt(1, rut);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el cliente con RUT " + rut + ".", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {

            ps.setInt(1, cliente.getRut());
            ps.setString(2, cliente.getRutdv());
            ps.setString(3, cliente.getPrimerNombre());
            setStringONull(ps, 4, cliente.getSegundoNombre());
            ps.setString(5, cliente.getPrimerApellido());
            setStringONull(ps, 6, cliente.getSegundoApellido());
            ps.setInt(7, cliente.getFono());
            ps.setString(8, cliente.getEmail());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo insertar el cliente con RUT " + cliente.getRut() + ".");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el cliente con RUT " + cliente.getRut() + ".", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, cliente.getRutdv());
            ps.setString(2, cliente.getPrimerNombre());
            setStringONull(ps, 3, cliente.getSegundoNombre());
            ps.setString(4, cliente.getPrimerApellido());
            setStringONull(ps, 5, cliente.getSegundoApellido());
            ps.setInt(6, cliente.getFono());
            ps.setString(7, cliente.getEmail());
            ps.setInt(8, cliente.getRut());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el cliente con RUT " + cliente.getRut() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el cliente con RUT " + cliente.getRut() + ".", e);
        }
    }

    @Override
    public void eliminar(int rut) throws PersistenciaException {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, rut);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el cliente con RUT " + rut + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el cliente con RUT " + rut + ".", e);
        }
    }

    private void setStringONull(PreparedStatement ps, int indice, String valor) throws SQLException {
        if (valor == null) {
            ps.setNull(indice, Types.VARCHAR);
        } else {
            ps.setString(indice, valor);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getString("email"),
                rs.getInt("fono"),
                rs.getString("primer_apellido"),
                rs.getString("primer_nombre"),
                rs.getInt("rut"),
                rs.getString("rutdv"),
                rs.getString("segundo_apellido"),
                rs.getString("segundo_nombre")
        );
    }
    //endregion
}