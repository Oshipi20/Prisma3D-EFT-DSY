package cl.duoc.prisma3d.excepcion;

/**
 * Se lanza cuando una operación válida en sus datos rompe una regla del negocio
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
