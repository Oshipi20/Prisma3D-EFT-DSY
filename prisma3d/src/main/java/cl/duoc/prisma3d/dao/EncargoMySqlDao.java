package cl.duoc.prisma3d.dao;

import cl.duoc.prisma3d.database.ConexionBD;
import cl.duoc.prisma3d.excepcion.PersistenciaException;
import cl.duoc.prisma3d.model.Cliente;
import cl.duoc.prisma3d.model.Encargo;
import cl.duoc.prisma3d.model.EncargoFdm;
import cl.duoc.prisma3d.model.EncargoLaser;
import cl.duoc.prisma3d.model.EncargoResina;
import cl.duoc.prisma3d.model.EstadoEncargo;
import cl.duoc.prisma3d.model.TipoEncargo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
/** Implementa el EncargoDao con SQL. Es una capa que habla con él también*/
public class EncargoMySqlDao implements EncargoDao {

    private static final String SQL_SELECT_BASE =
            "SELECT e.*, c.nombre AS cli_nombre, c.telefono AS cli_telefono "
                    + "FROM encargo e JOIN cliente c ON c.rut = e.rut_cliente ";
    private static final String SQL_LISTAR = SQL_SELECT_BASE + "ORDER BY e.codigo";
    private static final String SQL_BUSCAR = SQL_SELECT_BASE + "WHERE e.codigo = ?";

    private static final String SQL_INSERTAR =
            "INSERT INTO encargo (codigo, tipo, descripcion, cantidad_piezas, estado, rut_cliente, "
                    + "fdm_material, fdm_gramos, resina_tipo, resina_volumen_ml, laser_material, laser_minutos) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE encargo SET descripcion = ?, cantidad_piezas = ?, estado = ?, rut_cliente = ?, "
                    + "fdm_material = ?, fdm_gramos = ?, resina_tipo = ?, resina_volumen_ml = ?, "
                    + "laser_material = ?, laser_minutos = ? WHERE codigo = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM encargo WHERE codigo = ?"; /**El ? es un parámetro*/
    private static final String SQL_CONTAR_ACTIVOS =
            "SELECT COUNT(*) FROM encargo WHERE tipo = ? AND estado <> ? AND codigo <> ?";

    @Override
    public List<Encargo> listar() {
        Map<String, Cliente> clientes = new HashMap<>();
        List<Encargo> encargos = new ArrayList<>();
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                encargos.add(EncargoMapper.desdeResultSet(rs, clientes));
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudieron leer los encargos de la base de datos.", e);
        }
        return encargos;
    }

    @Override
    public Optional<Encargo> buscarPorCodigo(String codigo) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(EncargoMapper.desdeResultSet(rs, new HashMap<>()));
                }
                return Optional.empty();
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw new PersistenciaException("No se pudo buscar el encargo en la base de datos.", e);
        }
    }
    /**Se guarda el encargo SQL y se va a PhP*/
    @Override
    public void insertar(Encargo encargo) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, encargo.getCodigo());
            ps.setString(2, encargo.getTipo().name());
            ps.setString(3, encargo.getDescripcion());
            ps.setInt(4, encargo.getCantidadPiezas());
            ps.setString(5, encargo.getEstado().name());
            ps.setString(6, encargo.getCliente().getRut());
            asignarDatosPropios(ps, 7, encargo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el encargo en la base de datos.", e);
        }
    }

    @Override
    public void actualizar(Encargo encargo) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, encargo.getDescripcion());
            ps.setInt(2, encargo.getCantidadPiezas());
            ps.setString(3, encargo.getEstado().name());
            ps.setString(4, encargo.getCliente().getRut());
            asignarDatosPropios(ps, 5, encargo);
            ps.setString(11, encargo.getCodigo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el encargo en la base de datos.", e);
        }
    }
    /**El DAO borra registros*/
    @Override
    public void eliminar(String codigo) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el encargo de la base de datos.", e);
        }
    }

    @Override
    public int contarActivosPorTipo(TipoEncargo tipo, String codigoExcluido) {
        try (Connection con = ConexionBD.obtener();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_ACTIVOS)) {
            ps.setString(1, tipo.name());
            ps.setString(2, EstadoEncargo.ultimo().name());
            if (codigoExcluido == null) {
                codigoExcluido = "";
            }
            ps.setString(3, codigoExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudieron contar los encargos de tipo " + tipo.getEtiqueta() + ".", e);
        }
    }

    private void asignarDatosPropios(PreparedStatement ps, int primero, Encargo encargo) throws SQLException {
        String fdmMaterial = null;
        Integer fdmGramos = null;
        String resinaTipo = null;
        Integer resinaVolumen = null;
        String laserMaterial = null;
        Integer laserMinutos = null;

        if (encargo instanceof EncargoFdm) {
            EncargoFdm fdm = (EncargoFdm) encargo;
            fdmMaterial = fdm.getMaterial();
            fdmGramos = fdm.getGramos();
        } else if (encargo instanceof EncargoResina) {
            EncargoResina resina = (EncargoResina) encargo;
            resinaTipo = resina.getTipoResina();
            resinaVolumen = resina.getVolumenMl();
        } else if (encargo instanceof EncargoLaser) {
            EncargoLaser laser = (EncargoLaser) encargo;
            laserMaterial = laser.getMaterial();
            laserMinutos = laser.getMinutosCorte();
        }

        ps.setString(primero, fdmMaterial);
        ps.setObject(primero + 1, fdmGramos, Types.INTEGER);
        ps.setString(primero + 2, resinaTipo);
        ps.setObject(primero + 3, resinaVolumen, Types.INTEGER);
        ps.setString(primero + 4, laserMaterial);
        ps.setObject(primero + 5, laserMinutos, Types.INTEGER);
    }
}