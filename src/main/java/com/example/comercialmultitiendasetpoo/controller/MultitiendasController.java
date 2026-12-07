package com.example.comercialmultitiendasetpoo.controller;

import com.example.comercialmultitiendasetpoo.App;
import com.example.comercialmultitiendasetpoo.exception.NegocioException;
import com.example.comercialmultitiendasetpoo.exception.PersistenciaException;
import com.example.comercialmultitiendasetpoo.model.Cliente;
import com.example.comercialmultitiendasetpoo.model.DespachoDomicilio;
import com.example.comercialmultitiendasetpoo.model.Enviable;
import com.example.comercialmultitiendasetpoo.model.Notificable;
import com.example.comercialmultitiendasetpoo.model.Pedido;
import com.example.comercialmultitiendasetpoo.model.RetiroAgencia;
import com.example.comercialmultitiendasetpoo.model.RetiroEnTienda;
import com.example.comercialmultitiendasetpoo.repository.ClienteRepository;
import com.example.comercialmultitiendasetpoo.repository.PedidoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la ventana principal: tabla de pedidos, filtros, detalle y acciones.
 * Accede a los datos únicamente a través de PedidoRepository y ClienteRepository.
 */
public class MultitiendasController {

    //region ATRIBUTOS
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private PedidoRepository pedidoRepository;
    private ClienteRepository clienteRepository;

    private final ObservableList<Pedido> pedidosObservables = FXCollections.observableArrayList();
    private FilteredList<Pedido> pedidosFiltrados;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private Button btnLimpiarFiltros;

    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, Double> colMonto;
    @FXML private TableColumn<Pedido, Double> colCostoEnvio;
    @FXML private TableColumn<Pedido, String> colEstado;

    @FXML private TextArea txtDetallePedido;

    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnNotificar;
    @FXML private Button btnEliminar;
    @FXML private Button btnClientes;

    @FXML private Label lblMensaje;
    @FXML private Label lblCapacidadTienda;
    @FXML private Label lblCapacidadDespacho;
    @FXML private Label lblCapacidadAgencia;
    //endregion


