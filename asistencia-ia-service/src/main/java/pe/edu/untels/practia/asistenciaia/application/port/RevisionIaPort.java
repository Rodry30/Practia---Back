package pe.edu.untels.practia.asistenciaia.application.port;
import java.util.List;
public interface RevisionIaPort {
    record Hallazgo(String criterio, String sugerencia, String referencia) {}
    record Resultado(String proveedor, String modelo, List<Hallazgo> hallazgos) {}
    Resultado analizar(String textoInforme, String guia);
}
