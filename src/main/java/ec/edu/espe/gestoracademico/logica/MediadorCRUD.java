package ec.edu.espe.gestoracademico.logica;

import ec.edu.espe.gestoracademico.datos.IteradorEstudiantes;
import ec.edu.espe.gestoracademico.modelo.Estudiante;
import ec.edu.espe.gestoracademico.presentacion.PanelBarraAcciones;
import ec.edu.espe.gestoracademico.presentacion.PanelFormularioEstudiante;
import ec.edu.espe.gestoracademico.presentacion.PanelTablaEstudiantes;
import ec.edu.espe.gestoracademico.presentacion.VentanaPrincipalGUI;
import ec.edu.espe.gestoracademico.reportes.GeneradorReportePDF;
import java.io.File;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

// [PATRON: MEDIATOR] Coordinador concreto entre la logica de negocio, las vistas y los reportes
public class MediadorCRUD implements MediadorAcademico {

    public static final String FILTRO_TODOS = "Todos";
    public static final String FILTRO_APROBADOS = "Aprobados";
    public static final String FILTRO_NO_APROBADOS = "No aprobados";
    private static final String NOMBRE_ARCHIVO_PDF = "Reporte_No_Aprobados_ESPE.pdf";

    private final ControlEstudiante controlEstudiante;
    private final GeneradorReportePDF generadorReportePDF;

    private PanelFormularioEstudiante panelFormulario;
    private PanelTablaEstudiantes panelTabla;
    private PanelBarraAcciones panelBarraAcciones;
    private VentanaPrincipalGUI ventanaPrincipal;

    private String filtroActual = FILTRO_TODOS;
    private String idSeleccionado;
    private String ultimoMensajeError;
    private String ultimoMensajeInfo;

    public MediadorCRUD(ControlEstudiante controlEstudiante, GeneradorReportePDF generadorReportePDF) {
        this.controlEstudiante = Objects.requireNonNull(controlEstudiante, "El control de estudiantes es obligatorio");
        this.generadorReportePDF = Objects.requireNonNull(generadorReportePDF, "El generador de PDF es obligatorio");
    }

    public void registrarComponentes(PanelFormularioEstudiante panelFormulario,
                                     PanelTablaEstudiantes panelTabla,
                                     PanelBarraAcciones panelBarraAcciones,
                                     VentanaPrincipalGUI ventanaPrincipal) {
        this.panelFormulario = panelFormulario;
        this.panelTabla = panelTabla;
        this.panelBarraAcciones = panelBarraAcciones;
        this.ventanaPrincipal = ventanaPrincipal;
    }

    public void inicializarVista() {
        refrescarTabla();
        actualizarEstadoBotones();
    }

    // [PATRON: MEDIATOR] Coordina validacion, registro y refresco de componentes
    @Override
    public void notificarGuardar() {
        if (panelFormulario == null) {
            return;
        }
        try {
            controlEstudiante.registrar(
                    panelFormulario.getIdTexto(),
                    panelFormulario.getApellidosTexto(),
                    panelFormulario.getNombresTexto(),
                    panelFormulario.getEmailTexto(),
                    panelFormulario.getNotaP1Texto(),
                    panelFormulario.getNotaP2Texto(),
                    panelFormulario.getNotaP3Texto()
            );
            idSeleccionado = null;
            panelFormulario.limpiar();
            refrescarTabla();
            actualizarEstadoBotones();
            ultimoMensajeError = null;
        } catch (IllegalArgumentException ex) {
            notificarError(ex.getMessage());
        }
    }

    // [PATRON: MEDIATOR] Coordina validacion y actualizacion del estudiante seleccionado
    @Override
    public void notificarActualizar() {
        if (panelFormulario == null || idSeleccionado == null) {
            return;
        }
        try {
            controlEstudiante.actualizar(
                    idSeleccionado,
                    panelFormulario.getApellidosTexto(),
                    panelFormulario.getNombresTexto(),
                    panelFormulario.getEmailTexto(),
                    panelFormulario.getNotaP1Texto(),
                    panelFormulario.getNotaP2Texto(),
                    panelFormulario.getNotaP3Texto()
            );
            idSeleccionado = null;
            panelFormulario.limpiar();
            if (panelTabla != null) {
                panelTabla.limpiarSeleccion();
            }
            refrescarTabla();
            actualizarEstadoBotones();
            ultimoMensajeError = null;
        } catch (IllegalArgumentException ex) {
            notificarError(ex.getMessage());
        }
    }

