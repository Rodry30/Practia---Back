package pe.edu.untels.practia.asistenciaia.infrastructure.client;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import pe.edu.untels.practia.asistenciaia.application.port.RevisionIaPort;
@Component @ConditionalOnProperty(name="practia.ai.provider",havingValue="simulated",matchIfMissing=true)
public class SimulatedRevisionIaAdapter implements RevisionIaPort {
    @Override public Resultado analizar(String textoInforme, String guia) {
        if (textoInforme==null || textoInforme.isBlank() || guia==null || guia.isBlank())
            throw new IllegalArgumentException("Se requiere contenido y guía");
        return new Resultado("SIMULADO","sin-modelo-real",List.of(new Hallazgo("Demostración","Resultado simulado: verificar manualmente la estructura del informe; no constituye una evaluación real.","Sin referencia automática")));
    }
}
