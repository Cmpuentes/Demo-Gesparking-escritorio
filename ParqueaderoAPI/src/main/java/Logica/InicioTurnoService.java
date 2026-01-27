package Logica;

import Configuracion.ConfiguradorApi;
import Datos.InicioTurnoResponseDTO;
import Datos.TotalesMediosPagoAbonosDTO;
import Datos.TotalesMediosPagoDTO;
import DatosP.SessionData;
import DatosP.SessionManager;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class InicioTurnoService {

    // ===============================
    // CONSULTA INICIO DE TURNO
    // ===============================
    public InicioTurnoResponseDTO realizarConsulta(int numeroTurno) throws Exception {

        SessionData session = SessionManager.getInstance().getSessionData();

        if (session == null) {
            throw new RuntimeException("No hay sesión activa");
        }

        String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
        URL url = new URL(baseUrl + "/turno/consulta/" + numeroTurno);

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");

        // 🔐 HEADERS OBLIGATORIOS
        conn.setRequestProperty("Authorization", "Bearer " + session.getToken());
        conn.setRequestProperty("X-ID-EMPRESA", String.valueOf(session.getIdEmpresa()));

        // 🔍 DEBUG
        System.out.println("Consultando turno: " + numeroTurno);
        System.out.println("Empresa enviada: " + session.getIdEmpresa());

        if (conn.getResponseCode() != 200) {
            throw new RuntimeException("Error HTTP : " + conn.getResponseCode());
        }

        BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream())
        );

        ObjectMapper mapper = new ObjectMapper();
        InicioTurnoResponseDTO turno =
                mapper.readValue(br, InicioTurnoResponseDTO.class);

        conn.disconnect();
        return turno;
    }

    // ===============================
    // TOTALES MEDIOS DE PAGO
    // ===============================
    public TotalesMediosPagoDTO totalmedio_pagos(int numeroTurno) throws Exception {

        SessionData session = SessionManager.getInstance().getSessionData();

        String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
        URL url = new URL(
                baseUrl + "/api/salidas/escritorio/totales-medio-pago/" + numeroTurno
        );

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + session.getToken());
        conn.setRequestProperty("X-ID-EMPRESA", String.valueOf(session.getIdEmpresa()));

        if (conn.getResponseCode() != 200) {
            throw new RuntimeException("Error HTTP : " + conn.getResponseCode());
        }

        BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream())
        );

        ObjectMapper mapper = new ObjectMapper();
        TotalesMediosPagoDTO totales =
                mapper.readValue(br, TotalesMediosPagoDTO.class);

        conn.disconnect();
        return totales;
    }

    // ===============================
    // TOTALES MEDIOS DE PAGO ABONOS
    // ===============================
    public TotalesMediosPagoAbonosDTO totalmedio_pagos_abonos(int numeroTurno) throws Exception {

        SessionData session = SessionManager.getInstance().getSessionData();

        String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
        URL url = new URL(
                baseUrl + "/api/escritorio/abonos/totales/" + numeroTurno
        );

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + session.getToken());
        conn.setRequestProperty("X-ID-EMPRESA", String.valueOf(session.getIdEmpresa()));

        if (conn.getResponseCode() != 200) {
            throw new RuntimeException("Error HTTP : " + conn.getResponseCode());
        }

        BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream())
        );

        ObjectMapper mapper = new ObjectMapper();
        TotalesMediosPagoAbonosDTO totales =
                mapper.readValue(br, TotalesMediosPagoAbonosDTO.class);

        conn.disconnect();
        return totales;
    }
}
