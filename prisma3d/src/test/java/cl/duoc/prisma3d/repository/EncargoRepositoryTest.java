package cl.duoc.prisma3d.repository;

import cl.duoc.prisma3d.dao.ClienteMemoriaDao;
import cl.duoc.prisma3d.dao.EncargoMemoriaDao;
import cl.duoc.prisma3d.excepcion.ReglaNegocioException;
import cl.duoc.prisma3d.model.Cliente;
import cl.duoc.prisma3d.model.Encargo;
import cl.duoc.prisma3d.model.EncargoFdm;
import cl.duoc.prisma3d.model.EncargoLaser;
import cl.duoc.prisma3d.model.EncargoResina;
import cl.duoc.prisma3d.model.EstadoEncargo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Prueba la regla R3 y las demás reglas del repositorio con DAO en memoria (sin MySQL). */
class EncargoRepositoryTest {

    private EncargoMemoriaDao encargoDao;
    private EncargoRepository repositorio;
    private Cliente cliente;

    @BeforeEach
    void preparar() {
        encargoDao = new EncargoMemoriaDao();
        repositorio = new EncargoRepository(encargoDao, new ClienteMemoriaDao());
        cliente = new Cliente("12345678-5", "Camila Rojas Soto", "912345678");
        repositorio.registrar(nuevaResina(0), true); // registra también al cliente
        repositorio.eliminar("RES-0000");
    }

    private EncargoResina nuevaResina(int numero) {
        return new EncargoResina(String.format("RES-%04d", numero), "Figura", 1, EstadoEncargo.RECIBIDO,
                cliente, "Estándar", 20);
    }

    private void llenarResina(int cantidad) {
        for (int i = 1; i <= cantidad; i++) {
            repositorio.registrar(nuevaResina(i), false);
        }
    }

    @Test
    void r3_rechazaElSeptimoEncargoDeResinaConMotivo() {
        llenarResina(6);
        ReglaNegocioException ex = assertThrows(ReglaNegocioException.class,
                () -> repositorio.registrar(nuevaResina(7), false));
        assertTrue(ex.getMessage().contains("capacidad máxima es 6"), ex.getMessage());
        assertEquals(6, repositorio.listar().size());
    }

    @Test
    void r3_unEncargoRetiradoLiberaCupo() {
        llenarResina(6);
        Encargo primero = repositorio.listar().get(0);
        primero.setEstado(EstadoEncargo.RETIRADO);
        repositorio.actualizar(primero, false);

        assertDoesNotThrow(() -> repositorio.registrar(nuevaResina(7), false));
    }

    @Test
    void r3_noPuedeVolverAActivarseUnRetiradoSiElTipoEstaLleno() {
        llenarResina(6);
        Encargo primero = repositorio.listar().get(0);
        primero.setEstado(EstadoEncargo.RETIRADO);
        repositorio.actualizar(primero, false);
        repositorio.registrar(nuevaResina(7), false); // vuelve a quedar lleno

        primero.setEstado(EstadoEncargo.EN_PRODUCCION);
        assertThrows(ReglaNegocioException.class, () -> repositorio.actualizar(primero, false));
    }

    @Test
    void r3_editarUnEncargoActivoNoChocaConSigoMismo() {
        llenarResina(6);
        Encargo segundo = repositorio.listar().get(1);
        segundo.setEstado(EstadoEncargo.EN_PRODUCCION);
        assertDoesNotThrow(() -> repositorio.actualizar(segundo, false));
    }

    @Test
    void r3_editarUnActivoNoSeRechazaSiLaCapacidadYaEstabaExcedida() {
        // 7 activos cargados directo en la base (por un script SQL o tras bajar la capacidad)
        for (int i = 1; i <= 7; i++) {
            encargoDao.insertar(nuevaResina(i));
        }
        EncargoResina editado = nuevaResina(3);
        editado.setEstado(EstadoEncargo.EN_PRODUCCION);
        assertDoesNotThrow(() -> repositorio.actualizar(editado, false));
        // registrar uno nuevo sí se rechaza: la regla sigue protegiendo la capacidad
        assertThrows(ReglaNegocioException.class, () -> repositorio.registrar(nuevaResina(8), false));
    }

