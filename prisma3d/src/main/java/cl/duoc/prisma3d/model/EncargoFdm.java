package cl.duoc.prisma3d.model;

import java.util.Arrays;
import java.util.List;

/** Subclase de encargo para impresión FDM y que hereda atributos con super(), implementa PostProcesable y sobrescribe calcularValor()*/
public class EncargoFdm extends Encargo implements PostProcesable {

    public static final List<String> MATERIALES = Arrays.asList("PLA", "PETG", "ABS", "TPU");
    public static final int GRAMOS_MIN = 1;
    public static final int GRAMOS_MAX = 5000;

    private static final int COSTO_BASE = 5000;
    private static final int COSTO_POR_GRAMO = 40;
    private static final int RECARGO_MATERIAL_TECNICO = 3000;
    private static final int MINUTOS_POST_PROCESO_POR_PIEZA = 5;

    private String material;
    private int gramos;

    public EncargoFdm(String codigo, String descripcion, int cantidadPiezas, EstadoEncargo estado,
                      Cliente cliente, String material, int gramos) {
        super(TipoEncargo.FDM, codigo, descripcion, cantidadPiezas, estado, cliente);
        setMaterial(material);
        setGramos(gramos);
    }

    @Override
    public int calcularValor() {
        int porPieza = COSTO_BASE + COSTO_POR_GRAMO * gramos;
        if (material.equals("ABS") || material.equals("TPU")) {
            porPieza += RECARGO_MATERIAL_TECNICO;
        }
        return porPieza * getCantidadPiezas();
    }

    @Override
    public int minutosPostProceso() {
        return MINUTOS_POST_PROCESO_POR_PIEZA * getCantidadPiezas();
    }

    @Override
    public String resumenDatosPropios() {
        return material + ", " + gramos + " g por pieza";
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = validarOpcion("el material", material, MATERIALES);
    }

    public int getGramos() {
        return gramos;
    }

    public void setGramos(int gramos) {
        validarRango("La cantidad de gramos por pieza", gramos, GRAMOS_MIN, GRAMOS_MAX);
        this.gramos = gramos;
    }
}