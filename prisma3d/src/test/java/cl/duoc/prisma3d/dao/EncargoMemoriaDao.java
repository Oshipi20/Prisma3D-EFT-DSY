package cl.duoc.prisma3d.dao;

import cl.duoc.prisma3d.model.Encargo;
import cl.duoc.prisma3d.model.EncargoFdm;
import cl.duoc.prisma3d.model.EncargoLaser;
import cl.duoc.prisma3d.model.EncargoResina;
import cl.duoc.prisma3d.model.EstadoEncargo;
import cl.duoc.prisma3d.model.TipoEncargo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * DAO falso en memoria, solo para probar las reglas del repositorio sin necesitar MySQL.
 *
 * <p>Guarda y entrega copias, igual que una base de datos: así una prueba no puede cambiar
 * lo "guardado" con solo modificar el objeto que tiene en la mano.</p>
 */
public class EncargoMemoriaDao implements EncargoDao {

    private final Map<String, Encargo> encargos = new LinkedHashMap<>();

    @Override
    public List<Encargo> listar() {
        List<Encargo> copias = new ArrayList<>();
        for (Encargo encargo : encargos.values()) {
            copias.add(copiar(encargo));
        }
        return copias;
    }

    @Override
    public Optional<Encargo> buscarPorCodigo(String codigo) {
        Encargo encargo = encargos.get(codigo);
        return encargo == null ? Optional.empty() : Optional.of(copiar(encargo));
    }

    @Override
    public void insertar(Encargo encargo) {
        encargos.put(encargo.getCodigo(), copiar(encargo));
    }

    @Override
    public void actualizar(Encargo encargo) {
        encargos.put(encargo.getCodigo(), copiar(encargo));
    }

    @Override
    public void eliminar(String codigo) {
        encargos.remove(codigo);
    }

    @Override
    public int contarActivosPorTipo(TipoEncargo tipo, String codigoExcluido) {
        return (int) encargos.values().stream()
                .filter(e -> e.getTipo() == tipo)
                .filter(e -> e.getEstado() != EstadoEncargo.ultimo())
                .filter(e -> !e.getCodigo().equals(codigoExcluido))
                .count();
    }

    private static Encargo copiar(Encargo encargo) {
        if (encargo instanceof EncargoFdm fdm) {
            return new EncargoFdm(fdm.getCodigo(), fdm.getDescripcion(), fdm.getCantidadPiezas(),
                    fdm.getEstado(), fdm.getCliente(), fdm.getMaterial(), fdm.getGramos());
        }
        if (encargo instanceof EncargoResina resina) {
            return new EncargoResina(resina.getCodigo(), resina.getDescripcion(), resina.getCantidadPiezas(),
                    resina.getEstado(), resina.getCliente(), resina.getTipoResina(), resina.getVolumenMl());
        }
        EncargoLaser laser = (EncargoLaser) encargo;
        return new EncargoLaser(laser.getCodigo(), laser.getDescripcion(), laser.getCantidadPiezas(),
                laser.getEstado(), laser.getCliente(), laser.getMaterial(), laser.getMinutosCorte());
    }
}
