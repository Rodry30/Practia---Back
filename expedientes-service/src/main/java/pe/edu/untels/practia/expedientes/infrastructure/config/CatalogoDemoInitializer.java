package pe.edu.untels.practia.expedientes.infrastructure.config;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component @ConditionalOnProperty(name="practia.catalogo.demo.enabled",havingValue="true")
public class CatalogoDemoInitializer implements CommandLineRunner {
    private final JdbcTemplate jdbc;
    public CatalogoDemoInitializer(JdbcTemplate jdbc) {this.jdbc=jdbc;}
    @Override @Transactional public void run(String... args) {
        var escuela=UUID.fromString("00000000-0000-0000-0000-000000000001");
        var catalogo=UUID.fromString("10000000-0000-0000-0000-000000000001");
        int created=jdbc.update("INSERT INTO catalogo_requisitos(id,escuela_id,escuela_nombre,version,estado,fuente) VALUES(?,?,?,?,?,?) ON CONFLICT(escuela_id) DO NOTHING",catalogo,escuela,"Ingeniería de Sistemas","levantamiento-v2-sin-guia-v1","BORRADOR","BPMN de constancia aportado por el equipo; pendiente de confirmación de Secretaría.");
        if(created>0) {
        String[][] items={
            {"RQ-01","Pago de caja","El BPMN menciona el pago de caja. Confirma con Secretaría el concepto, monto, vigencia y evidencia que corresponde; Practia no procesa pagos."},
            {"RQ-02","Solicitud de prácticas","Denominación recogida en el BPMN para iniciar el trámite de constancia. El formato y sus campos deben confirmarse con Secretaría."},
            {"RQ-03","Informe de prácticas (primer entregable)","Adjunta el primer entregable de tu informe de prácticas en PDF. Consulta la estructura para prepararlo; no la adjuntes en reemplazo del informe."},
            {"RQ-05","Historial académico","Documento mencionado en el levantamiento. Confirma con Secretaría su vigencia y las condiciones aplicables al trámite."},
            {"RQ-06","Constancia o constancia de servicios legalizada","Se conserva la denominación del BPMN. Secretaría debe precisar el documento aceptado y las condiciones de legalización."}
        };
        for(var item:items){int numero=Integer.parseInt(item[0].substring(3));jdbc.update("INSERT INTO requisito_documental(id,catalogo_id,codigo,nombre,descripcion,orden) VALUES(?,?,?,?,?,?)",UUID.fromString(String.format("20000000-0000-0000-0000-%012d",numero)),catalogo,item[0],item[1],item[2],numero);}
        }
        jdbc.update("INSERT INTO requisito_documental(id,catalogo_id,codigo,nombre,descripcion,orden) VALUES(?,?,'REF-01','Estructura del informe de prácticas','Material de consulta para elaborar el informe. No es un adjunto de la solicitud. El archivo oficial está pendiente de publicación.',7) ON CONFLICT(catalogo_id,codigo) DO NOTHING",UUID.fromString("20000000-0000-0000-0000-000000000007"),catalogo);
        jdbc.update("INSERT INTO politica_presentacion(escuela_id,version,fuente,confirmado_institucionalmente,tipos_requeridos) VALUES(?,?,?,false,ARRAY['RQ-01','RQ-02','RQ-03','RQ-05','RQ-06']) ON CONFLICT(escuela_id) DO NOTHING",escuela,"cu02-equipo-v2-sin-guia-v1","Cinco adjuntos vigentes; la Guía de la Comisión fue retirada por indicación del responsable. RQ-03 es el primer entregable del informe; la estructura es material de consulta. Pendiente de validación institucional. PDF: 10 MB por archivo y 50 MB por envío.");
    }
}
