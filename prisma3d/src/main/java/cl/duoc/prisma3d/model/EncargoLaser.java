package cl.duoc.prisma3d.model;

import java.util.Arrays;
import java.util.List;

/** Subclase de Encargo para corte laser, que reutiliza atributos base con super() y define su propio cálculo de valor*/
public class EncargoLaser extends Encargo {

    public static final List<String> MATERIALES = Arrays.asList("MDF", "Acrílico", "Cartón", "Terciado");
    public static final int MINUTOS_MIN = 1;
    public static final int MINUTOS_MAX = 240;

    private static final int COSTO_BASE = 3000;
    private static final int COSTO_POR_MINUTO = 250;
    private static final int RECARGO_ACRILICO = 2000;

    private String material;
    private int minutosCorte;

    public EncargoLaser(String codigo, String descripcion, int cantidadPiezas, EstadoEncargo estado,
                        Cliente cliente, String material, int minutosCorte) {
        super(TipoEncargo.LASER, codigo, descripcion, cantidadPiezas, estado, cliente);
        setMaterial(material);
        setMinutosCorte(minutosCorte);
    }
    /** Interfaz y lista van con encargo*/
    @Override /** Sobreescribe con su formula*/
    public int calcularValor() {
        int porPieza = COSTO_BASE + COSTO_POR_MINUTO * minutosCorte;
        if (material.equals("Acrílico")) {
            porPieza += RECARGO_ACRILICO;
        }
        return porPieza * getCantidadPiezas();
    }

    @Override
    public String resumenDatosPropios() {
        return material + ", " + minutosCorte + " min de corte por pieza";
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = validarOpcion("el material", material, MATERIALES);
    }

    public int getMinutosCorte() {
        return minutosCorte;
    }

    public void setMinutosCorte(int minutosCorte) {
        validarRango("La cantidad de minutos de corte por pieza", minutosCorte, MINUTOS_MIN, MINUTOS_MAX);
        this.minutosCorte = minutosCorte;
    }
}