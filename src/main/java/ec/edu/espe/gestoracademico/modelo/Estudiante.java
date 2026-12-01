package ec.edu.espe.gestoracademico.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class Estudiante {

    public static final double NOTA_MINIMA_APROBACION = 14.00;
    public static final String ESTADO_APROBADO = "Aprobado";
    public static final String ESTADO_NO_APROBADO = "No aprobado";

    private final String id;
    private String apellidos;
    private String nombres;
    private String email;
    private double notaP1;
    private double notaP2;
    private double notaP3;
    private double promedio;
    private String resultado;

    public Estudiante(String id, String apellidos, String nombres, String email,
                      double notaP1, double notaP2, double notaP3) {
        this.id = Objects.requireNonNull(id, "El ID es obligatorio");
        this.apellidos = Objects.requireNonNull(apellidos, "Los apellidos son obligatorios");
        this.nombres = Objects.requireNonNull(nombres, "Los nombres son obligatorios");
        this.email = Objects.requireNonNull(email, "El correo es obligatorio");
        this.notaP1 = notaP1;
        this.notaP2 = notaP2;
        this.notaP3 = notaP3;
        recalcularAcademico();
    }

    public static double calcularPromedio(double notaP1, double notaP2, double notaP3) {
        BigDecimal suma = BigDecimal.valueOf(notaP1)
                .add(BigDecimal.valueOf(notaP2))
                .add(BigDecimal.valueOf(notaP3));
        return suma.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP).doubleValue();
    }

    public static String determinarResultado(double promedio) {
        return promedio >= NOTA_MINIMA_APROBACION ? ESTADO_APROBADO : ESTADO_NO_APROBADO;
    }

    private void recalcularAcademico() {
        this.promedio = calcularPromedio(this.notaP1, this.notaP2, this.notaP3);
        this.resultado = determinarResultado(this.promedio);
    }

    public String getId() {
        return id;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = Objects.requireNonNull(apellidos, "Los apellidos son obligatorios");
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = Objects.requireNonNull(nombres, "Los nombres son obligatorios");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Objects.requireNonNull(email, "El correo es obligatorio");
    }

    public double getNotaP1() {
        return notaP1;
    }

    public void setNotaP1(double notaP1) {
        this.notaP1 = notaP1;
        recalcularAcademico();
    }

    public double getNotaP2() {
        return notaP2;
    }

    public void setNotaP2(double notaP2) {
        this.notaP2 = notaP2;
        recalcularAcademico();
    }

    public double getNotaP3() {
        return notaP3;
    }

    public void setNotaP3(double notaP3) {
        this.notaP3 = notaP3;
        recalcularAcademico();
    }

    public void setNotas(double notaP1, double notaP2, double notaP3) {
        this.notaP1 = notaP1;
        this.notaP2 = notaP2;
        this.notaP3 = notaP3;
        recalcularAcademico();
    }

    public double getPromedio() {
        return promedio;
    }

    public String getResultado() {
        return resultado;
    }

    public String getNombreCompleto() {
        return apellidos + " " + nombres;
    }
}
