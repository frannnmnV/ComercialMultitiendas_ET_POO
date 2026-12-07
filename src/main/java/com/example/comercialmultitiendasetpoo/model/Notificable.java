package com.example.comercialmultitiendasetpoo.model;

import java.util.List;

public interface Notificable {

    String CANAL_EMAIL = "Correo";
    String CANAL_SMS = "SMS";

    List<String> CANALES = List.of(CANAL_EMAIL, CANAL_SMS);

    String generarMensajeSMS();
    String generarMensajeEmail();
}