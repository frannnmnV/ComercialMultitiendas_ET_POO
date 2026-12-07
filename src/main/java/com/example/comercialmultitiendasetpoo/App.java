package com.example.comercialmultitiendasetpoo;

import com.example.comercialmultitiendasetpoo.controller.MultitiendasController;
import com.example.comercialmultitiendasetpoo.dao.ClienteDAO;
import com.example.comercialmultitiendasetpoo.dao.ClienteJdbcDAO;
import com.example.comercialmultitiendasetpoo.dao.PedidoDAO;
import com.example.comercialmultitiendasetpoo.dao.PedidoJdbcDAO;
import com.example.comercialmultitiendasetpoo.exception.PersistenciaException;
import com.example.comercialmultitiendasetpoo.repository.ClienteRepository;
import com.example.comercialmultitiendasetpoo.repository.PedidoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

/**
 * Arma la cadena DAO -> Repository y carga la ventana principal.
 * Es el único lugar que conoce las implementaciones concretas del DAO.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        ClienteDAO clienteDAO = new ClienteJdbcDAO();
        PedidoDAO pedidoDAO = new PedidoJdbcDAO();

        ClienteRepository clienteRepository;
        PedidoRepository pedidoRepository;
        try {
            clienteRepository = new ClienteRepository(clienteDAO, new ArrayList<>(clienteDAO.obtenerTodos()));
            pedidoRepository = new PedidoRepository(pedidoDAO, clienteRepository);
        } catch (PersistenciaException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Multitiendas Pedidos");
            alerta.setHeaderText("No se pudo conectar con la base de datos");
            alerta.setContentText(e.getMessage() + "\nVerifica que MySQL esté encendido y que el script de la base de datos esté ejecutado.");
            alerta.showAndWait();
            return;
        }

        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        MultitiendasController controlador = fxmlLoader.getController();
        controlador.setRepositorios(pedidoRepository, clienteRepository);

        stage.setTitle("Multitiendas Pedidos");
        stage.setScene(scene);
        stage.show();
    }
}