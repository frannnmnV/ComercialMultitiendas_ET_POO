package com.example.comercialmultitiendasetpoo.controller;

import com.example.comercialmultitiendasetpoo.App;
import com.example.comercialmultitiendasetpoo.exception.NegocioException;
import com.example.comercialmultitiendasetpoo.exception.PersistenciaException;
import com.example.comercialmultitiendasetpoo.model.Cliente;
import com.example.comercialmultitiendasetpoo.model.DespachoDomicilio;
import com.example.comercialmultitiendasetpoo.model.Enviable;
import com.example.comercialmultitiendasetpoo.model.Pedido;
import com.example.comercialmultitiendasetpoo.model.RetiroAgencia;
import com.example.comercialmultitiendasetpoo.model.RetiroEnTienda;
import com.example.comercialmultitiendasetpoo.repository.ClienteRepository;
import com.example.comercialmultitiendasetpoo.repository.PedidoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Controlador del formulario de pedido (nuevo o edición).
 * Muestra solo los campos del tipo elegido y accede a los datos únicamente a través de los repositorios.
 */
public class PedidoFormController {

    //region CONSTANTES
    public static final String TIPO_TIENDA = "Retiro en tienda";
    public static final String TIPO_DESPACHO = "Despacho a domicilio";
    public static final String TIPO_AGENCIA = "Retiro en agencia";

    public static final List<String> TIPOS = List.of(TIPO_TIENDA, TIPO_DESPACHO, TIPO_AGENCIA);

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    //endregion


    //region ATRIBUTOS
    private PedidoRepository pedidoRepository;
    private ClienteRepository clienteRepository;

    /** Pedido que se está editando; null cuando el formulario registra uno nuevo. */
    private Pedido pedidoEnEdicion;

    /** Pedido guardado al cerrar la ventana; null si el usuario canceló. Lo lee la ventana principal. */
    private Pedido pedidoGuardado;

    @FXML private Label lblTituloFormulario;
    @FXML private ComboBox<String> cmbTipoPedido;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private Button btnNuevoCliente;
    @FXML private TextField txtCodigoPedido;
    @FXML private DatePicker dpFechaPago;
    @FXML private TextField txtMontoCompra;
    @FXML private ComboBox<String> cmbEstadoPedido;

    @FXML private VBox panelRetiroTienda;
    @FXML private ComboBox<String> cmbSucursal;
    @FXML private TextField txtCodigoRetiroTienda;
    @FXML private TextField txtPlazoRetiroTienda;

    @FXML private VBox panelDespachoDomicilio;
    @FXML private ComboBox<String> cmbRegion;
    @FXML private TextField txtComuna;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtPesoDespacho;
    @FXML private TextField txtVolumenDespacho;

    @FXML private VBox panelRetiroAgencia;
    @FXML private ComboBox<String> cmbAgencia;
    @FXML private TextField txtSucursalAgencia;
    @FXML private TextField txtPlazoRetiroAgencia;
    @FXML private TextField txtPesoAgencia;

    @FXML private Label lblCostoEnvio;
    @FXML private Label lblMensajePedido;
    @FXML private Button btnCancelarPedido;
    @FXML private Button btnGuardarPedido;
    //endregion


