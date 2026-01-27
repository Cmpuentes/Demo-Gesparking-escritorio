/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Logica;

import Configuracion.ConfiguradorApi;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Carlos Mario
 */
public class InicioTurnoApi {

    private final Gson gson = new Gson();

    // Clase interna para mapear los datos (match exacto con la entidad del backend)
    public static class InicioTurnoDTO {

        public int idturno;
        public String empleado;
        public String fecha_inicio;
        public String turno;
        public int numeroTurno;
        public String estado;
    }

    // Obtener listado de turnos desde el API
    public List<InicioTurnoDTO> listarTurnos() {
        try {

            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/turno/listar");
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("Accept", "application/json");

            int responseCode = con.getResponseCode();

            if (responseCode == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }

                in.close();

                Type listType = new TypeToken<List<InicioTurnoDTO>>() {
                }.getType();
                return gson.fromJson(response.toString(), listType);
            } else {
                System.out.println("Error al obtener turnos. Código: " + responseCode);
                return null;
            }

        } catch (Exception e) {
            System.out.println("Error en listarTurnos(): " + e.getMessage());
            return null;
        }
    }

    // Método para llenar la tabla
    public void llenarTablaInicioTurnos(JTable tabla) {
        List<InicioTurnoDTO> lista = listarTurnos();

        if (lista == null) {
            System.out.println("No se pudo cargar la tabla de inicio de turno.");
            return;
        }

        String[] columnas = {
            "ID Turno", "Empleado", "Fecha Inicio", "Turno", "Número Turno", "Estado"
        };

        DefaultTableModel model = new DefaultTableModel(columnas, 0);

        for (InicioTurnoDTO i : lista) {
            Object[] fila = {
                i.idturno,
                i.empleado,
                i.fecha_inicio,
                i.turno,
                i.numeroTurno,
                i.estado
            };

            model.addRow(fila);
        }

        tabla.setModel(model);
    }

    //Método para actualizar un turno
    public boolean actualizarTurno(int idturno, InicioTurnoDTO dto) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/turno/" + idturno);

            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("PUT");
            con.setRequestProperty("Content-Type", "application/json");
            con.setDoOutput(true);

            // Convertir objeto DTO a JSON
            String jsonInput = gson.toJson(dto);

            // Enviar JSON
            try (var os = con.getOutputStream()) {
                byte[] input = jsonInput.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                return true;
            } else {
                System.out.println("Error al actualizar turno. Código: " + responseCode);
                return false;
            }

        } catch (Exception e) {
            System.out.println("Error en actualizarTurno(): " + e.getMessage());
            return false;
        }
    }

    //Método para eliminar el inicio turno
    public boolean eliminarTurno(int idturno) {
        try {
            String urlString = ConfiguradorApi.getInstance().getApiBaseUrl() + "/turno/" + idturno;
            URL url = new URL(urlString);

            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("DELETE");
            con.setRequestProperty("Accept", "application/json");

            int responseCode = con.getResponseCode();

            if (responseCode == 200) {
                return true;
            } else {
                System.out.println("Error al eliminar turno. Código: " + responseCode);
                return false;
            }

        } catch (Exception e) {
            System.out.println("Error en eliminarTurno(): " + e.getMessage());
            return false;
        }
    }

}
