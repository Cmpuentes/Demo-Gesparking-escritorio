package Presentacion;

import Datos.BloqueosAdministrativoDTO;
import Datos.EmpleadoAdminDTO;
import Datos.EmpleadoLoginResponseDTO;
import Datos.ReglasDTO;
import Datos.TarifasAdminResDTO;
import Datos.ZonaAdminDTO;
import EstilosExcelPDF.Metodo_Excel_xlsx;
import Diseños.Estilo_tablas;
import Logica.ApiReglas;
import Logica.ApiSalidaService;
import Logica.Auditorias;
import LogicaP.AplicarIcono;
import Logica.BloqueoAdminService;
import Logica.CopiaCierreTurnoService;
import Logica.EmpleadoService;
import Logica.ExcelAuditSalida;
import Logica.InicioTurnoApi;
import Logica.ReportePrepagoService;
import Logica.SalidaTurnoApi;
import Logica.TarifasAdminService;
import Logica.ZonaService;
import LogicaP.InformePorFecha;
import ReporteP.SalidaTurnoReporteDTO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.HeadlessException;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

public class Javanzadop extends javax.swing.JFrame {

    private static final long serialVersionUID = 1L;

    public Javanzadop() {
        initComponents();
        AplicarIcono.icono(this, "/Imagenes/GN_Grande.png");
        InicioTurnoApi api = new InicioTurnoApi();
        api.llenarTablaInicioTurnos(tableInicioTurno);
        setTitle("ADMINISTRATIVO-GESPARKIN");
        SalidaTurnoApi apiSalidaTurno = new SalidaTurnoApi();
        apiSalidaTurno.llenarTablaSalidaTurno(tableSalidaTurno);
        mostrarp("");
        mostrarzona("");
        mostrart("");
        mostrarb("");
        mostrarBQ("");
        mostrarprepagos("");
        mostrarCopia("");
        mostrarReglas("");
        inhabilitar();
        habilitar();
        limpiarReglas();
        limpiarTarifas();
        Metodo_Excel_xlsx reportefecha = new Metodo_Excel_xlsx(); // Inicializamos el servicio
        Metodo_Excel_xlsx.llenarcboturno(cboturno1);
        Metodo_Excel_xlsx.llenarcboturno(cboturno2);
        Metodo_Excel_xlsx.llenarcboturno(cboturno3);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        configurarTabla();
        FiltrarBusqueda();
        FiltrarBusquedas();
        Actualizar();
        Pestañas();
        alturaPestañas();
        llenarCbo();

        // Evento de selección de fila
        tableInicioTurno.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                cargarDatosSeleccionados();
            }
        });

        tableSalidaTurno.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int fila = tableSalidaTurno.getSelectedRow();
                if (fila != -1) {
                    cargarDatosEnTextFields(fila);
                }
            }
        });

    }

    // METODO PARA INICIAR EL LLENADO DE LOS CBOS NECESARIOS. 
    private void llenarCbo() {
        TarifasAdminService cbo = new TarifasAdminService();
        cbo.llenarCboTipoServico(cbotiposervicio);

    }

    public void cargarDatosSesion(EmpleadoLoginResponseDTO session) {
        txtEmpresa.setText(session.getEmpresa());
        txtidEmpresa.setText(String.valueOf(session.getIdempresa()));
        lblEmpleado.setText(session.getEmpleado());
        lblacceso.setText(session.getAcceso());
    }

//ESTILO Y COLOR DE PESTAÑAS
    private void Pestañas() {
        jTabbedPane1.addChangeListener(e -> {

            for (int i = 0; i < jTabbedPane1.getTabCount(); i++) {

                JPanel tabPanel = (JPanel) jTabbedPane1.getTabComponentAt(i);
                JLabel lbl = (JLabel) tabPanel.getComponent(0);

                if (i == jTabbedPane1.getSelectedIndex()) {
                    tabPanel.setBackground(new Color(135, 206, 235)); // azul
                    lbl.setForeground(Color.WHITE);
                } else {
                    tabPanel.setBackground(new Color(200, 200, 200)); // gris
                    lbl.setForeground(Color.BLACK);
                }
            }
        });
    }
//CONFIGURAR TAMAÑO PESTAÑAS

    private void configurarTab(JTabbedPane tabbedPane, int index, String texto) {

        JPanel tabPanel = new JPanel(new BorderLayout());
        tabPanel.setPreferredSize(new Dimension(220, 45));
        tabPanel.setBackground(new Color(200, 200, 200));
        tabPanel.setOpaque(true); // 👈 MUY IMPORTANTE

        JLabel lbl = new JLabel(texto);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(Color.BLACK);

        tabPanel.add(lbl, BorderLayout.CENTER);
        tabbedPane.setTabComponentAt(index, tabPanel);
    }

// APLICAR LA ALTURA DE LAS PESTAÑAS
    private void alturaPestañas() {
        configurarTab(jTabbedPane1, 0, "REGISTRO DE EMPLEADOS");
        configurarTab(jTabbedPane1, 1, "COBERTURA Y RESTRICIONES");
        configurarTab(jTabbedPane1, 2, "REPORTE POR TURNOS");
        configurarTab(jTabbedPane1, 3, "REPORTE POR FECHAS");
        configurarTab(jTabbedPane1, 4, "REPORTE PREPAGOS");
        configurarTab(jTabbedPane1, 5, "COPIAS TURNOS");
        configurarTab(jTabbedPane1, 6, "AUDITORIA INGRESO");
        configurarTab(jTabbedPane1, 7, "AUDITORIA SALIDA");
        configurarTab(jTabbedPane1, 8, "EDICION TURNO ENTRADA");
        configurarTab(jTabbedPane1, 9, "EDICION TURNO SALIDA");
        configurarTab(jTabbedPane1, 10, "ZONAS Y BLOQUEOS");

    }

    private void Actualizar() {
        mostrarAuditoriaSalida();
        mostrarAuditoriaIngreso();
    }

    private void mostrarAuditoriaSalida() {
        Auditorias func = new Auditorias();
        DefaultTableModel modelo = func.mostrarAuditoriaSalida(tablaAuditoriaSalida);
        tablaAuditoriaSalida.setModel(modelo);
        ocultar_columnas();
//        lblregistro.setText("Total Registros: " + modelo.getRowCount());
    }

    private void mostrarAuditoriaIngreso() {
        Auditorias func = new Auditorias();
        DefaultTableModel modelo = func.mostrarAuditoriaIngreso(tablaAuditoriaIngreso);
        tablaAuditoriaIngreso.setModel(modelo);
        // Si necesitas ocultar columnas:
        ocultar_columnas();
    }

    //CARGAR DATOS DE LA TABLA A LOS TEXTFIELSD
    private void cargarDatosSeleccionados() {
        int fila = tableInicioTurno.getSelectedRow();

        if (fila == -1) {
            return; // No hay fila seleccionada
        }

        // Obtener valores de la tabla
        String idturno = tableInicioTurno.getValueAt(fila, 0).toString();
        String empleado = tableInicioTurno.getValueAt(fila, 1).toString();
        String fecha = tableInicioTurno.getValueAt(fila, 2).toString();
        String turno = tableInicioTurno.getValueAt(fila, 3).toString();
        String numeroTurno = tableInicioTurno.getValueAt(fila, 4).toString();
        String estado = tableInicioTurno.getValueAt(fila, 5).toString();

        // Asignar a tus textfields (ejemplo)
        txtidturno.setText(idturno);
        txtempleado.setText(empleado);
        txtfechainicio.setText(fecha);
        txtturno.setText(turno);
        txtnumeroturno.setText(numeroTurno);
        txtestado.setText(estado);
    }

    private void cargarDatosEnTextFields(int fila) {
        try {
            txtIdFinTurno.setText(tableSalidaTurno.getValueAt(fila, 0).toString());
            txtturnosalida.setText(tableSalidaTurno.getValueAt(fila, 1).toString());
            txtnumeroturnosalida.setText(tableSalidaTurno.getValueAt(fila, 2).toString());
            txtempleadosalida.setText(tableSalidaTurno.getValueAt(fila, 3).toString());
            txtfechaingresosalida.setText(tableSalidaTurno.getValueAt(fila, 4).toString());
            txtfechasalidasalida.setText(tableSalidaTurno.getValueAt(fila, 5).toString());
            txtrecibosalida.setText(tableSalidaTurno.getValueAt(fila, 6).toString());
            txttotalvehiculosalida.setText(tableSalidaTurno.getValueAt(fila, 7).toString());
            txtbasesalida.setText(tableSalidaTurno.getValueAt(fila, 8).toString());
            txtefectivosalida.setText(tableSalidaTurno.getValueAt(fila, 9).toString());
            txttarjetasalida.setText(tableSalidaTurno.getValueAt(fila, 10).toString());
            txttrasnferenciasalida.setText(tableSalidaTurno.getValueAt(fila, 11).toString());
            txtotrosingresossalida.setText(tableSalidaTurno.getValueAt(fila, 12).toString());
            txtefectivoliquidosalida.setText(tableSalidaTurno.getValueAt(fila, 13).toString());
            txttotalrecaudadosalida.setText(tableSalidaTurno.getValueAt(fila, 14).toString());
            txtestadosalida.setText(tableSalidaTurno.getValueAt(fila, 15).toString());
            txtobservacionessalida.setText(tableSalidaTurno.getValueAt(fila, 16).toString());
            txttotalabonossalida.setText(tableSalidaTurno.getValueAt(fila, 17).toString());
        } catch (Exception e) {
            System.out.println("Error al cargar datos: " + e.getMessage());
        }
    }

    private void FiltrarBusqueda() {
        txtBuscarAuditoriaIngreso.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarTablaGeneral(txtBuscarAuditoriaIngreso, tablaAuditoriaIngreso);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarTablaGeneral(txtBuscarAuditoriaIngreso, tablaAuditoriaIngreso);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarTablaGeneral(txtBuscarAuditoriaIngreso, tablaAuditoriaIngreso);
            }
        });
        txtBuscarAuditoria.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarTablaGeneral(txtBuscarAuditoria, tablaAuditoriaSalida);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarTablaGeneral(txtBuscarAuditoria, tablaAuditoriaSalida);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarTablaGeneral(txtBuscarAuditoria, tablaAuditoriaSalida);
            }
        });
    }

    private void filtrarTablaGeneral(JTextField txtBuscar, JTable tabla) {
        // Verificar si el modelo es del tipo correcto
        if (!(tabla.getModel() instanceof DefaultTableModel)) {
            return;
        }

        DefaultTableModel model = (DefaultTableModel) tabla.getModel();

        // Asegurar que la tabla tenga un RowSorter asignado
        if (tabla.getRowSorter() == null || !(tabla.getRowSorter() instanceof TableRowSorter)) {
            TableRowSorter<DefaultTableModel> newSorter = new TableRowSorter<>(model);
            tabla.setRowSorter(newSorter);
        }

        TableRowSorter<?> sorter = (TableRowSorter<?>) tabla.getRowSorter();
        String texto = txtBuscar.getText().trim();

        if (texto.isEmpty()) {
            sorter.setRowFilter(null); // Mostrar todos los registros
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(texto)));
        }
    }

    private void FiltrarBusquedas() {
        DocumentListener filtroListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aplicarFiltro();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aplicarFiltro();
            }
        };

        txtBuscar1.getDocument().addDocumentListener(filtroListener);
        txtBuscar2.getDocument().addDocumentListener(filtroListener);
        txtBuscar3.getDocument().addDocumentListener(filtroListener);

    }

    private void aplicarFiltro() {
        @SuppressWarnings("unchecked")
        TableRowSorter<DefaultTableModel> sorter = (TableRowSorter<DefaultTableModel>) TablaPrepagos.getRowSorter();

        if (sorter != null) {
            String texto1 = txtBuscar1.getText().trim();
            String texto2 = txtBuscar2.getText().trim();
            String texto3 = txtBuscar3.getText().trim();

            // Crear filtro para combinar las tres búsquedas
            RowFilter<DefaultTableModel, Object> filtro1 = RowFilter.regexFilter("(?i)" + texto1);
            RowFilter<DefaultTableModel, Object> filtro2 = RowFilter.regexFilter("(?i)" + texto2);
            RowFilter<DefaultTableModel, Object> filtro3 = RowFilter.regexFilter("(?i)" + texto3);

            // Aplicar los filtros combinados (coincide con cualquiera de los tres)
            List<RowFilter<DefaultTableModel, Object>> filtros = Arrays.asList(filtro1, filtro2, filtro3);
            sorter.setRowFilter(RowFilter.andFilter(filtros));
        }
    }

//MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void mostrarBQ(String buscar) {
        try {
            DefaultTableModel modelo;
            BloqueoAdminService func = new BloqueoAdminService();
            modelo = func.mostrar(buscar);

            tablalistadoBQ.setModel(modelo);
            ocultar_columnas();
            lblregistrosBQ.setText("Total Registros " + Integer.toString(func.totalregistros));

        } catch (Exception e) {
            JOptionPane.showConfirmDialog(rootPane, e);
        }

    }

    // COMFIGURAR LA ALTURA DE LAS PESTAÑAS
    private String accion = "guardar";

    public void imprimirFilaSeleccionada(JTable tabla) throws IOException {
        int fila = tablalistadoCopiaTurno.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(null, "Debe seleccionar una fila para imprimir.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // ✅ Numero de turno (para la API)
            String numeroTurno = tablalistadoCopiaTurno.getValueAt(fila, 2).toString();
            System.out.println("Número de turno: " + numeroTurno);

            // ✅ Nombre del turno (para el PDF)
            String nombreTurno = tablalistadoCopiaTurno.getValueAt(fila, 1).toString();
            System.out.println("Nombre del turno: " + nombreTurno);

            // ✅ Consumir API usando solo el número
            ApiSalidaService apiService = new ApiSalidaService();
            List<SalidaTurnoReporteDTO> lista = apiService.getCopiaCierreTurno(numeroTurno);

            if (lista.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No se encontró información del turno.", "Advertencia", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ✅ Limpiar el nombre del turno para usarlo como nombre de archivo
            String nombreLimpio = nombreTurno
                    .replace(" ", "_")
                    .replace("/", "-")
                    .replace("\\", "-")
                    .replace(":", "-");

            String nombrePDF = nombreLimpio + ".pdf";

            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(lista);

            Map<String, Object> parametros = new HashMap<>();
            parametros.put("turno", nombreTurno);

            // ✅ Usamos InputStream porque el parámetro está declarado como java.io.InputStream
            InputStream Gesnnova = getClass().getResourceAsStream("/Imagenes/GN_Pequeño.png");
            if (Gesnnova != null) {
                parametros.put("Gesnnova", Gesnnova);
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró la imagen de Gesnnova en los recursos.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            }
            // ✅ Usamos InputStream porque el parámetro está declarado como java.io.InputStream
            InputStream Combugas = getClass().getResourceAsStream("/Imagenes/Iconocombugas-trans.png");
            if (Gesnnova != null) {
                parametros.put("Combugas", Combugas);
            } else {
                JOptionPane.showMessageDialog(this, "No se encontró la imagen de Combugas en los recursos.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            }

            String rutaReporte = new File("").getAbsolutePath() + "/src/main/java/ReporteP/Copia_Cierre_Turno.jrxml";
            JasperReport reporte = JasperCompileManager.compileReport(rutaReporte);

            JasperPrint print = JasperFillManager.fillReport(reporte, parametros, dataSource);

            // ✅ Selector para guardar con el nombre del turno
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Guardar Reporte");
            fileChooser.setSelectedFile(new File(nombrePDF));

            if (fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {

                String rutaSalida = fileChooser.getSelectedFile().getAbsolutePath();

                JasperExportManager.exportReportToPdfFile(print, rutaSalida);

                File archivo = new File(rutaSalida);
                if (archivo.exists()) {
                    Desktop.getDesktop().open(archivo);
                }

                JOptionPane.showMessageDialog(null, "Reporte generado con éxito");
            }

        } catch (HeadlessException | IOException | JRException e) {
            JOptionPane.showMessageDialog(null,
                    "Error al imprimir: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

    }

    void ocultar_columnas() {

        int[] columnasOcultas = {0, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
        Estilo_tablas.ocultarColumnas(tablalistadoP, columnasOcultas);

        int[] columnasOcultasB = {0};
        Estilo_tablas.ocultarColumnas(tablalistadob, columnasOcultasB);

        int[] columnasOcultasBQ = {0};
        Estilo_tablas.ocultarColumnas(tablalistadoBQ, columnasOcultasBQ);

        int[] columnasOcultasZONA = {0};
        Estilo_tablas.ocultarColumnas(tablalistadozona, columnasOcultasZONA);

        int[] columnasOcultasTF = {0};
        Estilo_tablas.ocultarColumnas(tablalistadot, columnasOcultasTF);

        int[] columnasOcultasReglas = {0, 8};
        Estilo_tablas.ocultarColumnas(tablaReglas, columnasOcultasReglas);

    }

    //MIGRADO Y PROBANDO FUNCIONAMIENTO (SI LOS ESTÁ MOSTRANDO)
    private void mostrarb(String buscar) {
        try {
            DefaultTableModel modelo;
            BloqueoAdminService func = new BloqueoAdminService();
            modelo = func.mostrar(buscar);

            tablalistadob.setModel(modelo);
            ocultar_columnas();
            lblregistrosb.setText("Total Registros " + Integer.toString(func.totalregistros));

        } catch (Exception e) {
            JOptionPane.showConfirmDialog(rootPane, e);
        }
    }

    private void configurarTabla() {
        Estilo_tablas.configurarTabla(tablalistadoBQ);
        Estilo_tablas.configurarTabla(tablalistadoP);
        Estilo_tablas.configurarTabla(tablalistadob);

        Estilo_tablas.configurarTabla(tablalistadoinfo);
        Estilo_tablas.configurarTabla(tablalistador);
        Estilo_tablas.configurarTabla(tablalistadot);
        Estilo_tablas.configurarTabla(tablalistadozona);

        Estilo_tablas.configurarTabla(TablaPrepagos);
        Estilo_tablas.configurarTabla(tablaAuditoriaIngreso);
        Estilo_tablas.configurarTabla(tablaAuditoriaSalida);
        Estilo_tablas.configurarTabla(tableInicioTurno);
        Estilo_tablas.configurarTabla(tableSalidaTurno);
        Estilo_tablas.configurarTabla(tablalistadoCopiaTurno);
        Estilo_tablas.configurarTabla(tablaReglas);
        Estilo_tablas.configurarTabla(tablalistadots);

    }

    private void inhabilitar() {
        lbleps.setVisible(false);
        lblarl.setVisible(false);
        txteps.setVisible(false);
        txtarl.setVisible(false);
        txtidempleado.setVisible(false);
        txtidzona.setVisible(false);
        txtidtarifas.setVisible(false);
        txtidbloqueo.setVisible(false);
//        lblacceso.setVisible(false);
        lblarl.setVisible(false);
        lbleps.setVisible(false);
        txtarl.setVisible(false);
        txteps.setVisible(false);
        txtidzona.setVisible(false);

    }

    private void habilitar() {
        txtidempleado.setText("");
        txtnombres.setText("");
        txtapellidos.setText("");
        txtdocumento.setText("");
        txtdireccion.setText("");
        txttelefono.setText("");
        txtemail.setText("");
        txtpais.setText("");
        txtciudad.setText("");
        txtlogin.setText("");
        txtpassword.setText("");
        cboestado.setEnabled(true);
        txteps.setText("");
        txtarl.setText("");
        txttelefono.setText("");

    }

    private void limpiarReglas() {
        txtidEmpresa.setVisible(false);
        txtid_reglas.setVisible(false);

        cboBloques.setSelectedItem("SELECCIONE");
        cbotiposervicio.setSelectedItem("SELECCIONE");
        cboTipoCobro.setSelectedItem("SELECCIONE");
        chkGracia.setText("Tiempo de gracia");
        chkGracia.setSelected(false);
        spnminutosgracia.setValue(0);
        spnHorasMax.setValue(0);
        spnminutosadicionales.setValue(0);

    }

    private void limpiarTarifas() {
        txtidtarifas.setVisible(false);
        txttipovehiculo.setText("");
        txtprecio12h.setText("");
        txtdescuentorecibo.setText("");
        txtpreciohoras.setText("");

    }

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void mostrarp(String buscar) {
        try {
            DefaultTableModel modelo;
            EmpleadoService func = new EmpleadoService();
            modelo = func.mostrarp(buscar);

            tablalistadoP.setModel(modelo);
            ocultar_columnas();
            lbltotalregistrop.setText("Total Registros " + Integer.toString(func.totalregistros));

        } catch (Exception e) {
            JOptionPane.showConfirmDialog(rootPane, e);
        }
    }

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void mostrarzona(String buscar) {
        try {
            DefaultTableModel modelo;
            ZonaService func = new ZonaService();
            modelo = func.mostrar(buscar);

            tablalistadozona.setModel(modelo);
            lblregistrozona.setText("Total Registros " + Integer.toString(func.totalregistros));

        } catch (Exception e) {
            JOptionPane.showConfirmDialog(rootPane, e);
        }
    }

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void mostrart(String buscar) {
        try {
            DefaultTableModel modelo;
            TarifasAdminService func = new TarifasAdminService();
            modelo = func.mostrar(buscar);

            tablalistadot.setModel(modelo);
            lbltotalregistro.setText("Total Registros " + Integer.toString(func.totalregistros));

        } catch (Exception e) {
            JOptionPane.showConfirmDialog(rootPane, e);
        }
    }

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void mostrarprepagos(String buscar) {
        try {
            DefaultTableModel modelo;
            ReportePrepagoService func = new ReportePrepagoService();
            modelo = func.exportarReportePrepagos(TablaPrepagos);

            TablaPrepagos.setModel(modelo);
            ocultar_columnas();

        } catch (Exception e) {
            JOptionPane.showConfirmDialog(rootPane, e);
        }
    }

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void mostrarCopia(String buscar) {
        try {
            DefaultTableModel modelo;
            CopiaCierreTurnoService func = new CopiaCierreTurnoService();
            modelo = func.mostrar(buscar);

            tablalistadoCopiaTurno.setModel(modelo);

        } catch (Exception e) {
            JOptionPane.showConfirmDialog(rootPane, e);
        }
    }

    private void mostrarReglas(String buscar) {
        try {
            DefaultTableModel modelo;
            ApiReglas func = new ApiReglas();
            modelo = func.mostrar(buscar);

            tablaReglas.setModel(modelo);
            ocultar_columnas();
            lbltotalregistroReglas.setText("Total Registros " + Integer.toString(func.totalregistros));

        } catch (Exception e) {
            JOptionPane.showConfirmDialog(rootPane, e);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel6 = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        jLabel35 = new javax.swing.JLabel();
        cbotipo_bloqueo = new javax.swing.JComboBox<>();
        txtbloqueo = new javax.swing.JTextField();
        txtidbloqueo = new javax.swing.JTextField();
        jLabel36 = new javax.swing.JLabel();
        btnguardarb = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablalistadob = new javax.swing.JTable();
        btneliminarb = new javax.swing.JButton();
        lblregistrosb = new javax.swing.JLabel();
        btnnuevob = new javax.swing.JButton();
        jPanel13 = new javax.swing.JPanel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        EMPLEADOS = new javax.swing.JPanel();
        jptabla_empleado = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        txtbuscar = new javax.swing.JTextField();
        btnbuscar1 = new javax.swing.JButton();
        btneliminar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablalistadoP = new javax.swing.JTable();
        lbltotalregistrop = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel65 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        txtnombres = new javax.swing.JTextField();
        txtapellidos = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtdocumento = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        comtipodocumento = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        txtdireccion = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txttelefono = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        txtemail = new javax.swing.JTextField();
        txtpais = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtciudad = new javax.swing.JTextField();
        txtlogin = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtpassword = new javax.swing.JPasswordField();
        txtidempleado = new javax.swing.JTextField();
        lblarl = new javax.swing.JLabel();
        lbleps = new javax.swing.JLabel();
        txteps = new javax.swing.JTextField();
        txtarl = new javax.swing.JTextField();
        cboacceso = new javax.swing.JComboBox();
        jLabel5 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        cboestado = new javax.swing.JComboBox();
        jButton1 = new javax.swing.JButton();
        btnGuardarp = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel64 = new javax.swing.JLabel();
        COBERTURAS = new javax.swing.JPanel();
        COBERTURA = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tablalistadot = new javax.swing.JTable();
        lbltotalregistro = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        txttipovehiculo = new javax.swing.JTextField();
        txttiposervicio = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtprecio12h = new javax.swing.JTextField();
        txtdescuentorecibo = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        txtpreciohoras = new javax.swing.JTextField();
        txtidtarifas = new javax.swing.JTextField();
        btneliminart = new javax.swing.JButton();
        btnnuevot = new javax.swing.JButton();
        btnguardart = new javax.swing.JButton();
        jSeparator3 = new javax.swing.JSeparator();
        jLabel66 = new javax.swing.JLabel();
        jLabel67 = new javax.swing.JLabel();
        jSeparator4 = new javax.swing.JSeparator();
        jPanel3 = new javax.swing.JPanel();
        lblacceso = new javax.swing.JLabel();
        cboTipoCobro = new javax.swing.JComboBox<>();
        chkGracia = new javax.swing.JCheckBox();
        spnminutosadicionales = new javax.swing.JSpinner();
        spnHorasMax = new javax.swing.JSpinner();
        BtnGuardarReglas = new javax.swing.JButton();
        jButton13 = new javax.swing.JButton();
        BtnEliminarReglas = new javax.swing.JButton();
        txtid_reglas = new javax.swing.JTextField();
        jLabel76 = new javax.swing.JLabel();
        jLabel77 = new javax.swing.JLabel();
        jLabel78 = new javax.swing.JLabel();
        jLabel79 = new javax.swing.JLabel();
        spnminutosgracia = new javax.swing.JSpinner();
        jLabel80 = new javax.swing.JLabel();
        cbotiposervicio = new javax.swing.JComboBox<>();
        jLabel88 = new javax.swing.JLabel();
        cboBloques = new javax.swing.JComboBox<>();
        jScrollPane14 = new javax.swing.JScrollPane();
        tablaReglas = new javax.swing.JTable();
        jLabel94 = new javax.swing.JLabel();
        jLabel95 = new javax.swing.JLabel();
        jSeparator16 = new javax.swing.JSeparator();
        jSeparator17 = new javax.swing.JSeparator();
        jLabel96 = new javax.swing.JLabel();
        txtEmpresa = new javax.swing.JTextField();
        txtidEmpresa = new javax.swing.JTextField();
        lblEmpleado = new javax.swing.JLabel();
        lbltotalregistroReglas = new javax.swing.JLabel();
        REPORTETURNO = new javax.swing.JPanel();
        jButton2 = new javax.swing.JButton();
        cboturno1 = new javax.swing.JComboBox<>();
        cboturno2 = new javax.swing.JComboBox<>();
        cboturno3 = new javax.swing.JComboBox<>();
        jScrollPane8 = new javax.swing.JScrollPane();
        tablalistador = new javax.swing.JTable();
        btnconsultar = new javax.swing.JButton();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel31 = new javax.swing.JLabel();
        REPORTEFECHA = new javax.swing.JPanel();
        jScrollPane10 = new javax.swing.JScrollPane();
        tablalistadoinfo = new javax.swing.JTable();
        jLabel14 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        btnExcel = new javax.swing.JButton();
        btnConsultar = new javax.swing.JButton();
        jFechaEntrada = new com.toedter.calendar.JDateChooser();
        jFechaSalida = new com.toedter.calendar.JDateChooser();
        REPORTEPREPAGO = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        TablaPrepagos = new javax.swing.JTable();
        txtBuscar3 = new javax.swing.JTextField();
        jLabel45 = new javax.swing.JLabel();
        btnExcel1 = new javax.swing.JButton();
        jLabel46 = new javax.swing.JLabel();
        txtBuscar1 = new javax.swing.JTextField();
        jLabel47 = new javax.swing.JLabel();
        txtBuscar2 = new javax.swing.JTextField();
        COPIASTURNOS = new javax.swing.JPanel();
        jLabel44 = new javax.swing.JLabel();
        txtTurnos = new javax.swing.JTextField();
        jScrollPane9 = new javax.swing.JScrollPane();
        tablalistadoCopiaTurno = new javax.swing.JTable();
        jButton5 = new javax.swing.JButton();
        btnImprimir = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        AUDITORIAINGRESO = new javax.swing.JPanel();
        AuditoriaIngreso = new javax.swing.JPanel();
        jScrollPane11 = new javax.swing.JScrollPane();
        tablaAuditoriaIngreso = new javax.swing.JTable();
        jLabel24 = new javax.swing.JLabel();
        txtBuscarAuditoriaIngreso = new javax.swing.JTextField();
        jButton6 = new javax.swing.JButton();
        jLabel52 = new javax.swing.JLabel();
        AUDITORIASALIDA = new javax.swing.JPanel();
        AuditoriaSalida = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tablaAuditoriaSalida = new javax.swing.JTable();
        txtBuscarAuditoria = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jLabel51 = new javax.swing.JLabel();
        EDITARFINTURNO = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel40 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        jLabel38 = new javax.swing.JLabel();
        jLabel48 = new javax.swing.JLabel();
        jLabel49 = new javax.swing.JLabel();
        jLabel50 = new javax.swing.JLabel();
        jLabel53 = new javax.swing.JLabel();
        txttotalvehiculosalida = new javax.swing.JTextField();
        txtrecibosalida = new javax.swing.JTextField();
        txtfechasalidasalida = new javax.swing.JTextField();
        txtfechaingresosalida = new javax.swing.JTextField();
        txtempleadosalida = new javax.swing.JTextField();
        txtnumeroturnosalida = new javax.swing.JTextField();
        txtturnosalida = new javax.swing.JTextField();
        jLabel54 = new javax.swing.JLabel();
        txtefectivosalida = new javax.swing.JTextField();
        txttarjetasalida = new javax.swing.JTextField();
        jLabel55 = new javax.swing.JLabel();
        jLabel56 = new javax.swing.JLabel();
        txttrasnferenciasalida = new javax.swing.JTextField();
        jLabel57 = new javax.swing.JLabel();
        txtotrosingresossalida = new javax.swing.JTextField();
        txttotalrecaudadosalida = new javax.swing.JTextField();
        jLabel59 = new javax.swing.JLabel();
        jLabel58 = new javax.swing.JLabel();
        txtefectivoliquidosalida = new javax.swing.JTextField();
        txtestadosalida = new javax.swing.JTextField();
        jLabel60 = new javax.swing.JLabel();
        jLabel61 = new javax.swing.JLabel();
        txtobservacionessalida = new javax.swing.JTextField();
        txttotalabonossalida = new javax.swing.JTextField();
        jLabel62 = new javax.swing.JLabel();
        jLabel63 = new javax.swing.JLabel();
        txtbasesalida = new javax.swing.JTextField();
        txtIdFinTurno = new javax.swing.JTextField();
        jLabel75 = new javax.swing.JLabel();
        jSeparator12 = new javax.swing.JSeparator();
        btnEliminarSalidaTurno = new javax.swing.JButton();
        btnEditarSalidaTurno = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane13 = new javax.swing.JScrollPane();
        tableSalidaTurno = new javax.swing.JTable();
        jSeparator11 = new javax.swing.JSeparator();
        jLabel74 = new javax.swing.JLabel();
        EDITARTURNO = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        jScrollPane12 = new javax.swing.JScrollPane();
        tableInicioTurno = new javax.swing.JTable();
        jLabel73 = new javax.swing.JLabel();
        jSeparator10 = new javax.swing.JSeparator();
        jPanel10 = new javax.swing.JPanel();
        jLabel25 = new javax.swing.JLabel();
        txtempleado = new javax.swing.JTextField();
        txtfechainicio = new javax.swing.JTextField();
        jLabel32 = new javax.swing.JLabel();
        jLabel33 = new javax.swing.JLabel();
        txtnumeroturno = new javax.swing.JTextField();
        jLabel34 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        txtestado = new javax.swing.JTextField();
        txtidturno = new javax.swing.JTextField();
        txtturno = new javax.swing.JTextField();
        btneditar = new javax.swing.JButton();
        jLabel72 = new javax.swing.JLabel();
        jSeparator9 = new javax.swing.JSeparator();
        btneliminarinicioturno = new javax.swing.JButton();
        ZONASBLOQUEOS = new javax.swing.JPanel();
        ZONAS = new javax.swing.JPanel();
        jScrollPane7 = new javax.swing.JScrollPane();
        tablalistadozona = new javax.swing.JTable();
        lblregistrozona = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        cboestadozona = new javax.swing.JComboBox<>();
        cbocalle = new javax.swing.JComboBox<>();
        jLabel28 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        txtnumerozona = new javax.swing.JTextField();
        txtidzona = new javax.swing.JTextField();
        btnguardarz = new javax.swing.JButton();
        btnnuevoz = new javax.swing.JButton();
        jLabel68 = new javax.swing.JLabel();
        jSeparator5 = new javax.swing.JSeparator();
        jLabel69 = new javax.swing.JLabel();
        jSeparator6 = new javax.swing.JSeparator();
        btneliminar2 = new javax.swing.JButton();
        BLOQUEOS = new javax.swing.JPanel();
        jLabel42 = new javax.swing.JLabel();
        cbotipo_bloqueo1 = new javax.swing.JComboBox<>();
        txtbloqueo1 = new javax.swing.JTextField();
        jLabel43 = new javax.swing.JLabel();
        txtidbloqueo1 = new javax.swing.JTextField();
        btnguardarBQ = new javax.swing.JButton();
        btnnuevoBQ = new javax.swing.JButton();
        jScrollPane5 = new javax.swing.JScrollPane();
        tablalistadoBQ = new javax.swing.JTable();
        btneliminar1 = new javax.swing.JButton();
        lblregistrosBQ = new javax.swing.JLabel();
        jSeparator7 = new javax.swing.JSeparator();
        jLabel70 = new javax.swing.JLabel();
        jLabel71 = new javax.swing.JLabel();
        jSeparator8 = new javax.swing.JSeparator();
        JpanelServi = new javax.swing.JPanel();
        jLabel87 = new javax.swing.JLabel();
        jLabel90 = new javax.swing.JLabel();
        jLabel91 = new javax.swing.JLabel();
        txtvalor = new javax.swing.JTextField();
        btnguardarts = new javax.swing.JButton();
        btnnuevots = new javax.swing.JButton();
        txtidtipo = new javax.swing.JTextField();
        lbltotalregistrots = new javax.swing.JLabel();
        jScrollPane15 = new javax.swing.JScrollPane();
        tablalistadots = new javax.swing.JTable();
        btneliminarServicios = new javax.swing.JButton();
        txttipo_servicio = new javax.swing.JTextField();
        txttipo_convenio = new javax.swing.JTextField();
        jLabel92 = new javax.swing.JLabel();
        jSeparator13 = new javax.swing.JSeparator();
        jLabel93 = new javax.swing.JLabel();
        jSeparator14 = new javax.swing.JSeparator();

        jLabel35.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel35.setText("Tipo Bloqueo:");

        cbotipo_bloqueo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccionar", "Eliminar", "Modificar", "Otros", " ", " " }));

        jLabel36.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel36.setText("Codigo:");

        btnguardarb.setBackground(new java.awt.Color(102, 102, 102));
        btnguardarb.setForeground(new java.awt.Color(255, 255, 255));
        btnguardarb.setText("Guardar");
        btnguardarb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnguardarbActionPerformed(evt);
            }
        });

        jScrollPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jScrollPane1MouseClicked(evt);
            }
        });

        tablalistadob.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        tablalistadob.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3"
            }
        ));
        tablalistadob.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablalistadobMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tablalistadob);

        btneliminarb.setBackground(new java.awt.Color(204, 204, 204));
        btneliminarb.setFont(new java.awt.Font("Dialog", 1, 10)); // NOI18N
        btneliminarb.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/eliminar.png"))); // NOI18N
        btneliminarb.setText("Eliminar");
        btneliminarb.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        btneliminarb.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneliminarbActionPerformed(evt);
            }
        });

        lblregistrosb.setText("Registros");

        btnnuevob.setBackground(new java.awt.Color(102, 102, 102));
        btnnuevob.setForeground(new java.awt.Color(255, 255, 255));
        btnnuevob.setText("Nuevo");
        btnnuevob.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnnuevobActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel35)
                            .addComponent(jLabel36))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtidbloqueo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbotipo_bloqueo, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtbloqueo, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel19Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(btnnuevob)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnguardarb)
                        .addGap(30, 30, 30)))
                .addGap(39, 39, 39)
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addComponent(lblregistrosb)
                        .addGap(114, 114, 114)
                        .addComponent(btneliminarb))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 266, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(442, Short.MAX_VALUE))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btneliminarb, javax.swing.GroupLayout.PREFERRED_SIZE, 21, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(cbotipo_bloqueo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel35)
                        .addComponent(lblregistrosb)))
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtbloqueo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel36))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtidbloqueo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(80, 80, 80)
                        .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnnuevob, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnguardarb, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(34, Short.MAX_VALUE))
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(24, Short.MAX_VALUE))))
        );

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jPanel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(jPanel19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 249, Short.MAX_VALUE))
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel13.setBackground(new java.awt.Color(255, 255, 255));

        jTabbedPane1.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jTabbedPane1.setTabPlacement(javax.swing.JTabbedPane.LEFT);

        EMPLEADOS.setBackground(new java.awt.Color(204, 204, 204));

        jptabla_empleado.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel17.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel17.setText("Buscar:");

        txtbuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtbuscarActionPerformed(evt);
            }
        });

        btnbuscar1.setBackground(new java.awt.Color(204, 204, 204));
        btnbuscar1.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnbuscar1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/buscar.png"))); // NOI18N
        btnbuscar1.setText("Buscar");
        btnbuscar1.setBorder(null);
        btnbuscar1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnbuscar1ActionPerformed(evt);
            }
        });

        btneliminar.setBackground(new java.awt.Color(255, 51, 51));
        btneliminar.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btneliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/eliminar.png"))); // NOI18N
        btneliminar.setText("Eliminar");
        btneliminar.setBorder(null);
        btneliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneliminarActionPerformed(evt);
            }
        });

        tablalistadoP.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        tablalistadoP.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Nombres", "Apellidos", "Documento"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tablalistadoP.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablalistadoPMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tablalistadoP);

        lbltotalregistrop.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        lbltotalregistrop.setText("TOTAL REGISTROS:");

        jLabel65.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel65.setText("LISTADO");

        javax.swing.GroupLayout jptabla_empleadoLayout = new javax.swing.GroupLayout(jptabla_empleado);
        jptabla_empleado.setLayout(jptabla_empleadoLayout);
        jptabla_empleadoLayout.setHorizontalGroup(
            jptabla_empleadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator2)
            .addGroup(jptabla_empleadoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jptabla_empleadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(jptabla_empleadoLayout.createSequentialGroup()
                        .addGroup(jptabla_empleadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jptabla_empleadoLayout.createSequentialGroup()
                                .addComponent(jLabel17, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtbuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnbuscar1, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btneliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel65, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbltotalregistrop, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 239, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jptabla_empleadoLayout.setVerticalGroup(
            jptabla_empleadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jptabla_empleadoLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jLabel65)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jptabla_empleadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnbuscar1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jptabla_empleadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel17)
                        .addComponent(txtbuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btneliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 455, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(lbltotalregistrop)
                .addContainerGap())
        );

        jPanel14.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel2.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jLabel2.setText("DATOS");

        txtnombres.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtnombres.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtnombresActionPerformed(evt);
            }
        });

        txtapellidos.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtapellidos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtapellidosActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel3.setText("APELLIDOS:");

        txtdocumento.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtdocumento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtdocumentoActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel6.setText("DOCUMENTO:");

        jLabel7.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel7.setText("TIPO DOCUMENTO:");

        comtipodocumento.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        comtipodocumento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccionar", "Tarjeta de identidad", "Cedula de ciudadania", "Cedula extrangeria ", "Pasaporte", " " }));
        comtipodocumento.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comtipodocumentoActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel8.setText("DIRECCION:");

        txtdireccion.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtdireccion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtdireccionActionPerformed(evt);
            }
        });

        jLabel10.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel10.setText("TELEFONO:");

        txttelefono.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txttelefono.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txttelefonoActionPerformed(evt);
            }
        });

        jLabel11.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel11.setText("EMAIL:");

        txtemail.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtemail.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtemailActionPerformed(evt);
            }
        });

        txtpais.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtpais.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtpaisActionPerformed(evt);
            }
        });

        jLabel12.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel12.setText("PAIS:");

        jLabel13.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel13.setText("CIUDAD:");

        txtciudad.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtciudad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtciudadActionPerformed(evt);
            }
        });

        txtlogin.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N

        jLabel1.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel1.setText("USUARIO:");

        jLabel9.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel9.setText("CONTRASEÑA:");

        txtpassword.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtpassword.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtpasswordActionPerformed(evt);
            }
        });

        txtidempleado.setText("IDP");
        txtidempleado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtidempleadoActionPerformed(evt);
            }
        });

        lblarl.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        lblarl.setText("ARL:");

        lbleps.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        lbleps.setText("EPS:");

        txteps.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N

        txtarl.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N

        cboacceso.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        cboacceso.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Seleccionar", "Empleado", "Administrador", "General" }));

        jLabel5.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel5.setText("ACCESO:");

        jLabel15.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel15.setText("ESTADO:");

        cboestado.setFont(new java.awt.Font("Serif", 1, 14)); // NOI18N
        cboestado.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Activo", "Finalizado" }));

        jButton1.setBackground(new java.awt.Color(135, 206, 235));
        jButton1.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/registro_1.png"))); // NOI18N
        jButton1.setText("Nuevo");
        jButton1.setBorder(null);
        jButton1.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        btnGuardarp.setBackground(new java.awt.Color(204, 204, 204));
        btnGuardarp.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnGuardarp.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/disco-flexible.png"))); // NOI18N
        btnGuardarp.setText("Guardar");
        btnGuardarp.setBorder(null);
        btnGuardarp.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnGuardarp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarpActionPerformed(evt);
            }
        });

        jLabel64.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel64.setText("NOMBRES:");

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator1)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel64, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel11, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(txtapellidos, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(txtnombres, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(lblarl))
                                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(txtdocumento, javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txttelefono, javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(comtipodocumento, javax.swing.GroupLayout.Alignment.LEADING, 0, 184, Short.MAX_VALUE)
                                        .addComponent(txtdireccion, javax.swing.GroupLayout.Alignment.LEADING))
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addGap(196, 196, 196)
                                        .addComponent(lbleps)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtidempleado, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtarl, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txteps, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addComponent(txtpais, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel13))
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(cboacceso, javax.swing.GroupLayout.Alignment.LEADING, 0, 117, Short.MAX_VALUE)
                                            .addComponent(txtlogin, javax.swing.GroupLayout.Alignment.LEADING))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jLabel9)
                                            .addComponent(jLabel15))))
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addGap(5, 5, 5)
                                        .addComponent(txtciudad, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(cboestado, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(txtpassword, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                            .addComponent(txtemail, javax.swing.GroupLayout.PREFERRED_SIZE, 326, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addComponent(btnGuardarp, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(37, Short.MAX_VALUE))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel64)
                            .addComponent(lbleps)
                            .addComponent(txteps, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(txtapellidos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblarl)
                        .addComponent(txtarl, javax.swing.GroupLayout.PREFERRED_SIZE, 17, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(7, 7, 7)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel3)
                            .addComponent(txtnombres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(8, 8, 8)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtdocumento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtidempleado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jLabel7))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(comtipodocumento, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(jLabel8))
                    .addComponent(txtdireccion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(jLabel10))
                    .addComponent(txttelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addComponent(jLabel11))
                    .addComponent(txtemail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtciudad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtpais, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12)
                    .addComponent(jLabel13))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtlogin, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtpassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboacceso, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(jLabel15)
                    .addComponent(cboestado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarp, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout EMPLEADOSLayout = new javax.swing.GroupLayout(EMPLEADOS);
        EMPLEADOS.setLayout(EMPLEADOSLayout);
        EMPLEADOSLayout.setHorizontalGroup(
            EMPLEADOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(EMPLEADOSLayout.createSequentialGroup()
                .addComponent(jPanel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jptabla_empleado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        EMPLEADOSLayout.setVerticalGroup(
            EMPLEADOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jptabla_empleado, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("RESGISTRO DE EMPLEADOS", EMPLEADOS);

        COBERTURAS.setBackground(new java.awt.Color(204, 204, 204));

        tablalistadot.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        tablalistadot.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null}
            },
            new String [] {
                "TIPO VEHICULO", "GENERAL 12 H", "DESCUENTO RECIBO", "PRECIO * HORAS", "ID"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tablalistadot.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablalistadotMouseClicked(evt);
            }
        });
        jScrollPane4.setViewportView(tablalistadot);

        lbltotalregistro.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        lbltotalregistro.setText("TOTAL REGISTROS:");

        jLabel18.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel18.setText("TIPO VEHICULO:");

        txttipovehiculo.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txttipovehiculo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txttipovehiculoActionPerformed(evt);
            }
        });

        txttiposervicio.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txttiposervicio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txttiposervicioActionPerformed(evt);
            }
        });

        jLabel20.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel20.setText("TIPO SERVICIOS:");

        jLabel4.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel4.setText("PRECIO:");

        txtprecio12h.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtprecio12h.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtprecio12hActionPerformed(evt);
            }
        });

        txtdescuentorecibo.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtdescuentorecibo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtdescuentoreciboActionPerformed(evt);
            }
        });

        jLabel19.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel19.setText(" DECUENTO RECIBO:");

        jLabel21.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel21.setText("PRECIO POR HORAS:");

        txtpreciohoras.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        txtpreciohoras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtpreciohorasActionPerformed(evt);
            }
        });
        txtpreciohoras.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                txtpreciohorasKeyPressed(evt);
            }
        });

        txtidtarifas.setText("0");

        btneliminart.setBackground(new java.awt.Color(255, 51, 51));
        btneliminart.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btneliminart.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/eliminar.png"))); // NOI18N
        btneliminart.setText("Eliminar");
        btneliminart.setBorder(null);
        btneliminart.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btneliminart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneliminartActionPerformed(evt);
            }
        });

        btnnuevot.setBackground(new java.awt.Color(135, 206, 235));
        btnnuevot.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnnuevot.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/registro_1.png"))); // NOI18N
        btnnuevot.setText("Nuevo");
        btnnuevot.setBorder(null);
        btnnuevot.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnnuevot.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnnuevotActionPerformed(evt);
            }
        });

        btnguardart.setBackground(new java.awt.Color(204, 204, 204));
        btnguardart.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnguardart.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/disco-flexible.png"))); // NOI18N
        btnguardart.setText("Guardar");
        btnguardart.setBorder(null);
        btnguardart.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnguardart.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnguardartActionPerformed(evt);
            }
        });

        jLabel66.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel66.setText("TARIFAS");

        jLabel67.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel67.setText("LISTADO");

        javax.swing.GroupLayout COBERTURALayout = new javax.swing.GroupLayout(COBERTURA);
        COBERTURA.setLayout(COBERTURALayout);
        COBERTURALayout.setHorizontalGroup(
            COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator3)
            .addGroup(COBERTURALayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, COBERTURALayout.createSequentialGroup()
                        .addGap(0, 14, Short.MAX_VALUE)
                        .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel66)
                            .addComponent(lbltotalregistro, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(343, 343, 343))
                    .addGroup(COBERTURALayout.createSequentialGroup()
                        .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jSeparator4, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, COBERTURALayout.createSequentialGroup()
                                .addComponent(jLabel67)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnguardart)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnnuevot)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btneliminart))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, COBERTURALayout.createSequentialGroup()
                                .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(COBERTURALayout.createSequentialGroup()
                                        .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jLabel20, javax.swing.GroupLayout.Alignment.TRAILING))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(txttipovehiculo)
                                            .addComponent(txttiposervicio, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(COBERTURALayout.createSequentialGroup()
                                        .addGap(21, 21, 21)
                                        .addComponent(jLabel4)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtprecio12h, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(txtidtarifas, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(18, 18, 18)
                                .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel19)
                                    .addComponent(jLabel21))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtdescuentorecibo, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtpreciohoras, javax.swing.GroupLayout.PREFERRED_SIZE, 107, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())))
        );
        COBERTURALayout.setVerticalGroup(
            COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(COBERTURALayout.createSequentialGroup()
                .addComponent(jLabel66)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(txttipovehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21)
                    .addComponent(txtpreciohoras, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(txttiposervicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel19)
                    .addComponent(txtdescuentorecibo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtprecio12h, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtidtarifas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(66, 66, 66)
                .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel67)
                    .addGroup(COBERTURALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btneliminart, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnnuevot)
                        .addComponent(btnguardart, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.DEFAULT_SIZE, 299, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbltotalregistro)
                .addContainerGap())
        );

        jPanel3.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N

        lblacceso.setText("acceso");

        cboTipoCobro.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        cboTipoCobro.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECCIONE", "DIA", "HORA", "MIXTO", "FIJO" }));

        chkGracia.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        chkGracia.setText(" Tiempo de Gracias");

        spnminutosadicionales.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        BtnGuardarReglas.setBackground(new java.awt.Color(204, 204, 204));
        BtnGuardarReglas.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        BtnGuardarReglas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/disco-flexible.png"))); // NOI18N
        BtnGuardarReglas.setText("Guardar");
        BtnGuardarReglas.setBorder(null);
        BtnGuardarReglas.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        BtnGuardarReglas.setVerifyInputWhenFocusTarget(false);
        BtnGuardarReglas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnGuardarReglasActionPerformed(evt);
            }
        });

        jButton13.setBackground(new java.awt.Color(135, 206, 235));
        jButton13.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jButton13.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/registro_1.png"))); // NOI18N
        jButton13.setText("Nuevo");
        jButton13.setBorder(null);
        jButton13.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        jButton13.setVerifyInputWhenFocusTarget(false);
        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });

        BtnEliminarReglas.setBackground(new java.awt.Color(255, 51, 51));
        BtnEliminarReglas.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        BtnEliminarReglas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/basura.png"))); // NOI18N
        BtnEliminarReglas.setText("Eliminar");
        BtnEliminarReglas.setBorder(null);
        BtnEliminarReglas.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        BtnEliminarReglas.setVerifyInputWhenFocusTarget(false);
        BtnEliminarReglas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnEliminarReglasActionPerformed(evt);
            }
        });

        jLabel76.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel76.setText("TIPO DE SERVICIO:");

        jLabel77.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel77.setText("TIPO DE COBROS:");

        jLabel78.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel78.setText("MINUTOS ADICIONALES:");

        jLabel79.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel79.setText("HORAS MAXIMAS:");

        jLabel80.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel80.setText("MINUTOS GRACIA:");

        cbotiposervicio.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N

        jLabel88.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel88.setText("COBRO * BLOQUES:");

        cboBloques.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECCIONE", "12 H", "24 H" }));

        tablaReglas.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        tablaReglas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "TIPO DE SERVICIO", "TIPO DE COBROS", "TIEMPO DE GRACIA", "MINUTOS ADICIONALES", "HORAS MAXIMAS", "MINUTOS GRACIA", "Title 8", "ID EMPRESA"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.Object.class, java.lang.Integer.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tablaReglas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablaReglasMouseClicked(evt);
            }
        });
        jScrollPane14.setViewportView(tablaReglas);

        jLabel94.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel94.setText("TARIFAS");

        jLabel95.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel95.setText("LISTADO");

        jLabel96.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel96.setText("EMPRESA:");

        txtidEmpresa.setText("idemp");

        lblEmpleado.setText("Empleado");

        lbltotalregistroReglas.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        lbltotalregistroReglas.setText("TOTAL REGISTROS:");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jSeparator17)
                .addGap(70, 70, 70))
            .addComponent(jSeparator16)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel94)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel96, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(jLabel76)
                                        .addComponent(jLabel77))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(txtidEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtid_reglas, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(3, 3, 3)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(chkGracia)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel79))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(cbotiposervicio, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel78))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(cboTipoCobro, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel80))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(txtEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel88)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cboBloques, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(spnminutosgracia, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(spnHorasMax, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(spnminutosadicionales, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addComponent(lblacceso, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(30, 30, 30)
                                .addComponent(lblEmpleado, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addComponent(jScrollPane14, javax.swing.GroupLayout.DEFAULT_SIZE, 566, Short.MAX_VALUE))
                .addGap(9, 9, 9))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel95)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(BtnGuardarReglas)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton13, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(BtnEliminarReglas))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(lbltotalregistroReglas, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jLabel94, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(2, 2, 2)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jSeparator17, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(9, 9, 9)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel76, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbotiposervicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(spnminutosadicionales, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel77)
                            .addComponent(cboTipoCobro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(spnminutosgracia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel80))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(chkGracia)
                            .addComponent(txtidEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtid_reglas, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(1, 1, 1))
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel79)
                        .addComponent(spnHorasMax, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel96)
                    .addComponent(txtEmpresa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboBloques, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel88))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblacceso, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblEmpleado, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(BtnGuardarReglas)
                        .addComponent(jButton13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(BtnEliminarReglas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jLabel95))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator16, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane14, javax.swing.GroupLayout.DEFAULT_SIZE, 297, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lbltotalregistroReglas)
                .addContainerGap())
        );

        javax.swing.GroupLayout COBERTURASLayout = new javax.swing.GroupLayout(COBERTURAS);
        COBERTURAS.setLayout(COBERTURASLayout);
        COBERTURASLayout.setHorizontalGroup(
            COBERTURASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(COBERTURASLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(COBERTURA, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        COBERTURASLayout.setVerticalGroup(
            COBERTURASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(COBERTURASLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(COBERTURASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(COBERTURA, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );

        jTabbedPane1.addTab("COBERTURA Y RESTRICCIONES", COBERTURAS);

        REPORTETURNO.setBackground(new java.awt.Color(204, 204, 204));

        jButton2.setBackground(new java.awt.Color(0, 102, 0));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/Excel.png"))); // NOI18N
        jButton2.setText("Excel");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        cboturno1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cboturno1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cboturno2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cboturno2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cboturno3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cboturno3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        tablalistador.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        tablalistador.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4", "Title 5", "Title 6"
            }
        ));
        tablalistador.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablalistadorMouseClicked(evt);
            }
        });
        jScrollPane8.setViewportView(tablalistador);

        btnconsultar.setBackground(new java.awt.Color(204, 204, 204));
        btnconsultar.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnconsultar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/informacion.png"))); // NOI18N
        btnconsultar.setText("Buscar");
        btnconsultar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnconsultarActionPerformed(evt);
            }
        });

        jLabel29.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel29.setText("Turno 1:");

        jLabel30.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel30.setText("Turno 2:");

        jLabel31.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel31.setText("Turno 3:");

        javax.swing.GroupLayout REPORTETURNOLayout = new javax.swing.GroupLayout(REPORTETURNO);
        REPORTETURNO.setLayout(REPORTETURNOLayout);
        REPORTETURNOLayout.setHorizontalGroup(
            REPORTETURNOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(REPORTETURNOLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jLabel29)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboturno1, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel30)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboturno2, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel31)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboturno3, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnconsultar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(REPORTETURNOLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane8)
                .addContainerGap())
        );
        REPORTETURNOLayout.setVerticalGroup(
            REPORTETURNOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, REPORTETURNOLayout.createSequentialGroup()
                .addGap(4, 4, 4)
                .addGroup(REPORTETURNOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(REPORTETURNOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel29)
                        .addComponent(cboturno1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel30)
                        .addComponent(cboturno2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel31)
                        .addComponent(cboturno3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnconsultar)
                    .addComponent(jButton2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane8, javax.swing.GroupLayout.DEFAULT_SIZE, 498, Short.MAX_VALUE)
                .addGap(33, 33, 33))
        );

        jTabbedPane1.addTab("REPORTE  POR TURNOS", REPORTETURNO);

        REPORTEFECHA.setBackground(new java.awt.Color(204, 204, 204));

        tablalistadoinfo.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        tablalistadoinfo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4", "Title 5", "Title 6"
            }
        ));
        tablalistadoinfo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablalistadoinfoMouseClicked(evt);
            }
        });
        jScrollPane10.setViewportView(tablalistadoinfo);

        jLabel14.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jLabel14.setText("Fecha inico:");

        jLabel16.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jLabel16.setText("Fecha final:");

        btnExcel.setBackground(new java.awt.Color(0, 102, 0));
        btnExcel.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnExcel.setForeground(new java.awt.Color(255, 255, 255));
        btnExcel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/Excel.png"))); // NOI18N
        btnExcel.setText("Excel");
        btnExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcelActionPerformed(evt);
            }
        });

        btnConsultar.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnConsultar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/informacion.png"))); // NOI18N
        btnConsultar.setText("Buscar");
        btnConsultar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConsultarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout REPORTEFECHALayout = new javax.swing.GroupLayout(REPORTEFECHA);
        REPORTEFECHA.setLayout(REPORTEFECHALayout);
        REPORTEFECHALayout.setHorizontalGroup(
            REPORTEFECHALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(REPORTEFECHALayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(REPORTEFECHALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane10, javax.swing.GroupLayout.DEFAULT_SIZE, 1132, Short.MAX_VALUE)
                    .addGroup(REPORTEFECHALayout.createSequentialGroup()
                        .addGroup(REPORTEFECHALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel16)
                            .addComponent(jLabel14))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(REPORTEFECHALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jFechaSalida, javax.swing.GroupLayout.DEFAULT_SIZE, 143, Short.MAX_VALUE)
                            .addComponent(jFechaEntrada, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(36, 36, 36)
                        .addComponent(btnConsultar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnExcel)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        REPORTEFECHALayout.setVerticalGroup(
            REPORTEFECHALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, REPORTEFECHALayout.createSequentialGroup()
                .addGroup(REPORTEFECHALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(REPORTEFECHALayout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(REPORTEFECHALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnConsultar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(REPORTEFECHALayout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(REPORTEFECHALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jFechaEntrada, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel14))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(REPORTEFECHALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel16)
                    .addComponent(jFechaSalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(11, 11, 11)
                .addComponent(jScrollPane10, javax.swing.GroupLayout.DEFAULT_SIZE, 493, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("REPORTE POR FECHAS", REPORTEFECHA);

        REPORTEPREPAGO.setBackground(new java.awt.Color(204, 204, 204));

        TablaPrepagos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane6.setViewportView(TablaPrepagos);

        jLabel45.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel45.setText("3 Parametro:");

        btnExcel1.setBackground(new java.awt.Color(0, 102, 0));
        btnExcel1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnExcel1.setForeground(new java.awt.Color(255, 255, 255));
        btnExcel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/Excel.png"))); // NOI18N
        btnExcel1.setText("Excel");
        btnExcel1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcel1ActionPerformed(evt);
            }
        });

        jLabel46.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel46.setText("1 Parametro:");

        jLabel47.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel47.setText("2 Parametro:");

        javax.swing.GroupLayout REPORTEPREPAGOLayout = new javax.swing.GroupLayout(REPORTEPREPAGO);
        REPORTEPREPAGO.setLayout(REPORTEPREPAGOLayout);
        REPORTEPREPAGOLayout.setHorizontalGroup(
            REPORTEPREPAGOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(REPORTEPREPAGOLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(jLabel46)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtBuscar1, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel47)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtBuscar2, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel45)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtBuscar3, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnExcel1)
                .addContainerGap(179, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, REPORTEPREPAGOLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane6)
                .addContainerGap())
        );
        REPORTEPREPAGOLayout.setVerticalGroup(
            REPORTEPREPAGOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(REPORTEPREPAGOLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(REPORTEPREPAGOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(REPORTEPREPAGOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(REPORTEPREPAGOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtBuscar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel46))
                        .addGroup(REPORTEPREPAGOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtBuscar2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel47))
                        .addGroup(REPORTEPREPAGOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtBuscar3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel45)))
                    .addComponent(btnExcel1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.DEFAULT_SIZE, 505, Short.MAX_VALUE)
                .addGap(35, 35, 35))
        );

        jTabbedPane1.addTab("REPORTE PREPAGOS", REPORTEPREPAGO);

        COPIASTURNOS.setBackground(new java.awt.Color(204, 204, 204));

        jLabel44.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jLabel44.setText("Buscar * Turno:");

        txtTurnos.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N

        tablalistadoCopiaTurno.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane9.setViewportView(tablalistadoCopiaTurno);

        jButton5.setBackground(new java.awt.Color(204, 204, 204));
        jButton5.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jButton5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/informacion.png"))); // NOI18N
        jButton5.setText("Buscar");
        jButton5.setBorder(null);
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        btnImprimir.setBackground(new java.awt.Color(204, 204, 204));
        btnImprimir.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnImprimir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/impresora.png"))); // NOI18N
        btnImprimir.setText("Imprimir");
        btnImprimir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnImprimirActionPerformed(evt);
            }
        });

        jButton7.setBackground(new java.awt.Color(255, 51, 51));
        jButton7.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jButton7.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/pdf.png"))); // NOI18N
        jButton7.setText("Exportar");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout COPIASTURNOSLayout = new javax.swing.GroupLayout(COPIASTURNOS);
        COPIASTURNOS.setLayout(COPIASTURNOSLayout);
        COPIASTURNOSLayout.setHorizontalGroup(
            COPIASTURNOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(COPIASTURNOSLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(COPIASTURNOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane9)
                    .addGroup(COPIASTURNOSLayout.createSequentialGroup()
                        .addComponent(jLabel44)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTurnos, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnImprimir, javax.swing.GroupLayout.PREFERRED_SIZE, 114, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton7)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        COPIASTURNOSLayout.setVerticalGroup(
            COPIASTURNOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(COPIASTURNOSLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(COPIASTURNOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(COPIASTURNOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtTurnos, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel44))
                    .addGroup(COPIASTURNOSLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 2, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(COPIASTURNOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnImprimir, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane9, javax.swing.GroupLayout.DEFAULT_SIZE, 490, Short.MAX_VALUE)
                .addGap(39, 39, 39))
        );

        jTabbedPane1.addTab("COPIAS TURNOS", COPIASTURNOS);

        AuditoriaIngreso.setBackground(new java.awt.Color(204, 204, 204));

        tablaAuditoriaIngreso.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane11.setViewportView(tablaAuditoriaIngreso);

        jLabel24.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel24.setText("Buscar:");

        jButton6.setBackground(new java.awt.Color(0, 102, 0));
        jButton6.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jButton6.setForeground(new java.awt.Color(255, 255, 255));
        jButton6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/Excel.png"))); // NOI18N
        jButton6.setText("Excel");
        jButton6.setToolTipText("");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jLabel52.setBackground(new java.awt.Color(51, 153, 255));
        jLabel52.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/actualizar.png"))); // NOI18N
        jLabel52.setToolTipText("");
        jLabel52.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jLabel52.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jLabel52.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jLabel52.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jLabel52.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel52MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel52MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel52MouseExited(evt);
            }
        });

        javax.swing.GroupLayout AuditoriaIngresoLayout = new javax.swing.GroupLayout(AuditoriaIngreso);
        AuditoriaIngreso.setLayout(AuditoriaIngresoLayout);
        AuditoriaIngresoLayout.setHorizontalGroup(
            AuditoriaIngresoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AuditoriaIngresoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(AuditoriaIngresoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane11, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(AuditoriaIngresoLayout.createSequentialGroup()
                        .addComponent(jLabel24)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBuscarAuditoriaIngreso, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel52)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        AuditoriaIngresoLayout.setVerticalGroup(
            AuditoriaIngresoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AuditoriaIngresoLayout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(AuditoriaIngresoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AuditoriaIngresoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtBuscarAuditoriaIngreso, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton6)
                        .addComponent(jLabel24))
                    .addComponent(jLabel52))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane11, javax.swing.GroupLayout.DEFAULT_SIZE, 501, Short.MAX_VALUE)
                .addGap(27, 27, 27))
        );

        javax.swing.GroupLayout AUDITORIAINGRESOLayout = new javax.swing.GroupLayout(AUDITORIAINGRESO);
        AUDITORIAINGRESO.setLayout(AUDITORIAINGRESOLayout);
        AUDITORIAINGRESOLayout.setHorizontalGroup(
            AUDITORIAINGRESOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1144, Short.MAX_VALUE)
            .addGroup(AUDITORIAINGRESOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(AUDITORIAINGRESOLayout.createSequentialGroup()
                    .addGap(0, 0, 0)
                    .addComponent(AuditoriaIngreso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGap(0, 0, 0)))
        );
        AUDITORIAINGRESOLayout.setVerticalGroup(
            AUDITORIAINGRESOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 586, Short.MAX_VALUE)
            .addGroup(AUDITORIAINGRESOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(AUDITORIAINGRESOLayout.createSequentialGroup()
                    .addGap(0, 0, 0)
                    .addComponent(AuditoriaIngreso, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGap(0, 0, 0)))
        );

        jTabbedPane1.addTab("AUDITORÍA INGRESO", AUDITORIAINGRESO);

        AuditoriaSalida.setBackground(new java.awt.Color(204, 204, 204));

        tablaAuditoriaSalida.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(tablaAuditoriaSalida);

        jLabel22.setText("Buscar:");

        jButton4.setBackground(new java.awt.Color(0, 102, 0));
        jButton4.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jButton4.setForeground(new java.awt.Color(255, 255, 255));
        jButton4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/Excel.png"))); // NOI18N
        jButton4.setText("Excel");
        jButton4.setToolTipText("");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jLabel51.setBackground(new java.awt.Color(51, 153, 255));
        jLabel51.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/actualizar.png"))); // NOI18N
        jLabel51.setToolTipText("");
        jLabel51.setVerticalAlignment(javax.swing.SwingConstants.BOTTOM);
        jLabel51.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jLabel51.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        jLabel51.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        jLabel51.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel51MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                jLabel51MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                jLabel51MouseExited(evt);
            }
        });

        javax.swing.GroupLayout AuditoriaSalidaLayout = new javax.swing.GroupLayout(AuditoriaSalida);
        AuditoriaSalida.setLayout(AuditoriaSalidaLayout);
        AuditoriaSalidaLayout.setHorizontalGroup(
            AuditoriaSalidaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AuditoriaSalidaLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(AuditoriaSalidaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(AuditoriaSalidaLayout.createSequentialGroup()
                        .addComponent(jLabel22)
                        .addGap(9, 9, 9)
                        .addComponent(txtBuscarAuditoria, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel51)))
                .addContainerGap())
        );
        AuditoriaSalidaLayout.setVerticalGroup(
            AuditoriaSalidaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AuditoriaSalidaLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(AuditoriaSalidaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(AuditoriaSalidaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel22)
                        .addComponent(txtBuscarAuditoria, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton4))
                    .addComponent(jLabel51))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 503, Short.MAX_VALUE)
                .addGap(32, 32, 32))
        );

        javax.swing.GroupLayout AUDITORIASALIDALayout = new javax.swing.GroupLayout(AUDITORIASALIDA);
        AUDITORIASALIDA.setLayout(AUDITORIASALIDALayout);
        AUDITORIASALIDALayout.setHorizontalGroup(
            AUDITORIASALIDALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1144, Short.MAX_VALUE)
            .addGroup(AUDITORIASALIDALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(AUDITORIASALIDALayout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(AuditoriaSalida, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addContainerGap()))
        );
        AUDITORIASALIDALayout.setVerticalGroup(
            AUDITORIASALIDALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 586, Short.MAX_VALUE)
            .addGroup(AUDITORIASALIDALayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addComponent(AuditoriaSalida, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("AUDITORÍA SALIDA", AUDITORIASALIDA);

        EDITARFINTURNO.setBackground(new java.awt.Color(204, 204, 204));

        jLabel40.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel40.setText("TURNO:");

        jLabel39.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel39.setText("N° TURNO:");

        jLabel38.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel38.setText("EMPLEADO:");

        jLabel48.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel48.setText("FECHA INGRESO: ");

        jLabel49.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel49.setText("FECHA SALIDA:");

        jLabel50.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel50.setText("RECIBO:");

        jLabel53.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel53.setText("TOTAL VEHICULOS:");

        txtturnosalida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtturnosalidaActionPerformed(evt);
            }
        });

        jLabel54.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel54.setText("EFECTIVO: ");

        jLabel55.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel55.setText("TARJETA:");

        jLabel56.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel56.setText("TRANSFERENCIA:");

        jLabel57.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel57.setText("OTROS INGRESOS.");

        txtotrosingresossalida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtotrosingresossalidaActionPerformed(evt);
            }
        });

        txttotalrecaudadosalida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txttotalrecaudadosalidaActionPerformed(evt);
            }
        });

        jLabel59.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel59.setText("TOTAL RECAUDO:");

        jLabel58.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel58.setText("EFECTIVO LIQUIDO:");

        txtestadosalida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtestadosalidaActionPerformed(evt);
            }
        });

        jLabel60.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel60.setText("ESTADO:");

        jLabel61.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel61.setText("OBSERVACIONES:");

        txtobservacionessalida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtobservacionessalidaActionPerformed(evt);
            }
        });

        txttotalabonossalida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txttotalabonossalidaActionPerformed(evt);
            }
        });

        jLabel62.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel62.setText("TOTAL ABONOS:");

        jLabel63.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel63.setText("BASE:: ");

        txtbasesalida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtbasesalidaActionPerformed(evt);
            }
        });

        jLabel75.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jLabel75.setText("DATOS");

        btnEliminarSalidaTurno.setBackground(new java.awt.Color(255, 51, 51));
        btnEliminarSalidaTurno.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnEliminarSalidaTurno.setText("Eliminar");
        btnEliminarSalidaTurno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarSalidaTurnoActionPerformed(evt);
            }
        });

        btnEditarSalidaTurno.setBackground(new java.awt.Color(255, 255, 51));
        btnEditarSalidaTurno.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnEditarSalidaTurno.setText("Editar");
        btnEditarSalidaTurno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditarSalidaTurnoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel75)
                            .addComponent(jSeparator12))
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel48, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel49, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel53, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel40, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel39, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel38, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel50, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(txtrecibosalida)
                            .addComponent(txtturnosalida, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtnumeroturnosalida, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtempleadosalida, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtfechaingresosalida, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtfechasalidasalida, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txttotalvehiculosalida, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(54, 54, 54)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel56, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel57, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel58, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel59, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel60, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGap(6, 6, 6)
                                    .addComponent(jLabel55, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addComponent(jLabel54, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(txttotalrecaudadosalida)
                            .addComponent(txttarjetasalida, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txttrasnferenciasalida, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtotrosingresossalida, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtefectivoliquidosalida, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtestadosalida, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtefectivosalida, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(49, 49, 49)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel63, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel62, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel61, javax.swing.GroupLayout.Alignment.TRAILING))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txttotalabonossalida, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtobservacionessalida, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(txtbasesalida, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(txtIdFinTurno, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(122, 122, 122)
                                .addComponent(btnEditarSalidaTurno, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnEliminarSalidaTurno, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(377, 377, 377))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel75)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator12, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 7, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtobservacionessalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel61))
                            .addComponent(txtefectivosalida, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txttarjetasalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel62))
                            .addComponent(txttotalabonossalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txttrasnferenciasalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel63))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtbasesalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtIdFinTurno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtotrosingresossalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnEliminarSalidaTurno, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnEditarSalidaTurno, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel40)
                            .addComponent(txtturnosalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel54))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel39)
                            .addComponent(txtnumeroturnosalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel55))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel38)
                            .addComponent(txtempleadosalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel56))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel48)
                            .addComponent(txtfechaingresosalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel57))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel49)
                            .addComponent(txtfechasalidasalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel58)
                            .addComponent(txtefectivoliquidosalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel50)
                            .addComponent(txtrecibosalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel59)
                            .addComponent(txttotalrecaudadosalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel53)
                            .addComponent(txttotalvehiculosalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel60)
                            .addComponent(txtestadosalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap())
        );

        tableSalidaTurno.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Turno", "Num turno", "Empleado", "Fe ingreso", "Fe salida", "Recibo", "Total veh", "Base", "Efectivo", "Tarjeta", "Tranferencia", "Otros ingresos", "Efec liquido", "Total recaudo", "Estado", "Observacion", "Total abonos"
            }
        ));
        jScrollPane13.setViewportView(tableSalidaTurno);

        jLabel74.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jLabel74.setText("LISTADO");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator11)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel74)
                    .addComponent(jScrollPane13))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel74)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator11, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(jScrollPane13, javax.swing.GroupLayout.DEFAULT_SIZE, 269, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout EDITARFINTURNOLayout = new javax.swing.GroupLayout(EDITARFINTURNO);
        EDITARFINTURNO.setLayout(EDITARFINTURNOLayout);
        EDITARFINTURNOLayout.setHorizontalGroup(
            EDITARFINTURNOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(EDITARFINTURNOLayout.createSequentialGroup()
                .addGroup(EDITARFINTURNOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 1091, Short.MAX_VALUE)
                    .addGroup(EDITARFINTURNOLayout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(1, 1, 1)))
                .addGap(53, 53, 53))
        );
        EDITARFINTURNOLayout.setVerticalGroup(
            EDITARFINTURNOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, EDITARFINTURNOLayout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("EDICIÓN FIN DE TURNO", EDITARFINTURNO);

        EDITARTURNO.setBackground(new java.awt.Color(204, 204, 204));

        tableInicioTurno.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Id", "Empleado", "Fecha inicio", "Turno", "Número turno", "Estado"
            }
        ));
        jScrollPane12.setViewportView(tableInicioTurno);

        jLabel73.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jLabel73.setText("LISTADO");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator10)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addComponent(jLabel73, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane12, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel73)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator10, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(48, 48, 48)
                .addComponent(jScrollPane12, javax.swing.GroupLayout.DEFAULT_SIZE, 491, Short.MAX_VALUE)
                .addContainerGap())
        );

        jLabel25.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel25.setText("EMPLEADO:");

        txtempleado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtempleadoActionPerformed(evt);
            }
        });

        jLabel32.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel32.setText("FECHA INICIO:");

        jLabel33.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel33.setText("TURNO:");

        jLabel34.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel34.setText("N° TURNO");

        jLabel37.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel37.setText("ESTADO:");

        txtestado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtestadoActionPerformed(evt);
            }
        });

        txtidturno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtidturnoActionPerformed(evt);
            }
        });

        btneditar.setBackground(new java.awt.Color(255, 255, 51));
        btneditar.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btneditar.setText("Editar");
        btneditar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneditarActionPerformed(evt);
            }
        });

        jLabel72.setFont(new java.awt.Font("Dialog", 1, 14)); // NOI18N
        jLabel72.setText("DATOS");

        btneliminarinicioturno.setBackground(new java.awt.Color(255, 51, 51));
        btneliminarinicioturno.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btneliminarinicioturno.setText("Eliminar");
        btneliminarinicioturno.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneliminarinicioturnoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel33)
                            .addComponent(jLabel32)
                            .addComponent(jLabel34)
                            .addComponent(jLabel37))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtfechainicio, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtnumeroturno, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtestado, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtidturno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtturno, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel10Layout.createSequentialGroup()
                        .addComponent(jLabel25)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtempleado, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18))
            .addComponent(jSeparator9)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addComponent(jLabel72)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(btneditar, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btneliminarinicioturno, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel72)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator9, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(42, 42, 42)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtempleado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel25))
                .addGap(18, 18, 18)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel32)
                    .addComponent(txtfechainicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel33)
                    .addComponent(txtturno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtnumeroturno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel34))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtestado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel37))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtidturno, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btneditar, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btneliminarinicioturno, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout EDITARTURNOLayout = new javax.swing.GroupLayout(EDITARTURNO);
        EDITARTURNO.setLayout(EDITARTURNOLayout);
        EDITARTURNOLayout.setHorizontalGroup(
            EDITARTURNOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(EDITARTURNOLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        EDITARTURNOLayout.setVerticalGroup(
            EDITARTURNOLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel7, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("EDICIÓN DE TURNO", EDITARTURNO);

        ZONAS.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        tablalistadozona.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        tablalistadozona.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tablalistadozona.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablalistadozonaMouseClicked(evt);
            }
        });
        jScrollPane7.setViewportView(tablalistadozona);

        lblregistrozona.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        lblregistrozona.setText("TOTAL REGISTROS:");

        jLabel26.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel26.setText("ESTADO:");

        cboestadozona.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        cboestadozona.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccionar", "Disponible", "Ocupado", "Mantenimiento", " " }));

        cbocalle.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        cbocalle.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccionar", "Calle 1", "Calle 2", "Calle 3", "Calle 4" }));

        jLabel28.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel28.setText("CALLE:");

        jLabel27.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel27.setText("NUMERO:");

        btnguardarz.setBackground(new java.awt.Color(204, 204, 204));
        btnguardarz.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnguardarz.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/disco-flexible.png"))); // NOI18N
        btnguardarz.setText("Guardar");
        btnguardarz.setBorder(null);
        btnguardarz.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnguardarz.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnguardarzActionPerformed(evt);
            }
        });

        btnnuevoz.setBackground(new java.awt.Color(135, 206, 235));
        btnnuevoz.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnnuevoz.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/registro_1.png"))); // NOI18N
        btnnuevoz.setText("Nuevo");
        btnnuevoz.setBorder(null);
        btnnuevoz.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnnuevoz.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnnuevozActionPerformed(evt);
            }
        });

        jLabel68.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel68.setText("LISTADO");

        jLabel69.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel69.setText("ZONAS");

        btneliminar2.setBackground(new java.awt.Color(255, 51, 51));
        btneliminar2.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btneliminar2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/basura.png"))); // NOI18N
        btneliminar2.setText("Eliminar");
        btneliminar2.setBorder(null);
        btneliminar2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneliminar2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout ZONASLayout = new javax.swing.GroupLayout(ZONAS);
        ZONAS.setLayout(ZONASLayout);
        ZONASLayout.setHorizontalGroup(
            ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jSeparator6)
            .addComponent(jSeparator5)
            .addGroup(ZONASLayout.createSequentialGroup()
                .addGroup(ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(ZONASLayout.createSequentialGroup()
                        .addGroup(ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(ZONASLayout.createSequentialGroup()
                                .addContainerGap()
                                .addGroup(ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel26)
                                    .addComponent(jLabel27, javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel28, javax.swing.GroupLayout.Alignment.TRAILING))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(txtnumerozona, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cbocalle, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(cboestadozona, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtidzona, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel69)
                            .addComponent(jLabel68))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ZONASLayout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(ZONASLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblregistrozona, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(ZONASLayout.createSequentialGroup()
                        .addComponent(btnguardarz)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnnuevoz)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btneliminar2)))
                .addGap(12, 12, 12))
        );
        ZONASLayout.setVerticalGroup(
            ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ZONASLayout.createSequentialGroup()
                .addComponent(jLabel69)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator6, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(cboestadozona, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtidzona, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel28)
                    .addComponent(cbocalle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel27)
                    .addComponent(txtnumerozona, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addGroup(ZONASLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnguardarz)
                    .addComponent(btnnuevoz)
                    .addComponent(btneliminar2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel68)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(5, 5, 5)
                .addComponent(lblregistrozona)
                .addContainerGap())
        );

        BLOQUEOS.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel42.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel42.setText("TIPO DE BLOQUEO:");

        cbotipo_bloqueo1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cbotipo_bloqueo1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccionar", "Eliminar", "Modificar", "Otros", " ", " " }));

        jLabel43.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel43.setText("CODIGO:");

        btnguardarBQ.setBackground(new java.awt.Color(204, 204, 204));
        btnguardarBQ.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnguardarBQ.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/disco-flexible.png"))); // NOI18N
        btnguardarBQ.setText("Guardar");
        btnguardarBQ.setBorder(null);
        btnguardarBQ.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnguardarBQ.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnguardarBQActionPerformed(evt);
            }
        });

        btnnuevoBQ.setBackground(new java.awt.Color(135, 206, 235));
        btnnuevoBQ.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnnuevoBQ.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/registro_1.png"))); // NOI18N
        btnnuevoBQ.setText("Nuevo");
        btnnuevoBQ.setBorder(null);
        btnnuevoBQ.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnnuevoBQ.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnnuevoBQActionPerformed(evt);
            }
        });

        tablalistadoBQ.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tablalistadoBQ.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablalistadoBQMouseClicked(evt);
            }
        });
        tablalistadoBQ.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tablalistadoBQKeyPressed(evt);
            }
        });
        jScrollPane5.setViewportView(tablalistadoBQ);

        btneliminar1.setBackground(new java.awt.Color(255, 51, 51));
        btneliminar1.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btneliminar1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/basura.png"))); // NOI18N
        btneliminar1.setText("Eliminar");
        btneliminar1.setBorder(null);
        btneliminar1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneliminar1ActionPerformed(evt);
            }
        });

        lblregistrosBQ.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        lblregistrosBQ.setText("TOTAL REGISTROS:");

        jLabel70.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel70.setText("LISTADO");

        jLabel71.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel71.setText("BLOQUEOS");

        javax.swing.GroupLayout BLOQUEOSLayout = new javax.swing.GroupLayout(BLOQUEOS);
        BLOQUEOS.setLayout(BLOQUEOSLayout);
        BLOQUEOSLayout.setHorizontalGroup(
            BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BLOQUEOSLayout.createSequentialGroup()
                .addGroup(BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSeparator7)
                    .addComponent(jSeparator8)
                    .addGroup(BLOQUEOSLayout.createSequentialGroup()
                        .addGroup(BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(BLOQUEOSLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(lblregistrosBQ, javax.swing.GroupLayout.PREFERRED_SIZE, 192, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel70)
                            .addComponent(jLabel71)
                            .addGroup(BLOQUEOSLayout.createSequentialGroup()
                                .addGap(62, 62, 62)
                                .addGroup(BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel42)
                                    .addComponent(jLabel43))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cbotipo_bloqueo1, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(txtidbloqueo1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 105, Short.MAX_VALUE)
                                        .addComponent(txtbloqueo1, javax.swing.GroupLayout.Alignment.LEADING)))))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(BLOQUEOSLayout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addGroup(BLOQUEOSLayout.createSequentialGroup()
                                .addComponent(btnguardarBQ)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnnuevoBQ)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btneliminar1)))))
                .addContainerGap())
        );
        BLOQUEOSLayout.setVerticalGroup(
            BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(BLOQUEOSLayout.createSequentialGroup()
                .addComponent(jLabel71)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator8, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addGroup(BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbotipo_bloqueo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel42))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtbloqueo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel43))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtidbloqueo1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addGroup(BLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btneliminar1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnnuevoBQ)
                    .addComponent(btnguardarBQ))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel70)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator7, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblregistrosBQ)
                .addGap(18, 18, 18))
        );

        JpanelServi.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel87.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel87.setText("TIPO SEVICIO:");

        jLabel90.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel90.setText("VALOR:");

        jLabel91.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel91.setText("TIPO CONVENIO:");

        txtvalor.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N

        btnguardarts.setBackground(new java.awt.Color(204, 204, 204));
        btnguardarts.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnguardarts.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/disco-flexible.png"))); // NOI18N
        btnguardarts.setText("Guardar");
        btnguardarts.setBorder(null);
        btnguardarts.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnguardarts.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnguardartsActionPerformed(evt);
            }
        });

        btnnuevots.setBackground(new java.awt.Color(135, 206, 235));
        btnnuevots.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btnnuevots.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/registro_1.png"))); // NOI18N
        btnnuevots.setText("Nuevo");
        btnnuevots.setBorder(null);
        btnnuevots.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnnuevots.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnnuevotsActionPerformed(evt);
            }
        });

        txtidtipo.setText("0");

        lbltotalregistrots.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        lbltotalregistrots.setText("TOTAL REGISTROS:");

        tablalistadots.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        tablalistadots.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3"
            }
        ));
        tablalistadots.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablalistadotsMouseClicked(evt);
            }
        });
        jScrollPane15.setViewportView(tablalistadots);

        btneliminarServicios.setBackground(new java.awt.Color(255, 51, 51));
        btneliminarServicios.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        btneliminarServicios.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagenes/basura.png"))); // NOI18N
        btneliminarServicios.setText("Eliminar");
        btneliminarServicios.setBorder(null);
        btneliminarServicios.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btneliminarServicios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneliminarServiciosActionPerformed(evt);
            }
        });

        jLabel92.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel92.setText("OTROS SERVICIOS");

        jLabel93.setFont(new java.awt.Font("Dialog", 1, 12)); // NOI18N
        jLabel93.setText("LISTADO");

        javax.swing.GroupLayout JpanelServiLayout = new javax.swing.GroupLayout(JpanelServi);
        JpanelServi.setLayout(JpanelServiLayout);
        JpanelServiLayout.setHorizontalGroup(
            JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane15, javax.swing.GroupLayout.DEFAULT_SIZE, 553, Short.MAX_VALUE)
            .addComponent(jSeparator13)
            .addGroup(JpanelServiLayout.createSequentialGroup()
                .addGroup(JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbltotalregistrots, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel92))
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(JpanelServiLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(JpanelServiLayout.createSequentialGroup()
                        .addGroup(JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel91)
                            .addComponent(jLabel87)
                            .addComponent(jLabel90))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txttipo_servicio)
                            .addComponent(txttipo_convenio, javax.swing.GroupLayout.DEFAULT_SIZE, 169, Short.MAX_VALUE)
                            .addComponent(txtvalor))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtidtipo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30))
                    .addGroup(JpanelServiLayout.createSequentialGroup()
                        .addGroup(JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel93)
                            .addGroup(JpanelServiLayout.createSequentialGroup()
                                .addComponent(btnguardarts)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnnuevots, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btneliminarServicios)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(jSeparator14)))
        );
        JpanelServiLayout.setVerticalGroup(
            JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(JpanelServiLayout.createSequentialGroup()
                .addComponent(jLabel92)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator13, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel87)
                    .addComponent(txtidtipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txttipo_servicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel91)
                    .addComponent(txttipo_convenio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel90)
                    .addComponent(txtvalor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addGroup(JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(btnguardarts, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(JpanelServiLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnnuevots, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btneliminarServicios)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel93)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator14, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane15, javax.swing.GroupLayout.DEFAULT_SIZE, 321, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lbltotalregistrots))
        );

        javax.swing.GroupLayout ZONASBLOQUEOSLayout = new javax.swing.GroupLayout(ZONASBLOQUEOS);
        ZONASBLOQUEOS.setLayout(ZONASBLOQUEOSLayout);
        ZONASBLOQUEOSLayout.setHorizontalGroup(
            ZONASBLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ZONASBLOQUEOSLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(ZONAS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(BLOQUEOS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(JpanelServi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        ZONASBLOQUEOSLayout.setVerticalGroup(
            ZONASBLOQUEOSLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(ZONAS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(BLOQUEOS, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(JpanelServi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("ZONAS, BLOQUEOS", ZONASBLOQUEOS);

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addComponent(jTabbedPane1)
                .addGap(0, 0, 0))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1)
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnnuevobActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnnuevobActionPerformed
        // TODO add your handling code here:
        txtbloqueo.setText("");
        cbotipo_bloqueo.setSelectedItem("Seleccionar");
    }//GEN-LAST:event_btnnuevobActionPerformed


    private void btneliminarbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneliminarbActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btneliminarbActionPerformed

    private void jScrollPane1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jScrollPane1MouseClicked
        // TODO add your handling code here:
        btnguardarb.setText("Editar");
        btneliminarb.setEnabled(true);
        accion = "editar";

        int fila = tablalistadob.rowAtPoint(evt.getPoint());
        txtidbloqueo.setText(tablalistadob.getValueAt(fila, 0).toString());
        cbotipo_bloqueo.setSelectedItem(tablalistadob.getValueAt(fila, 1).toString());
        txtbloqueo.setText(tablalistadob.getValueAt(fila, 2).toString());
    }//GEN-LAST:event_jScrollPane1MouseClicked

    private void tablalistadobMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablalistadobMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tablalistadobMouseClicked

    //BOTÓN QUE INSERTA EL BLOQUEO 1 POSIBLE DUPLICADO DEL FORMULARIO
    private void btnguardarbActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnguardarbActionPerformed

    }//GEN-LAST:event_btnguardarbActionPerformed

    //MIGRADO Y PROBANDO FUNCIONAMIENTO - HACE FALTA PROBAR LA PARTE DEL EXCEL
    private void btnConsultarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultarActionPerformed

        //        // Obtener las fechas de los JTextField
        // 1. Obtener fechas desde JCalendar
        Date fechaInicioDate = jFechaEntrada.getDate();
        Date fechaFinDate = jFechaSalida.getDate();

// 2. Validar fecha inicio
        if (fechaInicioDate == null) {
            JOptionPane.showMessageDialog(this,
                    "Por favor, seleccione la fecha de inicio.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

// 3. Convertir fechas a String
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

        String fechaInicio = sdf.format(fechaInicioDate);
        String fechaFin = "";

        if (fechaFinDate != null) {
            fechaFin = sdf.format(fechaFinDate);
        }

// 4. Instanciar clase informe
        InformePorFecha informe = new InformePorFecha();

// 5. Lógica según fechas ingresadas
        DefaultTableModel modelo;

        if (fechaFin.isEmpty()) {
            // Solo fecha inicio
            modelo = informe.obtenerRegistrosPorFechas(fechaInicio, "", tablalistadoinfo);
        } else {
            // Fecha inicio y fecha fin
            modelo = informe.obtenerRegistrosPorFechas(
                    fechaInicio,
                    fechaFin,
                    tablalistadoinfo
            );
        }

// 6. Asignar modelo a la tabla
        if (modelo != null) {
            tablalistadoinfo.setModel(modelo);
        } else {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron obtener los datos.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }


    }//GEN-LAST:event_btnConsultarActionPerformed

    private void btnExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcelActionPerformed
        // TODO add your handling code here:
        ReportePrepagoService reporte = new ReportePrepagoService();
        reporte.exportarExcel(tablalistadoinfo);
    }//GEN-LAST:event_btnExcelActionPerformed

    private void tablalistadoinfoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablalistadoinfoMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tablalistadoinfoMouseClicked

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void btnconsultarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnconsultarActionPerformed
        // TODO add your handling code here:
        Metodo_Excel_xlsx consulta = new Metodo_Excel_xlsx();

        cboturno1.getSelectedItem().toString();
        cboturno1.getSelectedItem().toString();
        cboturno1.getSelectedItem().toString();

        consulta.exportarReporteDia(cboturno1, cboturno2, cboturno3, tablalistador);
    }//GEN-LAST:event_btnconsultarActionPerformed

    private void tablalistadorMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablalistadorMouseClicked

    }//GEN-LAST:event_tablalistadorMouseClicked

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        Metodo_Excel_xlsx metodo = new Metodo_Excel_xlsx();
        metodo.exportarExcel(tablalistador);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void btnnuevotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnnuevotActionPerformed
        // TODO add your handling code here:
        habilitar();
        btnguardart.setText("Guardar");
        btnguardart.setBackground(new Color(204, 204, 204));
        accion = "guardar";
    }//GEN-LAST:event_btnnuevotActionPerformed

    //POR REVISAR BOTON GUARDAR DE TARIFAS - MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void btnguardartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnguardartActionPerformed

        TarifasAdminResDTO dts = new TarifasAdminResDTO();
        TarifasAdminService func = new TarifasAdminService();

        dts.setPrecio12h(Integer.parseInt(txtprecio12h.getText()));
        dts.setPreciohoras(Integer.parseInt(txtpreciohoras.getText()));
        dts.setDescuentorecibo(Integer.parseInt(txtdescuentorecibo.getText()));
        dts.setTipovehiculo(txttipovehiculo.getText());
        dts.setTiposervicio(txttiposervicio.getText());

        if (accion.equals("guardar")) {
            if (func.insertar(dts)) {
                JOptionPane.showMessageDialog(rootPane, "Registrado satisfactoriamente");
                mostrart("");
                limpiarTarifas();

            }

        } else if (accion.equals("editar")) {
            Integer idtarifas = Integer.valueOf(txtidtarifas.getText());
            if (func.editar(idtarifas, dts)) {
                JOptionPane.showMessageDialog(rootPane, "Editado satisfactoriamente");
                mostrart("");
                limpiarTarifas();
                btnguardart.setBackground(new Color(204, 204, 204));
                btnguardart.setText("Guardar");
                accion = "guardar";

            }
        }
    }//GEN-LAST:event_btnguardartActionPerformed

    //POR REVISAR BOTÓN ELIMINAR TARIFAS - MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void btneliminartActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneliminartActionPerformed
        int[] filasSeleccionadas = tablalistadot.getSelectedRows();
        if (filasSeleccionadas.length == 0) {
            JOptionPane.showMessageDialog(
                    rootPane,
                    "Debes seleccionar al menos un registro",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if (!txtidtarifas.getText().equals("")) {
            int confirmacion = JOptionPane.showConfirmDialog(rootPane, "Estás seguro de Eliminar el registro?", "Confirmar", 2);

            if (confirmacion == 0) {
                TarifasAdminService func = new TarifasAdminService();
                Integer idtarifas = Integer.valueOf(txtidtarifas.getText());
                func.eliminar(idtarifas);
                mostrart("");
                limpiarTarifas();

            }

        }
    }//GEN-LAST:event_btneliminartActionPerformed

    private void tablalistadotMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablalistadotMouseClicked

        btnguardart.setText("Editar");
        btnguardart.setBackground(Color.YELLOW);
        btneliminart.setEnabled(true);
        accion = "editar";

        int fila = tablalistadot.rowAtPoint(evt.getPoint());

        txtidtarifas.setText(tablalistadot.getValueAt(fila, 0).toString());
        txttipovehiculo.setText(tablalistadot.getValueAt(fila, 1).toString());
        txttiposervicio.setText(tablalistadot.getValueAt(fila, 2).toString());
        txtprecio12h.setText(tablalistadot.getValueAt(fila, 3).toString());
        txtdescuentorecibo.setText(tablalistadot.getValueAt(fila, 4).toString());
        txtpreciohoras.setText(tablalistadot.getValueAt(fila, 5).toString());
    }//GEN-LAST:event_tablalistadotMouseClicked

    private void tablalistadozonaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablalistadozonaMouseClicked

        btnguardarz.setText("Editar");
        accion = "editar";

        int fila = tablalistadozona.rowAtPoint(evt.getPoint());
        txtidzona.setText(tablalistadozona.getValueAt(fila, 0).toString());
        cboestadozona.setSelectedItem(tablalistadozona.getValueAt(fila, 1).toString());
        txtnumerozona.setText(tablalistadozona.getValueAt(fila, 2).toString());
        cbocalle.setSelectedItem(tablalistadozona.getValueAt(fila, 3).toString());
    }//GEN-LAST:event_tablalistadozonaMouseClicked

    private void btnnuevozActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnnuevozActionPerformed
        // TODO add your handling code here:
        habilitar();
        btnguardarz.setText("Guardar");
        accion = "guardar";
    }//GEN-LAST:event_btnnuevozActionPerformed

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void btnguardarzActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnguardarzActionPerformed

        ZonaAdminDTO dts = new ZonaAdminDTO();
        ZonaService func = new ZonaService();

        int estado = cboestadozona.getSelectedIndex();
        dts.setEstado(cboestadozona.getItemAt(estado));

        dts.setNumero(txtnumerozona.getText());

        if (accion.equals("guardar")) {
            if (func.insertar(dts)) {
                JOptionPane.showMessageDialog(rootPane, " INGRESO SATISFACTORIAMENTE");
                mostrarzona("");
                //                inhabilitar();
            }

        } else if (accion.equals("editar")) {
            Integer idzona = Integer.valueOf(txtidzona.getText());
            if (func.editar(idzona, dts)) {
                JOptionPane.showMessageDialog(rootPane, "EDITADO SATISFACTORIAMENTE");
                mostrarzona("");
                //                    inhabilitar();

            }
        }
    }//GEN-LAST:event_btnguardarzActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        habilitar();
        btnGuardarp.setText("Guardar");
        btnGuardarp.setBackground(new Color(204, 204, 204));
        accion = "guardar";
    }//GEN-LAST:event_jButton1ActionPerformed

    //MIGRADO Y PROBANDO FUNCIONAMIENTO - REGISTRO Y EDICIÓN DE EMPLEADO
    @SuppressWarnings("deprecation")
    private void btnGuardarpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarpActionPerformed
        // TODO add your handling code here:
        if (txtnombres.getText().length() == 0) {
            JOptionPane.showConfirmDialog(rootPane, "Debes ingresar un Nombre para el empleado");
            txtnombres.requestFocus();
            return;
        }
        if (txtapellidos.getText().length() == 0) {
            JOptionPane.showConfirmDialog(rootPane, "Debes ingresar un apellido para el empleado");
            txtapellidos.requestFocus();
            return;
        }

        if (txtdocumento.getText().length() == 0) {
            JOptionPane.showConfirmDialog(rootPane, "Debes ingresar un Número de Doc para el empleado");
            txtdocumento.requestFocus();
            return;
        }

        if (txtlogin.getText().length() == 0) {
            JOptionPane.showConfirmDialog(rootPane, "Debes ingresar un login para el empleado");
            txtlogin.requestFocus();
            return;
        }
        if (txtpassword.getText().length() == 0) {
            JOptionPane.showConfirmDialog(rootPane, "Debes ingresar un password para el empleado");
            txtpassword.requestFocus();
            return;
        }

        EmpleadoAdminDTO dts = new EmpleadoAdminDTO();
        EmpleadoService func = new EmpleadoService();

        dts.setNombres(txtnombres.getText());
        dts.setApellidos(txtapellidos.getText());

        int seleccionado = comtipodocumento.getSelectedIndex();
        dts.setTipodocumento(comtipodocumento.getItemAt(seleccionado));
        dts.setDocumento(txtdocumento.getText());
        dts.setDireccion(txtdireccion.getText());
        dts.setTelefono(txttelefono.getText());
        dts.setEmail(txtemail.getText());
        dts.setPais(txtpais.getText());
        dts.setCiudad(txtciudad.getText());

        seleccionado = cboacceso.getSelectedIndex();
        dts.setAcceso((String) cboacceso.getItemAt(seleccionado));
        dts.setLogin(txtlogin.getText());
        dts.setPassword(txtpassword.getText());
        dts.setEps(txteps.getText());
        dts.setArl(txtarl.getText());
        dts.setEmpresa(Integer.valueOf(txtidEmpresa.getText()));

        seleccionado = cboestado.getSelectedIndex();
        dts.setEstado((String) cboestado.getItemAt(seleccionado));

        if (accion.equals("guardar")) {
            if (func.insertar(dts)) {
                JOptionPane.showMessageDialog(rootPane, "el empleado fue registrado satisfactoriamente");
                mostrarp("");
                inhabilitar();
            }

        } else if (accion.equals("editar")) {
            Integer idempleado = Integer.valueOf(txtidempleado.getText());

            if (func.editar(idempleado, dts)) {
                JOptionPane.showMessageDialog(rootPane, "El empleado fue Editado satisfactoriamente");
                mostrarp("");
                inhabilitar();
                btnGuardarp.setBackground(new Color(204, 204, 204));
            }
        }
    }//GEN-LAST:event_btnGuardarpActionPerformed

    private void txtciudadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtciudadActionPerformed
        // TODO add your handling code here:
        txtciudad.transferFocus();
    }//GEN-LAST:event_txtciudadActionPerformed

    private void txtpaisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtpaisActionPerformed
        // TODO add your handling code here:
        txtpais.transferFocus();
    }//GEN-LAST:event_txtpaisActionPerformed

    private void txtemailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtemailActionPerformed
        // TODO add your handling code here:
        txtemail.transferFocus();
    }//GEN-LAST:event_txtemailActionPerformed

    private void txttelefonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txttelefonoActionPerformed
        // TODO add your handling code here:
        txttelefono.transferFocus();
    }//GEN-LAST:event_txttelefonoActionPerformed

    private void txtdireccionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtdireccionActionPerformed
        // TODO add your handling code here:
        txtdireccion.transferFocus();
    }//GEN-LAST:event_txtdireccionActionPerformed

    private void comtipodocumentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comtipodocumentoActionPerformed
        // TODO add your handling code here:
        comtipodocumento.transferFocus();
    }//GEN-LAST:event_comtipodocumentoActionPerformed

    private void txtdocumentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtdocumentoActionPerformed
        // TODO add your handling code here:
        txtdocumento.transferFocus();
    }//GEN-LAST:event_txtdocumentoActionPerformed

    private void txtapellidosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtapellidosActionPerformed
        // TODO add your handling code here:
        txtapellidos.transferFocus();
    }//GEN-LAST:event_txtapellidosActionPerformed

    private void txtnombresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtnombresActionPerformed
        // TODO add your handling code here:
        txtnombres.transferFocus();
    }//GEN-LAST:event_txtnombresActionPerformed

    private void txtpasswordActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtpasswordActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtpasswordActionPerformed

    private void tablalistadoPMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablalistadoPMouseClicked
        // TODO add your handling code here:
        btnGuardarp.setText("Editar");
        btnGuardarp.setBackground(Color.YELLOW);
        habilitar();
        btneliminar.setEnabled(true);
        accion = "editar";

        int fila = tablalistadoP.rowAtPoint(evt.getPoint());

        txtidempleado.setText(tablalistadoP.getValueAt(fila, 0).toString());
        txtnombres.setText(tablalistadoP.getValueAt(fila, 1).toString());
        txtapellidos.setText(tablalistadoP.getValueAt(fila, 2).toString());
        comtipodocumento.setSelectedItem(tablalistadoP.getValueAt(fila, 3).toString());
        txtdocumento.setText(tablalistadoP.getValueAt(fila, 4).toString());
        txttelefono.setText(tablalistadoP.getValueAt(fila, 5).toString());
        txtdireccion.setText(tablalistadoP.getValueAt(fila, 6).toString());
        txtemail.setText(tablalistadoP.getValueAt(fila, 7).toString());
        txtpais.setText(tablalistadoP.getValueAt(fila, 8).toString());
        txtciudad.setText(tablalistadoP.getValueAt(fila, 9).toString());
        cboacceso.setSelectedItem(tablalistadoP.getValueAt(fila, 10).toString());
        txtlogin.setText(tablalistadoP.getValueAt(fila, 11).toString());
        txtpassword.setText(tablalistadoP.getValueAt(fila, 12).toString());
        cboestado.setSelectedItem(tablalistadoP.getValueAt(fila, 13).toString());
        txteps.setText(tablalistadoP.getValueAt(fila, 14).toString());
        txtarl.setText(tablalistadoP.getValueAt(fila, 15).toString());
    }//GEN-LAST:event_tablalistadoPMouseClicked

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void btneliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneliminarActionPerformed

        if (!txtidempleado.getText().equals("")) {
            int confirmacion = JOptionPane.showConfirmDialog(rootPane, "Estás seguro de Eliminar el empleado?", "Confirmar", 2);

            if (confirmacion == 0) {
                EmpleadoService func = new EmpleadoService();
                Integer idempleado = Integer.valueOf(txtidempleado.getText());

                func.eliminar(idempleado);
                mostrarp("");
                inhabilitar();

            }

        }
    }//GEN-LAST:event_btneliminarActionPerformed

    private void btnbuscar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnbuscar1ActionPerformed
        // TODO add your handling code here:
        mostrarp(txtbuscar.getText());
    }//GEN-LAST:event_btnbuscar1ActionPerformed

    private void txtbuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtbuscarActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtbuscarActionPerformed

    private void txtidempleadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtidempleadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtidempleadoActionPerformed

    private void txttipovehiculoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txttipovehiculoActionPerformed
        // TODO add your handling code here:
        txttipovehiculo.transferFocus();
    }//GEN-LAST:event_txttipovehiculoActionPerformed

    private void txtprecio12hActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtprecio12hActionPerformed
        // TODO add your handling code here:
        txtprecio12h.transferFocus();
    }//GEN-LAST:event_txtprecio12hActionPerformed

    private void txtdescuentoreciboActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtdescuentoreciboActionPerformed
        // TODO add your handling code here:
        txtdescuentorecibo.transferFocus();
    }//GEN-LAST:event_txtdescuentoreciboActionPerformed

    private void txtpreciohorasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtpreciohorasActionPerformed
        // TODO add your handling code here:
        txtpreciohoras.transferFocus();
    }//GEN-LAST:event_txtpreciohorasActionPerformed

    //POR REVISAR KEYPRESSES DE TARIFAS - MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void txtpreciohorasKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtpreciohorasKeyPressed
        // TODO add your handling code here:
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {

            TarifasAdminResDTO dts = new TarifasAdminResDTO();
            TarifasAdminService func = new TarifasAdminService();

            dts.setPrecio12h(Integer.parseInt(txtprecio12h.getText()));
            dts.setPreciohoras(Integer.parseInt(txtpreciohoras.getText()));
            dts.setDescuentorecibo(Integer.parseInt(txtdescuentorecibo.getText()));
            dts.setTipovehiculo(txttipovehiculo.getText());

            if (accion.equals("guardar")) {
                if (func.insertar(dts)) {
                    JOptionPane.showMessageDialog(rootPane, "Registrado satisfactoriamente");
                    mostrart("");

                }

            } else if (accion.equals("editar")) {
                Integer idtarifas = Integer.valueOf(txtidtarifas.getText());
                if (func.editar(idtarifas, dts)) {
                    JOptionPane.showMessageDialog(rootPane, "Editado satisfactoriamente");
                    mostrart("");

                }
            }

        }
    }//GEN-LAST:event_txtpreciohorasKeyPressed

    private void txttiposervicioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txttiposervicioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txttiposervicioActionPerformed

    //BOTÓN QUE INSERTA EL BLOQUEO 2 (ESTE BOTÓN ES EL QUE EL FORMULARIO ESTÁ LEYENDO)
    private void btnguardarBQActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnguardarBQActionPerformed
        // TODO add your handling code here:

        System.out.println("SOSPECHA DE BOTÓN PARA GUARDAR BLOQUEO");
        System.out.println("TXTBLOQUEO: " + txtbloqueo1.getText());
        txtbloqueo.setText("Probando bloqueo");
        if (txtbloqueo.getText().length() == 0) {
            JOptionPane.showConfirmDialog(rootPane, "DEBES INGRESAR UN CODIGO");
            txtbloqueo.requestFocus();
            return;
        }

        if (cbotipo_bloqueo1.getSelectedIndex() == 0) {
            JOptionPane.showConfirmDialog(rootPane, "DEBES SELECCIONAR UN TIPO DE BLOQUEO");
            cbotipo_bloqueo.requestFocus();
            return;
        }

        BloqueosAdministrativoDTO dts = new BloqueosAdministrativoDTO();
        BloqueoAdminService func = new BloqueoAdminService();

