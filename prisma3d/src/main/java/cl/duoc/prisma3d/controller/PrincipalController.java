package cl.duoc.prisma3d.controller;

import cl.duoc.prisma3d.excepcion.PersistenciaException;
import cl.duoc.prisma3d.excepcion.ReglaNegocioException;
import cl.duoc.prisma3d.model.Encargo;
import cl.duoc.prisma3d.model.EstadoEncargo;
import cl.duoc.prisma3d.model.PostProcesable;
import cl.duoc.prisma3d.model.TipoEncargo;
import cl.duoc.prisma3d.repository.EncargoRepository;
import cl.duoc.prisma3d.util.Alertas;
import cl.duoc.prisma3d.util.FiltroEncargos;
import cl.duoc.prisma3d.util.Formato;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class PrincipalController {

    private static final String TODOS = "Todos";

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<OpcionTipo> cmbFiltroTipo;
    @FXML private TableView<Encargo> tblEncargos;
    @FXML private TableColumn<Encargo, String> colCodigo;
    @FXML private TableColumn<Encargo, String> colTipo;
    @FXML private TableColumn<Encargo, String> colDescripcion;
    @FXML private TableColumn<Encargo, String> colCliente;
    @FXML private TableColumn<Encargo, String> colDetalle;
    @FXML private TableColumn<Encargo, Integer> colPostProceso;
    @FXML private TableColumn<Encargo, EstadoEncargo> colEstado;
    @FXML private TableColumn<Encargo, Integer> colValor;
    @FXML private Label lblEstado;

    private final EncargoRepository repositorio;
    private final ObservableList<Encargo> encargos = FXCollections.observableArrayList();
    private FilteredList<Encargo> encargosFiltrados;

    public PrincipalController(EncargoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @FXML
    private void initialize() {
        configurarColumnas();
        configurarFiltros();
        configurarDobleClic();
        recargar();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo().getEtiqueta()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colDescripcion.setCellFactory(columna -> celdaConTooltip());
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().toString()));
        colCliente.setCellFactory(columna -> celdaConTooltip());
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().resumenDatosPropios()));
        colDetalle.setCellFactory(columna -> celdaConTooltip());

        colPostProceso.setCellValueFactory(c -> new SimpleObjectProperty<>(minutosPostProceso(c.getValue())));
        colPostProceso.setCellFactory(columna -> new TableCell<Encargo, Integer>() {
            @Override
            protected void updateItem(Integer minutos, boolean vacia) {
                super.updateItem(minutos, vacia);
                if (vacia) {
                    setText(null);
                } else {
                    setText(minutos == null ? "No requiere" : minutos + " min");
                }
            }
        });

        colEstado.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getEstado()));

        colValor.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().calcularValor()).asObject());
        colValor.setCellFactory(columna -> {
            TableCell<Encargo, Integer> celda = new TableCell<Encargo, Integer>() {
                @Override
                protected void updateItem(Integer valor, boolean vacia) {
                    super.updateItem(valor, vacia);
                    if (vacia || valor == null) {
                        setText(null);
                    } else {
                        setText(Formato.pesos(valor));
                    }
                }
            };
            celda.setStyle("-fx-alignment: CENTER-RIGHT;");
            return celda;
        });
    }

    private TableCell<Encargo, String> celdaConTooltip() {
        return new TableCell<Encargo, String>() {
            @Override
            protected void updateItem(String texto, boolean vacia) {
                super.updateItem(texto, vacia);
                setText(vacia ? null : texto);
                if (vacia || texto == null) {
                    setTooltip(null);
                } else {
                    setTooltip(new Tooltip(texto));
                }
            }
        };
    }

    private void configurarFiltros() {
        cmbFiltroTipo.getItems().add(new OpcionTipo(TODOS, null));
        for (TipoEncargo tipo : TipoEncargo.values()) {
            cmbFiltroTipo.getItems().add(new OpcionTipo(tipo.getEtiqueta(), tipo));
        }
        cmbFiltroTipo.getSelectionModel().selectFirst();

        encargosFiltrados = new FilteredList<>(encargos, e -> true);
        SortedList<Encargo> ordenados = new SortedList<>(encargosFiltrados);
        ordenados.comparatorProperty().bind(tblEncargos.comparatorProperty());
        tblEncargos.setItems(ordenados);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    private void configurarDobleClic() {
        tblEncargos.setRowFactory(tabla -> {
            TableRow<Encargo> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getButton() == MouseButton.PRIMARY
                        && evento.getClickCount() == 2
                        && !fila.isEmpty()) {
                    tblEncargos.getSelectionModel().select(fila.getItem());
                    abrirFormulario(fila.getItem());
                }
            });
            return fila;
        });
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText();
        OpcionTipo opcion = cmbFiltroTipo.getValue();
        TipoEncargo tipo = opcion == null ? null : opcion.getTipo();
        encargosFiltrados.setPredicate(encargo -> FiltroEncargos.cumple(encargo, tipo, texto));
        actualizarContador();
    }

    private void actualizarContador() {
        lblEstado.setText("Mostrando " + encargosFiltrados.size() + " de " + encargos.size() + " encargos");
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        Encargo seleccionado = tblEncargos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.informacion("Seleccione un encargo",
                    "Haga clic sobre una fila de la tabla para elegir el encargo que desea editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        Encargo seleccionado = tblEncargos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alertas.informacion("Seleccione un encargo",
                    "Haga clic sobre una fila de la tabla para elegir el encargo que desea eliminar.");
            return;
        }
        boolean confirmado = Alertas.confirmar("¿Eliminar el encargo " + seleccionado.getCodigo() + "?",
                seleccionado.getDescripcion() + " (" + seleccionado.getCliente().getNombre()
                        + ")\nEsta acción no se puede deshacer.");
        if (confirmado) {
            ejecutar("No se pudo eliminar", () -> repositorio.eliminar(seleccionado.getCodigo()));
            recargar();
        }
    }

    @FXML
    private void onLimpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroTipo.getSelectionModel().selectFirst();
    }

    private void abrirFormulario(Encargo encargoAEditar) {
        try {
            FXMLLoader cargador = new FXMLLoader(
                    getClass().getResource("/cl/duoc/prisma3d/view/FormularioEncargoView.fxml"));
            cargador.setControllerFactory(clase -> new FormularioEncargoController(repositorio, encargoAEditar));
            Parent raiz = cargador.load();

            Stage ventana = new Stage();
            ventana.setTitle(encargoAEditar == null ? "Nuevo encargo" : "Editar encargo " + encargoAEditar.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tblEncargos.getScene().getWindow());
            ventana.setScene(new Scene(raiz));
            ventana.centerOnScreen();
            ventana.showAndWait();

            recargar();
        } catch (IOException | RuntimeException e) {
            Alertas.error("No se pudo abrir el formulario", e.getMessage());
        }
    }

    private void recargar() {
        ejecutar("No se pudieron cargar los encargos", () -> {
            encargos.setAll(repositorio.listar());
            aplicarFiltros();
        });
    }

    private void ejecutar(String titulo, Runnable accion) {
        try {
            accion.run();
        } catch (ReglaNegocioException | PersistenciaException e) {
            Alertas.error(titulo, e.getMessage());
        }
    }

    private Integer minutosPostProceso(Encargo encargo) {
        if (encargo instanceof PostProcesable) {
            return ((PostProcesable) encargo).minutosPostProceso();
        }
        return null;
    }

    private static class OpcionTipo {
        private final String etiqueta;
        private final TipoEncargo tipo;

        public OpcionTipo(String etiqueta, TipoEncargo tipo) {
            this.etiqueta = etiqueta;
            this.tipo = tipo;
        }

        public TipoEncargo getTipo() {
            return tipo;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }
}