    //region INICIALIZACION
    @FXML
    private void initialize() {
        cmbTipoPedido.setItems(FXCollections.observableArrayList(TIPOS));
        cmbEstadoPedido.setItems(FXCollections.observableArrayList(Pedido.ESTADOS));
        cmbSucursal.setItems(FXCollections.observableArrayList(RetiroEnTienda.SUCURSALES));
        cmbRegion.setItems(FXCollections.observableArrayList(DespachoDomicilio.REGIONES));
        cmbAgencia.setItems(FXCollections.observableArrayList(RetiroAgencia.AGENCIAS));

        cmbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente cliente) {
                if (cliente == null) {
                    return "";
                }
                return cliente.getRut() + "-" + cliente.getRutdv() + "  " + cliente.obtenerNombreCompleto();
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });

        cmbTipoPedido.valueProperty().addListener((obs, anterior, actual) -> actualizarPanelesPorTipo());
        registrarActualizacionDeCosto();

        // Valores iniciales de un pedido nuevo; setPedidoEnEdicion los reemplaza si se edita.
        dpFechaPago.setValue(LocalDate.now());
        cmbEstadoPedido.setValue(Pedido.ESTADO_PAGADO);
        actualizarPanelesPorTipo();
        actualizarCostoEnvio();
    }

    /** Recibe los repositorios desde la ventana que abre el formulario. */
    public void setRepositorios(PedidoRepository pedidoRepository, ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        cmbCliente.setItems(FXCollections.observableArrayList(clienteRepository.obtenerTodos()));
    }

    /** Recibe el pedido a editar; con null el formulario queda listo para registrar uno nuevo. */
    public void setPedidoEnEdicion(Pedido pedido) {
        pedidoEnEdicion = pedido;
        if (pedido == null) {
            lblTituloFormulario.setText("Nuevo Pedido");
            return;
        }

        lblTituloFormulario.setText("Editar Pedido " + pedido.generarCodigoCompleto());
        cmbTipoPedido.setValue(obtenerNombreTipo(pedido));
        cmbCliente.setValue(pedido.getCliente());
        txtCodigoPedido.setText(String.format("%06d", pedido.getCodigoPedido()));
        dpFechaPago.setValue(pedido.getFechaPago());
        txtMontoCompra.setText(formatearNumero(pedido.getMontoCompra()));
        cmbEstadoPedido.setValue(pedido.getEstado());

        if (pedido instanceof RetiroEnTienda tienda) {
            cmbSucursal.setValue(tienda.getSucursal());
            txtCodigoRetiroTienda.setText(tienda.getCodigoRetiro());
            txtPlazoRetiroTienda.setText(String.valueOf(tienda.getPlazoRetiro()));
        } else if (pedido instanceof DespachoDomicilio despacho) {
            cmbRegion.setValue(despacho.getRegion());
            txtComuna.setText(despacho.getComuna());
            txtDireccion.setText(despacho.getDireccion());
            txtPesoDespacho.setText(formatearNumero(despacho.getPesoKg()));
            txtVolumenDespacho.setText(formatearNumero(despacho.getVolumenM3()));
        } else if (pedido instanceof RetiroAgencia agencia) {
            cmbAgencia.setValue(agencia.getAgencia());
            txtSucursalAgencia.setText(agencia.getSucursal());
            txtPlazoRetiroAgencia.setText(String.valueOf(agencia.getPlazoRetiro()));
            txtPesoAgencia.setText(formatearNumero(agencia.getPesoKg()));
        }

        // El tipo y el código forman la clave del pedido, por eso no se pueden cambiar al editar.
        cmbTipoPedido.setDisable(true);
        txtCodigoPedido.setDisable(true);
    }

    public Pedido getPedidoGuardado() {
        return pedidoGuardado;
    }
    //endregion


    //region ACCIONES
    @FXML
    private void onGuardar() {
        Pedido pedido;
        try {
            pedido = crearPedidoDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (pedidoEnEdicion == null) {
                pedidoRepository.registrar(pedido);
            } else {
                pedidoRepository.actualizar(pedido);
            }
            pedidoGuardado = pedido;
            cerrarVentana();
        } catch (NegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    @FXML
    private void onNuevoCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("cliente-form.fxml"));
            Scene scene = new Scene(loader.load());

            ClienteFormController controlador = loader.getController();
            controlador.setClienteRepository(clienteRepository);

            Stage ventana = new Stage();
            ventana.setTitle("Gestión de clientes");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(btnNuevoCliente.getScene().getWindow());
            ventana.setScene(scene);
            ventana.showAndWait();

            // Se recarga la lista y se deja elegido el cliente recién guardado.
            Cliente previo = cmbCliente.getValue();
            Cliente nuevo = controlador.getUltimoClienteGuardado();
            cmbCliente.setItems(FXCollections.observableArrayList(clienteRepository.obtenerTodos()));
            cmbCliente.setValue(nuevo != null ? nuevo : previo);
        } catch (IOException e) {
            mostrarError("No se pudo abrir la gestión de clientes: " + e.getMessage());
        }
    }
    //endregion


    //region METODOS
    /** Nombre del tipo de pedido que se muestra al usuario; lo usa también la ventana principal. */
    public static String obtenerNombreTipo(Pedido pedido) {
        if (pedido instanceof RetiroEnTienda) {
            return TIPO_TIENDA;
        }
        if (pedido instanceof DespachoDomicilio) {
            return TIPO_DESPACHO;
        }
        return TIPO_AGENCIA;
    }

    private Pedido crearPedidoDesdeFormulario() {
        String tipo = cmbTipoPedido.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de pedido.");
        }
        Cliente cliente = cmbCliente.getValue();
        if (cliente == null) {
            throw new IllegalArgumentException("Selecciona el cliente del pedido.");
        }
        String textoCodigo = txtCodigoPedido.getText().trim();
        if (!textoCodigo.matches("\\d{6}")) {
            throw new IllegalArgumentException("El código del pedido debe tener exactamente 6 dígitos numéricos (ej: 100001).");
        }
        int codigoPedido = Integer.parseInt(textoCodigo);
        LocalDate fechaPago = dpFechaPago.getValue();
        if (fechaPago == null) {
            throw new IllegalArgumentException("Selecciona la fecha de pago.");
        }
        double montoCompra = leerDecimal(txtMontoCompra.getText(), "El monto de compra debe ser un número (ej: 25990).");
        String estado = cmbEstadoPedido.getValue();
        if (estado == null) {
            throw new IllegalArgumentException("Selecciona el estado del pedido.");
        }

        return switch (tipo) {
            case TIPO_TIENDA -> crearRetiroEnTienda(cliente, codigoPedido, estado, fechaPago, montoCompra);
            case TIPO_DESPACHO -> crearDespachoDomicilio(cliente, codigoPedido, estado, fechaPago, montoCompra);
            default -> crearRetiroAgencia(cliente, codigoPedido, estado, fechaPago, montoCompra);
        };
    }

    private RetiroEnTienda crearRetiroEnTienda(Cliente cliente, int codigoPedido, String estado, LocalDate fechaPago, double montoCompra) {
        String sucursal = cmbSucursal.getValue();
        if (sucursal == null) {
            throw new IllegalArgumentException("Selecciona la sucursal de retiro.");
        }
        String codigoRetiro = txtCodigoRetiroTienda.getText().trim();
        if (!codigoRetiro.matches("\\d{9}")) {
            throw new IllegalArgumentException("El código de retiro debe tener exactamente 9 dígitos numéricos.");
        }
        int plazoRetiro = leerEntero(txtPlazoRetiroTienda.getText(), "El plazo de retiro debe ser un número entero de días (1 a 7).");

        return new RetiroEnTienda(cliente, codigoPedido, estado, fechaPago, montoCompra, codigoRetiro, plazoRetiro, sucursal);
    }

    private DespachoDomicilio crearDespachoDomicilio(Cliente cliente, int codigoPedido, String estado, LocalDate fechaPago, double montoCompra) {
        String region = cmbRegion.getValue();
        if (region == null) {
            throw new IllegalArgumentException("Selecciona la región de despacho.");
        }
        String comuna = validarTexto(txtComuna.getText(), "comuna", DespachoDomicilio.COMUNA_MIN, DespachoDomicilio.COMUNA_MAX);
        String direccion = validarTexto(txtDireccion.getText(), "dirección", DespachoDomicilio.DIRECCION_MIN, DespachoDomicilio.DIRECCION_MAX);
        double pesoKg = leerDecimal(txtPesoDespacho.getText(), "El peso debe ser un número en kilogramos (ej: 2.5).");
        double volumenM3 = leerDecimal(txtVolumenDespacho.getText(), "El volumen debe ser un número en metros cúbicos (ej: 0.25).");

        return new DespachoDomicilio(cliente, codigoPedido, estado, fechaPago, montoCompra, comuna, direccion, pesoKg, region, volumenM3);
    }

    private RetiroAgencia crearRetiroAgencia(Cliente cliente, int codigoPedido, String estado, LocalDate fechaPago, double montoCompra) {
        String agencia = cmbAgencia.getValue();
        if (agencia == null) {
            throw new IllegalArgumentException("Selecciona la agencia courier.");
        }
        String sucursal = validarTexto(txtSucursalAgencia.getText(), "sucursal de la agencia", RetiroAgencia.SUCURSAL_MIN, RetiroAgencia.SUCURSAL_MAX);
        int plazoRetiro = leerEntero(txtPlazoRetiroAgencia.getText(), "El plazo de retiro debe ser un número entero de días (1 a 10).");
        double pesoKg = leerDecimal(txtPesoAgencia.getText(), "El peso debe ser un número en kilogramos (ej: 2.5).");

        return new RetiroAgencia(cliente, codigoPedido, estado, fechaPago, montoCompra, agencia, pesoKg, plazoRetiro, sucursal);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /** Acepta punto o coma como separador decimal y rechaza cualquier otro formato. */
    private double leerDecimal(String texto, String mensajeError) {
        String limpio = texto.trim();
        if (!limpio.matches("\\d+([.,]\\d+)?")) {
            throw new IllegalArgumentException(mensajeError);
        }
        return Double.parseDouble(limpio.replace(',', '.'));
    }

    /** Valida un texto obligatorio indicando en el mensaje qué campo debe corregir el usuario. */
    private String validarTexto(String valor, String etiqueta, int min, int max) {
        String limpio = valor.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El campo " + etiqueta + " es obligatorio.");
        }
        if (limpio.length() < min || limpio.length() > max) {
            throw new IllegalArgumentException("El campo " + etiqueta + " debe tener entre " + min + " y " + max + " caracteres.");
        }
        return limpio;
    }

    /** Muestra solo el panel del tipo elegido y oculta los demás sin dejar espacios vacíos. */
    private void actualizarPanelesPorTipo() {
        String tipo = cmbTipoPedido.getValue();
        mostrarPanel(panelRetiroTienda, TIPO_TIENDA.equals(tipo));
        mostrarPanel(panelDespachoDomicilio, TIPO_DESPACHO.equals(tipo));
        mostrarPanel(panelRetiroAgencia, TIPO_AGENCIA.equals(tipo));

        // Mientras la ventana aún no existe (carga inicial) no hay nada que redimensionar.
        if (lblTituloFormulario.getScene() != null && lblTituloFormulario.getScene().getWindow() != null) {
            lblTituloFormulario.getScene().getWindow().sizeToScene();
        }
    }

    private void mostrarPanel(VBox panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    /** El costo de envío estimado se recalcula cada vez que cambia cualquier dato del formulario. */
    private void registrarActualizacionDeCosto() {
        TextField[] campos = {txtCodigoPedido, txtMontoCompra, txtCodigoRetiroTienda, txtPlazoRetiroTienda,
                txtComuna, txtDireccion, txtPesoDespacho, txtVolumenDespacho,
                txtSucursalAgencia, txtPlazoRetiroAgencia, txtPesoAgencia};
        for (TextField campo : campos) {
            campo.textProperty().addListener((obs, anterior, actual) -> actualizarCostoEnvio());
        }

        ComboBox<?>[] combos = {cmbTipoPedido, cmbCliente, cmbEstadoPedido, cmbSucursal, cmbRegion, cmbAgencia};
        for (ComboBox<?> combo : combos) {
            combo.valueProperty().addListener((obs, anterior, actual) -> actualizarCostoEnvio());
        }
        dpFechaPago.valueProperty().addListener((obs, anterior, actual) -> actualizarCostoEnvio());
    }

    /** Usa el propio modelo para calcular el costo; si el formulario aún está incompleto no se muestra. */
    private void actualizarCostoEnvio() {
        try {
            Pedido pedido = crearPedidoDesdeFormulario();
            double costo = 0;
            if (pedido instanceof Enviable enviable) {
                costo = enviable.calcularCostoEnvio();
            }
            lblCostoEnvio.setText("Costo de envío estimado: " + String.format(LOCALE_CL, "$%,.0f", costo));
        } catch (IllegalArgumentException e) {
            lblCostoEnvio.setText("Costo de envío estimado: —");
        }
    }

    private String formatearNumero(double valor) {
        if (valor == Math.floor(valor)) {
            return String.valueOf((long) valor);
        }
        return String.valueOf(valor);
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnCancelarPedido.getScene().getWindow();
        ventana.close();
    }

    private void mostrarError(String mensaje) {
        lblMensajePedido.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: #fbeeee;"
                + " -fx-border-color: #e0a3a3; -fx-text-fill: #8a1f1f;");
        lblMensajePedido.setText(mensaje);
    }
    //endregion
}