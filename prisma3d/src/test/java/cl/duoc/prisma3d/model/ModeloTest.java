package cl.duoc.prisma3d.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModeloTest {

    private final Cliente cliente = new Cliente("12345678-5", "Camila Rojas Soto", "912345678");

    private EncargoFdm fdm(String material, int gramos, int piezas) {
        return new EncargoFdm("FDM-0001", "Soporte", piezas, EstadoEncargo.RECIBIDO, cliente, material, gramos);
    }

    // ---- C2: cada tipo calcula su valor con su propia regla (polimorfismo) ----

    @Test
    void valorFdmPlaYAbs() {
        assertEquals(19600, fdm("PLA", 120, 2).calcularValor());   // (5000 + 40*120) * 2
        assertEquals(12000, fdm("ABS", 100, 1).calcularValor());   // 5000 + 4000 + 3000
    }

    @Test
    void valorResina() {
        Encargo estandar = new EncargoResina("RES-0001", "Figura", 3, EstadoEncargo.RECIBIDO, cliente, "Estándar", 50);
        Encargo resistente = new EncargoResina("RES-0002", "Figura", 1, EstadoEncargo.RECIBIDO, cliente, "Resistente", 50);
        assertEquals(42000, estandar.calcularValor());   // (8000 + 120*50) * 3
        assertEquals(18000, resistente.calcularValor()); // 8000 + 6000 + 4000
    }

    @Test
    void valorLaser() {
        Encargo mdf = new EncargoLaser("LAS-0001", "Letrero", 4, EstadoEncargo.RECIBIDO, cliente, "MDF", 30);
        Encargo acrilico = new EncargoLaser("LAS-0002", "Letrero", 1, EstadoEncargo.RECIBIDO, cliente, "Acrílico", 10);
        assertEquals(42000, mdf.calcularValor());      // (3000 + 250*30) * 4
        assertEquals(7500, acrilico.calcularValor());  // 3000 + 2500 + 2000
    }

    // ---- C3: interfaz PostProcesable, solo FDM y resina ----

    @Test
    void postProcesoSoloEnFdmYResina() {
        Encargo resina = new EncargoResina("RES-0001", "Figura", 4, EstadoEncargo.RECIBIDO, cliente, "Estándar", 50);
        Encargo laser = new EncargoLaser("LAS-0001", "Letrero", 4, EstadoEncargo.RECIBIDO, cliente, "MDF", 30);

        assertEquals(20, ((PostProcesable) fdm("PLA", 10, 4)).minutosPostProceso());  // 5 * 4
        assertEquals(27, ((PostProcesable) resina).minutosPostProceso());             // 15 + 3 * 4
        assertFalse(laser instanceof PostProcesable);
    }

    // ---- C5: código con formato, distinto por tipo, no se puede cambiar ----

    @Test
    void codigoDebeRespetarElFormatoDelTipo() {
        assertThrows(IllegalArgumentException.class,
                () -> new EncargoFdm("FDM-1", "Soporte", 1, EstadoEncargo.RECIBIDO, cliente, "PLA", 10));
        assertThrows(IllegalArgumentException.class,
                () -> new EncargoFdm("RES-0001", "Soporte", 1, EstadoEncargo.RECIBIDO, cliente, "PLA", 10));
        assertThrows(IllegalArgumentException.class,
                () -> new EncargoFdm("  ", "Soporte", 1, EstadoEncargo.RECIBIDO, cliente, "PLA", 10));
        assertEquals("FDM-0007",
                new EncargoFdm(" fdm-0007 ", "Soporte", 1, EstadoEncargo.RECIBIDO, cliente, "PLA", 10).getCodigo());
    }

    // ---- C6: estados en orden ----

    @Test
    void estadosEnOrdenDefinido() {
        assertEquals(EstadoEncargo.RECIBIDO, EstadoEncargo.inicial());
        assertEquals(EstadoEncargo.RETIRADO, EstadoEncargo.ultimo());
        assertEquals(4, EstadoEncargo.values().length);
    }

    // ---- C7: validaciones con mensaje ----

    @Test
    void rechazaDatosInvalidosConMensaje() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> fdm("PLA", 0, 1));
        assertTrue(ex.getMessage().contains("entre 1 y 5000"));

        assertThrows(IllegalArgumentException.class, () -> fdm("PLA", 5001, 1));
        assertThrows(IllegalArgumentException.class, () -> fdm("PLA", 10, 0));
        assertThrows(IllegalArgumentException.class, () -> fdm("PLA", 10, 101));
        assertThrows(IllegalArgumentException.class, () -> fdm("Madera", 10, 1));  // fuera de la lista cerrada
        assertThrows(IllegalArgumentException.class, () -> fdm(null, 10, 1));
        assertThrows(IllegalArgumentException.class, () ->
                new EncargoFdm("FDM-0001", "   ", 1, EstadoEncargo.RECIBIDO, cliente, "PLA", 10));
        assertThrows(IllegalArgumentException.class, () ->
                new EncargoFdm("FDM-0001", "Soporte", 1, EstadoEncargo.RECIBIDO, null, "PLA", 10));
        assertThrows(IllegalArgumentException.class, () ->
                new EncargoFdm("FDM-0001", "Soporte", 1, null, cliente, "PLA", 10));
    }

    @Test
    void validaCliente() {
        assertThrows(IllegalArgumentException.class, () -> new Cliente("12.345.678-5", "Ana", "912345678"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente("12345678-5", "", "912345678"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente("12345678-5", "Ana", "91234567"));
        assertThrows(IllegalArgumentException.class, () -> new Cliente("12345678-5", "Ana", "91234567a"));
        assertEquals("18765432-K", new Cliente("18765432-k", "Ana", "912345678").getRut());
    }

    @Test
    void validaRangosDeResinaYLaser() {
        assertThrows(IllegalArgumentException.class, () ->
                new EncargoResina("RES-0001", "Figura", 1, EstadoEncargo.RECIBIDO, cliente, "Estándar", 4));
        assertThrows(IllegalArgumentException.class, () ->
                new EncargoResina("RES-0001", "Figura", 1, EstadoEncargo.RECIBIDO, cliente, "Dorada", 50));
        assertThrows(IllegalArgumentException.class, () ->
                new EncargoLaser("LAS-0001", "Letrero", 1, EstadoEncargo.RECIBIDO, cliente, "MDF", 241));
        assertThrows(IllegalArgumentException.class, () ->
                new EncargoLaser("LAS-0001", "Letrero", 1, EstadoEncargo.RECIBIDO, cliente, "Vidrio", 20));
    }

    // ---- R3: la capacidad vive en el tipo ----

    @Test
    void capacidadesPorTipo() {
        assertEquals(15, TipoEncargo.FDM.getCapacidadMaxima());
        assertEquals(6, TipoEncargo.RESINA.getCapacidadMaxima());
        assertEquals(10, TipoEncargo.LASER.getCapacidadMaxima());
    }
}
