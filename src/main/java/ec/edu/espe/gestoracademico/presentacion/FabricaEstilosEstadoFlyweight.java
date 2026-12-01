package ec.edu.espe.gestoracademico.presentacion;

import ec.edu.espe.gestoracademico.modelo.Estudiante;
import java.util.HashMap;
import java.util.Map;

// [PATRON: FLYWEIGHT] Fabrica y cache que reutiliza un maximo de dos instancias de estilo
public class FabricaEstilosEstadoFlyweight {

    private final Map<String, EstiloEstadoFlyweight> poolEstilos = new HashMap<>();

    // [PATRON: FLYWEIGHT] Retorna una instancia compartida del pool segun el estado academico
    public EstiloEstadoFlyweight obtenerEstilo(String resultado) {
        String clave = normalizarClave(resultado);
        return poolEstilos.computeIfAbsent(clave, this::crearEstilo);
    }

    private String normalizarClave(String resultado) {
        if (resultado != null && Estudiante.ESTADO_APROBADO.equalsIgnoreCase(resultado.trim())) {
            return Estudiante.ESTADO_APROBADO;
        }
        return Estudiante.ESTADO_NO_APROBADO;
    }

    private EstiloEstadoFlyweight crearEstilo(String clave) {
        if (Estudiante.ESTADO_APROBADO.equals(clave)) {
            return new EstiloEstadoFlyweight(
                    Estudiante.ESTADO_APROBADO,
                    "#DCFCE7",
                    "#166534",
                    "#86EFAC",
                    "Promedio mayor o igual a 14.00"
            );
        }
        return new EstiloEstadoFlyweight(
                Estudiante.ESTADO_NO_APROBADO,
                "#FEE2E2",
                "#991B1B",
                "#FCA5A5",
                "Promedio inferior a 14.00"
        );
    }

    public int cantidadEstilosEnCache() {
        return poolEstilos.size();
    }
}
