/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Logica;

import Configuracion.ConfiguradorApi;
import Datos.AuditoriaSalidaDTO;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 *
 * @author Carlos Mario
 */
public class Auditorias {

    public DefaultTableModel mostrarAuditoriaSalida(JTable TablaAudit) {
        String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl(); // Cambia por tu endpoint real

        String[] columnas = {
            "ID Auditoría", "Operación", "Placa Anterior", "Placa Nueva",
            "Valor Anterior", "Valor Nuevo", "Efectivo Anterior", "Efectivo Nuevo",
            "Tarjeta Anterior", "Tarjeta Nueva", "Transferencia Anterior", "Transferencia Nueva",
            "Total Anterior", "Total Nuevo", "Empleado Salida", "Usuario", "Fecha", "Turno"
        };

        DefaultTableModel modelo = new DefaultTableModel(null, columnas);

        try {
            // Conexión HTTP GET
            URL url = new URL(baseUrl + "/auditoria-salida/listar");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                throw new RuntimeException("Error en la conexión: Código HTTP " + conn.getResponseCode());
            }

            // Leer respuesta
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();
            conn.disconnect();

            // Convertir JSON → Lista de objetos con Gson
            Gson gson = new Gson();
            Type listType = new TypeToken<List<AuditoriaSalidaDTO>>() {
            }.getType();
            List<AuditoriaSalidaDTO> lista = gson.fromJson(response.toString(), listType);

            // Llenar el modelo con los datos
            for (AuditoriaSalidaDTO a : lista) {
                modelo.addRow(new Object[]{
                    a.getId_auditoria(),
                    a.getOperacion(),
                    a.getPlaca_anterior(),
                    a.getPlaca_nueva(),
                    a.getValor_anterior(),
                    a.getValor_nuevo(),
                    a.getEfectivo_anterior(),
                    a.getEfectivo_nuevo(),
                    a.getTarjeta_anterior(),
                    a.getTarjeta_nueva(),
                    a.getTransferencia_anterior(),
                    a.getTransferencia_nueva(),
                    a.getTotal_anterior(),
                    a.getTotal_nuevo(),
                    a.getEmpleado_salida(),
                    a.getUsuario_app(),
                    a.getFecha(),
                    a.getTurno()
                });
            }

            // Habilitar ordenamiento y filtrado
            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modelo);
            TablaAudit.setRowSorter(sorter);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al mostrar auditoría desde API: " + e.getMessage());
            e.printStackTrace();
        }

        return modelo;
    }

    public DefaultTableModel mostrarAuditoriaIngreso(JTable tabla) {
        String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
        String urlString = baseUrl + "/auditoria-ingreso/listar";

        String[] columnas = {
            "ID Auditoría", "Operación", "Placa Anterior", "Placa Nueva",
            "Tipo Vehículo Anterior", "Tipo Vehículo Nuevo",
            "Tipo Servicio Anterior", "Tipo Servicio Nuevo",
            "Estado Anterior", "Estado Nuevo",
            "Empleado", "Turno",
            "Fecha Ingreso",
            "Observaciones",   // ⭐ NUEVA COLUMNA
            "Usuario", "Fecha Auditoría"
        };

        DefaultTableModel modelo = new DefaultTableModel(null, columnas);

        try {
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8)
                );

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                // Convertir JSON a lista de objetos
                Gson gson = new Gson();
                Type listType = new TypeToken<List<Map<String, Object>>>() {
                }.getType();
                List<Map<String, Object>> lista = gson.fromJson(response.toString(), listType);

                // Llenar el modelo
                for (Map<String, Object> item : lista) {
                    modelo.addRow(new Object[]{
                        item.get("idAuditoria"),
                        item.get("operacion"),
                        item.get("placaAnterior"),
                        item.get("placaNueva"),
                        item.get("tipoVehiculoAnterior"),
                        item.get("tipoVehiculoNuevo"),
                        item.get("tipoServicioAnterior"),
                        item.get("tipoServicioNuevo"),
                        item.get("estadoAnterior"),
                        item.get("estadoNuevo"),
                        item.get("empleado"),
                        item.get("turno"),
                        item.get("fechaIngresoNuevo"),
                        item.get("observacionesNueva"),
                        item.get("usuarioApp"),
                        item.get("fecha")
                    });
                }

                // Asignar modelo a la tabla y habilitar ordenamiento
                tabla.setModel(modelo);
                TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modelo);
                tabla.setRowSorter(sorter);

            } else {
                JOptionPane.showMessageDialog(null, "Error HTTP: " + conn.getResponseCode());
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al cargar auditoría ingreso: " + e.getMessage());
            e.printStackTrace();
        }

        return modelo;
    }

}
