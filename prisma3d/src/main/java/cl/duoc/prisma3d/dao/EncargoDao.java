package cl.duoc.prisma3d.dao;

import cl.duoc.prisma3d.model.Encargo;
import cl.duoc.prisma3d.model.TipoEncargo;

import java.util.List;
import java.util.Optional;
/** Interfaz DAO y CRUD. Se encarga de listar*/
public interface EncargoDao {
    List<Encargo> listar();
    Optional<Encargo> buscarPorCodigo(String codigo);
    void insertar(Encargo encargo);
    void actualizar(Encargo encargo);
    void eliminar(String codigo);
    int contarActivosPorTipo(TipoEncargo tipo, String codigoExcluido);
}