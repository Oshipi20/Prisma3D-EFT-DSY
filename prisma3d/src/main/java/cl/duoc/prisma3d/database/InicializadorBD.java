package cl.duoc.prisma3d.database;

import cl.duoc.prisma3d.excepcion.PersistenciaException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
/**Al abrir la aplicación crea las tablas a partir de schema*/
public class InicializadorBD {

    public static void crearTablas() {
        String script = leerScript();
        try (Connection con = ConexionBD.obtener();
             Statement st = con.createStatement()) {
            String[] sentencias = script.split(";");
            for (String sentencia : sentencias) {
                if (!sentencia.trim().isEmpty()) {
                    st.execute(sentencia);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo preparar la base de datos", e);
        }
    }

    private static String leerScript() {
        InputStream entrada = InicializadorBD.class.getResourceAsStream("/schema.sql");
        if (entrada == null) {
            throw new PersistenciaException("No se encontró schema.sql", null);
        }

        StringBuilder limpio = new StringBuilder();
        try (BufferedReader lector = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                int inicioComentario = linea.indexOf("--");
                if (inicioComentario >= 0) {
                    linea = linea.substring(0, inicioComentario);
                }
                limpio.append(linea).append('\n');
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer schema.sql", e);
        }
        return limpio.toString();
    }
}