package Logica;

import Configuracion.ConfiguradorApi;
import Configuracion.Session;
import Datos.ReglasDTO;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class ApiReglas {

    public Integer totalregistros = 0;

    //FUNCIÓN PARA MOSTRAR LOS DATOS DELA ZONA, ESTO HACE PRTE DEL MODULO DE ADMINISTRATIVOS
    public DefaultTableModel mostrar(String buscar) {
        String[] titulos = {"Id", "TIPO COBRO", "TIPO SERVICIO", "MINUTO GRACIA", "MINUTO EXTRA", "MAXIMA HORAS", "GRACIA", "BLOQUES", "ID EMPRESA"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            String endpoint = baseUrl + "/api/reglas/empresa/" + Session.ID_EMPRESA;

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
                    List<ReglasDTO> lista = gson.fromJson(
                            response.toString(), new TypeToken<List<ReglasDTO>>() {
                    }.getType()
                    );

                    for (ReglasDTO r : lista) {
                        modelo.addRow(new Object[]{
                            r.getIdreglas(),
                            r.getTipocobro(),
                            r.getTiposervicio(),
                            r.getMinutogracia(),
                            r.getMinutoextra(),
                            r.getMaxhoras(),
                            r.getAplicagracia(),
                            r.getCobrobloques(),
                            r.getIdempresa()
                        });
                        totalregistros++;
                    }
                }
            }
        } catch (JsonSyntaxException | IOException e) {
        }

        return modelo;
    }

    //FUNCIÓN PARA HACER EL REGISTRO DE LA ZONA EN EL MODULO DE ADMINISTRATIVOS
    public boolean insertar(ReglasDTO dts) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            dts.setIdempresa(Session.ID_EMPRESA); // MUY IMPORTANTE
            URL url = new URL(baseUrl + "/api/reglas");
//            URL url = new URL(baseUrl + "/api/reglas" + "?idempresa=" + Session.ID_EMPRESA);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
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
            return code == HttpURLConnection.HTTP_CREATED;

        } catch (IOException e) {
            return false;
        }
    }

    //FUNCIÓN PARA EDITAR LA ZONA DEL MODULO DE ADMINISTRADOR
    public boolean editar(Integer id, ReglasDTO dts) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            dts.setIdempresa(Session.ID_EMPRESA);
            URL url = new URL(baseUrl + "/api/reglas/" + Session.ID_EMPRESA + "/" + id);
//          URL url = new URL(baseUrl + "/api/reglas/" + id + "?idempresa=" + Session.ID_EMPRESA);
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
            return code == HttpURLConnection.HTTP_OK;

        } catch (IOException e) {
            return false;
        }
    }

    public boolean eliminar(Integer id) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/api/reglas/" + Session.ID_EMPRESA + "/" + id);

//            URL url = new URL(baseUrl + "/api/reglas/" + id + "?idempresa=" + Session.ID_EMPRESA);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");

            int code = conn.getResponseCode();
            return code == 200; // éxito
        } catch (IOException e) {
            return false;
        }
    }
}
