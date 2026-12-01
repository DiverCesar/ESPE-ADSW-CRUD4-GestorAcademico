package ec.edu.espe.gestoracademico.presentacion;

import ec.edu.espe.gestoracademico.logica.MediadorAcademico;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

// [PATRON: MEDIATOR] Colega de acciones que delega comandos de usuario al mediador
public class PanelBarraAcciones extends JPanel {

    private static final Color VERDE_ESPE = Color.decode("#005A32");
    private static final Color COLOR_BORDE = Color.decode("#E2E8F0");
    private static final Color COLOR_BORDE_BOTON = Color.decode("#CBD5E1");
    private static final Color COLOR_TEXTO = Color.decode("#1E293B");
    private static final Color COLOR_ROJO_TEXTO = Color.decode("#991B1B");
    private static final Color COLOR_ROJO_BORDE = Color.decode("#FCA5A5");

    private final MediadorAcademico mediador;

    private final JButton btnRegistrar = new JButton("Registrar");
    private final JButton btnActualizar = new JButton("Actualizar");
    private final JButton btnEliminar = new JButton("Eliminar");
    private final JButton btnLimpiar = new JButton("Limpiar");
    private final JButton btnExportarPdf = new JButton("Exportar PDF (No aprobados)");

    public PanelBarraAcciones(MediadorAcademico mediador) {
        this.mediador = Objects.requireNonNull(mediador, "El mediador es obligatorio");
        construirInterfaz();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izquierda.setBackground(Color.WHITE);

        estilizarBotonPrimario(btnRegistrar);
        estilizarBotonSecundario(btnActualizar);
        estilizarBotonPeligro(btnEliminar);
        estilizarBotonSecundario(btnLimpiar);

        izquierda.add(btnRegistrar);
        izquierda.add(btnActualizar);
        izquierda.add(btnEliminar);
        izquierda.add(btnLimpiar);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        derecha.setBackground(Color.WHITE);
        estilizarBotonPdf(btnExportarPdf);
        derecha.add(btnExportarPdf);

        add(izquierda, BorderLayout.WEST);
        add(derecha, BorderLayout.EAST);

        btnRegistrar.addActionListener(e -> mediador.notificarGuardar());
        btnActualizar.addActionListener(e -> mediador.notificarActualizar());
        btnEliminar.addActionListener(e -> mediador.notificarEliminar());
        btnLimpiar.addActionListener(e -> mediador.notificarLimpiar());
        btnExportarPdf.addActionListener(e -> mediador.notificarExportarPdfNoAprobados());

        actualizarEstadoAcciones(false, false);
    }

    public void actualizarEstadoAcciones(boolean haySeleccion, boolean hayNoAprobados) {
        btnRegistrar.setEnabled(!haySeleccion);
        btnActualizar.setEnabled(haySeleccion);
        btnEliminar.setEnabled(haySeleccion);
        btnExportarPdf.setEnabled(true);
    }

    private void estilizarBotonPrimario(JButton boton) {
        boton.setBackground(VERDE_ESPE);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    private void estilizarBotonSecundario(JButton boton) {
        boton.setBackground(Color.WHITE);
        boton.setForeground(COLOR_TEXTO);
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_BOTON, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
    }

    private void estilizarBotonPeligro(JButton boton) {
        boton.setBackground(Color.WHITE);
        boton.setForeground(COLOR_ROJO_TEXTO);
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_ROJO_BORDE, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
    }

    private void estilizarBotonPdf(JButton boton) {
        boton.setBackground(Color.WHITE);
        boton.setForeground(VERDE_ESPE);
        boton.setFont(new Font("SansSerif", Font.BOLD, 12));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(VERDE_ESPE, 1),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
    }
}
