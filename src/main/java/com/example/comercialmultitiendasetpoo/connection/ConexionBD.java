package com.example.comercialmultitiendasetpoo.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Modificación del estudiante: datos de conexión del laboratorio.
    private static final String URL = "jdbc:mysql://localhost:3306/multitiendas_sur";
    private static final String USUARIO = "multitiendas_app";
    private static final String CLAVE = "88665522";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
