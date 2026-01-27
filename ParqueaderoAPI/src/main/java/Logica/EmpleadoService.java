
package Logica;

import Configuracion.ConfiguradorApi;
import Configuracion.Session;
import Datos.EmpleadoAdminDTO;
import Datos.EmpleadoAdministrativoDTO;
import Datos.EmpleadoLoginRequestDTO;
import Datos.EmpleadoLoginResponseDTO;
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

/**
 *
 * @author Carlos Mario
 */
public class EmpleadoService {

    public Integer totalregistros = 0;

    //FUNCIÓN MOSTRARP LLAMADA EN JAVANZADO PARA LOS ADMINISTRATIVOS
    public DefaultTableModel mostrarp(String buscar) {
        String[] titulos = {"Id", "Nombres", "Apellidos", "Tipodocumento", "Documento",
            "Teléfono", "Dirección", "Email", "Pais", "Ciudad", "Acceso",
            "Login", "Password", "Estado", "Eps", "Arl"};
        DefaultTableModel modelo = new DefaultTableModel(null, titulos);

        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
               String endpoint = baseUrl + "/api/escritorio/empleados?idempresa=" + Session.ID_EMPRESA;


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
                    List<EmpleadoAdministrativoDTO> lista = gson.fromJson(
                            response.toString(), new TypeToken<List<EmpleadoAdministrativoDTO>>() {
                    }.getType()
                    );

                    for (EmpleadoAdministrativoDTO e : lista) {
                        modelo.addRow(new Object[]{
                            e.getIdempleado(),
                            e.getNombres(),
                            e.getApellidos(),
                            e.getTipodocumento(),
                            e.getDocumento(),
                            e.getTelefono(),
                            e.getDireccion(),
                            e.getEmail(),
                            e.getPais(),
                            e.getCiudad(),
                            e.getAcceso(),
                            e.getLogin(),
                            e.getPassword(),
                            e.getEstado(),
                            e.getEps(),
                            e.getArl()
                        });
                        totalregistros++;
                    }
                }
            }
       } catch (Exception e) {
    e.printStackTrace();
}


        return modelo;
    }

    //FUNCIÓN PARA HACER EL REGISTRO DELELMPLEASO EN EL MODULO ADMINISTRADOR
    public boolean insertar(EmpleadoAdminDTO empleado) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/api/escritorio/empleados/"+ "?idempresa=" + Session.ID_EMPRESA);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);

            Gson gson = new Gson();
            String jsonInput = gson.toJson(empleado);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            int code = conn.getResponseCode();
            System.out.println("Response code insertarEmpleado: " + code);

            if (code == HttpURLConnection.HTTP_OK || code == HttpURLConnection.HTTP_CREATED) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        response.append(line.trim());
                    }
                    System.out.println("Respuesta servidor: " + response);
                    return true;
                }
            } else {
                System.out.println("Error al insertar empleado. Código: " + code);
                return false;
            }

        } catch (IOException e) {
            return false;
        }
    }

    //FUNCIÓN PARA EDITAR EL EMPLEADO DESDE EL MOSULO DE ADMINISTRADOR
    public boolean editar(Integer id, EmpleadoAdminDTO dto) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/api/escritorio/empleados/" + id + "?idempresa=" + Session.ID_EMPRESA);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("PUT");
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
            System.out.println("Response code editar: " + code);

            if (code == HttpURLConnection.HTTP_OK) {
                return true;
            } else {
                System.out.println("Error al editar empleado. Código: " + code);
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //FUNCIÓN PARA ELIMINAR EL EMPLEADO EN EL MODULO ADMINISTRATIVO
    public boolean eliminar(Integer id) {
        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/api/escritorio/empleados/" + id + "?idempresa=" + Session.ID_EMPRESA);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("DELETE");
            conn.setRequestProperty("Accept", "application/json");

            int code = conn.getResponseCode();
            System.out.println("Response code eliminar: " + code);

            if (code == HttpURLConnection.HTTP_NO_CONTENT) {
                return true;
            } else {
                System.out.println("Error al eliminar empleado. Código: " + code);
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //VALIDAR EL LOGIN DEL ADMINISTRADOR
    public EmpleadoLoginResponseDTO login(String login, String password) {

        try {
            String baseUrl = ConfiguradorApi.getInstance().getApiBaseUrl();
            URL url = new URL(baseUrl + "/api/administrativos/login");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            Gson gson = new Gson();

            EmpleadoLoginRequestDTO request
                    = new EmpleadoLoginRequestDTO(login, password);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(gson.toJson(request).getBytes(StandardCharsets.UTF_8));
            }

            if (conn.getResponseCode() == 200) {
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()))) {

                    return gson.fromJson(br.readLine(),
                            EmpleadoLoginResponseDTO.class);
                }
            }

        } catch (JsonSyntaxException | IOException e) {
        }
        return null;
    }

}
