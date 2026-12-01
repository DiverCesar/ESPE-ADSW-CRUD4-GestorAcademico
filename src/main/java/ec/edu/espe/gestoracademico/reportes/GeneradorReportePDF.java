package ec.edu.espe.gestoracademico.reportes;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import ec.edu.espe.gestoracademico.datos.ColeccionEstudiantes;
import ec.edu.espe.gestoracademico.datos.IteradorEstudiantes;
import ec.edu.espe.gestoracademico.modelo.Estudiante;
import ec.edu.espe.gestoracademico.presentacion.EstiloEstadoFlyweight;
import ec.edu.espe.gestoracademico.presentacion.FabricaEstilosEstadoFlyweight;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

public class GeneradorReportePDF {

    private static final Color VERDE_ESPE = Color.decode("#005A32");
    private static final Color FONDO_ALTERNO = Color.decode("#F8FAFC");
    private static final Color BORDE_SUTIL = Color.decode("#E2E8F0");
    private static final Color TEXTO_PRINCIPAL = Color.decode("#1E293B");
    private static final Color TEXTO_SECUNDARIO = Color.decode("#64748B");

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final FabricaEstilosEstadoFlyweight fabricaEstilos;

    public GeneradorReportePDF(FabricaEstilosEstadoFlyweight fabricaEstilos) {
        this.fabricaEstilos = Objects.requireNonNull(fabricaEstilos, "La fabrica de estilos es obligatoria");
    }

    public int generarReporteNoAprobados(File archivoDestino, ColeccionEstudiantes coleccion,
                                         int totalRegistrados) throws IOException {
        Objects.requireNonNull(archivoDestino, "El archivo de destino es obligatorio");
        Objects.requireNonNull(coleccion, "La coleccion de estudiantes es obligatoria");

        // [PATRON: ITERATOR] Recorrido exclusivo de estudiantes no aprobados mediante IteradorEstudiantes
        IteradorEstudiantes iterador = coleccion.crearIteradorNoAprobados();
        if (!iterador.tieneSiguiente()) {
            throw new IllegalStateException("No existen estudiantes no aprobados para generar el reporte.");
        }

        // [PATRON: FLYWEIGHT] Obtencion del estilo compartido para celdas de estado no aprobado
        EstiloEstadoFlyweight estiloNoAprobado = fabricaEstilos.obtenerEstilo(Estudiante.ESTADO_NO_APROBADO);

        Document documento = new Document(PageSize.A4.rotate(), 28, 28, 28, 28);
        int totalNoAprobados = 0;

        try (FileOutputStream salida = new FileOutputStream(archivoDestino)) {
            PdfWriter.getInstance(documento, salida);
            documento.open();
            try {
                agregarEncabezadoInstitucional(documento);

                PdfPTable tabla = crearTablaReporte();
                boolean filaAlterna = false;

                while (iterador.tieneSiguiente()) {
                    Estudiante estudiante = iterador.siguiente();
                    Color fondoFila = filaAlterna ? FONDO_ALTERNO : Color.WHITE;
                    agregarFilaEstudiante(tabla, estudiante, fondoFila, estiloNoAprobado);
                    filaAlterna = !filaAlterna;
                    totalNoAprobados++;
                }

                documento.add(tabla);
                agregarPieResumen(documento, totalRegistrados, totalNoAprobados);
            } finally {
                if (documento.isOpen()) {
                    documento.close();
                }
            }
        } catch (DocumentException ex) {
            throw new IOException("No se pudo construir el documento PDF: " + ex.getMessage(), ex);
        }

        return totalNoAprobados;
    }

