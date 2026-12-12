package cl.duoc.prisma3d;

import cl.duoc.prisma3d.controller.PrincipalController;
import cl.duoc.prisma3d.dao.ClienteMySqlDao;
import cl.duoc.prisma3d.dao.EncargoMySqlDao;
import cl.duoc.prisma3d.database.InicializadorBD;
import cl.duoc.prisma3d.excepcion.PersistenciaException;
import cl.duoc.prisma3d.repository.EncargoRepository;
import cl.duoc.prisma3d.util.Alertas;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    /** Registra la tipografía Poppins incluida en el proyecto (si falla, se usa la fuente del sistema). */
    private static void cargarFuentes() {
        for (String archivo : new String[]{"Poppins-Regular.ttf", "Poppins-Bold.ttf"}) {
            try (java.io.InputStream flujo = App.class.getResourceAsStream("/cl/duoc/prisma3d/view/fonts/" + archivo)) {
                if (flujo != null) {
                    Font.loadFont(flujo, 13);
                }
            } catch (IOException e) {
                // sin la fuente propia se usa la del sistema
            }
        }
    }

    @Override
    public void start(Stage escenario) throws IOException {
        cargarFuentes();
        EncargoRepository repositorio = crearRepositorio();
        if (repositorio == null) {
            Platform.exit();
            return;
        }

        FXMLLoader cargador = new FXMLLoader(App.class.getResource("/cl/duoc/prisma3d/view/PrincipalView.fxml"));
        cargador.setControllerFactory(clase -> new PrincipalController(repositorio));
        Parent raiz = cargador.load();

        escenario.setTitle("Prisma3D - Gestión de encargos");
        escenario.setScene(new Scene(raiz));
        escenario.show();
    }

    private EncargoRepository crearRepositorio() {
        try {
            InicializadorBD.crearTablas();
            return new EncargoRepository(new EncargoMySqlDao(), new ClienteMySqlDao());
        } catch (PersistenciaException e) {
            Alertas.error("No se pudo usar la base de datos",
                    e.getMessage() + "\n\nRevise que MySQL esté encendido y que el usuario y la clave de "
                            + "db.properties sean correctos.");
            return null;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}