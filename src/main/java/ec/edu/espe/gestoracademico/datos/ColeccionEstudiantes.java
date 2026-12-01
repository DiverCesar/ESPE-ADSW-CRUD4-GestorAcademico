package ec.edu.espe.gestoracademico.datos;

// [PATRON: ITERATOR] Interfaz agregado que fabrica iteradores de estudiantes
public interface ColeccionEstudiantes {

    IteradorEstudiantes crearIteradorTodos();

    IteradorEstudiantes crearIteradorNoAprobados();
}
