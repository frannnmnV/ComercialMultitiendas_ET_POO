package com.example.comercialmultitiendasetpoo.controller;

import com.example.comercialmultitiendasetpoo.exception.NegocioException;
import com.example.comercialmultitiendasetpoo.exception.PersistenciaException;
import com.example.comercialmultitiendasetpoo.model.Cliente;
import com.example.comercialmultitiendasetpoo.repository.ClienteRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la ventana de clientes: formulario, tabla y área de mensajes.
 * Accede a los datos únicamente a través de ClienteRepository.
 */
public class ClienteFormController {

    //region ATRIBUTOS
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private ClienteRepository clienteRepository;

    /** Cliente que se está editando; null cuando el formulario registra uno nuevo. */
    private Cliente clienteEnEdicion;

    /** Último cliente guardado en esta ventana; lo lee el formulario de pedido. */
    private Cliente ultimoClienteGuardado;

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombreCompleto;
    @FXML private TableColumn<Cliente, Integer> colFono;
    @FXML private TableColumn<Cliente, String> colEmail;

    @FXML private TextField txtRut;
    @FXML private TextField txtRutDv;
    @FXML private TextField txtPrimerNombre;
    @FXML private TextField txtSegundoNombre;
    @FXML private TextField txtPrimerApellido;
    @FXML private TextField txtSegundoApellido;
    @FXML private TextField txtFono;
    @FXML private TextField txtEmail;

    @FXML private Button btnGuardarCliente;
    @FXML private Button btnEliminarCliente;
    @FXML private Button btnLimpiarCliente;
    @FXML private Button btnCerrarCliente;

    @FXML private Label lblMensajeCliente;
    //endregion


