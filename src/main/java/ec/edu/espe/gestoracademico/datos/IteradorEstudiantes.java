package ec.edu.espe.gestoracademico.datos;

import ec.edu.espe.gestoracademico.modelo.Estudiante;

// [PATRON: ITERATOR] Interfaz del iterador para recorrer estudiantes sin exponer la coleccion interna
public interface IteradorEstudiantes {

    boolean tieneSiguiente();

    Estudiante siguiente();
}
