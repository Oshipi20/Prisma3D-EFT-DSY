package cl.duoc.prisma3d.database;

import cl.duoc.prisma3d.excepcion.PersistenciaException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
/**Abre la conexion SQL con db.properties*/
public class ConexionBD {

    private static final String ARCHIVO_CONFIG = "/db.properties";
    private static final Properties CONFIG = cargarConfiguracion();

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getResourceAsStream(ARCHIVO_CONFIG)) {
            if (entrada != null) {
                propiedades.load(entrada);
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el archivo db.properties.", e);
        }
        return propiedades;
    }

    private static String obtenerPropiedad(String clave, String variableEntorno) {
        String deEntorno = System.getenv(variableEntorno);
        if (deEntorno != null && !deEntorno.trim().isEmpty()) {
            return deEntorno;
        }
        return CONFIG.getProperty(clave, "");
    }

    public static Connection obtener() throws SQLException {
        String url = obtenerPropiedad("db.url", "PRISMA3D_DB_URL");
        String usuario = obtenerPropiedad("db.usuario", "PRISMA3D_DB_USER");
        String clave = obtenerPropiedad("db.clave", "PRISMA3D_DB_PASSWORD");
        return DriverManager.getConnection(url, usuario, clave);
    }
}