    private void agregarEncabezadoInstitucional(Document documento) throws DocumentException {
        PdfPTable franja = new PdfPTable(1);
        franja.setWidthPercentage(100);
        franja.setSpacingAfter(10f);

        Font fuenteTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, Color.WHITE);
        Font fuenteSubtitulo = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(220, 252, 231));

        PdfPCell celda = new PdfPCell();
        celda.setBackgroundColor(VERDE_ESPE);
        celda.setBorder(Rectangle.NO_BORDER);
        celda.setPaddingTop(12f);
        celda.setPaddingBottom(12f);
        celda.setPaddingLeft(14f);
        celda.setPaddingRight(14f);

        Paragraph titulo = new Paragraph(
                "UNIVERSIDAD DE LAS FUERZAS ARMADAS ESPE — REPORTE DE ESTUDIANTES NO APROBADOS",
                fuenteTitulo
        );
        titulo.setSpacingAfter(4f);

        Paragraph fecha = new Paragraph(
                "Fecha y hora de emisión: " + LocalDateTime.now().format(FORMATO_FECHA),
                fuenteSubtitulo
        );

        celda.addElement(titulo);
        celda.addElement(fecha);
        franja.addCell(celda);
        documento.add(franja);
    }

    private PdfPTable crearTablaReporte() throws DocumentException {
        PdfPTable tabla = new PdfPTable(new float[]{1.2f, 2.7f, 2.8f, 0.8f, 0.8f, 0.8f, 1.0f, 1.4f});
        tabla.setWidthPercentage(100);
        tabla.setHeaderRows(1);
        tabla.setSpacingAfter(12f);

        String[] encabezados = {
                "ID", "Apellidos y Nombres", "Correo Institucional",
                "P1", "P2", "P3", "Promedio", "Resultado"
        };
        Font fuenteHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);

        for (int i = 0; i < encabezados.length; i++) {
            PdfPCell celda = new PdfPCell(new Phrase(encabezados[i], fuenteHeader));
            celda.setBackgroundColor(VERDE_ESPE);
            celda.setBorderColor(VERDE_ESPE);
            celda.setPadding(7f);
            celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
            celda.setHorizontalAlignment(i >= 3 && i <= 7 ? Element.ALIGN_CENTER : Element.ALIGN_LEFT);
            tabla.addCell(celda);
        }
        return tabla;
    }

    private void agregarFilaEstudiante(PdfPTable tabla, Estudiante estudiante, Color fondoFila,
                                       EstiloEstadoFlyweight estiloEstado) {
        Font fuenteDato = FontFactory.getFont(FontFactory.HELVETICA, 9, TEXTO_PRINCIPAL);
        Font fuentePromedio = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, TEXTO_PRINCIPAL);
        Font fuenteEstado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, estiloEstado.getColorTexto());

        tabla.addCell(crearCeldaDato(estudiante.getId(), fuenteDato, fondoFila, Element.ALIGN_LEFT));
        tabla.addCell(crearCeldaDato(estudiante.getNombreCompleto(), fuenteDato, fondoFila, Element.ALIGN_LEFT));
        tabla.addCell(crearCeldaDato(estudiante.getEmail(), fuenteDato, fondoFila, Element.ALIGN_LEFT));
        tabla.addCell(crearCeldaDato(formatearNota(estudiante.getNotaP1()), fuenteDato, fondoFila, Element.ALIGN_CENTER));
        tabla.addCell(crearCeldaDato(formatearNota(estudiante.getNotaP2()), fuenteDato, fondoFila, Element.ALIGN_CENTER));
        tabla.addCell(crearCeldaDato(formatearNota(estudiante.getNotaP3()), fuenteDato, fondoFila, Element.ALIGN_CENTER));
        tabla.addCell(crearCeldaDato(formatearNota(estudiante.getPromedio()), fuentePromedio, fondoFila, Element.ALIGN_CENTER));

        PdfPCell celdaResultado = new PdfPCell(new Phrase(estiloEstado.getEtiqueta(), fuenteEstado));
        celdaResultado.setBackgroundColor(estiloEstado.getColorFondo());
        celdaResultado.setBorderColor(estiloEstado.getColorBorde());
        celdaResultado.setPadding(6f);
        celdaResultado.setHorizontalAlignment(Element.ALIGN_CENTER);
        celdaResultado.setVerticalAlignment(Element.ALIGN_MIDDLE);
        tabla.addCell(celdaResultado);
    }

    private PdfPCell crearCeldaDato(String texto, Font fuente, Color fondo, int alineacion) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fuente));
        celda.setBackgroundColor(fondo);
        celda.setBorderColor(BORDE_SUTIL);
        celda.setPadding(6f);
        celda.setHorizontalAlignment(alineacion);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return celda;
    }

    private void agregarPieResumen(Document documento, int totalRegistrados, int totalNoAprobados)
            throws DocumentException {
        PdfPTable resumen = new PdfPTable(3);
        resumen.setWidthPercentage(100);

        Font fuenteEtiqueta = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, TEXTO_SECUNDARIO);
        Font fuenteValor = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, TEXTO_PRINCIPAL);

        resumen.addCell(crearCeldaResumen("Total de estudiantes registrados",
                String.valueOf(totalRegistrados), fuenteEtiqueta, fuenteValor));
        resumen.addCell(crearCeldaResumen("Total de estudiantes no aprobados",
                String.valueOf(totalNoAprobados), fuenteEtiqueta, fuenteValor));
        resumen.addCell(crearCeldaResumen("Nota mínima reglamentaria ESPE",
                String.format(Locale.US, "%.2f / 20.00", Estudiante.NOTA_MINIMA_APROBACION),
                fuenteEtiqueta, fuenteValor));

        documento.add(resumen);
    }

    private PdfPCell crearCeldaResumen(String etiqueta, String valor, Font fuenteEtiqueta, Font fuenteValor) {
        PdfPCell celda = new PdfPCell();
        celda.setBackgroundColor(FONDO_ALTERNO);
        celda.setBorderColor(BORDE_SUTIL);
        celda.setPadding(8f);

        Paragraph pEtiqueta = new Paragraph(etiqueta, fuenteEtiqueta);
        pEtiqueta.setSpacingAfter(2f);
        Paragraph pValor = new Paragraph(valor, fuenteValor);

        celda.addElement(pEtiqueta);
        celda.addElement(pValor);
        return celda;
    }

    private String formatearNota(double nota) {
        return String.format(Locale.US, "%.2f", nota);
    }
}
