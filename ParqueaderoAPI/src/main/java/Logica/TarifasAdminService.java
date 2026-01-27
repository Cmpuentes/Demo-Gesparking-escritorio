package Logica;

import Configuracion.Session;
import Datos.TarifasAdminResDTO;
import Datos.TarifasAdministrativoDTO;
import Configuracion.ConfiguradorApi;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import java.awt.HeadlessException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Carlos Mario
 */
public class TarifasAdminService {

    public Integer totalregistros = 0;

    //FUNCIÓN PARA MOSTRAR LAS TARIFAS EN EL MODULO ADMINISTRADOR
    public DefaultTableModel mostrar(String buscar) {
        String[] titulos = {"ID", "Tipo Vehiculo", "Tipo Servicio", "Precio 12h", "Descuento Recibo", "Precio Horas"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            String endpoint = baseUrl + "/api/tarifas/escritorio/administrativos" + "?idempresa=" + Session.ID_EMPRESA;

//            if (buscar != null && !buscar.isEmpty()) {
//                endpoint += "?tipovehiculo=" + buscar;
//            }

            URL url = new URL(endpoint);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() == 200) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line.trim());
                    }

                    Gson gson = new Gson();
                    List<TarifasAdministrativoDTO> lista = gson.fromJson(
                            response.toString(), new TypeToken<List<TarifasAdministrativoDTO>>() {
                    }.getType()
                    );

                    for (TarifasAdministrativoDTO t : lista) {
                        modelo.addRow(new Object[]{
                            t.getIdtarifas(),
                            t.getTipovehiculo(),
                            t.getTiposervicio(),
                            t.getPrecio12h(),
                            t.getDescuentorecibo(),
                            t.getPreciohoras(),
                        });
                        totalregistros++;
                    }
                }
            }
        } catch (JsonSyntaxException | IOException e) {
        }

        return modelo;
    }

    //FUNCIÓN PARA LA INSERSIÓN DE LAS TARIFAS EN EL MODULO ADMINISTRATIVO
    public boolean insertar(TarifasAdminResDTO dto) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/api/tarifas/escritorio" + "?idempresa=" + Session.ID_EMPRESA);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            Gson gson = new Gson();
            String jsonInput = gson.toJson(dto);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int code = conn.getResponseCode();
            System.out.println("Response code insertar tarifa: " + code);

            return code == HttpURLConnection.HTTP_OK || code == HttpURLConnection.HTTP_CREATED;

        } catch (IOException e) {
            return false;
        }
    }

    //FUNCIÓN PARA EDITAR LAS TARIFAS EN EL MODULO DE ADMINISTRATIVOS
    public boolean editar(Integer id, TarifasAdminResDTO dts) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/api/tarifas/escritorio/" + id + "?idempresa=" + Session.ID_EMPRESA);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            Gson gson = new Gson();
            String jsonInput = gson.toJson(dts);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_OK) {
                return true; // actualización exitosa
            } else {
                System.err.println("Error al editar tarifa. Código: " + code);
                return false;
            }

        } catch (IOException e) {
            return false;
        }
    }

    //FUNCIÓN PARA ELIMINAR EL REGISTRO DE TARIFAS
    public boolean eliminar(Integer id) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/api/tarifas/escritorio/" + id + "?idempresa=" + Session.ID_EMPRESA);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");

            int code = conn.getResponseCode();
            return code == 200; // éxito
        } catch (IOException e) {
            return false;
        }
    }

// llenar cbo tipp de servicio
    public void llenarCboTipoServico(JComboBox<String> combo) {

        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        combo.setModel(model);

        model.addElement("SELECCIONE");

        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(
                    baseUrl + "/api/tarifas/escritorio/combo/tiposervicio"
                    + "?idempresa=" + Session.ID_EMPRESA
            );

            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("Accept", "application/json");

            if (con.getResponseCode() == HttpURLConnection.HTTP_OK) {

                BufferedReader br = new BufferedReader(
                        new InputStreamReader(con.getInputStream(), "utf-8")
                );

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }

                Gson gson = new Gson();
                Type listType = new TypeToken<List<String>>() {
                }.getType();
                List<String> servicios = gson.fromJson(response.toString(), listType);

                for (String tipo : servicios) {
                    model.addElement(tipo);
                }

            } else {
                JOptionPane.showMessageDialog(
                        null,
                        "❌ Error HTTP: " + con.getResponseCode()
                );
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    null,
                    "❌ Error llenando combo: " + e.getMessage()
            );
        }
    }

}
