package ec.edu.espe.gestoracademico.logica;

import ec.edu.espe.gestoracademico.datos.ColeccionEstudiantes;
import ec.edu.espe.gestoracademico.datos.IteradorEstudiantes;
import ec.edu.espe.gestoracademico.datos.RepositorioEstudiante;
import ec.edu.espe.gestoracademico.modelo.Estudiante;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

public class ControlEstudiante {

    private static final Pattern PATRON_ID_ESPE = Pattern.compile("^L\\d{8}$");
    private static final Pattern PATRON_SOLO_LETRAS = Pattern.compile("^[a-zA-ZáéíóúÁÉÍÓÚüÜñÑ]+( [a-zA-ZáéíóúÁÉÍÓÚüÜñÑ]+)*$");
    private static final Pattern PATRON_EMAIL_ESPE = Pattern.compile("^[a-zA-Z0-9._%+-]+@espe\\.edu\\.ec$");
    private static final Pattern PATRON_DECIMAL = Pattern.compile("^[+-]?\\d+(\\.\\d+)?$");

    private static final int LONGITUD_MIN_NOMBRE = 2;
    private static final int LONGITUD_MAX_NOMBRE = 60;
    private static final double NOTA_MINIMA = 0.00;
    private static final double NOTA_MAXIMA = 20.00;

    private final RepositorioEstudiante repositorio;

    public ControlEstudiante(RepositorioEstudiante repositorio) {
        this.repositorio = Objects.requireNonNull(repositorio, "El repositorio es obligatorio");
    }

    public Estudiante registrar(String id, String apellidos, String nombres, String email,
                                String notaP1Texto, String notaP2Texto, String notaP3Texto) {
        double p1 = parsearNota(notaP1Texto, "Nota P1");
        double p2 = parsearNota(notaP2Texto, "Nota P2");
        double p3 = parsearNota(notaP3Texto, "Nota P3");
        return registrar(id, apellidos, nombres, email, p1, p2, p3);
    }

    public Estudiante registrar(String id, String apellidos, String nombres, String email,
                                double notaP1, double notaP2, double notaP3) {
        String idNormalizado = validarYNormalizarId(id);
        if (repositorio.existeId(idNormalizado)) {
            throw new IllegalArgumentException("Ya existe un estudiante registrado con el ID " + idNormalizado + ".");
        }

        String apellidosNormalizados = validarYNormalizarTexto(apellidos, "Los apellidos");
        String nombresNormalizados = validarYNormalizarTexto(nombres, "Los nombres");
        String emailNormalizado = validarYNormalizarEmail(email);
        if (repositorio.existeEmail(emailNormalizado, null)) {
            throw new IllegalArgumentException("Ya existe un estudiante registrado con el correo " + emailNormalizado + ".");
        }

        validarRangoNota(notaP1, "Nota P1");
        validarRangoNota(notaP2, "Nota P2");
        validarRangoNota(notaP3, "Nota P3");

        Estudiante nuevo = new Estudiante(
                idNormalizado, apellidosNormalizados, nombresNormalizados,
                emailNormalizado, notaP1, notaP2, notaP3
        );
        repositorio.agregar(nuevo);
        return nuevo;
    }

    public Estudiante actualizar(String id, String apellidos, String nombres, String email,
                                 String notaP1Texto, String notaP2Texto, String notaP3Texto) {
        double p1 = parsearNota(notaP1Texto, "Nota P1");
        double p2 = parsearNota(notaP2Texto, "Nota P2");
        double p3 = parsearNota(notaP3Texto, "Nota P3");
        return actualizar(id, apellidos, nombres, email, p1, p2, p3);
    }

