package cl.duoc.prisma3d.excepcion;

/**
 * Se lanza cuando una operación válida en sus datos rompe una regla del negocio:
 * por ejemplo, superar la capacidad por tipo (R3) o repetir un código.
 * Su mensaje explica el motivo y se muestra tal cual al usuario.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
