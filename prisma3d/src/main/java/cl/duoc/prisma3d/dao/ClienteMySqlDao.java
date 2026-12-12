package cl.duoc.prisma3d.dao;

import cl.duoc.prisma3d.database.ConexionBD;
import cl.duoc.prisma3d.excepcion.PersistenciaException;
import cl.duoc.prisma3d.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteMySqlDao implements ClienteDao {

    private static final String SQL_LISTAR = "SELECT rut, nombre, telefono FROM cliente ORDER BY nombre";
    private static final String SQL_BUSCAR = "SELECT rut, nombre, telefono FROM cliente WHERE rut = ?";
    private static final String SQL_INSERTAR = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Cliente> listar() {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(desdeResultSet(rs));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron leer los clientes de la base de datos.", e);
        }
        return clientes;
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(desdeResultSet(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo buscar el cliente en la base de datos.", e);
        }
    }

    @Override
    public void insertar(Cliente cliente) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el cliente en la base de datos.", e);
        }
    }

    private Cliente desdeResultSet(ResultSet rs) throws SQLException {
        return new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
    }
}