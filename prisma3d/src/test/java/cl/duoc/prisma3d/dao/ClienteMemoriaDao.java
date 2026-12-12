package cl.duoc.prisma3d.dao;

import cl.duoc.prisma3d.model.Cliente;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** DAO falso en memoria, solo para probar las reglas del repositorio sin necesitar MySQL. */
public class ClienteMemoriaDao implements ClienteDao {

    private final Map<String, Cliente> clientes = new LinkedHashMap<>();

    @Override
    public List<Cliente> listar() {
        return new ArrayList<>(clientes.values());
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) {
        return Optional.ofNullable(clientes.get(rut));
    }

    @Override
    public void insertar(Cliente cliente) {
        clientes.put(cliente.getRut(), cliente);
    }
}
