package ec.edu.espe.gestoracademico.presentacion;

import ec.edu.espe.gestoracademico.logica.MediadorAcademico;
import ec.edu.espe.gestoracademico.modelo.Estudiante;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Locale;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

// [PATRON: MEDIATOR] Colega de entrada de datos que se comunica unicamente con MediadorAcademico
public class PanelFormularioEstudiante extends JPanel {

    private static final Color COLOR_SUPERFICIE = Color.WHITE;
    private static final Color COLOR_FONDO_SOLO_LECTURA = Color.decode("#F8FAFC");
    private static final Color COLOR_BORDE = Color.decode("#E2E8F0");
    private static final Color COLOR_BORDE_CAMPO = Color.decode("#CBD5E1");
    private static final Color COLOR_TEXTO = Color.decode("#1E293B");
    private static final Color COLOR_TEXTO_SECUNDARIO = Color.decode("#64748B");

    private final MediadorAcademico mediador;
    private final FabricaEstilosEstadoFlyweight fabricaEstilos;

    private final JTextField txtId = new JTextField();
    private final JTextField txtApellidos = new JTextField();
    private final JTextField txtNombres = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtNotaP1 = new JTextField();
    private final JTextField txtNotaP2 = new JTextField();
    private final JTextField txtNotaP3 = new JTextField();

    private final JLabel lblPromedioValor = new JLabel("—", SwingConstants.CENTER);
    private final JLabel lblResultadoValor = new JLabel("—", SwingConstants.CENTER);

    public PanelFormularioEstudiante(MediadorAcademico mediador,
                                     FabricaEstilosEstadoFlyweight fabricaEstilos) {
        this.mediador = Objects.requireNonNull(mediador, "El mediador es obligatorio");
        this.fabricaEstilos = Objects.requireNonNull(fabricaEstilos, "La fabrica de estilos es obligatoria");
        construirInterfaz();
        registrarVistaPreviaEnVivo();
    }

    private void construirInterfaz() {
        setLayout(new GridBagLayout());
        setBackground(COLOR_SUPERFICIE);
        setPreferredSize(new Dimension(350, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);

        JLabel lblTitulo = new JLabel("Datos del Estudiante");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTitulo.setForeground(COLOR_TEXTO);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 14, 0);
        add(lblTitulo, gbc);

        int fila = 1;
        fila = agregarCampo(gbc, fila, "ID Banner (ej. L00412345)", txtId);
        fila = agregarCampo(gbc, fila, "Apellidos", txtApellidos);
        fila = agregarCampo(gbc, fila, "Nombres", txtNombres);
        fila = agregarCampo(gbc, fila, "Correo (@espe.edu.ec)", txtEmail);

        JPanel panelNotas = new JPanel(new GridLayout(1, 3, 8, 0));
        panelNotas.setBackground(COLOR_SUPERFICIE);
        panelNotas.add(crearGrupoNota("Nota P1 (0-20)", txtNotaP1));
        panelNotas.add(crearGrupoNota("Nota P2 (0-20)", txtNotaP2));
        panelNotas.add(crearGrupoNota("Nota P3 (0-20)", txtNotaP3));

        gbc.gridy = fila++;
        gbc.insets = new Insets(4, 0, 14, 0);
        add(panelNotas, gbc);

        JPanel panelIndicadores = new JPanel(new GridLayout(1, 2, 10, 0));
        panelIndicadores.setBackground(COLOR_SUPERFICIE);
        panelIndicadores.add(crearIndicadorSoloLectura("Promedio (solo lectura)", lblPromedioValor));
        panelIndicadores.add(crearIndicadorSoloLectura("Resultado (solo lectura)", lblResultadoValor));

        gbc.gridy = fila++;
        gbc.insets = new Insets(0, 0, 10, 0);
        add(panelIndicadores, gbc);

        gbc.gridy = fila;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JPanel relleno = new JPanel();
        relleno.setOpaque(false);
        add(relleno, gbc);

        restablecerIndicadores();
    }

    private int agregarCampo(GridBagConstraints gbc, int fila, String etiqueta, JTextField campo) {
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(COLOR_TEXTO_SECUNDARIO);

        estilizarCampoTexto(campo);

        gbc.gridy = fila;
        gbc.insets = new Insets(0, 0, 4, 0);
        add(lbl, gbc);

        gbc.gridy = fila + 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        add(campo, gbc);

        return fila + 2;
    }

    private JPanel crearGrupoNota(String etiqueta, JTextField campo) {
        JPanel grupo = new JPanel(new GridBagLayout());
        grupo.setBackground(COLOR_SUPERFICIE);

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lbl.setForeground(COLOR_TEXTO_SECUNDARIO);

        estilizarCampoTexto(campo);
        campo.setHorizontalAlignment(SwingConstants.CENTER);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0;
        g.insets = new Insets(0, 0, 4, 0);
        grupo.add(lbl, g);

        g.gridy = 1;
        g.insets = new Insets(0, 0, 0, 0);
        grupo.add(campo, g);
        return grupo;
    }

    private JPanel crearIndicadorSoloLectura(String etiqueta, JLabel lblValor) {
        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(COLOR_FONDO_SOLO_LECTURA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));

        JLabel lblTitulo = new JLabel(etiqueta, SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblTitulo.setForeground(COLOR_TEXTO_SECUNDARIO);

        lblValor.setOpaque(true);
        lblValor.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblValor.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridy = 0;
        g.insets = new Insets(0, 0, 4, 0);
        tarjeta.add(lblTitulo, g);

        g.gridy = 1;
        g.insets = new Insets(0, 0, 0, 0);
        tarjeta.add(lblValor, g);
        return tarjeta;
    }

