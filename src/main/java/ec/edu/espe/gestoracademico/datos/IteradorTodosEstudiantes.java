package ec.edu.espe.gestoracademico.datos;

import ec.edu.espe.gestoracademico.modelo.Estudiante;
import java.util.List;
import java.util.NoSuchElementException;

// [PATRON: ITERATOR] Iterador concreto para recorrido secuencial completo
public class IteradorTodosEstudiantes implements IteradorEstudiantes {

    private final List<Estudiante> estudiantes;
    private int posicion;

    public IteradorTodosEstudiantes(List<Estudiante> estudiantes) {
        this.estudiantes = List.copyOf(estudiantes);
        this.posicion = 0;
    }

    // [PATRON: ITERATOR] Verifica si quedan elementos en el recorrido completo
    @Override
    public boolean tieneSiguiente() {
        return posicion < estudiantes.size();
    }

    // [PATRON: ITERATOR] Retorna el siguiente estudiante de la coleccion
    @Override
    public Estudiante siguiente() {
        if (!tieneSiguiente()) {
            throw new NoSuchElementException("No hay mas estudiantes en el iterador");
        }
        return estudiantes.get(posicion++);
    }
}
