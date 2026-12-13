package cl.duoc.prisma3d.model;

import java.util.Arrays;
import java.util.List;

/** Subclase de Encargo para impresión en resina aplica herencia con extends e implementa PostProcesable*/
public class EncargoResina extends Encargo implements PostProcesable {

    public static final List<String> TIPOS_RESINA = Arrays.asList("Estándar", "Resistente", "Flexible");
    public static final int VOLUMEN_MIN = 5;
    public static final int VOLUMEN_MAX = 1000;

    private static final int COSTO_BASE = 8000;
    private static final int COSTO_POR_ML = 120;
    private static final int RECARGO_RESINA_ESPECIAL = 4000;
    private static final int MINUTOS_FIJOS_LAVADO_CURADO = 15;
    private static final int MINUTOS_POR_PIEZA = 3;

    private String tipoResina;
    private int volumenMl;

    public EncargoResina(String codigo, String descripcion, int cantidadPiezas, EstadoEncargo estado,
                         Cliente cliente, String tipoResina, int volumenMl) {
        super(TipoEncargo.RESINA, codigo, descripcion, cantidadPiezas, estado, cliente);
        setTipoResina(tipoResina);
        setVolumenMl(volumenMl);
    }

    @Override /** Sobreescribe con su formula*/
    public int calcularValor() {
        int porPieza = COSTO_BASE + COSTO_POR_ML * volumenMl;
        if (!tipoResina.equals("Estándar")) {
            porPieza += RECARGO_RESINA_ESPECIAL;
        }
        return porPieza * getCantidadPiezas();
    }

    @Override
    public int minutosPostProceso() {
        return MINUTOS_FIJOS_LAVADO_CURADO + MINUTOS_POR_PIEZA * getCantidadPiezas();
    }

    @Override
    public String resumenDatosPropios() {
        return "Resina " + tipoResina + ", " + volumenMl + " ml por pieza";
    }

    public String getTipoResina() {
        return tipoResina;
    }

    public void setTipoResina(String tipoResina) {
        this.tipoResina = validarOpcion("el tipo de resina", tipoResina, TIPOS_RESINA);
    }

    public int getVolumenMl() {
        return volumenMl;
    }

    public void setVolumenMl(int volumenMl) {
        validarRango("El volumen de resina por pieza (ml)", volumenMl, VOLUMEN_MIN, VOLUMEN_MAX);
        this.volumenMl = volumenMl;
    }
}