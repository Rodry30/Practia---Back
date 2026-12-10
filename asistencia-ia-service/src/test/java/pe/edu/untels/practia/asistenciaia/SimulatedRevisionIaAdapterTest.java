package pe.edu.untels.practia.asistenciaia;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import pe.edu.untels.practia.asistenciaia.infrastructure.client.SimulatedRevisionIaAdapter;
class SimulatedRevisionIaAdapterTest {
    @Test void identificaElResultadoComoSimulado() {
        var result=new SimulatedRevisionIaAdapter().analizar("Contenido de informe","Guía v1");
        assertEquals("SIMULADO",result.proveedor());assertFalse(result.hallazgos().isEmpty());
        assertTrue(result.hallazgos().getFirst().sugerencia().contains("no constituye una evaluación real"));
    }
    @Test void rechazaAnalisisSinDocumentoOGuia() {
        var adapter=new SimulatedRevisionIaAdapter();
        assertThrows(IllegalArgumentException.class,()->adapter.analizar("","Guía"));
        assertThrows(IllegalArgumentException.class,()->adapter.analizar("Informe",""));
    }
}