    public Estudiante actualizar(String id, String apellidos, String nombres, String email,
                                 double notaP1, double notaP2, double notaP3) {
        String idNormalizado = validarYNormalizarId(id);
        Estudiante existente = repositorio.buscarPorId(idNormalizado)
                .orElseThrow(() -> new IllegalArgumentException("No existe un estudiante con el ID " + idNormalizado + "."));

        String apellidosNormalizados = validarYNormalizarTexto(apellidos, "Los apellidos");
        String nombresNormalizados = validarYNormalizarTexto(nombres, "Los nombres");
        String emailNormalizado = validarYNormalizarEmail(email);
        if (repositorio.existeEmail(emailNormalizado, idNormalizado)) {
            throw new IllegalArgumentException("El correo " + emailNormalizado + " pertenece a otro estudiante.");
        }

        validarRangoNota(notaP1, "Nota P1");
        validarRangoNota(notaP2, "Nota P2");
        validarRangoNota(notaP3, "Nota P3");

        existente.setApellidos(apellidosNormalizados);
        existente.setNombres(nombresNormalizados);
        existente.setEmail(emailNormalizado);
        existente.setNotas(notaP1, notaP2, notaP3);
        repositorio.actualizar(existente);
        return existente;
    }

    public void eliminar(String id) {
        String idNormalizado = validarYNormalizarId(id);
        if (!repositorio.eliminarPorId(idNormalizado)) {
            throw new IllegalArgumentException("No existe un estudiante con el ID " + idNormalizado + ".");
        }
    }

    public Optional<Estudiante> buscarPorId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }
        return repositorio.buscarPorId(id.trim().toUpperCase(Locale.ROOT));
    }

    public IteradorEstudiantes obtenerIteradorTodos() {
        return repositorio.crearIteradorTodos();
    }

    public IteradorEstudiantes obtenerIteradorNoAprobados() {
        return repositorio.crearIteradorNoAprobados();
    }

    public ColeccionEstudiantes getColeccion() {
        return repositorio;
    }

    public int cantidadTotal() {
        return repositorio.cantidadTotal();
    }

    public int cantidadNoAprobados() {
        int contador = 0;
        IteradorEstudiantes iterador = repositorio.crearIteradorNoAprobados();
        while (iterador.tieneSiguiente()) {
            iterador.siguiente();
            contador++;
        }
        return contador;
    }

    public static double parsearNota(String textoNota, String nombreParcial) {
        if (textoNota == null || textoNota.trim().isEmpty()) {
            throw new IllegalArgumentException("La " + nombreParcial + " es obligatoria.");
        }
        String normalizada = textoNota.trim().replace(',', '.');
        if (!PATRON_DECIMAL.matcher(normalizada).matches()) {
            throw new IllegalArgumentException("La " + nombreParcial + " debe ser un valor numerico valido.");
        }
        double valor = Double.parseDouble(normalizada);
        validarRangoNota(valor, nombreParcial);
        return valor;
    }

    private static void validarRangoNota(double nota, String nombreParcial) {
        if (Double.isNaN(nota) || Double.isInfinite(nota) || nota < NOTA_MINIMA || nota > NOTA_MAXIMA) {
            throw new IllegalArgumentException("La " + nombreParcial + " debe estar entre 0.00 y 20.00.");
        }
    }

    private String validarYNormalizarId(String id) {
        String normalizado = id == null ? "" : id.trim().toUpperCase(Locale.ROOT);
        if (!PATRON_ID_ESPE.matcher(normalizado).matches()) {
            throw new IllegalArgumentException("El ID debe seguir el formato institucional ESPE (ej. L00412345).");
        }
        return normalizado;
    }

    private String validarYNormalizarTexto(String texto, String etiquetaCampo) {
        String normalizado = texto == null ? "" : texto.trim().replaceAll("\\s+", " ");
        if (normalizado.length() < LONGITUD_MIN_NOMBRE || normalizado.length() > LONGITUD_MAX_NOMBRE) {
            throw new IllegalArgumentException(etiquetaCampo + " deben tener entre 2 y 60 caracteres.");
        }
        if (!PATRON_SOLO_LETRAS.matcher(normalizado).matches()) {
            throw new IllegalArgumentException(etiquetaCampo + " solo pueden contener letras y espacios.");
        }
        return normalizado;
    }

    private String validarYNormalizarEmail(String email) {
        String normalizado = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (!PATRON_EMAIL_ESPE.matcher(normalizado).matches()) {
            throw new IllegalArgumentException("El correo debe ser institucional (@espe.edu.ec).");
        }
        return normalizado;
    }
}
