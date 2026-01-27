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
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Carlos Mario
 */
public class SalidaTurnoApi {

    private final Gson gson = new Gson();

    // DTO interno para mapear exactamente la respuesta del backend
    public static class SalidaTurnoDTO {

        public int idfinturno;
        public String turno;
        public String numeroturno;
        public String empleado;
        public String fechaingreso;
        public String fechasalida;
        public String recibos;
        public int totalvehiculos;
        public int base;
        public int efectivo;
        public int tarjeta;
        public int transferencia;
        public int otrosingresos;
        public int efectivoliquido;
        public int totalrecaudado;
        public String estado;
        public String observaciones;
        public int totalabonos;
    }

    // Consumir API
    public List<SalidaTurnoDTO> listarSalidaTurnos() {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/salida_turno/escritorio");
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

                Type listType = new TypeToken<List<SalidaTurnoDTO>>() {
                }.getType();
                return gson.fromJson(response.toString(), listType);

            } else {
                System.out.println("Error al obtener salida de turno. Código: " + responseCode);
                return null;
            }

        } catch (Exception e) {
            System.out.println("Error listarSalidaTurnos(): " + e.getMessage());
            return null;
        }
    }

    // Llenar la tabla en orden DESC por idfinturno
    public void llenarTablaSalidaTurno(JTable tabla) {

        List<SalidaTurnoDTO> lista = listarSalidaTurnos();

        if (lista == null) {
            System.out.println("No se pudo cargar la tabla de salida de turno.");
            return;
        }

        // Orden descendente
        Collections.sort(lista, Comparator.comparingInt(o -> o.idfinturno));
        Collections.reverse(lista);

        String[] columnas = {
            "ID", "Turno", "Número Turno", "Empleado", "Fecha Ingreso", "Fecha Salida",
            "Recibos", "Total Vehículos", "Base", "Efectivo", "Tarjeta", "Transferencia",
            "Otros Ingresos", "Efectivo Líquido", "Total Recaudado", "Estado",
            "Observaciones", "Total Abonos"
        };

        DefaultTableModel model = new DefaultTableModel(columnas, 0);

        for (SalidaTurnoDTO s : lista) {
            Object[] fila = {
                s.idfinturno, s.turno, s.numeroturno, s.empleado, s.fechaingreso, s.fechasalida,
                s.recibos, s.totalvehiculos, s.base, s.efectivo, s.tarjeta, s.transferencia,
                s.otrosingresos, s.efectivoliquido, s.totalrecaudado, s.estado,
                s.observaciones, s.totalabonos
            };
            model.addRow(fila);
        }

        tabla.setModel(model);
    }

    //FUNCIÓN PARA EDITAR LA SALIDATURNO
    public boolean editarSalidaTurno(int id, SalidaTurnoDTO dto) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/salida_turno/escritorio/" + id);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("PUT");
            con.setRequestProperty("Content-Type", "application/json");
            con.setDoOutput(true);

            String json = gson.toJson(dto);

            try (OutputStream os = con.getOutputStream()) {
                byte[] input = json.getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int responseCode = con.getResponseCode();

            if (responseCode == 200 || responseCode == 204) {
                return true;
            } else {
                System.out.println("Error al editar SalidaTurno. Código: " + responseCode);
                return false;
            }

        } catch (Exception e) {
            System.out.println("Error en editarSalidaTurno(): " + e.getMessage());
            return false;
        }
    }

    // Eliminar lógico (cambia estado a Eliminado)
    public boolean eliminarSalidaTurno(int id) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/salida_turno/escritorio/" + id);  // Cambia según tu ruta real
            HttpURLConnection con = (HttpURLConnection) url.openConnection();

            con.setRequestMethod("DELETE");
            con.setRequestProperty("Accept", "application/json");

            int responseCode = con.getResponseCode();

            if (responseCode == 200) {
                return true;
            } else {
                System.out.println("Error al eliminar salida. Código: " + responseCode);
                return false;
            }

        } catch (Exception e) {
            System.out.println("Error en eliminarSalidaTurno(): " + e.getMessage());
            return false;
        }
    }

}
