package ec.edu.espe.gestoracademico.logica;

// [PATRON: MEDIATOR] Interfaz del mediador para desacoplar vistas, logica y reportes
public interface MediadorAcademico {

    void notificarGuardar();

    void notificarActualizar();

    void notificarEliminar();

    void notificarSeleccionTabla(String id);

    void notificarCambioFiltro(String filtro);

    void notificarLimpiar();

    void notificarExportarPdfNoAprobados();
}