    private void estilizarCampoTexto(JTextField campo) {
        campo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        campo.setForeground(COLOR_TEXTO);
        campo.setBackground(Color.WHITE);
        Border bordeInterno = BorderFactory.createEmptyBorder(6, 8, 6, 8);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_CAMPO, 1),
                bordeInterno
        ));
    }

    private void registrarVistaPreviaEnVivo() {
        DocumentListener listenerNotas = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarVistaPreviaCalculada();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarVistaPreviaCalculada();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarVistaPreviaCalculada();
            }
        };
        txtNotaP1.getDocument().addDocumentListener(listenerNotas);
        txtNotaP2.getDocument().addDocumentListener(listenerNotas);
        txtNotaP3.getDocument().addDocumentListener(listenerNotas);
    }

    private void actualizarVistaPreviaCalculada() {
        Double p1 = intentarParsearNota(txtNotaP1.getText());
        Double p2 = intentarParsearNota(txtNotaP2.getText());
        Double p3 = intentarParsearNota(txtNotaP3.getText());
        if (p1 == null || p2 == null || p3 == null) {
            restablecerIndicadores();
            return;
        }
        double promedio = Estudiante.calcularPromedio(p1, p2, p3);
        String resultado = Estudiante.determinarResultado(promedio);
        mostrarIndicadores(promedio, resultado);
    }

    private Double intentarParsearNota(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        String normalizado = texto.trim().replace(',', '.');
        if (!normalizado.matches("^\\d+(\\.\\d+)?$")) {
            return null;
        }
        double valor = Double.parseDouble(normalizado);
        if (valor < 0.00 || valor > 20.00) {
            return null;
        }
        return valor;
    }

    private void mostrarIndicadores(double promedio, String resultado) {
        lblPromedioValor.setText(String.format(Locale.US, "%.2f", promedio));
        lblPromedioValor.setBackground(COLOR_FONDO_SOLO_LECTURA);
        lblPromedioValor.setForeground(COLOR_TEXTO);

        // [PATRON: FLYWEIGHT] Reutiliza el estilo compartido para mostrar el resultado calculado
        EstiloEstadoFlyweight estilo = fabricaEstilos.obtenerEstilo(resultado);
        lblResultadoValor.setText(estilo.getEtiqueta());
        lblResultadoValor.setBackground(estilo.getColorFondo());
        lblResultadoValor.setForeground(estilo.getColorTexto());
        lblResultadoValor.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(estilo.getColorBorde(), 1),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)
        ));
    }

    private void restablecerIndicadores() {
        lblPromedioValor.setText("—");
        lblPromedioValor.setBackground(COLOR_FONDO_SOLO_LECTURA);
        lblPromedioValor.setForeground(COLOR_TEXTO_SECUNDARIO);

        lblResultadoValor.setText("—");
        lblResultadoValor.setBackground(COLOR_FONDO_SOLO_LECTURA);
        lblResultadoValor.setForeground(COLOR_TEXTO_SECUNDARIO);
        lblResultadoValor.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
    }

    public void cargarEstudiante(Estudiante estudiante) {
        txtId.setText(estudiante.getId());
        txtId.setEditable(false);
        txtId.setBackground(COLOR_FONDO_SOLO_LECTURA);
        txtApellidos.setText(estudiante.getApellidos());
        txtNombres.setText(estudiante.getNombres());
        txtEmail.setText(estudiante.getEmail());
        txtNotaP1.setText(String.format(Locale.US, "%.2f", estudiante.getNotaP1()));
        txtNotaP2.setText(String.format(Locale.US, "%.2f", estudiante.getNotaP2()));
        txtNotaP3.setText(String.format(Locale.US, "%.2f", estudiante.getNotaP3()));
        mostrarIndicadores(estudiante.getPromedio(), estudiante.getResultado());
    }

    public void limpiar() {
        txtId.setText("");
        txtId.setEditable(true);
        txtId.setBackground(Color.WHITE);
        txtApellidos.setText("");
        txtNombres.setText("");
        txtEmail.setText("");
        txtNotaP1.setText("");
        txtNotaP2.setText("");
        txtNotaP3.setText("");
        restablecerIndicadores();
        txtId.requestFocusInWindow();
    }

    public void setCampos(String id, String apellidos, String nombres, String email,
                          String p1, String p2, String p3) {
        txtId.setText(id);
        txtApellidos.setText(apellidos);
        txtNombres.setText(nombres);
        txtEmail.setText(email);
        txtNotaP1.setText(p1);
        txtNotaP2.setText(p2);
        txtNotaP3.setText(p3);
    }

    public String getPromedioMostrado() {
        return lblPromedioValor.getText();
    }

    public String getResultadoMostrado() {
        return lblResultadoValor.getText();
    }

    public MediadorAcademico getMediador() {
        return mediador;
    }

    public String getIdTexto() {
        return txtId.getText();
    }

    public String getApellidosTexto() {
        return txtApellidos.getText();
    }

    public String getNombresTexto() {
        return txtNombres.getText();
    }

    public String getEmailTexto() {
        return txtEmail.getText();
    }

    public String getNotaP1Texto() {
        return txtNotaP1.getText();
    }

    public String getNotaP2Texto() {
        return txtNotaP2.getText();
    }

    public String getNotaP3Texto() {
        return txtNotaP3.getText();
    }
}
