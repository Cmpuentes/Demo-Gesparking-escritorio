/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Logica;

import java.awt.Desktop;
import java.awt.HeadlessException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 *
 * @author Carlos Mario
 */
public class ExcelAuditSalida {

    public void exportarExcel(JTable tablalistado) {
        try {
            JFileChooser jFileChooser = new JFileChooser();
            jFileChooser.showSaveDialog(tablalistado);
            File saveFile = jFileChooser.getSelectedFile();
            if (saveFile != null) {
                saveFile = new File(saveFile.toString() + ".xlsx");
                FileOutputStream out;
                try (XSSFWorkbook wb = new XSSFWorkbook()) {
                    Sheet sheet = wb.createSheet("Reporte");
                    // Crear una fuente personalizada para el encabezado
                    XSSFFont fuenteEncabezado = wb.createFont();
                    fuenteEncabezado.setFontName("Arial");
                    fuenteEncabezado.setBold(true);
                    fuenteEncabezado.setFontHeightInPoints((short) 16);
                    fuenteEncabezado.setColor(IndexedColors.BLACK.getIndex());
                    // Crear un estilo para el encabezado
                    XSSFCellStyle estiloEncabezado = wb.createCellStyle();
                    estiloEncabezado.setFont(fuenteEncabezado);
                    estiloEncabezado.setFillForegroundColor(IndexedColors.WHITE.getIndex());
                    estiloEncabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                    estiloEncabezado.setAlignment(HorizontalAlignment.CENTER);
                    estiloEncabezado.setVerticalAlignment(VerticalAlignment.CENTER);
                    // Crear una fila para el encabezado
                    Row rowEncabezado = sheet.createRow(0);
                    rowEncabezado.setHeightInPoints(50); // Ajustar altura de la fila
                    Cell cellEncabezado = rowEncabezado.createCell(0);
                    cellEncabezado.setCellValue("SISTEMA GESNNOVA - PITS PARKING");
                    cellEncabezado.setCellStyle(estiloEncabezado);
                    // Fusionar celdas para el encabezado (toda la fila de las columnas)
                    sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, tablalistado.getColumnCount() - 1));
                    // Crear una fila para el subtítulo
                    Row rowSubtitulo = sheet.createRow(1);
                    rowSubtitulo.setHeightInPoints(30); // Ajustar altura de la fila
                    Cell cellSubtitulo = rowSubtitulo.createCell(0);
                    cellSubtitulo.setCellValue("AUDITORIA DE CAMBIOS EN SALIDAS");
                    cellSubtitulo.setCellStyle(estiloEncabezado);
                    // Combinar celdas para el subtítulo
                    sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, tablalistado.getColumnCount() - 1));
                    // Crear fila para los nombres de las columnas
                    Row rowCol = sheet.createRow(2);
                    // Crear una fuente personalizada para los títulos
                    XSSFFont fuenteTitulo = wb.createFont();
                    fuenteTitulo.setFontName("Arial");
                    fuenteTitulo.setBold(true);
                    fuenteTitulo.setFontHeightInPoints((short) 12);
                    fuenteTitulo.setColor(IndexedColors.BLACK.getIndex());
                    // Crear un estilo para los títulos de las columnas
                    XSSFCellStyle estiloTitulo = wb.createCellStyle();
                    estiloTitulo.setFont(fuenteTitulo);
                    estiloTitulo.setFillForegroundColor(IndexedColors.WHITE.getIndex());
                    estiloTitulo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                    estiloTitulo.setAlignment(HorizontalAlignment.CENTER);
                    estiloTitulo.setVerticalAlignment(VerticalAlignment.CENTER);
                    estiloTitulo.setBorderTop(BorderStyle.THIN);
                    estiloTitulo.setBorderBottom(BorderStyle.THIN);
                    estiloTitulo.setBorderLeft(BorderStyle.THIN);
                    estiloTitulo.setBorderRight(BorderStyle.THIN);
                    // Crear celdas para los títulos de las columnas
                    for (int i = 0; i < tablalistado.getColumnCount(); i++) {
                        Cell cell = rowCol.createCell(i);
                        cell.setCellValue(tablalistado.getColumnName(i));
                        cell.setCellStyle(estiloTitulo);
                    }   // Crear una fuente para los datos
                    XSSFFont fuenteDatos = wb.createFont();
                    fuenteDatos.setFontName("Calibri");
                    fuenteDatos.setFontHeightInPoints((short) 11);
                    // Crear un estilo para los datos
                    XSSFCellStyle estiloDatos = wb.createCellStyle();
                    estiloDatos.setFont(fuenteDatos);
                    estiloDatos.setBorderTop(BorderStyle.THIN);
                    estiloDatos.setBorderBottom(BorderStyle.THIN);
                    estiloDatos.setBorderLeft(BorderStyle.THIN);
                    estiloDatos.setBorderRight(BorderStyle.THIN);
                    estiloDatos.setAlignment(HorizontalAlignment.LEFT);
                    estiloDatos.setVerticalAlignment(VerticalAlignment.CENTER);
                    // Llenar los datos
                    for (int j = 0; j < tablalistado.getRowCount(); j++) {
                        Row row = sheet.createRow(j + 3); // +2 para dejar espacio para el encabezado y los títulos
                        for (int k = 0; k < tablalistado.getColumnCount(); k++) {
                            Cell cell = row.createCell(k);
                            if (tablalistado.getValueAt(j, k) != null) {
                                cell.setCellValue(tablalistado.getValueAt(j, k).toString());
                            }
                            cell.setCellStyle(estiloDatos);
                        }
                    }   // Ajustar automáticamente el ancho de las columnas
                    for (int i = 0; i < tablalistado.getColumnCount(); i++) {
                        sheet.autoSizeColumn(i);
                    }   // Guardar el archivo
                    out = new FileOutputStream(new File(saveFile.toString()));
                    wb.write(out);
                }
                out.close();
                openFile(saveFile.toString());
            } else {
                JOptionPane.showMessageDialog(null, "Error al generar el archivo Excel");
            }
        } catch (HeadlessException | IOException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    public void exportarExcelIngreso(JTable tablalistado) {
        try {
            JFileChooser jFileChooser = new JFileChooser();
            jFileChooser.showSaveDialog(tablalistado);
            File saveFile = jFileChooser.getSelectedFile();
            if (saveFile != null) {
                saveFile = new File(saveFile.toString() + ".xlsx");
                FileOutputStream out;
                try (XSSFWorkbook wb = new XSSFWorkbook()) {
                    Sheet sheet = wb.createSheet("Reporte");
                    // Crear una fuente personalizada para el encabezado
                    XSSFFont fuenteEncabezado = wb.createFont();
                    fuenteEncabezado.setFontName("Arial");
                    fuenteEncabezado.setBold(true);
                    fuenteEncabezado.setFontHeightInPoints((short) 16);
                    fuenteEncabezado.setColor(IndexedColors.BLACK.getIndex());
                    // Crear un estilo para el encabezado
                    XSSFCellStyle estiloEncabezado = wb.createCellStyle();
                    estiloEncabezado.setFont(fuenteEncabezado);
                    estiloEncabezado.setFillForegroundColor(IndexedColors.WHITE.getIndex());
                    estiloEncabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                    estiloEncabezado.setAlignment(HorizontalAlignment.CENTER);
                    estiloEncabezado.setVerticalAlignment(VerticalAlignment.CENTER);
                    // Crear una fila para el encabezado
                    Row rowEncabezado = sheet.createRow(0);
                    rowEncabezado.setHeightInPoints(50); // Ajustar altura de la fila
                    Cell cellEncabezado = rowEncabezado.createCell(0);
                    cellEncabezado.setCellValue("SISTEMA GESNNOVA - PITS PARKING");
                    cellEncabezado.setCellStyle(estiloEncabezado);
                    // Fusionar celdas para el encabezado (toda la fila de las columnas)
                    sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, tablalistado.getColumnCount() - 1));
                    // Crear una fila para el subtítulo
                    Row rowSubtitulo = sheet.createRow(1);
                    rowSubtitulo.setHeightInPoints(30); // Ajustar altura de la fila
                    Cell cellSubtitulo = rowSubtitulo.createCell(0);
                    cellSubtitulo.setCellValue("AUDITORIA DE CAMBIOS EN INGRESO");
                    cellSubtitulo.setCellStyle(estiloEncabezado);
                    // Combinar celdas para el subtítulo
                    sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, tablalistado.getColumnCount() - 1));
                    // Crear fila para los nombres de las columnas
                    Row rowCol = sheet.createRow(2);
                    // Crear una fuente personalizada para los títulos
                    XSSFFont fuenteTitulo = wb.createFont();
                    fuenteTitulo.setFontName("Arial");
                    fuenteTitulo.setBold(true);
                    fuenteTitulo.setFontHeightInPoints((short) 12);
                    fuenteTitulo.setColor(IndexedColors.BLACK.getIndex());
                    // Crear un estilo para los títulos de las columnas
                    XSSFCellStyle estiloTitulo = wb.createCellStyle();
                    estiloTitulo.setFont(fuenteTitulo);
                    estiloTitulo.setFillForegroundColor(IndexedColors.WHITE.getIndex());
                    estiloTitulo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                    estiloTitulo.setAlignment(HorizontalAlignment.CENTER);
                    estiloTitulo.setVerticalAlignment(VerticalAlignment.CENTER);
                    estiloTitulo.setBorderTop(BorderStyle.THIN);
                    estiloTitulo.setBorderBottom(BorderStyle.THIN);
                    estiloTitulo.setBorderLeft(BorderStyle.THIN);
                    estiloTitulo.setBorderRight(BorderStyle.THIN);
                    // Crear celdas para los títulos de las columnas
                    for (int i = 0; i < tablalistado.getColumnCount(); i++) {
                        Cell cell = rowCol.createCell(i);
                        cell.setCellValue(tablalistado.getColumnName(i));
                        cell.setCellStyle(estiloTitulo);
                    }   // Crear una fuente para los datos
                    XSSFFont fuenteDatos = wb.createFont();
                    fuenteDatos.setFontName("Calibri");
                    fuenteDatos.setFontHeightInPoints((short) 11);
                    // Crear un estilo para los datos
                    XSSFCellStyle estiloDatos = wb.createCellStyle();
                    estiloDatos.setFont(fuenteDatos);
                    estiloDatos.setBorderTop(BorderStyle.THIN);
                    estiloDatos.setBorderBottom(BorderStyle.THIN);
                    estiloDatos.setBorderLeft(BorderStyle.THIN);
                    estiloDatos.setBorderRight(BorderStyle.THIN);
                    estiloDatos.setAlignment(HorizontalAlignment.LEFT);
                    estiloDatos.setVerticalAlignment(VerticalAlignment.CENTER);
                    // Llenar los datos
                    for (int j = 0; j < tablalistado.getRowCount(); j++) {
                        Row row = sheet.createRow(j + 3); // +2 para dejar espacio para el encabezado y los títulos
                        for (int k = 0; k < tablalistado.getColumnCount(); k++) {
                            Cell cell = row.createCell(k);
                            if (tablalistado.getValueAt(j, k) != null) {
                                cell.setCellValue(tablalistado.getValueAt(j, k).toString());
                            }
                            cell.setCellStyle(estiloDatos);
                        }
                    }   // Ajustar automáticamente el ancho de las columnas
                    for (int i = 0; i < tablalistado.getColumnCount(); i++) {
                        sheet.autoSizeColumn(i);
                    }   // Guardar el archivo
                    out = new FileOutputStream(new File(saveFile.toString()));
                    wb.write(out);
                }
                out.close();
                openFile(saveFile.toString());
            } else {
                JOptionPane.showMessageDialog(null, "Error al generar el archivo Excel");
            }
        } catch (HeadlessException | IOException e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    public void openFile(String file) {
        try {
            File path = new File(file);
            Desktop.getDesktop().open(path);
        } catch (IOException ioe) {
            System.out.println(ioe);
        }

    }

}
