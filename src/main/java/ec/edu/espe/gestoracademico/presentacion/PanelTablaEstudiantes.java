package ec.edu.espe.gestoracademico.presentacion;

import ec.edu.espe.gestoracademico.datos.IteradorEstudiantes;
import ec.edu.espe.gestoracademico.logica.MediadorAcademico;
import ec.edu.espe.gestoracademico.logica.MediadorCRUD;
import ec.edu.espe.gestoracademico.modelo.Estudiante;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Locale;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

// [PATRON: MEDIATOR] Colega de visualizacion tabular que notifica eventos solo al mediador
public class PanelTablaEstudiantes extends JPanel {

    private static final Color VERDE_ESPE = Color.decode("#005A32");
    private static final Color COLOR_BORDE = Color.decode("#E2E8F0");
    private static final Color COLOR_FILA_ALTERNA = Color.decode("#F8FAFC");
    private static final Color COLOR_SELECCION = Color.decode("#ECFDF5");
    private static final Color COLOR_TEXTO = Color.decode("#1E293B");
    private static final Color COLOR_TEXTO_SECUNDARIO = Color.decode("#64748B");

    private final MediadorAcademico mediador;
    private final FabricaEstilosEstadoFlyweight fabricaEstilos;

    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private final JLabel lblConteo = new JLabel("0 registros");

    private final JToggleButton btnTodos = crearBotonFiltro(MediadorCRUD.FILTRO_TODOS, true);
    private final JToggleButton btnAprobados = crearBotonFiltro(MediadorCRUD.FILTRO_APROBADOS, false);
    private final JToggleButton btnNoAprobados = crearBotonFiltro(MediadorCRUD.FILTRO_NO_APROBADOS, false);

    private boolean actualizandoTabla;

