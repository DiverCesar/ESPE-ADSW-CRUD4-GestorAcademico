package ec.edu.espe.gestoracademico;

import ec.edu.espe.gestoracademico.datos.RepositorioEstudiante;
import ec.edu.espe.gestoracademico.logica.ControlEstudiante;
import ec.edu.espe.gestoracademico.logica.MediadorCRUD;
import ec.edu.espe.gestoracademico.modelo.Estudiante;
import ec.edu.espe.gestoracademico.presentacion.FabricaEstilosEstadoFlyweight;
import ec.edu.espe.gestoracademico.presentacion.PanelBarraAcciones;
import ec.edu.espe.gestoracademico.presentacion.PanelFormularioEstudiante;
import ec.edu.espe.gestoracademico.presentacion.PanelTablaEstudiantes;
import ec.edu.espe.gestoracademico.reportes.GeneradorReportePDF;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MediadorCRUDTest {

    private ControlEstudiante control;
    private MediadorCRUD mediador;
    private PanelFormularioEstudiante formulario;
    private PanelTablaEstudiantes tabla;
    private PanelBarraAcciones barraAcciones;

    @BeforeEach
    void configurar() {
        RepositorioEstudiante repositorio = new RepositorioEstudiante();
        control = new ControlEstudiante(repositorio);
        FabricaEstilosEstadoFlyweight fabrica = new FabricaEstilosEstadoFlyweight();
        GeneradorReportePDF generadorPdf = new GeneradorReportePDF(fabrica);
        mediador = new MediadorCRUD(control, generadorPdf);

        formulario = new PanelFormularioEstudiante(mediador, fabrica);
        tabla = new PanelTablaEstudiantes(mediador, fabrica);
        barraAcciones = new PanelBarraAcciones(mediador);

        mediador.registrarComponentes(formulario, tabla, barraAcciones, null);
        mediador.inicializarVista();
    }

    @Test
    void coordinaRegistroFiltradoActualizacionYEliminacion() {
        assertEquals(0, tabla.cantidadFilasMostradas());

        formulario.setCampos("L00400001", "Salazar", "Lucía", "lsalazar@espe.edu.ec", "16", "17", "18");
        assertEquals("17.00", formulario.getPromedioMostrado());
        assertEquals(Estudiante.ESTADO_APROBADO, formulario.getResultadoMostrado());
        mediador.notificarGuardar();

        formulario.setCampos("L00400002", "Benítez", "Pedro", "pbenitez@espe.edu.ec", "10", "11", "12");
        assertEquals("11.00", formulario.getPromedioMostrado());
        assertEquals(Estudiante.ESTADO_NO_APROBADO, formulario.getResultadoMostrado());
        mediador.notificarGuardar();

        assertEquals(2, control.cantidadTotal());
        assertEquals(2, tabla.cantidadFilasMostradas());

        mediador.notificarCambioFiltro(MediadorCRUD.FILTRO_APROBADOS);
        assertEquals(1, tabla.cantidadFilasMostradas());

        mediador.notificarCambioFiltro(MediadorCRUD.FILTRO_NO_APROBADOS);
        assertEquals(1, tabla.cantidadFilasMostradas());

        mediador.notificarCambioFiltro(MediadorCRUD.FILTRO_TODOS);
        assertEquals(2, tabla.cantidadFilasMostradas());

        mediador.notificarSeleccionTabla("L00400002");
        assertEquals("L00400002", mediador.getIdSeleccionado());
        assertEquals("Benítez", formulario.getApellidosTexto());

        formulario.setCampos("L00400002", "Benítez", "Pedro", "pbenitez@espe.edu.ec", "15", "15", "15");
        mediador.notificarActualizar();
        assertNull(mediador.getIdSeleccionado());
        assertEquals(0, control.cantidadNoAprobados());

        mediador.notificarSeleccionTabla("L00400001");
        mediador.notificarEliminar();
        assertEquals(1, control.cantidadTotal());
        assertEquals(1, tabla.cantidadFilasMostradas());
    }

    @Test
    void capturaErrorDeValidacionSinRegistrarEstudianteInvalido() {
        formulario.setCampos("INVALIDO", "Mendoza", "Juan", "jmendoza@gmail.com", "15", "15", "15");
        mediador.notificarGuardar();

        assertNotNull(mediador.getUltimoMensajeError());
        assertEquals(0, control.cantidadTotal());
        assertEquals(0, tabla.cantidadFilasMostradas());
    }

    @Test
    void exportaPdfSoloCuandoExistenEstudiantesNoAprobados(@TempDir Path dirTemporal) throws IOException {
        formulario.setCampos("L00400010", "Núñez", "Sofía", "snunez@espe.edu.ec", "18", "18", "18");
        mediador.notificarGuardar();

        mediador.notificarExportarPdfNoAprobados();
        assertEquals("No existen estudiantes no aprobados para exportar.", mediador.getUltimoMensajeInfo());

        File pdfVacio = dirTemporal.resolve("vacio.pdf").toFile();
        assertEquals(0, mediador.exportarPdfEnArchivo(pdfVacio));
        assertFalse(pdfVacio.exists());

        formulario.setCampos("L00400011", "Quispe", "Mateo", "mquispe@espe.edu.ec", "11", "12", "13");
        mediador.notificarGuardar();

        File pdfGenerado = dirTemporal.resolve("Reporte_No_Aprobados_ESPE.pdf").toFile();
        int exportados = mediador.exportarPdfEnArchivo(pdfGenerado);

        assertEquals(1, exportados);
        assertTrue(pdfGenerado.exists());
        byte[] bytes = Files.readAllBytes(pdfGenerado.toPath());
        assertTrue(bytes.length > 500);
        assertEquals("%PDF", new String(bytes, 0, 4));
    }
}
