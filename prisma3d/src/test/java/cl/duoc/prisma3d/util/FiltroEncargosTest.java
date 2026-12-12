package cl.duoc.prisma3d.util;

import cl.duoc.prisma3d.model.Cliente;
import cl.duoc.prisma3d.model.Encargo;
import cl.duoc.prisma3d.model.EncargoFdm;
import cl.duoc.prisma3d.model.EncargoLaser;
import cl.duoc.prisma3d.model.EncargoResina;
import cl.duoc.prisma3d.model.EstadoEncargo;
import cl.duoc.prisma3d.model.TipoEncargo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Prueba la combinación de filtro por tipo y búsqueda de texto (RF3 + I3) sin JavaFX. */
class FiltroEncargosTest {

    private final Cliente cliente = new Cliente("12345678-5", "Camila Rojas Soto", "912345678");
    private final Encargo fdm = new EncargoFdm("FDM-0001", "Soporte", 1,
            EstadoEncargo.RECIBIDO, cliente, "PLA", 10);
    private final Encargo resina = new EncargoResina("RES-0001", "Figura", 1,
            EstadoEncargo.RECIBIDO, cliente, "Estándar", 50);

    @Test
    void sinTipoNiTextoMuestraTodos() {
        assertTrue(FiltroEncargos.cumple(fdm, null, ""));
        assertTrue(FiltroEncargos.cumple(resina, null, null));
        assertTrue(FiltroEncargos.cumple(fdm, null, "   "));
    }

    @Test
    void filtraPorTipo() {
        assertTrue(FiltroEncargos.cumple(fdm, TipoEncargo.FDM, ""));
        assertFalse(FiltroEncargos.cumple(fdm, TipoEncargo.RESINA, ""));
        assertTrue(FiltroEncargos.cumple(resina, TipoEncargo.RESINA, ""));
        assertFalse(FiltroEncargos.cumple(resina, TipoEncargo.LASER, ""));
    }

    @Test
    void buscaPorCodigoRutYNombreDelCliente() {
        assertTrue(FiltroEncargos.cumple(fdm, null, "FDM-0001"));
        assertTrue(FiltroEncargos.cumple(fdm, null, "12345678-5"));
        assertTrue(FiltroEncargos.cumple(fdm, null, "camila"));
        assertFalse(FiltroEncargos.cumple(fdm, null, "9876543-2"));
    }

    @Test
    void combinaAmbosCriterios() {
        // el texto coincide, pero el tipo no: no debe mostrarse
        assertFalse(FiltroEncargos.cumple(fdm, TipoEncargo.RESINA, "FDM-0001"));
        // ambos criterios coinciden
        assertTrue(FiltroEncargos.cumple(fdm, TipoEncargo.FDM, "Camila"));
        // ningún criterio de texto coincide
        assertFalse(FiltroEncargos.cumple(fdm, TipoEncargo.FDM, "no-existe"));
    }

    @Test
    void ignoraMayusculasYEspaciosDelBorde() {
        assertTrue(FiltroEncargos.cumple(fdm, null, "  fdm-0001  "));
        assertTrue(FiltroEncargos.cumple(fdm, null, "CAMILA ROJAS"));
    }

    @Test
    void ignoraTildesYPuntosDelRut() {
        Cliente matias = new Cliente("18765432-K", "Matías Fuentes Díaz", "987654321");
        Encargo laser = new EncargoLaser("LAS-0001", "Letrero", 1, EstadoEncargo.RECIBIDO, matias, "MDF", 10);
        assertTrue(FiltroEncargos.cumple(laser, null, "matias"));
        assertTrue(FiltroEncargos.cumple(laser, null, "DIAZ"));
        assertTrue(FiltroEncargos.cumple(laser, null, "18.765.432"));
        // solo puntos no debe mostrar todos los encargos
        assertFalse(FiltroEncargos.cumple(laser, null, "."));
    }
}
