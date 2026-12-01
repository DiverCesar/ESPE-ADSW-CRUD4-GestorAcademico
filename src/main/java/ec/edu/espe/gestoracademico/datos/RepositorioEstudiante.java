package ec.edu.espe.gestoracademico.datos;

import ec.edu.espe.gestoracademico.modelo.Estudiante;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// [PATRON: ITERATOR] Agregado concreto que expone recorridos mediante iteradores
public class RepositorioEstudiante implements ColeccionEstudiantes {

    private final List<Estudiante> estudiantes = new ArrayList<>();

    public void agregar(Estudiante estudiante) {
        estudiantes.add(estudiante);
    }

    public boolean actualizar(Estudiante actualizado) {
        for (int i = 0; i < estudiantes.size(); i++) {
            if (estudiantes.get(i).getId().equalsIgnoreCase(actualizado.getId())) {
                estudiantes.set(i, actualizado);
                return true;
            }
        }
        return false;
    }

    public boolean eliminarPorId(String id) {
        return estudiantes.removeIf(e -> e.getId().equalsIgnoreCase(id));
    }

    public Optional<Estudiante> buscarPorId(String id) {
        for (Estudiante estudiante : estudiantes) {
            if (estudiante.getId().equalsIgnoreCase(id)) {
                return Optional.of(estudiante);
            }
        }
        return Optional.empty();
    }

    public boolean existeId(String id) {
        return buscarPorId(id).isPresent();
    }

    public boolean existeEmail(String email, String idExcluido) {
        for (Estudiante estudiante : estudiantes) {
            boolean mismoEmail = estudiante.getEmail().equalsIgnoreCase(email);
            boolean esExcluido = idExcluido != null && estudiante.getId().equalsIgnoreCase(idExcluido);
            if (mismoEmail && !esExcluido) {
                return true;
            }
        }
        return false;
    }

    public int cantidadTotal() {
        return estudiantes.size();
    }

    // [PATRON: ITERATOR] Fabrica el iterador secuencial de todos los estudiantes
    @Override
    public IteradorEstudiantes crearIteradorTodos() {
        return new IteradorTodosEstudiantes(estudiantes);
    }

    // [PATRON: ITERATOR] Fabrica el iterador filtrado de estudiantes no aprobados
    @Override
    public IteradorEstudiantes crearIteradorNoAprobados() {
        return new IteradorNoAprobados(estudiantes);
    }
}