    //region INICIALIZACION
    @FXML
    private void initialize() {
        colRut.setCellValueFactory(c ->
                new SimpleStringProperty(String.format(LOCALE_CL, "%,d-%s", c.getValue().getRut(), c.getValue().getRutdv())));
        colNombreCompleto.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().obtenerNombreCompleto()));
        colFono.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getFono()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        tablaClientes.setPlaceholder(new Label("No hay clientes para mostrar."));

        // Al seleccionar un cliente de la tabla, sus datos pasan al formulario para editarlos.
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarEnFormulario(actual);
            }
        });
        limpiarFormulario();
    }

    /** Recibe el repositorio desde quien abre la ventana y carga la tabla. */
    public void setClienteRepository(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
        cargarTabla();
    }

    public Cliente getUltimoClienteGuardado() {
        return ultimoClienteGuardado;
    }
    //endregion


    //region ACCIONES
    @FXML
    private void onGuardar() {
        Cliente cliente;
        try {
            cliente = crearClienteDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (clienteEnEdicion == null) {
                clienteRepository.registrar(cliente);
                mostrarExito(describir(cliente) + " registrado correctamente.");
            } else {
                clienteRepository.actualizar(cliente);
                mostrarExito(describir(cliente) + " actualizado correctamente.");
            }
            ultimoClienteGuardado = clienteRepository.buscarPorRut(cliente.getRut());
            cargarTabla();
            limpiarFormulario();
        } catch (NegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un cliente de la tabla para eliminar.");
            return;
        }
        if (!confirmar("¿Seguro que deseas eliminar a " + describir(seleccionado) + "?")) {
            return;
        }
        try {
            clienteRepository.eliminar(seleccionado.getRut());
            if (ultimoClienteGuardado == seleccionado) {
                ultimoClienteGuardado = null;
            }
            cargarTabla();
            limpiarFormulario();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (NegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
        mostrarInfo("Formulario limpio. Los datos ingresados corresponderán a un cliente nuevo.");
    }

    @FXML
    private void onCerrar() {
        Stage ventana = (Stage) btnCerrarCliente.getScene().getWindow();
        ventana.close();
    }
    //endregion


    //region METODOS
    private void cargarTabla() {
        tablaClientes.setItems(FXCollections.observableArrayList(clienteRepository.obtenerTodos()));
    }

    private void cargarEnFormulario(Cliente cliente) {
        clienteEnEdicion = cliente;
        txtRut.setText(String.valueOf(cliente.getRut()));
        txtRutDv.setText(cliente.getRutdv());
        txtPrimerNombre.setText(cliente.getPrimerNombre());
        txtSegundoNombre.setText(cliente.getSegundoNombre() == null ? "" : cliente.getSegundoNombre());
        txtPrimerApellido.setText(cliente.getPrimerApellido());
        txtSegundoApellido.setText(cliente.getSegundoApellido() == null ? "" : cliente.getSegundoApellido());
        txtFono.setText(String.valueOf(cliente.getFono()));
        txtEmail.setText(cliente.getEmail());

        // El RUT es la clave del cliente, por eso no se puede cambiar al editar.
        txtRut.setDisable(true);
        txtRutDv.setDisable(true);
        btnGuardarCliente.setText("Guardar cambios");
        txtPrimerNombre.requestFocus();
        mostrarInfo("Editando a " + describir(cliente) + ". Modifica los datos y presiona Guardar cambios.");
    }

    private Cliente crearClienteDesdeFormulario() {
        int rut = leerEntero(txtRut.getText(), "El RUT debe ser un número entero, sin puntos ni dígito verificador.");
        String rutdv = txtRutDv.getText().trim();
        if (rutdv.isEmpty()) {
            throw new IllegalArgumentException("El dígito verificador es obligatorio.");
        }
        String primerNombre = validarTexto(txtPrimerNombre.getText(), "primer nombre",
                Cliente.NOMBREAPELLIDO_MIN, Cliente.NOMBREAPELLIDO_MAX, true);
        String segundoNombre = validarTexto(txtSegundoNombre.getText(), "segundo nombre",
                Cliente.NOMBREAPELLIDO_MIN, Cliente.NOMBREAPELLIDO_MAX, false);
        String primerApellido = validarTexto(txtPrimerApellido.getText(), "primer apellido",
                Cliente.NOMBREAPELLIDO_MIN, Cliente.NOMBREAPELLIDO_MAX, true);
        String segundoApellido = validarTexto(txtSegundoApellido.getText(), "segundo apellido",
                Cliente.NOMBREAPELLIDO_MIN, Cliente.NOMBREAPELLIDO_MAX, false);
        int fono = leerEntero(txtFono.getText(), "El teléfono debe ser un número de 9 dígitos (ej: 912345678).");
        String email = txtEmail.getText().trim();
        if (email.isEmpty()) {
            throw new IllegalArgumentException("El campo correo es obligatorio.");
        }

        return new Cliente(email, fono, primerApellido, primerNombre, rut, rutdv, segundoApellido, segundoNombre);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /** Valida un texto del formulario indicando en el mensaje qué campo debe corregir el usuario. */
    private String validarTexto(String valor, String etiqueta, int min, int max, boolean obligatorio) {
        String limpio = valor.trim();
        if (limpio.isEmpty()) {
            if (obligatorio) {
                throw new IllegalArgumentException("El campo " + etiqueta + " es obligatorio.");
            }
            return "";
        }
        if (limpio.length() < min || limpio.length() > max) {
            throw new IllegalArgumentException("El campo " + etiqueta + " debe tener entre " + min + " y " + max + " caracteres.");
        }
        return limpio;
    }

    private void limpiarFormulario() {
        clienteEnEdicion = null;
        txtRut.clear();
        txtRutDv.clear();
        txtPrimerNombre.clear();
        txtSegundoNombre.clear();
        txtPrimerApellido.clear();
        txtSegundoApellido.clear();
        txtFono.clear();
        txtEmail.clear();
        txtRut.setDisable(false);
        txtRutDv.setDisable(false);
        btnGuardarCliente.setText("Guardar");
        tablaClientes.getSelectionModel().clearSelection();
    }

    private String describir(Cliente cliente) {
        return cliente.obtenerNombreCompleto() + " (" + cliente.getRut() + "-" + cliente.getRutdv() + ")";
    }

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensajeCliente.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensajeCliente.setText(mensaje);
    }
    //endregion
}