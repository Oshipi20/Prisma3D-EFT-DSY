package cl.duoc.prisma3d.model;
/** Enum: Recibido, producción, terminado, retirado*/
public enum EstadoEncargo {

    RECIBIDO("Recibido"),
    EN_PRODUCCION("En producción"),
    TERMINADO("Terminado"),
    RETIRADO("Retirado");

    private final String etiqueta;

    EstadoEncargo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoEncargo inicial() {
        return RECIBIDO;
    }

    public static EstadoEncargo ultimo() {
        return RETIRADO;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}