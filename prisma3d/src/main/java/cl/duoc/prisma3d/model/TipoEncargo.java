package cl.duoc.prisma3d.model;
/** Lista cerrada de valores*/
public enum TipoEncargo {

    FDM("Impresión FDM", "FDM", 15), /** Valor permitido*/
    RESINA("Impresión en resina", "RES", 6),
    LASER("Corte láser", "LAS", 10);

    private final String etiqueta;
    private final String prefijoCodigo;
    private final int capacidadMaxima;

    TipoEncargo(String etiqueta, String prefijoCodigo, int capacidadMaxima) {
        this.etiqueta = etiqueta;
        this.prefijoCodigo = prefijoCodigo;
        this.capacidadMaxima = capacidadMaxima;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getPrefijoCodigo() {
        return prefijoCodigo;
    }

    public int getCapacidadMaxima() {
        return capacidadMaxima;
    }

    public String getFormatoCodigo() {
        return prefijoCodigo + "-0000";
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}