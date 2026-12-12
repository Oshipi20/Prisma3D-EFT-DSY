package cl.duoc.prisma3d.dao;

import cl.duoc.prisma3d.model.Cliente;

import java.util.List;
import java.util.Optional;

public interface ClienteDao {
    List<Cliente> listar();
    Optional<Cliente> buscarPorRut(String rut);
    void insertar(Cliente cliente);
}