    @Test
    void r3_cadaTipoTieneSuPropiaCapacidad() {
        llenarResina(6); // resina llena
        EncargoFdm fdm = new EncargoFdm("FDM-0001", "Soporte", 1, EstadoEncargo.RECIBIDO, cliente, "PLA", 50);
        EncargoLaser laser = new EncargoLaser("LAS-0001", "Letrero", 1, EstadoEncargo.RECIBIDO, cliente, "MDF", 5);
        assertDoesNotThrow(() -> repositorio.registrar(fdm, false));
        assertDoesNotThrow(() -> repositorio.registrar(laser, false));
    }

    @Test
    void r3_fdmAdmiteQuinceYRechazaElDieciseis() {
        for (int i = 1; i <= 15; i++) {
            repositorio.registrar(new EncargoFdm(String.format("FDM-%04d", i), "Pieza", 1,
                    EstadoEncargo.RECIBIDO, cliente, "PLA", 10), false);
        }
        assertThrows(ReglaNegocioException.class, () -> repositorio.registrar(
                new EncargoFdm("FDM-0016", "Pieza", 1, EstadoEncargo.RECIBIDO, cliente, "PLA", 10), false));
    }

    @Test
    void r3_laserAdmiteDiezYRechazaElOnce() {
        for (int i = 1; i <= 10; i++) {
            repositorio.registrar(new EncargoLaser(String.format("LAS-%04d", i), "Pieza", 1,
                    EstadoEncargo.RECIBIDO, cliente, "MDF", 10), false);
        }
        assertThrows(ReglaNegocioException.class, () -> repositorio.registrar(
                new EncargoLaser("LAS-0011", "Pieza", 1, EstadoEncargo.RECIBIDO, cliente, "MDF", 10), false));
    }

    @Test
    void codigoRepetidoSeRechaza() {
        llenarResina(1);
        assertThrows(ReglaNegocioException.class, () -> repositorio.registrar(nuevaResina(1), false));
    }

    @Test
    void nuevoEncargoDebeEntrarEnElPrimerEstado() {
        EncargoResina enProduccion = new EncargoResina("RES-0001", "Figura", 1, EstadoEncargo.EN_PRODUCCION,
                cliente, "Estándar", 20);
        assertThrows(ReglaNegocioException.class, () -> repositorio.registrar(enProduccion, false));
    }

    @Test
    void clienteNuevoConRutRepetidoSeRechaza() {
        Cliente repetido = new Cliente("12345678-5", "Otra Persona", "987654321");
        EncargoFdm fdm = new EncargoFdm("FDM-0001", "Soporte", 1, EstadoEncargo.RECIBIDO, repetido, "PLA", 10);
        assertThrows(ReglaNegocioException.class, () -> repositorio.registrar(fdm, true));
    }

    @Test
    void clienteNoRegistradoSeRechazaSiNoSeMarcaComoNuevo() {
        Cliente desconocido = new Cliente("18765432-K", "Matías Fuentes Díaz", "987654321");
        EncargoFdm fdm = new EncargoFdm("FDM-0001", "Soporte", 1, EstadoEncargo.RECIBIDO, desconocido, "PLA", 10);
        assertThrows(ReglaNegocioException.class, () -> repositorio.registrar(fdm, false));
    }

    @Test
    void siFallaUnaReglaNoSeGuardaElClienteNuevo() {
        llenarResina(6);
        Cliente nuevo = new Cliente("18765432-K", "Matías Fuentes Díaz", "987654321");
        EncargoResina septima = new EncargoResina("RES-0007", "Figura", 1, EstadoEncargo.RECIBIDO, nuevo, "Estándar", 20);
        assertThrows(ReglaNegocioException.class, () -> repositorio.registrar(septima, true));
        assertEquals(1, repositorio.listarClientes().size()); // solo Camila: el cliente nuevo no quedó huérfano
    }

    @Test
    void eliminarYEditar() {
        llenarResina(2);
        repositorio.eliminar("RES-0001");
        assertEquals(1, repositorio.listar().size());
        assertThrows(ReglaNegocioException.class, () -> repositorio.eliminar("RES-0001"));
    }
}
