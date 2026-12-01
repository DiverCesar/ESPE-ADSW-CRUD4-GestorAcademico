package ec.edu.espe.gestoracademico;

import ec.edu.espe.gestoracademico.datos.RepositorioEstudiante;
import ec.edu.espe.gestoracademico.logica.ControlEstudiante;
import ec.edu.espe.gestoracademico.logica.MediadorCRUD;
import ec.edu.espe.gestoracademico.presentacion.FabricaEstilosEstadoFlyweight;
import ec.edu.espe.gestoracademico.presentacion.PanelBarraAcciones;
import ec.edu.espe.gestoracademico.presentacion.PanelFormularioEstudiante;
import ec.edu.espe.gestoracademico.presentacion.PanelTablaEstudiantes;
import ec.edu.espe.gestoracademico.presentacion.VentanaPrincipalGUI;
import ec.edu.espe.gestoracademico.reportes.GeneradorReportePDF;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configurarApariencia();

            RepositorioEstudiante repositorio = new RepositorioEstudiante();
            ControlEstudiante controlEstudiante = new ControlEstudiante(repositorio);
            FabricaEstilosEstadoFlyweight fabricaEstilos = new FabricaEstilosEstadoFlyweight();
            GeneradorReportePDF generadorReportePDF = new GeneradorReportePDF(fabricaEstilos);

            // [PATRON: MEDIATOR] Ensamblaje de dependencias por inyeccion sin Singleton
            MediadorCRUD mediador = new MediadorCRUD(controlEstudiante, generadorReportePDF);

            PanelFormularioEstudiante panelFormulario = new PanelFormularioEstudiante(mediador, fabricaEstilos);
            PanelTablaEstudiantes panelTabla = new PanelTablaEstudiantes(mediador, fabricaEstilos);
            PanelBarraAcciones panelBarraAcciones = new PanelBarraAcciones(mediador);
            VentanaPrincipalGUI ventana = new VentanaPrincipalGUI(panelFormulario, panelTabla, panelBarraAcciones);

            mediador.registrarComponentes(panelFormulario, panelTabla, panelBarraAcciones, ventana);
            mediador.inicializarVista();

            ventana.setVisible(true);
        });
    }

    private static void configurarApariencia() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }
}
