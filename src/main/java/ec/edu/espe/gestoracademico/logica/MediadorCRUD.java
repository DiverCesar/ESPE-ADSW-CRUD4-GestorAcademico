package ec.edu.espe.gestoracademico.logica;

import java.util.Objects;

// [PATRON: MEDIATOR] Coordinador concreto entre la logica de negocio y los colegas de presentacion
public class MediadorCRUD implements MediadorAcademico {

    public static final String FILTRO_TODOS = "Todos";
    public static final String FILTRO_APROBADOS = "Aprobados";
    public static final String FILTRO_NO_APROBADOS = "No aprobados";

    private final ControlEstudiante controlEstudiante;
    private String filtroActual = FILTRO_TODOS;
    private String idSeleccionado;

    public MediadorCRUD(ControlEstudiante controlEstudiante) {
        this.controlEstudiante = Objects.requireNonNull(controlEstudiante, "El control de estudiantes es obligatorio");
    }

    // [PATRON: MEDIATOR] Coordina el registro de un nuevo estudiante
    @Override
    public void notificarGuardar() {
    }

    // [PATRON: MEDIATOR] Coordina la actualizacion del estudiante seleccionado
    @Override
    public void notificarActualizar() {
    }

    // [PATRON: MEDIATOR] Coordina la eliminacion del estudiante seleccionado
    @Override
    public void notificarEliminar() {
    }

    // [PATRON: MEDIATOR] Coordina la seleccion de una fila en la tabla
    @Override
    public void notificarSeleccionTabla(String id) {
        this.idSeleccionado = id;
    }

    // [PATRON: MEDIATOR] Coordina el cambio de filtro de visualizacion
    @Override
    public void notificarCambioFiltro(String filtro) {
        this.filtroActual = (filtro == null || filtro.isBlank()) ? FILTRO_TODOS : filtro;
    }

    // [PATRON: MEDIATOR] Coordina el reinicio del formulario y la seleccion activa
    @Override
    public void notificarLimpiar() {
        this.idSeleccionado = null;
    }

    // [PATRON: MEDIATOR] Coordina la generacion del reporte PDF de estudiantes no aprobados
    @Override
    public void notificarExportarPdfNoAprobados() {
    }

    public ControlEstudiante getControlEstudiante() {
        return controlEstudiante;
    }

    public String getFiltroActual() {
        return filtroActual;
    }

    public String getIdSeleccionado() {
        return idSeleccionado;
    }
}
