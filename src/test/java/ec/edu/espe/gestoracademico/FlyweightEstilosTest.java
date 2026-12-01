package ec.edu.espe.gestoracademico;

import ec.edu.espe.gestoracademico.modelo.Estudiante;
import ec.edu.espe.gestoracademico.presentacion.EstiloEstadoFlyweight;
import ec.edu.espe.gestoracademico.presentacion.FabricaEstilosEstadoFlyweight;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlyweightEstilosTest {

    @Test
    void reutilizaUnicamenteDosInstanciasTrasMilConsultas() {
        FabricaEstilosEstadoFlyweight fabrica = new FabricaEstilosEstadoFlyweight();

        EstiloEstadoFlyweight baseAprobado = fabrica.obtenerEstilo(Estudiante.ESTADO_APROBADO);
        EstiloEstadoFlyweight baseNoAprobado = fabrica.obtenerEstilo(Estudiante.ESTADO_NO_APROBADO);

        assertNotSame(baseAprobado, baseNoAprobado);

        for (int i = 0; i < 1000; i++) {
            String estado = (i % 2 == 0) ? Estudiante.ESTADO_APROBADO : Estudiante.ESTADO_NO_APROBADO;
            EstiloEstadoFlyweight obtenido = fabrica.obtenerEstilo(estado);
            if (i % 2 == 0) {
                assertSame(baseAprobado, obtenido);
            } else {
                assertSame(baseNoAprobado, obtenido);
            }
        }

        assertEquals(2, fabrica.cantidadEstilosEnCache());
        assertEquals("#DCFCE7", baseAprobado.getColorFondoHex());
        assertEquals("#166534", baseAprobado.getColorTextoHex());
        assertEquals("#FEE2E2", baseNoAprobado.getColorFondoHex());
        assertEquals("#991B1B", baseNoAprobado.getColorTextoHex());
    }

    @Test
    void combinaEstadoIntrinsecoConExtrinsecoSinAlterarFlyweight() {
        FabricaEstilosEstadoFlyweight fabrica = new FabricaEstilosEstadoFlyweight();
        EstiloEstadoFlyweight estilo = fabrica.obtenerEstilo(Estudiante.ESTADO_NO_APROBADO);

        String resumen = estilo.formatearEstadoEstudiante("L00412345", "Paredes", "Juan", 11.50);
        assertTrue(resumen.contains("L00412345"));
        assertTrue(resumen.contains("11.50"));
        assertTrue(resumen.contains("No aprobado"));
    }
}
