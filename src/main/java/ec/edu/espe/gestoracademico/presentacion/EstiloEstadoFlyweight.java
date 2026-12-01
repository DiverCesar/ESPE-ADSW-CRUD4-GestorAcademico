package ec.edu.espe.gestoracademico.presentacion;

import java.awt.Color;
import java.util.Locale;

// [PATRON: FLYWEIGHT] Objeto inmutable con estado intrinseco visual compartido
public final class EstiloEstadoFlyweight {

    private final String etiqueta;
    private final String colorFondoHex;
    private final String colorTextoHex;
    private final String colorBordeHex;
    private final Color colorFondo;
    private final Color colorTexto;
    private final Color colorBorde;
    private final String descripcionCorta;

    public EstiloEstadoFlyweight(String etiqueta, String colorFondoHex, String colorTextoHex,
                                 String colorBordeHex, String descripcionCorta) {
        this.etiqueta = etiqueta;
        this.colorFondoHex = colorFondoHex;
        this.colorTextoHex = colorTextoHex;
        this.colorBordeHex = colorBordeHex;
        this.colorFondo = Color.decode(colorFondoHex);
        this.colorTexto = Color.decode(colorTextoHex);
        this.colorBorde = Color.decode(colorBordeHex);
        this.descripcionCorta = descripcionCorta;
    }

    // [PATRON: FLYWEIGHT] Combina estado intrinseco con estado extrinseco por estudiante
    public String formatearEstadoEstudiante(String id, String apellidos, String nombres, double promedio) {
        return String.format(Locale.US, "%s - %s %s (%.2f): %s",
                id, apellidos, nombres, promedio, etiqueta);
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getColorFondoHex() {
        return colorFondoHex;
    }

    public String getColorTextoHex() {
        return colorTextoHex;
    }

    public String getColorBordeHex() {
        return colorBordeHex;
    }

    public Color getColorFondo() {
        return colorFondo;
    }

    public Color getColorTexto() {
        return colorTexto;
    }

    public Color getColorBorde() {
        return colorBorde;
    }

    public String getDescripcionCorta() {
        return descripcionCorta;
    }
}
