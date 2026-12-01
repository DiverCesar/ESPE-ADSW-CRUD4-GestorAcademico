package ec.edu.espe.gestoracademico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.espe.gestoracademico.datos.IteradorEstudiantes;
import ec.edu.espe.gestoracademico.datos.RepositorioEstudiante;
import ec.edu.espe.gestoracademico.modelo.Estudiante;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class IteradorEstudiantesTest {

    @Test
    void recorreTodosYFiltraSoloNoAprobados() {
        RepositorioEstudiante repo = new RepositorioEstudiante();
        repo.agregar(new Estudiante("L00000001", "Arias", "Juan", "jarias@espe.edu.ec", 16, 17, 18));
        repo.agregar(new Estudiante("L00000002", "Brito", "Ana", "abrito@espe.edu.ec", 10, 12, 11));
        repo.agregar(new Estudiante("L00000003", "Cárdenas", "Luis", "lcardenas@espe.edu.ec", 14, 14, 14));
        repo.agregar(new Estudiante("L00000004", "Díaz", "Rosa", "rdiaz@espe.edu.ec", 13.5, 13.5, 13.5));

        IteradorEstudiantes iterTodos = repo.crearIteradorTodos();
        List<String> idsTodos = new ArrayList<>();
        while (iterTodos.tieneSiguiente()) {
            idsTodos.add(iterTodos.siguiente().getId());
        }
        assertEquals(List.of("L00000001", "L00000002", "L00000003", "L00000004"), idsTodos);
        assertThrows(NoSuchElementException.class, iterTodos::siguiente);

        IteradorEstudiantes iterNoAprobados = repo.crearIteradorNoAprobados();
        List<String> idsNoAprobados = new ArrayList<>();
        while (iterNoAprobados.tieneSiguiente()) {
            idsNoAprobados.add(iterNoAprobados.siguiente().getId());
        }
        assertEquals(List.of("L00000002", "L00000004"), idsNoAprobados);
        assertFalse(iterNoAprobados.tieneSiguiente());
        assertThrows(NoSuchElementException.class, iterNoAprobados::siguiente);
    }

    @Test
    void soportaMilRegistrosManteniendoConteoExactoDeNoAprobados() {
        RepositorioEstudiante repo = new RepositorioEstudiante();
        for (int i = 0; i < 1000; i++) {
            String id = String.format("L%08d", i + 1);
            double nota = (i % 2 == 0) ? 16.0 : 11.0;
            repo.agregar(new Estudiante(id, "Apellido", "Nombre", "est" + i + "@espe.edu.ec", nota, nota, nota));
        }

        int total = 0;
        IteradorEstudiantes todos = repo.crearIteradorTodos();
        while (todos.tieneSiguiente()) {
            todos.siguiente();
            total++;
        }

        int noAprobados = 0;
        IteradorEstudiantes reprobados = repo.crearIteradorNoAprobados();
        while (reprobados.tieneSiguiente()) {
            Estudiante est = reprobados.siguiente();
            assertTrue(est.getPromedio() < 14.0);
            noAprobados++;
        }

        assertEquals(1000, total);
        assertEquals(500, noAprobados);
    }
}
