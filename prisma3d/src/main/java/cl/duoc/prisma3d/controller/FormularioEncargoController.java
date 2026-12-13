package cl.duoc.prisma3d.controller;

import cl.duoc.prisma3d.excepcion.PersistenciaException;
import cl.duoc.prisma3d.excepcion.ReglaNegocioException;
import cl.duoc.prisma3d.model.Cliente;
import cl.duoc.prisma3d.model.Encargo;
import cl.duoc.prisma3d.model.EncargoFdm;
import cl.duoc.prisma3d.model.EncargoLaser;
import cl.duoc.prisma3d.model.EncargoResina;
import cl.duoc.prisma3d.model.EstadoEncargo;
import cl.duoc.prisma3d.model.TipoEncargo;
import cl.duoc.prisma3d.repository.EncargoRepository;
import cl.duoc.prisma3d.util.Alertas;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class FormularioEncargoController {

    private static final String PROMPT_CODIGO = "Elija el tipo de encargo";

    @FXML private Label lblTitulo;
    @FXML private ComboBox<TipoEncargo> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<EstadoEncargo> cmbEstado;

    @FXML private ComboBox<String> cmbMaterialFdm;
    @FXML private TextField txtGramos;
    @FXML private ComboBox<String> cmbTipoResina;
    @FXML private TextField txtVolumenMl;
    @FXML private ComboBox<String> cmbMaterialLaser;
    @FXML private TextField txtMinutosCorte;

    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private CheckBox chkClienteNuevo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    @FXML private Label lblMensaje;

    private final EncargoRepository repositorio;
    private final Encargo encargoAEditar;

    public FormularioEncargoController(EncargoRepository repositorio, Encargo encargoAEditar) {
        this.repositorio = repositorio;
        this.encargoAEditar = encargoAEditar;
    }

    private boolean estaEditando() {
        return encargoAEditar != null;
    }

    @FXML
    private void initialize() {
        cargarOpciones();
        limitarCampos();

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> habilitarDatosPropios(nuevo));
        chkClienteNuevo.selectedProperty().addListener((obs, anterior, nuevo) -> habilitarClienteNuevo(nuevo));

        habilitarDatosPropios(null);
        habilitarClienteNuevo(false);
        limpiarMensajeAlEditar();

        if (estaEditando()) {
            cargarEncargo(encargoAEditar);
        } else {
            lblTitulo.setText("Nuevo encargo");
            cmbEstado.setValue(EstadoEncargo.inicial());
            cmbEstado.setDisable(true); /**UN ESTADO SIEMPRE PARTE EN RECIBIDO*/
        }

        Platform.runLater(() -> {
            if (estaEditando()) {
                txtDescripcion.requestFocus();
            } else {
                cmbTipo.requestFocus();
            }
        });
    }

    private void cargarOpciones() {
        cmbTipo.getItems().addAll(TipoEncargo.values());
        cmbEstado.getItems().addAll(EstadoEncargo.values());
        cmbMaterialFdm.getItems().addAll(EncargoFdm.MATERIALES);
        cmbTipoResina.getItems().addAll(EncargoResina.TIPOS_RESINA);
        cmbMaterialLaser.getItems().addAll(EncargoLaser.MATERIALES);
        cmbCliente.getItems().addAll(leerClientes());
    }

    private List<Cliente> leerClientes() {
        try {
            return repositorio.listarClientes();
        } catch (PersistenciaException e) {
            Alertas.error("No se pudieron cargar los clientes", e.getMessage());
            return new ArrayList<>();
        }
    }

    private void limitarCampos() {
        soloDigitos(txtCantidad, Encargo.CANTIDAD_MAX);
        soloDigitos(txtGramos, EncargoFdm.GRAMOS_MAX);
        soloDigitos(txtVolumenMl, EncargoResina.VOLUMEN_MAX);
        soloDigitos(txtMinutosCorte, EncargoLaser.MINUTOS_MAX);
        limitarLongitud(txtCodigo, 8);
        limitarLongitud(txtDescripcion, Encargo.DESCRIPCION_MAX);
        limitarLongitud(txtNombre, Cliente.NOMBRE_MAX);

        txtTelefono.setTextFormatter(new TextFormatter<>(cambio ->
                cambio.getControlNewText().matches("\\d{0,9}") ? cambio : null));
        txtRut.setTextFormatter(new TextFormatter<>(cambio ->
                cambio.getControlNewText().matches("[0-9kK-]{0,10}") ? cambio : null));
    }

    private void soloDigitos(TextField campo, int maximo) {
        int cifras = String.valueOf(maximo).length();
        campo.setTextFormatter(new TextFormatter<>(cambio ->
                cambio.getControlNewText().matches("\\d{0," + cifras + "}") ? cambio : null));
    }

    private void limitarLongitud(TextField campo, int maximoCaracteres) {
        campo.setTextFormatter(new TextFormatter<>(cambio ->
                cambio.getControlNewText().length() <= maximoCaracteres ? cambio : null));
    }

    private void habilitarDatosPropios(TipoEncargo tipo) {
        boolean esFdm = tipo == TipoEncargo.FDM;
        boolean esResina = tipo == TipoEncargo.RESINA;
        boolean esLaser = tipo == TipoEncargo.LASER;

        cmbMaterialFdm.setDisable(!esFdm);
        txtGramos.setDisable(!esFdm);
        cmbTipoResina.setDisable(!esResina);
        txtVolumenMl.setDisable(!esResina);
        cmbMaterialLaser.setDisable(!esLaser);
        txtMinutosCorte.setDisable(!esLaser);

        if (!esFdm) {
            cmbMaterialFdm.setValue(null);
            txtGramos.clear();
        }
        if (!esResina) {
            cmbTipoResina.setValue(null);
            txtVolumenMl.clear();
        }
        if (!esLaser) {
            cmbMaterialLaser.setValue(null);
            txtMinutosCorte.clear();
        }
        if (!estaEditando()) {
            txtCodigo.clear();
            if (tipo == null) {
                txtCodigo.setPromptText(PROMPT_CODIGO);
            } else {
                txtCodigo.setPromptText(tipo.getPrefijoCodigo() + "-0001");
            }
        }
    }

    private void habilitarClienteNuevo(boolean esNuevo) {
        cmbCliente.setDisable(esNuevo);
        txtRut.setDisable(!esNuevo);
        txtNombre.setDisable(!esNuevo);
        txtTelefono.setDisable(!esNuevo);
        if (esNuevo) {
            txtRut.requestFocus();
        } else {
            cmbCliente.requestFocus();
        }
    }

    private void limpiarMensajeAlEditar() {
        alCambiar(txtCodigo.textProperty());
        alCambiar(txtDescripcion.textProperty());
        alCambiar(txtCantidad.textProperty());
        alCambiar(txtGramos.textProperty());
        alCambiar(txtVolumenMl.textProperty());
        alCambiar(txtMinutosCorte.textProperty());
        alCambiar(txtRut.textProperty());
        alCambiar(txtNombre.textProperty());
        alCambiar(txtTelefono.textProperty());
        alCambiar(cmbTipo.valueProperty());
        alCambiar(cmbEstado.valueProperty());
        alCambiar(cmbMaterialFdm.valueProperty());
        alCambiar(cmbTipoResina.valueProperty());
        alCambiar(cmbMaterialLaser.valueProperty());
        alCambiar(cmbCliente.valueProperty());
        alCambiar(chkClienteNuevo.selectedProperty());
    }

    private void alCambiar(ObservableValue<?> valor) {
        valor.addListener((obs, anterior, nuevo) -> lblMensaje.setText(""));
    }

    private void cargarEncargo(Encargo encargo) {
        lblTitulo.setText("Editar encargo " + encargo.getCodigo());
        cmbTipo.setValue(encargo.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(encargo.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(encargo.getDescripcion());
        txtCantidad.setText(String.valueOf(encargo.getCantidadPiezas()));
        cmbEstado.setValue(encargo.getEstado());

        if (encargo instanceof EncargoFdm) {
            EncargoFdm fdm = (EncargoFdm) encargo;
            cmbMaterialFdm.setValue(fdm.getMaterial());
            txtGramos.setText(String.valueOf(fdm.getGramos()));
        } else if (encargo instanceof EncargoResina) {
            EncargoResina resina = (EncargoResina) encargo;
            cmbTipoResina.setValue(resina.getTipoResina());
            txtVolumenMl.setText(String.valueOf(resina.getVolumenMl()));
        } else if (encargo instanceof EncargoLaser) {
            EncargoLaser laser = (EncargoLaser) encargo;
            cmbMaterialLaser.setValue(laser.getMaterial());
            txtMinutosCorte.setText(String.valueOf(laser.getMinutosCorte()));
        }

        for (Cliente cliente : cmbCliente.getItems()) {
            if (cliente.getRut().equals(encargo.getCliente().getRut())) {
                cmbCliente.setValue(cliente);
            }
        }
    }

    @FXML
    private void onGuardar() { /**El controlador arma, llama al repositorio y muestra el error si hay*/
        lblMensaje.setText("");
        try {
            Cliente cliente = obtenerCliente();
            Encargo encargo = construirEncargo(cliente);
            boolean clienteNuevo = chkClienteNuevo.isSelected();

            if (estaEditando()) {
                repositorio.actualizar(encargo, clienteNuevo);
            } else {
                repositorio.registrar(encargo, clienteNuevo);
            }
            cerrar();
        } catch (IllegalArgumentException | ReglaNegocioException e) {
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("No se pudo guardar", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private Cliente obtenerCliente() {
        if (chkClienteNuevo.isSelected()) {
            return new Cliente(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
        }
        Cliente elegido = cmbCliente.getValue();
        if (elegido == null) {
            cmbCliente.requestFocus();
            throw new IllegalArgumentException("Elija un cliente de la lista o marque \"Registrar un cliente nuevo\".");
        }
        return elegido;
    }

    private Encargo construirEncargo(Cliente cliente) {
        TipoEncargo tipo = cmbTipo.getValue();
        if (tipo == null) {
            cmbTipo.requestFocus();
            throw new IllegalArgumentException("Debe elegir el tipo de encargo");
        }
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();
        int cantidad = leerEntero(txtCantidad, "la cantidad de piezas");
        EstadoEncargo estado = cmbEstado.getValue();

        switch (tipo) {
            case FDM:
                return new EncargoFdm(codigo, descripcion, cantidad, estado, cliente,
                        cmbMaterialFdm.getValue(), leerEntero(txtGramos, "los gramos por pieza"));
            case RESINA:
                return new EncargoResina(codigo, descripcion, cantidad, estado, cliente,
                        cmbTipoResina.getValue(), leerEntero(txtVolumenMl, "el volumen por pieza"));
            case LASER:
                return new EncargoLaser(codigo, descripcion, cantidad, estado, cliente,
                        cmbMaterialLaser.getValue(), leerEntero(txtMinutosCorte, "los minutos de corte por pieza"));
            default:
                throw new IllegalArgumentException("Tipo de encargo no soportado.");
        }
    }

    private int leerEntero(TextField campo, String nombreCampo) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        if (texto.isEmpty()) {
            enfocar(campo);
            throw new IllegalArgumentException("Debe ingresar " + nombreCampo + ".");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            enfocar(campo);
            throw new IllegalArgumentException(
                    "Debe ingresar " + nombreCampo + " como numero entero, sin letras ni decimales");
        }
    }

    private void enfocar(TextField campo) {
        campo.requestFocus();
        campo.selectAll();
    }

    private void cerrar() {
        ((Stage) lblMensaje.getScene().getWindow()).close();
    }
}