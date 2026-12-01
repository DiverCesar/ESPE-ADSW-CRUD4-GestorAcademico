package ec.edu.espe.gestoracademico.presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;

public class VentanaPrincipalGUI extends JFrame {

    private static final Color VERDE_ESPE = Color.decode("#005A32");
    private static final Color FONDO_GENERAL = Color.decode("#F8FAFC");

    public VentanaPrincipalGUI(PanelFormularioEstudiante panelFormulario,
                               PanelTablaEstudiantes panelTabla,
                               PanelBarraAcciones panelBarraAcciones) {
        super("ESPE · Gestión Académica de Estudiantes");
        construirVentana(panelFormulario, panelTabla, panelBarraAcciones);
    }

    private void construirVentana(PanelFormularioEstudiante panelFormulario,
                                  PanelTablaEstudiantes panelTabla,
                                  PanelBarraAcciones panelBarraAcciones) {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 620));
        setSize(1200, 660);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(FONDO_GENERAL);

        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(VERDE_ESPE);
        barraSuperior.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel lblTitulo = new JLabel("ESPE · Gestión Académica de Estudiantes");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTitulo.setForeground(Color.WHITE);
        barraSuperior.add(lblTitulo, BorderLayout.WEST);

        JPanel contenido = new JPanel(new BorderLayout(16, 14));
        contenido.setBackground(FONDO_GENERAL);
        contenido.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        contenido.add(panelFormulario, BorderLayout.WEST);
        contenido.add(panelTabla, BorderLayout.CENTER);
        contenido.add(panelBarraAcciones, BorderLayout.SOUTH);

        add(barraSuperior, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validación", JOptionPane.WARNING_MESSAGE);
    }

    public void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Gestión Académica ESPE", JOptionPane.INFORMATION_MESSAGE);
    }

    public boolean confirmarEliminacion(String id, String nombreCompleto) {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar al estudiante " + nombreCompleto + " (" + id + ")?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return opcion == JOptionPane.YES_OPTION;
    }

    public File seleccionarArchivoPdf(String nombreSugerido) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar reporte PDF de estudiantes no aprobados");
        selector.setSelectedFile(new File(nombreSugerido));
        selector.setFileFilter(new FileNameExtensionFilter("Documentos PDF (*.pdf)", "pdf"));

        int resultado = selector.showSaveDialog(this);
        if (resultado != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".pdf");
        }
        return archivo;
    }
}