//        dts.set(Integer.parseInt(txtidbloqueo.getText()));
        dts.setCodigo(txtbloqueo1.getText());
        int tipo_bloqueo = cbotipo_bloqueo1.getSelectedIndex();
        dts.setTipobloqueo(cbotipo_bloqueo1.getItemAt(tipo_bloqueo));

        if (accion.equals("guardar")) {
            if (func.insertar(dts)) {
                JOptionPane.showMessageDialog(rootPane, " INGRESO SATISFACTORIAMENTE");
                mostrarBQ("");

            }

        } else if (accion.equals("editar")) {
            System.out.println("IDEBLOQUEO: " + txtidbloqueo.getText());
            Integer idbloqueo = Integer.valueOf(txtidbloqueo.getText());
            if (func.editar(idbloqueo, dts)) {
                JOptionPane.showMessageDialog(rootPane, "EDITADO SATISFACTORIAMENTE");
                mostrarBQ("");
            }
        }
    }//GEN-LAST:event_btnguardarBQActionPerformed

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void btneliminar1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneliminar1ActionPerformed

        System.out.println("PROBANDO SI ESTE ES EL BOTÓN ELIMINAR");
        System.out.println("IDEBLOQUEO PARA ELIMINAR: " + txtidbloqueo.getText());
        // TODO add your handling code here:
        if (!txtidbloqueo.getText().equals("")) {
            int confirmacion = JOptionPane.showConfirmDialog(rootPane, "Confirma para eliminar?", "Confirmar", JOptionPane.YES_NO_OPTION);

            if (confirmacion == JOptionPane.YES_OPTION) {

                Integer idbloqueo = Integer.valueOf(txtidbloqueo.getText());
                BloqueoAdminService func = new BloqueoAdminService();

                func.eliminar(idbloqueo);
                mostrarBQ("");
//                inhabilitar();

            }

        }
    }//GEN-LAST:event_btneliminar1ActionPerformed

    private void btnnuevoBQActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnnuevoBQActionPerformed
        // TODO add your handling code here:
        txtbloqueo.setText("");
        cbotipo_bloqueo.setSelectedItem("Seleccionar");
    }//GEN-LAST:event_btnnuevoBQActionPerformed

    private void tablalistadoBQKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tablalistadoBQKeyPressed


    }//GEN-LAST:event_tablalistadoBQKeyPressed

    private void tablalistadoBQMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablalistadoBQMouseClicked

        btnguardarBQ.setText("Editar");
        btneliminar.setEnabled(true);
        accion = "editar";

        int fila = tablalistadoBQ.rowAtPoint(evt.getPoint());

        txtidbloqueo.setText(tablalistadoBQ.getValueAt(fila, 0).toString());
        cbotipo_bloqueo.setSelectedItem(tablalistadoBQ.getValueAt(fila, 1).toString());
        txtbloqueo.setText(tablalistadoBQ.getValueAt(fila, 2).toString());

    }//GEN-LAST:event_tablalistadoBQMouseClicked

    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void btnExcel1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcel1ActionPerformed
        // TODO add your handling code here:
        ReportePrepagoService reporte = new ReportePrepagoService();
        reporte.exportarExcel(TablaPrepagos);
    }//GEN-LAST:event_btnExcel1ActionPerformed

    //VAMOS POR AQUÍ
    //MIGRADO Y PROBANDO FUNCIONAMIENTO
    private void btnImprimirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnImprimirActionPerformed
        try {
            // Crear un diálogo de carga con barra de progreso
            JDialog loadingDialog = new JDialog((Frame) null, "Imprimiendo...", true);
            JPanel panel = new JPanel(new BorderLayout());

            // Icono personalizado (reemplaza con tu ruta y ajusta el tamaño si deseas)
            ImageIcon iconoLogo = new ImageIcon(new ImageIcon(getClass().getResource("/Imagenes/impresora.png")).getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH));
            JLabel iconLabel = new JLabel(iconoLogo, JLabel.CENTER);

            // Texto y barra de progreso
            JLabel lblTexto = new JLabel("Generando impresión...", JLabel.CENTER);
            JProgressBar barra = new JProgressBar();
            barra.setIndeterminate(true);

            panel.add(iconLabel, BorderLayout.NORTH);
            panel.add(lblTexto, BorderLayout.CENTER);
            panel.add(barra, BorderLayout.SOUTH);
            loadingDialog.getContentPane().add(panel);
            loadingDialog.setSize(300, 150);
            loadingDialog.setLocationRelativeTo(null);

            // Ejecutar impresión en un hilo separado
            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    CopiaCierreTurnoService copiaTurno = new CopiaCierreTurnoService();
                    copiaTurno.imprimirFilaSeleccionada(tablalistadoCopiaTurno);
                    return null;
                }

                @Override
                protected void done() {
                    loadingDialog.dispose();
                    JOptionPane.showMessageDialog(null, "Impresión completada correctamente", "Confirmación",
                            JOptionPane.INFORMATION_MESSAGE, iconoLogo);
                }
            };

            worker.execute();
            loadingDialog.setVisible(true);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(null, "Ocurrió un error durante la impresión:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnImprimirActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
//        mostrarCopia(txtTurnos.getText());
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        try {
            // TODO add your handling code here:
            imprimirFilaSeleccionada(tablalistadoCopiaTurno);
        } catch (IOException ex) {
            Logger.getLogger(Javanzadop.class.getName()).log(Level.SEVERE, null, ex);
        }
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
        ExcelAuditSalida metodo = new ExcelAuditSalida();
        metodo.exportarExcelIngreso(tablaAuditoriaIngreso);
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jLabel52MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel52MouseClicked
        // TODO add your handling code here:
        JDialog dialog = new JDialog();
        dialog.setUndecorated(false); // Sin bordes
        dialog.setSize(200, 150);
        dialog.setLocationRelativeTo(null); // Centrar pantalla

        // Panel principal con borde redondeado y fondo blanco
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Etiqueta con icono y texto
        JLabel label = new JLabel("Actualizando", new ImageIcon(getClass().getResource("/Imagenes/check.png")), JLabel.CENTER);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(new Color(34, 139, 34)); // Verde elegante
        label.setHorizontalTextPosition(SwingConstants.RIGHT);
        label.setIconTextGap(10);

        // Barra de progreso
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setPreferredSize(new Dimension(250, 8));
        progressBar.setMaximumSize(new Dimension(250, 8));
        progressBar.setBorderPainted(false);
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Añadir componentes
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(progressBar);

        dialog.add(panel);

        // Timer para cerrar
        Timer timer = new Timer(2000, e -> dialog.dispose());
        timer.setRepeats(false);
        timer.start();

        Actualizar();

        dialog.setVisible(true);
    }//GEN-LAST:event_jLabel52MouseClicked

    private void jLabel52MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel52MouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_jLabel52MouseEntered

    private void jLabel52MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel52MouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_jLabel52MouseExited

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        ExcelAuditSalida metodo = new ExcelAuditSalida();
        metodo.exportarExcel(tablaAuditoriaSalida);
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jLabel51MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel51MouseClicked
        // TODO add your handling code here:

        JDialog dialog = new JDialog();
        dialog.setUndecorated(false); // Sin bordes
        dialog.setSize(200, 150);
        dialog.setLocationRelativeTo(null); // Centrar pantalla

        // Panel principal con borde redondeado y fondo blanco
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            }
        };
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Etiqueta con icono y texto
        JLabel label = new JLabel("Actualizando", new ImageIcon(getClass().getResource("/Imagenes/check.png")), JLabel.CENTER);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 16));
        label.setForeground(new Color(34, 139, 34)); // Verde elegante
        label.setHorizontalTextPosition(SwingConstants.RIGHT);
        label.setIconTextGap(10);

        // Barra de progreso
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setPreferredSize(new Dimension(250, 8));
        progressBar.setMaximumSize(new Dimension(250, 8));
        progressBar.setBorderPainted(false);
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Añadir componentes
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(progressBar);

        dialog.add(panel);

        // Timer para cerrar
        Timer timer = new Timer(2000, e -> dialog.dispose());
        timer.setRepeats(false);
        timer.start();

        Actualizar();

        dialog.setVisible(true);
    }//GEN-LAST:event_jLabel51MouseClicked

    private void jLabel51MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel51MouseEntered

    }//GEN-LAST:event_jLabel51MouseEntered

    private void jLabel51MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel51MouseExited

    }//GEN-LAST:event_jLabel51MouseExited

    private void txtempleadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtempleadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtempleadoActionPerformed

    private void txtestadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtestadoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtestadoActionPerformed

    //Botón para editar turno
    private void btneditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneditarActionPerformed
        // TODO add your handling code here:

        // Validar selección
        if (txtidturno.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un turno primero.");
            return;
        }

        // Construir DTO
        InicioTurnoApi api = new InicioTurnoApi();
        InicioTurnoApi.InicioTurnoDTO dto = new InicioTurnoApi.InicioTurnoDTO();

        int idturno = Integer.parseInt(txtidturno.getText().trim());

        dto.empleado = txtempleado.getText().trim();
        dto.fecha_inicio = txtfechainicio.getText().trim();
        dto.turno = txtturno.getText().trim();
        dto.numeroTurno = Integer.parseInt(txtnumeroturno.getText().trim());
        dto.estado = txtestado.getText().trim();

        boolean ok = api.actualizarTurno(idturno, dto);

        if (ok) {
            JOptionPane.showMessageDialog(this, "Turno actualizado correctamente.");

            // Volver a recargar la tabla
            api.llenarTablaInicioTurnos(tableInicioTurno);
        } else {
            JOptionPane.showMessageDialog(this, "Error al actualizar el turno.");
        }
    }//GEN-LAST:event_btneditarActionPerformed

    //Botón para eliminar el inicio de turno
    private void btneliminarinicioturnoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneliminarinicioturnoActionPerformed
        // TODO add your handling code here:

        try {
            String idText = txtidturno.getText().trim();

            if (idText.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Debe seleccionar un turno para eliminar.",
                        "Advertencia",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            int idturno = Integer.parseInt(idText);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "¿Está seguro que desea eliminar este turno?",
                    "Confirmar eliminación",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            InicioTurnoApi api = new InicioTurnoApi();
            boolean eliminado = api.eliminarTurno(idturno);

            if (eliminado) {
                JOptionPane.showMessageDialog(this,
                        "Turno eliminado correctamente.",
                        "Éxito",
                        JOptionPane.INFORMATION_MESSAGE);

                // Volver a cargar la tabla
                api.llenarTablaInicioTurnos(tableInicioTurno);

                // Limpiar los textfields
                txtidturno.setText("");
                txtempleado.setText("");
                txtfechainicio.setText("");
                txtturno.setText("");
                txtnumeroturno.setText("");
                txtestado.setText("");

            } else {
                JOptionPane.showMessageDialog(this,
                        "No se pudo eliminar el turno.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error en la operación: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }

    }//GEN-LAST:event_btneliminarinicioturnoActionPerformed

    private void txtidturnoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtidturnoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtidturnoActionPerformed

    private void txtturnosalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtturnosalidaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtturnosalidaActionPerformed

    private void txtotrosingresossalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtotrosingresossalidaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtotrosingresossalidaActionPerformed

    private void txttotalrecaudadosalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txttotalrecaudadosalidaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txttotalrecaudadosalidaActionPerformed

    private void txtestadosalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtestadosalidaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtestadosalidaActionPerformed

    private void txtobservacionessalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtobservacionessalidaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtobservacionessalidaActionPerformed

    private void txttotalabonossalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txttotalabonossalidaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txttotalabonossalidaActionPerformed

    private void btnEditarSalidaTurnoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarSalidaTurnoActionPerformed
        // TODO add your handling code here:
        try {
            int id = Integer.parseInt(txtIdFinTurno.getText());

            SalidaTurnoApi api = new SalidaTurnoApi();
            SalidaTurnoApi.SalidaTurnoDTO dto = new SalidaTurnoApi.SalidaTurnoDTO();

            dto.turno = txtturnosalida.getText();
            dto.numeroturno = txtnumeroturnosalida.getText();
            dto.empleado = txtempleadosalida.getText();
            dto.fechaingreso = txtfechaingresosalida.getText();
            dto.fechasalida = txtfechasalidasalida.getText();
            dto.recibos = txtrecibosalida.getText();
            dto.totalvehiculos = Integer.parseInt(txttotalvehiculosalida.getText());
            dto.base = Integer.parseInt(txtbasesalida.getText());
            dto.efectivo = Integer.parseInt(txtefectivosalida.getText());
            dto.tarjeta = Integer.parseInt(txttarjetasalida.getText());
            dto.transferencia = Integer.parseInt(txttrasnferenciasalida.getText());
            dto.otrosingresos = Integer.parseInt(txtotrosingresossalida.getText());
            dto.efectivoliquido = Integer.parseInt(txtefectivoliquidosalida.getText());
            dto.totalrecaudado = Integer.parseInt(txttotalrecaudadosalida.getText());
            dto.estado = txtestadosalida.getText();
            dto.observaciones = txtobservacionessalida.getText();
            dto.totalabonos = Integer.parseInt(txttotalabonossalida.getText());

            boolean exito = api.editarSalidaTurno(id, dto);

            if (exito) {
                JOptionPane.showMessageDialog(this, "Registro actualizado correctamente.");

                // Refrescar tabla
                api.llenarTablaSalidaTurno(tableSalidaTurno);

            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar el registro.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }//GEN-LAST:event_btnEditarSalidaTurnoActionPerformed

    private void txtbasesalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtbasesalidaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtbasesalidaActionPerformed

    private void limpiarCampos() {
        txtIdFinTurno.setText("");
        txtturnosalida.setText("");
        txtnumeroturnosalida.setText("");
        txtempleadosalida.setText("");
        txtfechaingresosalida.setText("");
        txtfechasalidasalida.setText("");
        txtrecibosalida.setText("");
        txttotalvehiculosalida.setText("");
        txtbasesalida.setText("");
        txtefectivosalida.setText("");
        txttarjetasalida.setText("");
        txttrasnferenciasalida.setText("");
        txtotrosingresossalida.setText("");
        txtefectivoliquidosalida.setText("");
        txttotalrecaudadosalida.setText("");
        txtestadosalida.setText("");
        txtobservacionessalida.setText("");
        txttotalabonossalida.setText("");
    }


    private void btnEliminarSalidaTurnoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarSalidaTurnoActionPerformed
        // TODO add your handling code here:

        // Validar que hay un ID cargado
        if (txtIdFinTurno.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro primero.");
            return;
        }

        int id = Integer.parseInt(txtIdFinTurno.getText());

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro que desea eliminar este turno?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        SalidaTurnoApi api = new SalidaTurnoApi();
        boolean ok = api.eliminarSalidaTurno(id);

        if (ok) {
            JOptionPane.showMessageDialog(this, "Turno eliminado correctamente.");

            // Recargar tabla
            api.llenarTablaSalidaTurno(tableSalidaTurno);

            // Limpiar campos
            limpiarCampos();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo eliminar el turno.");
        }
    }//GEN-LAST:event_btnEliminarSalidaTurnoActionPerformed

    private void BtnGuardarReglasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnGuardarReglasActionPerformed
        // TODO add your handling code here:

        // Crear objetos
        ReglasDTO dts = new ReglasDTO();
        ApiReglas func = new ApiReglas();

        dts.setIdempresa(Integer.valueOf(txtidEmpresa.getText()));

        int tipoServicioIndex = cbotiposervicio.getSelectedIndex();
        dts.setTiposervicio(cbotiposervicio.getItemAt(tipoServicioIndex));

        int tipoCobroIndex = cboTipoCobro.getSelectedIndex();
        dts.setTipocobro(cboTipoCobro.getItemAt(tipoCobroIndex));

        int minutosGracia = (Integer) spnminutosgracia.getValue();
        dts.setMinutogracia(minutosGracia);

        int horasMax = (Integer) spnHorasMax.getValue();
        dts.setMaxhoras(horasMax);

        int minutosAdicionales = (Integer) spnminutosadicionales.getValue();
        dts.setMinutoextra(minutosAdicionales);

        boolean graciaActivada = chkGracia.isSelected();
        dts.setAplicagracia(graciaActivada);

        int bloques = cboBloques.getSelectedIndex();
        dts.setCobrobloques(cboBloques.getItemAt(bloques));

        if (accion.equals("guardar")) {
            if (func.insertar(dts)) {
                JOptionPane.showMessageDialog(null, "Regla guardada correctamente.");
                mostrarReglas("");
                limpiarReglas();
            }
        } else if (accion.equals("editar")) {
            Integer idreglas = Integer.valueOf(txtid_reglas.getText());
            if (func.editar(idreglas, dts)) {
                JOptionPane.showMessageDialog(rootPane, "EDITADO SATISFACTORIAMENTE");
                mostrarReglas("");
                limpiarReglas();
                BtnGuardarReglas.setText("Guardar");
                BtnGuardarReglas.setBackground(new Color(204, 204, 204));
                accion = "guardar";
            }
        }

    }//GEN-LAST:event_BtnGuardarReglasActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed

        BtnGuardarReglas.setText("Guardar");
        BtnGuardarReglas.setBackground(new Color(204, 204, 204));
        accion = "guardar";
        limpiarReglas();
        llenarCbo();

    }//GEN-LAST:event_jButton13ActionPerformed

    private void BtnEliminarReglasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnEliminarReglasActionPerformed
        int[] filasSeleccionadas = tablaReglas.getSelectedRows();
        if (filasSeleccionadas.length == 0) {
            JOptionPane.showMessageDialog(
                    rootPane,
                    "Debes seleccionar al menos un registro",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        if (!txtidtarifas.getText().equals("")) {
            int confirmacion = JOptionPane.showConfirmDialog(rootPane, "Estás seguro de Eliminar el registro?", "Confirmar", 2);

            if (confirmacion == 0) {
                ApiReglas func = new ApiReglas();
                Integer idtarifas = Integer.valueOf(txtid_reglas.getText());
                func.eliminar(idtarifas);
                mostrarReglas("");

            }

        }
    }//GEN-LAST:event_BtnEliminarReglasActionPerformed

    private void tablaReglasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablaReglasMouseClicked
        // TODO add your handling code here:
        BtnGuardarReglas.setText("Editar");
        BtnGuardarReglas.setBackground(Color.YELLOW);
        BtnEliminarReglas.setEnabled(true);
        accion = "editar";

        int fila = tablaReglas.rowAtPoint(evt.getPoint());

        txtid_reglas.setText(tablaReglas.getValueAt(fila, 0).toString());
        cboTipoCobro.setSelectedItem(tablaReglas.getValueAt(fila, 1).toString());
        cbotiposervicio.setSelectedItem(tablaReglas.getValueAt(fila, 2).toString());
        spnminutosgracia.setValue(Integer.valueOf(tablaReglas.getValueAt(fila, 3).toString()));
        spnminutosadicionales.setValue(Integer.valueOf(tablaReglas.getValueAt(fila, 4).toString()));
        spnHorasMax.setValue(Integer.valueOf(tablaReglas.getValueAt(fila, 5).toString()));
        chkGracia.setText(tablaReglas.getValueAt(fila, 6).toString());
        cboBloques.setSelectedItem(tablaReglas.getValueAt(fila, 7).toString());
        txtidEmpresa.setText(tablaReglas.getValueAt(fila, 8).toString());

    }//GEN-LAST:event_tablaReglasMouseClicked

    private void btnguardartsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnguardartsActionPerformed

//        if (txttipo_servicio.getText().length() == 0) {
//            JOptionPane.showConfirmDialog(rootPane, "Debes ingresar un tipo de servicios", "Advertencia", JOptionPane.WARNING_MESSAGE);
//            txttipo_servicio.requestFocus();
//            return;
//        }
//        Dtipo dts = new Dtipo();
//        Ftipo func = new Ftipo();
//
//        dts.setTipo_servicio(txttipo_servicio.getText());
//        dts.setTipo_convenio(txttipo_convenio.getText());
//        dts.setValor(txtvalor.getText().trim());
//
//        if (accion.equals("guardar")) {
//            if (func.insertar(dts)) {
//                JOptionPane.showMessageDialog(rootPane, "el empleado fue registrado satisfactoriamente");
//                mostrarts("");
//                habilitar();
//            }
//
//        } else if (accion.equals("editar")) {
//            dts.setIdtipo(Integer.parseInt(txtidtipo.getText()));
//
//            try {
//                if (func.editar(dts)) {
//                    JOptionPane.showMessageDialog(rootPane, "El empleado fue Editado satisfactoriamente");
//                    mostrarts("");
//                    habilitar();
//                    btnguardarts.setText("Guardar");
//                    accion = "guardar";
//                }
//            } catch (SQLException ex) {
//
//            }
//        }
    }//GEN-LAST:event_btnguardartsActionPerformed

    private void btnnuevotsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnnuevotsActionPerformed
        // TODO add your handling code here:
        habilitar();
        btnguardarts.setText("Guardar");
        accion = "guardar";
    }//GEN-LAST:event_btnnuevotsActionPerformed

    private void tablalistadotsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablalistadotsMouseClicked
        // TODO add your handling code here:
        btnguardarts.setText("Editar");
        btneliminarServicios.setEnabled(true);
        accion = "editar";

        int fila = tablalistadots.rowAtPoint(evt.getPoint());

        txtidtipo.setText(tablalistadots.getValueAt(fila, 0).toString());
        txttipo_servicio.setText(tablalistadots.getValueAt(fila, 1).toString());
        txttipo_convenio.setText(tablalistadots.getValueAt(fila, 2).toString());
        txtvalor.setText(tablalistadots.getValueAt(fila, 3).toString());
    }//GEN-LAST:event_tablalistadotsMouseClicked

    private void btneliminarServiciosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneliminarServiciosActionPerformed
        // TODO add your handling code here:
//        if (!txtidtipo.getText().equals("")) {
//            int confirmacion = JOptionPane.showConfirmDialog(rootPane, "Estás seguro de Eliminar el empleado?", "Confirmar", 2);
//
//            if (confirmacion == 0) {
//                Ftipo func = new Ftipo();
//                Dtipo dts = new Dtipo();
//
//                dts.setIdtipo(Integer.parseInt(txtidtipo.getText()));
//                func.eliminar(dts);
//                mostrarp();
//                inhabilitar();
//                habilitar();
//
//            }
//
//        }
    }//GEN-LAST:event_btneliminarServiciosActionPerformed

    private void btneliminar2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneliminar2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btneliminar2ActionPerformed

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> {
            new Javanzadop().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel AUDITORIAINGRESO;
    private javax.swing.JPanel AUDITORIASALIDA;
    private javax.swing.JPanel AuditoriaIngreso;
    private javax.swing.JPanel AuditoriaSalida;
    private javax.swing.JPanel BLOQUEOS;
    private javax.swing.JButton BtnEliminarReglas;
    private javax.swing.JButton BtnGuardarReglas;
    private javax.swing.JPanel COBERTURA;
    private javax.swing.JPanel COBERTURAS;
    private javax.swing.JPanel COPIASTURNOS;
    private javax.swing.JPanel EDITARFINTURNO;
    private javax.swing.JPanel EDITARTURNO;
    private javax.swing.JPanel EMPLEADOS;
    private javax.swing.JPanel JpanelServi;
    private javax.swing.JPanel REPORTEFECHA;
    private javax.swing.JPanel REPORTEPREPAGO;
    private javax.swing.JPanel REPORTETURNO;
    private javax.swing.JTable TablaPrepagos;
    private javax.swing.JPanel ZONAS;
    private javax.swing.JPanel ZONASBLOQUEOS;
    private javax.swing.JButton btnConsultar;
    private javax.swing.JButton btnEditarSalidaTurno;
    private javax.swing.JButton btnEliminarSalidaTurno;
    private javax.swing.JButton btnExcel;
    private javax.swing.JButton btnExcel1;
    private javax.swing.JButton btnGuardarp;
    private javax.swing.JButton btnImprimir;
    private javax.swing.JButton btnbuscar1;
    private javax.swing.JButton btnconsultar;
    private javax.swing.JButton btneditar;
    private javax.swing.JButton btneliminar;
    private javax.swing.JButton btneliminar1;
    private javax.swing.JButton btneliminar2;
    private javax.swing.JButton btneliminarServicios;
    private javax.swing.JButton btneliminarb;
    private javax.swing.JButton btneliminarinicioturno;
    private javax.swing.JButton btneliminart;
    private javax.swing.JButton btnguardarBQ;
    private javax.swing.JButton btnguardarb;
    private javax.swing.JButton btnguardart;
    private javax.swing.JButton btnguardarts;
    private javax.swing.JButton btnguardarz;
    private javax.swing.JButton btnnuevoBQ;
    private javax.swing.JButton btnnuevob;
    private javax.swing.JButton btnnuevot;
    private javax.swing.JButton btnnuevots;
    private javax.swing.JButton btnnuevoz;
    private javax.swing.JComboBox<String> cboBloques;
    private javax.swing.JComboBox<String> cboTipoCobro;
    private javax.swing.JComboBox cboacceso;
    private javax.swing.JComboBox<String> cbocalle;
    private javax.swing.JComboBox cboestado;
    private javax.swing.JComboBox<String> cboestadozona;
    private javax.swing.JComboBox<String> cbotipo_bloqueo;
    private javax.swing.JComboBox<String> cbotipo_bloqueo1;
    private javax.swing.JComboBox<String> cbotiposervicio;
    private javax.swing.JComboBox<String> cboturno1;
    private javax.swing.JComboBox<String> cboturno2;
    private javax.swing.JComboBox<String> cboturno3;
    private javax.swing.JCheckBox chkGracia;
    private javax.swing.JComboBox<String> comtipodocumento;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private com.toedter.calendar.JDateChooser jFechaEntrada;
    private com.toedter.calendar.JDateChooser jFechaSalida;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel50;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel52;
    private javax.swing.JLabel jLabel53;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel55;
    private javax.swing.JLabel jLabel56;
    private javax.swing.JLabel jLabel57;
    private javax.swing.JLabel jLabel58;
    private javax.swing.JLabel jLabel59;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel60;
    private javax.swing.JLabel jLabel61;
    private javax.swing.JLabel jLabel62;
    private javax.swing.JLabel jLabel63;
    private javax.swing.JLabel jLabel64;
    private javax.swing.JLabel jLabel65;
    private javax.swing.JLabel jLabel66;
    private javax.swing.JLabel jLabel67;
    private javax.swing.JLabel jLabel68;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel70;
    private javax.swing.JLabel jLabel71;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel74;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel76;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel87;
    private javax.swing.JLabel jLabel88;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel90;
    private javax.swing.JLabel jLabel91;
    private javax.swing.JLabel jLabel92;
    private javax.swing.JLabel jLabel93;
    private javax.swing.JLabel jLabel94;
    private javax.swing.JLabel jLabel95;
    private javax.swing.JLabel jLabel96;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane11;
    private javax.swing.JScrollPane jScrollPane12;
    private javax.swing.JScrollPane jScrollPane13;
    private javax.swing.JScrollPane jScrollPane14;
    private javax.swing.JScrollPane jScrollPane15;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator10;
    private javax.swing.JSeparator jSeparator11;
    private javax.swing.JSeparator jSeparator12;
    private javax.swing.JSeparator jSeparator13;
    private javax.swing.JSeparator jSeparator14;
    private javax.swing.JSeparator jSeparator16;
    private javax.swing.JSeparator jSeparator17;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator5;
    private javax.swing.JSeparator jSeparator6;
    private javax.swing.JSeparator jSeparator7;
    private javax.swing.JSeparator jSeparator8;
    private javax.swing.JSeparator jSeparator9;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JPanel jptabla_empleado;
    public static javax.swing.JLabel lblEmpleado;
    public static javax.swing.JLabel lblacceso;
    private javax.swing.JLabel lblarl;
    private javax.swing.JLabel lbleps;
    private javax.swing.JLabel lblregistrosBQ;
    private javax.swing.JLabel lblregistrosb;
    private javax.swing.JLabel lblregistrozona;
    private javax.swing.JLabel lbltotalregistro;
    private javax.swing.JLabel lbltotalregistroReglas;
    private javax.swing.JLabel lbltotalregistrop;
    private javax.swing.JLabel lbltotalregistrots;
    private javax.swing.JSpinner spnHorasMax;
    private javax.swing.JSpinner spnminutosadicionales;
    private javax.swing.JSpinner spnminutosgracia;
    private javax.swing.JTable tablaAuditoriaIngreso;
    private javax.swing.JTable tablaAuditoriaSalida;
    private javax.swing.JTable tablaReglas;
    private javax.swing.JTable tablalistadoBQ;
    private javax.swing.JTable tablalistadoCopiaTurno;
    private javax.swing.JTable tablalistadoP;
    private javax.swing.JTable tablalistadob;
    private javax.swing.JTable tablalistadoinfo;
    private javax.swing.JTable tablalistador;
    private javax.swing.JTable tablalistadot;
    private javax.swing.JTable tablalistadots;
    private javax.swing.JTable tablalistadozona;
    private javax.swing.JTable tableInicioTurno;
    private javax.swing.JTable tableSalidaTurno;
    private javax.swing.JTextField txtBuscar1;
    private javax.swing.JTextField txtBuscar2;
    private javax.swing.JTextField txtBuscar3;
    private javax.swing.JTextField txtBuscarAuditoria;
    private javax.swing.JTextField txtBuscarAuditoriaIngreso;
    private javax.swing.JTextField txtEmpresa;
    private javax.swing.JTextField txtIdFinTurno;
    private javax.swing.JTextField txtTurnos;
    private javax.swing.JTextField txtapellidos;
    private javax.swing.JTextField txtarl;
    private javax.swing.JTextField txtbasesalida;
    private javax.swing.JTextField txtbloqueo;
    private javax.swing.JTextField txtbloqueo1;
    private javax.swing.JTextField txtbuscar;
    private javax.swing.JTextField txtciudad;
    private javax.swing.JTextField txtdescuentorecibo;
    private javax.swing.JTextField txtdireccion;
    private javax.swing.JTextField txtdocumento;
    private javax.swing.JTextField txtefectivoliquidosalida;
    private javax.swing.JTextField txtefectivosalida;
    private javax.swing.JTextField txtemail;
    private javax.swing.JTextField txtempleado;
    private javax.swing.JTextField txtempleadosalida;
    private javax.swing.JTextField txteps;
    private javax.swing.JTextField txtestado;
    private javax.swing.JTextField txtestadosalida;
    private javax.swing.JTextField txtfechaingresosalida;
    private javax.swing.JTextField txtfechainicio;
    private javax.swing.JTextField txtfechasalidasalida;
    private javax.swing.JTextField txtidEmpresa;
    private javax.swing.JTextField txtid_reglas;
    private javax.swing.JTextField txtidbloqueo;
    private javax.swing.JTextField txtidbloqueo1;
    private javax.swing.JTextField txtidempleado;
    private javax.swing.JTextField txtidtarifas;
    private javax.swing.JTextField txtidtipo;
    private javax.swing.JTextField txtidturno;
    private javax.swing.JTextField txtidzona;
    private javax.swing.JTextField txtlogin;
    private javax.swing.JTextField txtnombres;
    private javax.swing.JTextField txtnumeroturno;
    private javax.swing.JTextField txtnumeroturnosalida;
    private javax.swing.JTextField txtnumerozona;
    private javax.swing.JTextField txtobservacionessalida;
    private javax.swing.JTextField txtotrosingresossalida;
    private javax.swing.JTextField txtpais;
    private javax.swing.JPasswordField txtpassword;
    private javax.swing.JTextField txtprecio12h;
    private javax.swing.JTextField txtpreciohoras;
    private javax.swing.JTextField txtrecibosalida;
    private javax.swing.JTextField txttarjetasalida;
    private javax.swing.JTextField txttelefono;
    private javax.swing.JTextField txttipo_convenio;
    private javax.swing.JTextField txttipo_servicio;
    private javax.swing.JTextField txttiposervicio;
    private javax.swing.JTextField txttipovehiculo;
    private javax.swing.JTextField txttotalabonossalida;
    private javax.swing.JTextField txttotalrecaudadosalida;
    private javax.swing.JTextField txttotalvehiculosalida;
    private javax.swing.JTextField txttrasnferenciasalida;
    private javax.swing.JTextField txtturno;
    private javax.swing.JTextField txtturnosalida;
    private javax.swing.JTextField txtvalor;
    // End of variables declaration//GEN-END:variables

}
