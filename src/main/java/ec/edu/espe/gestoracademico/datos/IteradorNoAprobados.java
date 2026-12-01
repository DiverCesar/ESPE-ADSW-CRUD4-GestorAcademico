package ec.edu.espe.gestoracademico.datos;

import ec.edu.espe.gestoracademico.modelo.Estudiante;
import java.util.List;
import java.util.NoSuchElementException;

// [PATRON: ITERATOR] Iterador concreto filtrado para estudiantes con estado "No aprobado"
public class IteradorNoAprobados implements IteradorEstudiantes {

    private final List<Estudiante> estudiantes;
    private int posicion;

    public IteradorNoAprobados(List<Estudiante> estudiantes) {
        this.estudiantes = List.copyOf(estudiantes);
        this.posicion = 0;
        avanzarAlSiguienteNoAprobado();
    }

    private void avanzarAlSiguienteNoAprobado() {
        while (posicion < estudiantes.size()
                && !Estudiante.ESTADO_NO_APROBADO.equals(estudiantes.get(posicion).getResultado())) {
            posicion++;
        }
    }

    // [PATRON: ITERATOR] Verifica si existe otro estudiante no aprobado disponible
    @Override
    public boolean tieneSiguiente() {
        return posicion < estudiantes.size();
    }

    // [PATRON: ITERATOR] Retorna el siguiente estudiante no aprobado y avanza el cursor
    @Override
    public Estudiante siguiente() {
        if (!tieneSiguiente()) {
            throw new NoSuchElementException("No hay mas estudiantes no aprobados en el iterador");
        }
        Estudiante actual = estudiantes.get(posicion++);
        avanzarAlSiguienteNoAprobado();
        return actual;
    }
}
