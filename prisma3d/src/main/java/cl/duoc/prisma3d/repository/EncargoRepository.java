package cl.duoc.prisma3d.repository;

import cl.duoc.prisma3d.dao.ClienteDao;
import cl.duoc.prisma3d.dao.EncargoDao;
import cl.duoc.prisma3d.excepcion.ReglaNegocioException;
import cl.duoc.prisma3d.model.Cliente;
import cl.duoc.prisma3d.model.Encargo;
import cl.duoc.prisma3d.model.EstadoEncargo;
import cl.duoc.prisma3d.model.TipoEncargo;

import java.util.List;
import java.util.Optional;
/**Aplica las reglas de negocio y llama a DAO*/
public class EncargoRepository {

    private final EncargoDao encargoDao;
    private final ClienteDao clienteDao;
    /**Recibe los DAO por el constructor*/
    public EncargoRepository(EncargoDao encargoDao, ClienteDao clienteDao) {
        this.encargoDao = encargoDao;
        this.clienteDao = clienteDao;
    }

    public List<Encargo> listar() {
        return encargoDao.listar();
    }

    public List<Cliente> listarClientes() {
        return clienteDao.listar();
    }

    public void registrar(Encargo encargo, boolean clienteNuevo) { /**Son reglas antes de guardar, si falla manda a Exception*/
        if (encargo.getEstado() != EstadoEncargo.inicial()) {
            throw new ReglaNegocioException("Un encargo nuevo debe registrarse en estado "
                    + EstadoEncargo.inicial().getEtiqueta() + ".");
        }
        if (encargoDao.buscarPorCodigo(encargo.getCodigo()).isPresent()) {
            throw new ReglaNegocioException("Ya existe un encargo con el código " + encargo.getCodigo()
                    + ". Use otro código");
        }
        validarCapacidad(encargo);
        guardarCliente(encargo.getCliente(), clienteNuevo);
        encargoDao.insertar(encargo);
    }

    public void actualizar(Encargo encargo, boolean clienteNuevo) {
        Optional<Encargo> encontrado = encargoDao.buscarPorCodigo(encargo.getCodigo());
        if (!encontrado.isPresent()) {
            throw new ReglaNegocioException("El encargo " + encargo.getCodigo() + " ya no existe");
        }
        Encargo guardado = encontrado.get();
        if (guardado.getEstado() == EstadoEncargo.ultimo()) {
            validarCapacidad(encargo);
        }
        guardarCliente(encargo.getCliente(), clienteNuevo);
        encargoDao.actualizar(encargo);
    }
    /**Elimina, revisa que exista y llama al DAO*/
    public void eliminar(String codigo) {
        if (!encargoDao.buscarPorCodigo(codigo).isPresent()) {
            throw new ReglaNegocioException("El encargo " + codigo + " ya no existe");
        }
        encargoDao.eliminar(codigo);
    }
    /**Regla R3: Los retirados no cuentan (regla capacidad por tipo)*/
    private void validarCapacidad(Encargo encargo) {
        if (encargo.getEstado() == EstadoEncargo.ultimo()) {
            return;
        }
        TipoEncargo tipo = encargo.getTipo();
        int activos = encargoDao.contarActivosPorTipo(tipo, encargo.getCodigo());
        if (activos >= tipo.getCapacidadMaxima()) {
            throw new ReglaNegocioException("No se puede guardar el encargo: el taller ya tiene " + activos
                    + " encargos de tipo " + tipo.getEtiqueta() + " sin retirar y la capacidad máxima es "
                    + tipo.getCapacidadMaxima() + ". Espere a que se retire alguno.");
        }
    }

    private void guardarCliente(Cliente cliente, boolean clienteNuevo) {
        boolean existe = clienteDao.buscarPorRut(cliente.getRut()).isPresent();
        if (clienteNuevo) {
            if (existe) {
                throw new ReglaNegocioException("Ya existe un cliente con el RUT " + cliente.getRut()
                        + ". Selecciónelo de la lista");
            }
            clienteDao.insertar(cliente);
        } else if (!existe) {
            throw new ReglaNegocioException("El cliente con RUT " + cliente.getRut() + " no está registrado");
        }
    }
}