    // [PATRON: MEDIATOR] Coordina confirmacion y eliminacion del estudiante seleccionado
    @Override
    public void notificarEliminar() {
        if (idSeleccionado == null) {
            return;
        }
        Optional<Estudiante> encontrado = controlEstudiante.buscarPorId(idSeleccionado);
        if (encontrado.isEmpty()) {
            notificarLimpiar();
            return;
        }
        Estudiante est = encontrado.get();
        if (ventanaPrincipal != null && !ventanaPrincipal.confirmarEliminacion(est.getId(), est.getNombreCompleto())) {
            return;
        }
        try {
            controlEstudiante.eliminar(est.getId());
            idSeleccionado = null;
            if (panelFormulario != null) {
                panelFormulario.limpiar();
            }
            if (panelTabla != null) {
                panelTabla.limpiarSeleccion();
            }
            refrescarTabla();
            actualizarEstadoBotones();
            ultimoMensajeError = null;
        } catch (IllegalArgumentException ex) {
            notificarError(ex.getMessage());
        }
    }

    // [PATRON: MEDIATOR] Coordina carga en formulario al seleccionar una fila de la tabla
    @Override
    public void notificarSeleccionTabla(String id) {
        if (id == null || id.isBlank()) {
            return;
        }
        Optional<Estudiante> encontrado = controlEstudiante.buscarPorId(id);
        if (encontrado.isPresent()) {
            this.idSeleccionado = encontrado.get().getId();
            if (panelFormulario != null) {
                panelFormulario.cargarEstudiante(encontrado.get());
            }
            actualizarEstadoBotones();
        }
    }

    // [PATRON: MEDIATOR] Coordina cambio de filtro consumiendo el iterador adecuado
    @Override
    public void notificarCambioFiltro(String filtro) {
        this.filtroActual = (filtro == null || filtro.isBlank()) ? FILTRO_TODOS : filtro;
        refrescarTabla();
    }

    // [PATRON: MEDIATOR] Coordina limpieza de formulario y seleccion activa
    @Override
    public void notificarLimpiar() {
        this.idSeleccionado = null;
        if (panelFormulario != null) {
            panelFormulario.limpiar();
        }
        if (panelTabla != null) {
            panelTabla.limpiarSeleccion();
        }
        actualizarEstadoBotones();
    }

    // [PATRON: MEDIATOR] Coordina validacion previa y exportacion del reporte PDF
    @Override
    public void notificarExportarPdfNoAprobados() {
        if (controlEstudiante.cantidadNoAprobados() == 0) {
            notificarInfo("No existen estudiantes no aprobados para exportar.");
            return;
        }
        if (ventanaPrincipal == null) {
            return;
        }
        File destino = ventanaPrincipal.seleccionarArchivoPdf(NOMBRE_ARCHIVO_PDF);
        if (destino == null) {
            return;
        }
        exportarPdfEnArchivo(destino);
    }

    public int exportarPdfEnArchivo(File destino) {
        try {
            int exportados = generadorReportePDF.generarReporteNoAprobados(
                    destino,
                    controlEstudiante.getColeccion(),
                    controlEstudiante.cantidadTotal()
            );
            notificarInfo("Reporte PDF generado correctamente (" + exportados + " no aprobados).");
            return exportados;
        } catch (IllegalStateException | IOException ex) {
            notificarError(ex.getMessage());
            return 0;
        }
    }

    private void refrescarTabla() {
        if (panelTabla == null) {
            return;
        }
        // [PATRON: ITERATOR] Selecciona el iterador segun el filtro solicitado
        IteradorEstudiantes iterador = FILTRO_NO_APROBADOS.equals(filtroActual)
                ? controlEstudiante.obtenerIteradorNoAprobados()
                : controlEstudiante.obtenerIteradorTodos();
        panelTabla.actualizarTabla(iterador, filtroActual);
    }

    private void actualizarEstadoBotones() {
        if (panelBarraAcciones != null) {
            panelBarraAcciones.actualizarEstadoAcciones(
                    idSeleccionado != null,
                    controlEstudiante.cantidadNoAprobados() > 0
            );
        }
    }

    private void notificarError(String mensaje) {
        this.ultimoMensajeError = mensaje;
        if (ventanaPrincipal != null) {
            ventanaPrincipal.mostrarError(mensaje);
        }
    }

    private void notificarInfo(String mensaje) {
        this.ultimoMensajeInfo = mensaje;
        if (ventanaPrincipal != null) {
            ventanaPrincipal.mostrarInfo(mensaje);
        }
    }

    public String getFiltroActual() {
        return filtroActual;
    }

    public String getIdSeleccionado() {
        return idSeleccionado;
    }

    public String getUltimoMensajeError() {
        return ultimoMensajeError;
    }

    public String getUltimoMensajeInfo() {
        return ultimoMensajeInfo;
    }
}
