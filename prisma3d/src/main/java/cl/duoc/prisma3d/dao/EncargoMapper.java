package cl.duoc.prisma3d.dao;

import cl.duoc.prisma3d.model.Cliente;
import cl.duoc.prisma3d.model.Encargo;
import cl.duoc.prisma3d.model.EncargoFdm;
import cl.duoc.prisma3d.model.EncargoLaser;
import cl.duoc.prisma3d.model.EncargoResina;
import cl.duoc.prisma3d.model.EstadoEncargo;
import cl.duoc.prisma3d.model.TipoEncargo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

class EncargoMapper {

    static Encargo desdeResultSet(ResultSet rs, Map<String, Cliente> clientes) throws SQLException {
        String rut = rs.getString("rut_cliente");
        Cliente cliente = clientes.get(rut);
        if (cliente == null) {
            cliente = new Cliente(rut, rs.getString("cli_nombre"), rs.getString("cli_telefono"));
            clientes.put(rut, cliente);
        }

        TipoEncargo tipo = TipoEncargo.valueOf(rs.getString("tipo"));
        EstadoEncargo estado = EstadoEncargo.valueOf(rs.getString("estado"));
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int cantidad = rs.getInt("cantidad_piezas");

        Encargo encargo = null;
        switch (tipo) {
            case FDM:
                encargo = new EncargoFdm(codigo, descripcion, cantidad, estado, cliente,
                        rs.getString("fdm_material"), rs.getInt("fdm_gramos"));
                break;
            case RESINA:
                encargo = new EncargoResina(codigo, descripcion, cantidad, estado, cliente,
                        rs.getString("resina_tipo"), rs.getInt("resina_volumen_ml"));
                break;
            case LASER:
                encargo = new EncargoLaser(codigo, descripcion, cantidad, estado, cliente,
                        rs.getString("laser_material"), rs.getInt("laser_minutos"));
                break;
        }

        if (encargo != null) {
            cliente.agregarEncargo(encargo);
        }
        return encargo;
    }
}