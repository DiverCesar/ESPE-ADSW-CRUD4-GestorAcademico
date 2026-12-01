package ec.edu.espe.gestoracademico;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.edu.espe.gestoracademico.datos.RepositorioEstudiante;
import ec.edu.espe.gestoracademico.logica.ControlEstudiante;
import ec.edu.espe.gestoracademico.modelo.Estudiante;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ControlEstudianteTest {

    private RepositorioEstudiante repositorio;
    private ControlEstudiante control;

    @BeforeEach
    void configurar() {
        repositorio = new RepositorioEstudiante();
        control = new ControlEstudiante(repositorio);
    }

    @Test
    void repositorioIniciaSinDatosPrecargados() {
        assertEquals(0, control.cantidadTotal());
        assertEquals(0, control.cantidadNoAprobados());
    }

    @Test
    void registraYNormalizaEstudianteAprobadoConComaDecimal() {
        Estudiante est = control.registrar(
                " l00412345 ",
                "  Galarza   Villalva ",
                "  César   Luis ",
                " CLGALARZA@ESPE.EDU.EC ",
                "14,00",
                "15.50",
                "16.00"
        );

        assertEquals("L00412345", est.getId());
        assertEquals("Galarza Villalva", est.getApellidos());
        assertEquals("César Luis", est.getNombres());
        assertEquals("clgalarza@espe.edu.ec", est.getEmail());
        assertEquals(15.17, est.getPromedio());
        assertEquals(Estudiante.ESTADO_APROBADO, est.getResultado());
    }

    @Test
    void aplicaCorteExactoReglamentarioEspe14Sobre20() {
        Estudiante justoAprobado = control.registrar(
                "L00000001", "Pérez", "Ana", "aperez@espe.edu.ec", 14.00, 14.00, 14.00);
        Estudiante justoNoAprobado = control.registrar(
                "L00000002", "López", "Juan", "jlopez@espe.edu.ec", 13.99, 14.00, 14.00);

        assertEquals(14.00, justoAprobado.getPromedio());
        assertEquals(Estudiante.ESTADO_APROBADO, justoAprobado.getResultado());

        assertEquals(14.00, Estudiante.calcularPromedio(14.00, 14.00, 14.00));
        assertEquals(13.99, Estudiante.calcularPromedio(13.99, 13.99, 13.99));
        assertEquals(14.00, justoNoAprobado.getPromedio());

        Estudiante reprobado = control.registrar(
                "L00000003", "Mora", "Luis", "lmora@espe.edu.ec", 13.99, 13.99, 14.00);
        assertEquals(13.99, reprobado.getPromedio());
        assertEquals(Estudiante.ESTADO_NO_APROBADO, reprobado.getResultado());
    }

    @Test
    void rechazaIdInvalidoYDuplicadoSinDistinguirMayusculas() {
        assertThrows(IllegalArgumentException.class, () ->
                control.registrar("A00412345", "Vera", "Carlos", "cvera@espe.edu.ec", 15, 15, 15));
        assertThrows(IllegalArgumentException.class, () ->
                control.registrar("L004123", "Vera", "Carlos", "cvera@espe.edu.ec", 15, 15, 15));

        control.registrar("L00412345", "Vera", "Carlos", "cvera@espe.edu.ec", 15, 15, 15);
        assertThrows(IllegalArgumentException.class, () ->
                control.registrar("l00412345", "Otro", "Nombre", "otro@espe.edu.ec", 16, 16, 16));
    }

    @Test
    void rechazaCorreoNoInstitucionalYDuplicado() {
        assertThrows(IllegalArgumentException.class, () ->
                control.registrar("L00111111", "Ruiz", "María", "mruiz@gmail.com", 15, 15, 15));

        control.registrar("L00111111", "Ruiz", "María", "mruiz@espe.edu.ec", 15, 15, 15);
        assertThrows(IllegalArgumentException.class, () ->
                control.registrar("L00222222", "Ruiz", "Mario", "MRUIZ@espe.edu.ec", 15, 15, 15));
    }

    @Test
    void rechazaNombresConDigitosONotasFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () ->
                control.registrar("L00111111", "Ruiz1", "María", "mruiz@espe.edu.ec", 15, 15, 15));
        assertThrows(IllegalArgumentException.class, () ->
                control.registrar("L00111111", "A", "María", "mruiz@espe.edu.ec", 15, 15, 15));
        assertThrows(IllegalArgumentException.class, () ->
                control.registrar("L00111111", "Ruiz", "María", "mruiz@espe.edu.ec", -0.1, 15, 15));
        assertThrows(IllegalArgumentException.class, () ->
                control.registrar("L00111111", "Ruiz", "María", "mruiz@espe.edu.ec", 15, 20.01, 15));
        assertThrows(IllegalArgumentException.class, () ->
                control.registrar("L00111111", "Ruiz", "María", "mruiz@espe.edu.ec", "15d", "15", "15"));
    }

    @Test
    void actualizaYEliminaEstudianteRecalculandoEstado() {
        control.registrar("L00333333", "Díaz", "Sofía", "sdiaz@espe.edu.ec", 10, 11, 12);
        Estudiante actualizado = control.actualizar(
                "L00333333", "Díaz Mena", "Sofía Belén", "sdiaz@espe.edu.ec", 16, 17, 18);

        assertEquals(17.00, actualizado.getPromedio());
        assertEquals(Estudiante.ESTADO_APROBADO, actualizado.getResultado());

        control.eliminar("L00333333");
        assertTrue(control.buscarPorId("L00333333").isEmpty());
        assertEquals(0, control.cantidadTotal());
    }
}