    //region INICIALIZACION
    @FXML
    private void initialize() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList(PedidoFormController.TIPOS));
        cmbFiltroEstado.setItems(FXCollections.observableArrayList(Pedido.ESTADOS));

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().generarCodigoCompleto()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(PedidoFormController.obtenerNombreTipo(c.getValue())));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().obtenerNombreCompleto()));
        colMonto.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getMontoCompra()));
        colCostoEnvio.setCellValueFactory(c -> new SimpleObjectProperty<>(calcularCostoEnvio(c.getValue())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colMonto.setCellFactory(columna -> crearCeldaMoneda());
        colCostoEnvio.setCellFactory(columna -> crearCeldaMoneda());
        tablaPedidos.setPlaceholder(new Label("No hay pedidos para mostrar."));

        // La tabla muestra una lista ordenable que envuelve a la lista filtrable de pedidos.
        pedidosFiltrados = new FilteredList<>(pedidosObservables, pedido -> true);
        SortedList<Pedido> pedidosOrdenados = new SortedList<>(pedidosFiltrados);
        pedidosOrdenados.comparatorProperty().bind(tablaPedidos.comparatorProperty());
        tablaPedidos.setItems(pedidosOrdenados);

        // El filtro se actualiza en cada cambio, sin botón de confirmación.
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltros());

        tablaPedidos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> mostrarDetalle(actual));
        mostrarDetalle(null);
    }

    /** Recibe los repositorios desde App y carga los datos en la tabla. */
    public void setRepositorios(PedidoRepository pedidoRepository, ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        refrescarTabla();
        mostrarInfo("Listo. " + pedidoRepository.obtenerTodos().size() + " pedidos cargados.");
    }
    //endregion


    //region ACCIONES
    @FXML
    private void onNuevo() {
        abrirFormularioPedido(null);
    }

    @FXML
    private void onEditar() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pedido de la tabla para editar.");
            return;
        }
        abrirFormularioPedido(seleccionado);
    }

    @FXML
    private void onAvanzarEstado() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pedido de la tabla para avanzar su estado.");
            return;
        }
        try {
            pedidoRepository.avanzarEstado(seleccionado);
            refrescarTabla();
            mostrarExito("El pedido " + seleccionado.generarCodigoCompleto()
                    + " ahora está en estado " + seleccionado.getEstado() + ".");
        } catch (NegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onNotificar() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pedido de la tabla para notificar al cliente.");
            return;
        }
        if (!(seleccionado instanceof Notificable notificable)) {
            mostrarError("Los pedidos de tipo " + PedidoFormController.obtenerNombreTipo(seleccionado)
                    + " no se notifican al cliente.");
            return;
        }

        ChoiceDialog<String> dialogo = new ChoiceDialog<>(Notificable.CANAL_EMAIL, Notificable.CANALES);
        dialogo.setTitle("Notificar pedido");
        dialogo.setHeaderText("Pedido " + seleccionado.generarCodigoCompleto());
        dialogo.setContentText("Canal de notificación:");
        Optional<String> canal = dialogo.showAndWait();
        if (canal.isEmpty()) {
            return;
        }

        Cliente cliente = seleccionado.getCliente();
        String destino;
        String mensaje;
        if (Notificable.CANAL_SMS.equals(canal.get())) {
            destino = String.valueOf(cliente.getFono());
            mensaje = notificable.generarMensajeSMS();
        } else {
            destino = cliente.getEmail();
            mensaje = notificable.generarMensajeEmail();
        }

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Notificación");
        alerta.setHeaderText("Mensaje enviado por " + canal.get() + " a " + destino);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
        mostrarExito("Se notificó a " + cliente.obtenerNombreCompleto() + " por " + canal.get() + ".");
    }

    @FXML
    private void onEliminar() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un pedido de la tabla para eliminar.");
            return;
        }
        if (!confirmar("¿Seguro que deseas eliminar el pedido " + seleccionado.generarCodigoCompleto() + "?")) {
            return;
        }
        try {
            pedidoRepository.eliminar(seleccionado);
            tablaPedidos.getSelectionModel().clearSelection();
            refrescarTabla();
            mostrarExito("El pedido " + seleccionado.generarCodigoCompleto() + " se eliminó correctamente.");
        } catch (NegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("cliente-form.fxml"));
            Scene scene = new Scene(loader.load());

            ClienteFormController controlador = loader.getController();
            controlador.setClienteRepository(clienteRepository);

            Stage ventana = new Stage();
            ventana.setTitle("Gestión de clientes");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaPedidos.getScene().getWindow());
            ventana.setScene(scene);
            ventana.showAndWait();

            // Los nombres de los clientes pudieron cambiar mientras la ventana estaba abierta.
            refrescarTabla();
        } catch (IOException e) {
            mostrarError("No se pudo abrir la gestión de clientes: " + e.getMessage());
        }
    }

    @FXML
    private void onLimpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroTipo.setValue(null);
        cmbFiltroEstado.setValue(null);
    }
    //endregion


    //region METODOS
    /** Abre el formulario de pedido; con pedido null registra uno nuevo, si no edita el recibido. */
    private void abrirFormularioPedido(Pedido pedido) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("pedido-form.fxml"));
            Scene scene = new Scene(loader.load());

            PedidoFormController controlador = loader.getController();
            controlador.setRepositorios(pedidoRepository, clienteRepository);
            controlador.setPedidoEnEdicion(pedido);

            Stage ventana = new Stage();
            ventana.setTitle(pedido == null ? "Nuevo pedido" : "Editar pedido");
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tablaPedidos.getScene().getWindow());
            ventana.setScene(scene);
            ventana.showAndWait();

            Pedido guardado = controlador.getPedidoGuardado();
            refrescarTabla();
            if (guardado != null) {
                seleccionarPedido(guardado);
                mostrarExito("El pedido " + guardado.generarCodigoCompleto() + " se guardó correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario de pedido: " + e.getMessage());
        }
    }

    /** Vuelve a leer los pedidos desde el repositorio y actualiza tabla, detalle y capacidades. */
    private void refrescarTabla() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        pedidosObservables.setAll(pedidoRepository.obtenerTodos());
        if (seleccionado != null) {
            seleccionarPedido(seleccionado);
        }
        mostrarDetalle(tablaPedidos.getSelectionModel().getSelectedItem());
        actualizarCapacidades();
    }

    private void seleccionarPedido(Pedido pedido) {
        if (pedidosFiltrados.contains(pedido)) {
            tablaPedidos.getSelectionModel().select(pedido);
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText().trim().toLowerCase().replace(".", "");
        String tipo = cmbFiltroTipo.getValue();
        String estado = cmbFiltroEstado.getValue();

        pedidosFiltrados.setPredicate(pedido ->
                coincideConTexto(pedido, texto)
                        && (tipo == null || tipo.equals(PedidoFormController.obtenerNombreTipo(pedido)))
                        && (estado == null || estado.equals(pedido.getEstado())));
    }

    private boolean coincideConTexto(Pedido pedido, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        Cliente cliente = pedido.getCliente();
        String rutCompleto = cliente.getRut() + "-" + cliente.getRutdv();
        return pedido.generarCodigoCompleto().toLowerCase().contains(texto)
                || cliente.obtenerNombreCompleto().toLowerCase().contains(texto)
                || rutCompleto.toLowerCase().contains(texto);
    }

    private void actualizarCapacidades() {
        lblCapacidadTienda.setText("Tienda: " + pedidoRepository.contarPorTipo(RetiroEnTienda.class)
                + "/" + PedidoRepository.CAPACIDAD_TIENDA);
        lblCapacidadDespacho.setText("Despacho: " + pedidoRepository.contarPorTipo(DespachoDomicilio.class)
                + "/" + PedidoRepository.CAPACIDAD_DESPACHO);
        lblCapacidadAgencia.setText("Agencia: " + pedidoRepository.contarPorTipo(RetiroAgencia.class)
                + "/" + PedidoRepository.CAPACIDAD_AGENCIA);
    }

    private void mostrarDetalle(Pedido pedido) {
        if (pedido == null) {
            txtDetallePedido.clear();
            return;
        }
        Cliente cliente = pedido.getCliente();
        StringBuilder detalle = new StringBuilder();
        detalle.append("Código: ").append(pedido.generarCodigoCompleto()).append("\n");
        detalle.append("Tipo: ").append(PedidoFormController.obtenerNombreTipo(pedido)).append("\n");
        detalle.append("Cliente: ").append(cliente.obtenerNombreCompleto()).append("\n");
        detalle.append("RUT: ").append(cliente.getRut()).append("-").append(cliente.getRutdv()).append("\n");
        detalle.append("Fecha de pago: ").append(pedido.getFechaPago().format(FORMATO_FECHA)).append("\n");
        detalle.append("Monto: ").append(formatearMonto(pedido.getMontoCompra())).append("\n");
        detalle.append("Costo de envío: ").append(formatearMonto(calcularCostoEnvio(pedido))).append("\n");
        detalle.append("Estado: ").append(pedido.getEstado()).append("\n\n");

        if (pedido instanceof RetiroEnTienda tienda) {
            detalle.append("Sucursal: ").append(tienda.getSucursal()).append("\n");
            detalle.append("Código de retiro: ").append(tienda.getCodigoRetiro()).append("\n");
            detalle.append("Plazo de retiro: ").append(tienda.getPlazoRetiro()).append(" días\n");
        } else if (pedido instanceof DespachoDomicilio despacho) {
            detalle.append("Región: ").append(despacho.getRegion()).append("\n");
            detalle.append("Comuna: ").append(despacho.getComuna()).append("\n");
            detalle.append("Dirección: ").append(despacho.getDireccion()).append("\n");
            detalle.append(String.format(LOCALE_CL, "Peso: %.2f kg%n", despacho.getPesoKg()));
            detalle.append(String.format(LOCALE_CL, "Volumen: %.2f m³%n", despacho.getVolumenM3()));
        } else if (pedido instanceof RetiroAgencia agencia) {
            detalle.append("Agencia: ").append(agencia.getAgencia()).append("\n");
            detalle.append("Sucursal: ").append(agencia.getSucursal()).append("\n");
            detalle.append("Plazo de retiro: ").append(agencia.getPlazoRetiro()).append(" días\n");
            detalle.append(String.format(LOCALE_CL, "Peso: %.2f kg%n", agencia.getPesoKg()));
        }

        detalle.append("\nSignificado del estado:\n").append(pedido.obtenerDescripcionEstado());
        txtDetallePedido.setText(detalle.toString());
    }

    /** Solo los pedidos Enviable tienen costo de envío; el retiro en tienda no cobra envío. */
    private double calcularCostoEnvio(Pedido pedido) {
        if (pedido instanceof Enviable enviable) {
            return enviable.calcularCostoEnvio();
        }
        return 0;
    }

    private TableCell<Pedido, Double> crearCeldaMoneda() {
        return new TableCell<>() {
            @Override
            protected void updateItem(Double valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : formatearMonto(valor));
            }
        };
    }

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.OK;
    }

    private String formatearMonto(double monto) {
        return String.format(LOCALE_CL, "$%,.0f", monto);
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
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
    //endregion
}