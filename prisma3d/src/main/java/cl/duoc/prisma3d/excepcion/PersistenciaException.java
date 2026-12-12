package cl.duoc.prisma3d.excepcion;

/**
 * Envuelve los errores de base de datos (SQLException) para que las capas de arriba
 * no dependan de JDBC. Es RuntimeException para no obligar a declarar throws en todo el código.
 *
 * <p>El mensaje incluye el motivo técnico de la causa (por ejemplo "Communications link failure"
 * o "Access denied"), porque es lo que se muestra al usuario y le indica qué revisar.</p>
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje, Throwable causa) {
        super(conMotivo(mensaje, causa), causa);
    }

    private static String conMotivo(String mensaje, Throwable causa) {
        if (causa == null || causa.getMessage() == null || causa.getMessage().isBlank()) {
            return mensaje;
        }
        return mensaje + "\nMotivo: " + causa.getMessage();
    }
}