    public PanelTablaEstudiantes(MediadorAcademico mediador,
                                 FabricaEstilosEstadoFlyweight fabricaEstilos) {
        this.mediador = Objects.requireNonNull(mediador, "El mediador es obligatorio");
        this.fabricaEstilos = Objects.requireNonNull(fabricaEstilos, "La fabrica de estilos es obligatoria");

        String[] columnas = {"ID", "Apellidos", "Nombres", "Correo Institucional", "P1", "P2", "P3", "Promedio", "Resultado"};
        this.modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tabla = new JTable(modeloTabla);

        construirInterfaz();
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(0, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(Color.WHITE);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelFiltros.setBackground(Color.WHITE);

        JLabel lblFiltro = new JLabel("Filtro:");
        lblFiltro.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblFiltro.setForeground(COLOR_TEXTO_SECUNDARIO);
        panelFiltros.add(lblFiltro);

        ButtonGroup grupoFiltros = new ButtonGroup();
        grupoFiltros.add(btnTodos);
        grupoFiltros.add(btnAprobados);
        grupoFiltros.add(btnNoAprobados);

        panelFiltros.add(btnTodos);
        panelFiltros.add(btnAprobados);
        panelFiltros.add(btnNoAprobados);

        btnTodos.addActionListener(e -> {
            actualizarEstiloFiltros();
            mediador.notificarCambioFiltro(MediadorCRUD.FILTRO_TODOS);
        });
        btnAprobados.addActionListener(e -> {
            actualizarEstiloFiltros();
            mediador.notificarCambioFiltro(MediadorCRUD.FILTRO_APROBADOS);
        });
        btnNoAprobados.addActionListener(e -> {
            actualizarEstiloFiltros();
            mediador.notificarCambioFiltro(MediadorCRUD.FILTRO_NO_APROBADOS);
        });

        lblConteo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblConteo.setForeground(COLOR_TEXTO_SECUNDARIO);

        barraSuperior.add(panelFiltros, BorderLayout.WEST);
        barraSuperior.add(lblConteo, BorderLayout.EAST);
        add(barraSuperior, BorderLayout.NORTH);

        configurarTabla();
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
        add(scroll, BorderLayout.CENTER);
    }

    private void configurarTabla() {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(32);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabla.setForeground(COLOR_TEXTO);
        tabla.setGridColor(COLOR_BORDE);
        tabla.setShowVerticalLines(false);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setFillsViewportHeight(true);

        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setBackground(VERDE_ESPE);
        encabezado.setForeground(Color.WHITE);
        encabezado.setFont(new Font("SansSerif", Font.BOLD, 12));
        encabezado.setReorderingAllowed(false);
        encabezado.setPreferredSize(new Dimension(0, 34));

        DefaultTableCellRenderer renderGeneral = new RenderizadorFilaAlterna();
        DefaultTableCellRenderer renderCentrado = new RenderizadorFilaAlterna();
        renderCentrado.setHorizontalAlignment(SwingConstants.CENTER);

        TableColumnModel columnas = tabla.getColumnModel();
        for (int i = 0; i < columnas.getColumnCount(); i++) {
            if (i >= 4 && i <= 7) {
                columnas.getColumn(i).setCellRenderer(renderCentrado);
            } else if (i != 8) {
                columnas.getColumn(i).setCellRenderer(renderGeneral);
            }
        }
        columnas.getColumn(8).setCellRenderer(new RenderizadorEstadoFlyweight());

        columnas.getColumn(0).setPreferredWidth(92);
        columnas.getColumn(1).setPreferredWidth(130);
        columnas.getColumn(2).setPreferredWidth(130);
        columnas.getColumn(3).setPreferredWidth(185);
        columnas.getColumn(4).setPreferredWidth(52);
        columnas.getColumn(5).setPreferredWidth(52);
        columnas.getColumn(6).setPreferredWidth(52);
        columnas.getColumn(7).setPreferredWidth(72);
        columnas.getColumn(8).setPreferredWidth(110);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (actualizandoTabla || e.getValueIsAdjusting()) {
                return;
            }
            int fila = tabla.getSelectedRow();
            if (fila >= 0) {
                String id = String.valueOf(modeloTabla.getValueAt(fila, 0));
                mediador.notificarSeleccionTabla(id);
            }
        });
    }

    // [PATRON: ITERATOR] Carga la tabla consumiendo unicamente IteradorEstudiantes
    public void actualizarTabla(IteradorEstudiantes iterador, String filtro) {
        actualizandoTabla = true;
        try {
            modeloTabla.setRowCount(0);
            int conteo = 0;
            while (iterador.tieneSiguiente()) {
                Estudiante est = iterador.siguiente();
                if (MediadorCRUD.FILTRO_APROBADOS.equals(filtro)
                        && !Estudiante.ESTADO_APROBADO.equals(est.getResultado())) {
                    continue;
                }
                modeloTabla.addRow(new Object[]{
                        est.getId(),
                        est.getApellidos(),
                        est.getNombres(),
                        est.getEmail(),
                        String.format(Locale.US, "%.2f", est.getNotaP1()),
                        String.format(Locale.US, "%.2f", est.getNotaP2()),
                        String.format(Locale.US, "%.2f", est.getNotaP3()),
                        String.format(Locale.US, "%.2f", est.getPromedio()),
                        est.getResultado()
                });
                conteo++;
            }
            lblConteo.setText(conteo == 1 ? "1 registro" : conteo + " registros");
        } finally {
            actualizandoTabla = false;
        }
    }

    public void limpiarSeleccion() {
        actualizandoTabla = true;
        try {
            tabla.clearSelection();
        } finally {
            actualizandoTabla = false;
        }
    }

    public int cantidadFilasMostradas() {
        return modeloTabla.getRowCount();
    }

    private JToggleButton crearBotonFiltro(String texto, boolean seleccionado) {
        JToggleButton boton = new JToggleButton(texto, seleccionado);
        boton.setFocusPainted(false);
        boton.setFont(new Font("SansSerif", Font.BOLD, 11));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        aplicarEstiloBotonFiltro(boton);
        return boton;
    }

    private void actualizarEstiloFiltros() {
        aplicarEstiloBotonFiltro(btnTodos);
        aplicarEstiloBotonFiltro(btnAprobados);
        aplicarEstiloBotonFiltro(btnNoAprobados);
    }

    private void aplicarEstiloBotonFiltro(JToggleButton boton) {
        if (boton.isSelected()) {
            boton.setBackground(VERDE_ESPE);
            boton.setForeground(Color.WHITE);
            boton.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        } else {
            boton.setBackground(COLOR_FILA_ALTERNA);
            boton.setForeground(COLOR_TEXTO);
            boton.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDE, 1),
                    BorderFactory.createEmptyBorder(5, 11, 5, 11)
            ));
        }
    }

    private class RenderizadorFilaAlterna extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setForeground(COLOR_TEXTO);
            if (isSelected) {
                setBackground(COLOR_SELECCION);
            } else {
                setBackground(row % 2 == 0 ? Color.WHITE : COLOR_FILA_ALTERNA);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return this;
        }
    }

    // [PATRON: FLYWEIGHT] Renderizador de columna Resultado que reutiliza las instancias compartidas
    private class RenderizadorEstadoFlyweight extends DefaultTableCellRenderer {
        private final JPanel contenedor = new JPanel(new BorderLayout());
        private final JLabel insignia = new JLabel("", SwingConstants.CENTER);

        RenderizadorEstadoFlyweight() {
            contenedor.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            insignia.setOpaque(true);
            insignia.setFont(new Font("SansSerif", Font.BOLD, 11));
            contenedor.add(insignia, BorderLayout.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            String estado = value == null ? "" : value.toString();
            EstiloEstadoFlyweight estilo = fabricaEstilos.obtenerEstilo(estado);

            contenedor.setBackground(isSelected
                    ? COLOR_SELECCION
                    : (row % 2 == 0 ? Color.WHITE : COLOR_FILA_ALTERNA));

            insignia.setText(estilo.getEtiqueta());
            insignia.setBackground(estilo.getColorFondo());
            insignia.setForeground(estilo.getColorTexto());
            insignia.setBorder(BorderFactory.createLineBorder(estilo.getColorBorde(), 1));
            return contenedor;
        }
    }
}
